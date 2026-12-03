package com.odakkampi.app.data

import android.content.Context
import android.content.SharedPreferences
import com.odakkampi.app.notify.TimerAlarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/**
 * Uygulamanın tüm verisi telefonda saklanır (SharedPreferences + JSON).
 * Sunucu yoktur; kullanıcı verisi cihazdan çıkmaz.
 */
object Repo {
    private lateinit var prefs: SharedPreferences
    private lateinit var appContext: Context

    private val _profile = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile

    private val _sessions = MutableStateFlow<List<FocusSession>>(emptyList())
    val sessions: StateFlow<List<FocusSession>> = _sessions

    private val _denemeler = MutableStateFlow<List<Deneme>>(emptyList())
    val denemeler: StateFlow<List<Deneme>> = _denemeler

    private val _timer = MutableStateFlow(TimerState())
    val timer: StateFlow<TimerState> = _timer

    /** Kullanıcı uygulamadan çıkarsa bu kadar süre içinde dönerse fidan solmaz. */
    private const val GRACE_MS = 10_000L

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        appContext = context.applicationContext
        prefs = appContext.getSharedPreferences("odak", Context.MODE_PRIVATE)
        _profile.value = readProfile()
        _sessions.value = readSessions()
        _denemeler.value = readDenemeler()
        _timer.value = readTimer()
        if (_profile.value.installTime == 0L) {
            saveProfile(_profile.value.copy(installTime = System.currentTimeMillis()))
        }
    }

    // ---------- Profil ----------

    fun saveProfile(p: Profile) {
        _profile.value = p
        prefs.edit().putString("profile", JSONObject().apply {
            put("name", p.name)
            put("exam", p.exam)
            put("examDate", p.examDate)
            put("weeklyGoalHours", p.weeklyGoalHours)
            put("onboarded", p.onboarded)
            put("installTime", p.installTime)
            put("adFreeUntil", p.adFreeUntil)
        }.toString()).apply()
    }

    fun isAdFree(): Boolean = System.currentTimeMillis() < _profile.value.adFreeUntil

    fun grantAdFreeDay() {
        val base = maxOf(System.currentTimeMillis(), _profile.value.adFreeUntil)
        saveProfile(_profile.value.copy(adFreeUntil = base + 24L * 60 * 60 * 1000))
    }

    private fun readProfile(): Profile {
        val s = prefs.getString("profile", null) ?: return Profile()
        return try {
            val o = JSONObject(s)
            Profile(
                name = o.optString("name"),
                exam = o.optString("exam", "YKS"),
                examDate = o.optLong("examDate"),
                weeklyGoalHours = o.optInt("weeklyGoalHours", 20),
                onboarded = o.optBoolean("onboarded"),
                installTime = o.optLong("installTime"),
                adFreeUntil = o.optLong("adFreeUntil")
            )
        } catch (e: Exception) {
            Profile()
        }
    }

    // ---------- Odak sayacı ----------

    fun startTimer(minutes: Int, subject: String) {
        val now = System.currentTimeMillis()
        val t = TimerState(
            running = true, startAt = now, endAt = now + minutes * 60_000L,
            minutes = minutes, subject = subject
        )
        saveTimer(t)
        TimerAlarm.schedule(appContext, t.endAt)
    }

    /** Kullanıcı "Vazgeç" derse ya da uygulamadan uzun süre çıkarsa. */
    fun failTimer() {
        val t = _timer.value
        if (!t.running) return
        addSession(FocusSession(t.startAt, t.minutes, t.subject, completed = false))
        TimerAlarm.cancel(appContext)
        saveTimer(TimerState(minutes = t.minutes, subject = t.subject, lastResult = "failed", lastMinutes = t.minutes))
    }

    fun checkCompletion() {
        val t = _timer.value
        if (t.running && System.currentTimeMillis() >= t.endAt && t.leftAt == 0L) {
            addSession(FocusSession(t.startAt, t.minutes, t.subject, completed = true))
            TimerAlarm.cancel(appContext)
            saveTimer(TimerState(minutes = t.minutes, subject = t.subject, lastResult = "done", lastMinutes = t.minutes))
        }
    }

    fun clearResult() {
        saveTimer(_timer.value.copy(lastResult = null))
    }

    /** Uygulama arka plana geçti. Ekran kapandıysa sorun yok; başka uygulamaya geçildiyse not alınır. */
    fun onAppBackground(screenOn: Boolean) {
        val t = _timer.value
        if (t.running && screenOn && t.leftAt == 0L) {
            saveTimer(t.copy(leftAt = System.currentTimeMillis()))
        }
    }

    fun onAppForeground() {
        val t = _timer.value
        if (t.running && t.leftAt > 0L) {
            val now = System.currentTimeMillis()
            val leftDuringSession = t.leftAt < t.endAt
            val awayTooLong = minOf(now, t.endAt) - t.leftAt > GRACE_MS
            if (leftDuringSession && awayTooLong) {
                failTimer()
                return
            }
            saveTimer(t.copy(leftAt = 0L))
        }
        checkCompletion()
    }

    private fun saveTimer(t: TimerState) {
        _timer.value = t
        prefs.edit().putString("timer", JSONObject().apply {
            put("running", t.running)
            put("startAt", t.startAt)
            put("endAt", t.endAt)
            put("minutes", t.minutes)
            put("subject", t.subject)
            put("leftAt", t.leftAt)
            put("lastResult", t.lastResult ?: "")
            put("lastMinutes", t.lastMinutes)
        }.toString()).apply()
    }

    private fun readTimer(): TimerState {
        val s = prefs.getString("timer", null) ?: return TimerState()
        return try {
            val o = JSONObject(s)
            TimerState(
                running = o.optBoolean("running"),
                startAt = o.optLong("startAt"),
                endAt = o.optLong("endAt"),
                minutes = o.optInt("minutes", 25),
                subject = o.optString("subject"),
                leftAt = o.optLong("leftAt"),
                lastResult = o.optString("lastResult").ifEmpty { null },
                lastMinutes = o.optInt("lastMinutes")
            )
        } catch (e: Exception) {
            TimerState()
        }
    }

    // ---------- Oturumlar ----------

    private fun addSession(s: FocusSession) {
        val list = (_sessions.value + s).takeLast(2000)
        _sessions.value = list
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("start", it.start); put("minutes", it.minutes)
                put("subject", it.subject); put("completed", it.completed)
            })
        }
        prefs.edit().putString("sessions", arr.toString()).apply()
    }

    private fun readSessions(): List<FocusSession> {
        val s = prefs.getString("sessions", null) ?: return emptyList()
        return try {
            val arr = JSONArray(s)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                FocusSession(o.getLong("start"), o.getInt("minutes"), o.optString("subject"), o.optBoolean("completed"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ---------- Denemeler ----------

    fun addDeneme(d: Deneme) {
        writeDenemeler((_denemeler.value + d).sortedByDescending { it.date })
    }

    fun deleteDeneme(id: Long) {
        writeDenemeler(_denemeler.value.filterNot { it.id == id })
    }

    private fun writeDenemeler(list: List<Deneme>) {
        _denemeler.value = list
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id); put("type", d.type); put("title", d.title); put("date", d.date)
                put("sections", JSONArray().apply {
                    d.sections.forEach { s ->
                        put(JSONObject().apply {
                            put("name", s.name); put("total", s.total)
                            put("dogru", s.dogru); put("yanlis", s.yanlis)
                        })
                    }
                })
            })
        }
        prefs.edit().putString("denemeler", arr.toString()).apply()
    }

    private fun readDenemeler(): List<Deneme> {
        val s = prefs.getString("denemeler", null) ?: return emptyList()
        return try {
            val arr = JSONArray(s)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val sa = o.getJSONArray("sections")
                Deneme(
                    id = o.getLong("id"),
                    type = o.optString("type"),
                    title = o.optString("title"),
                    date = o.getLong("date"),
                    sections = (0 until sa.length()).map { j ->
                        val so = sa.getJSONObject(j)
                        Section(so.optString("name"), so.optInt("total"), so.optInt("dogru"), so.optInt("yanlis"))
                    }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ---------- İstatistik yardımcıları ----------

    fun startOfDay(time: Long): Long = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    /** Bu haftanın pazartesisi 00:00 */
    fun startOfWeek(time: Long = System.currentTimeMillis()): Long = Calendar.getInstance().apply {
        timeInMillis = startOfDay(time)
        val dow = get(Calendar.DAY_OF_WEEK) // Pazar=1 ... Cumartesi=7
        val diff = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        add(Calendar.DAY_OF_YEAR, -diff)
    }.timeInMillis

    fun minutesBetween(list: List<FocusSession>, from: Long, to: Long): Int =
        list.filter { it.completed && it.start in from until to }.sumOf { it.minutes }

    fun todayMinutes(list: List<FocusSession>): Int {
        val s = startOfDay(System.currentTimeMillis())
        return minutesBetween(list, s, s + DAY)
    }

    /** Pazartesiden pazara 7 günün dakikaları */
    fun weekByDay(list: List<FocusSession>): List<Int> {
        val w = startOfWeek()
        return (0 until 7).map { i ->
            val from = dayOffset(w, i)
            minutesBetween(list, from, dayOffset(w, i + 1))
        }
    }

    fun streak(list: List<FocusSession>): Int {
        val days = list.filter { it.completed }.map { startOfDay(it.start) }.toSet()
        var day = startOfDay(System.currentTimeMillis())
        if (day !in days) day = dayOffset(day, -1)
        var count = 0
        while (day in days) {
            count++
            day = dayOffset(day, -1)
        }
        return count
    }

    fun weekBySubject(list: List<FocusSession>): List<Pair<String, Int>> {
        val w = startOfWeek()
        return list.filter { it.completed && it.start >= w }
            .groupBy { it.subject }
            .map { (k, v) -> k to v.sumOf { it.minutes } }
            .sortedByDescending { it.second }
    }

    fun daysUntil(target: Long): Int {
        if (target == 0L) return -1
        val diff = startOfDay(target) - startOfDay(System.currentTimeMillis())
        return Math.round(diff / DAY.toDouble()).toInt()
    }

    private fun dayOffset(day: Long, n: Int): Long = Calendar.getInstance().apply {
        timeInMillis = day
        add(Calendar.DAY_OF_YEAR, n)
    }.timeInMillis

    private const val DAY = 24L * 60 * 60 * 1000
}
