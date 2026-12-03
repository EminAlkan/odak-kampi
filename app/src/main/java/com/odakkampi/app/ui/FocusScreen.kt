@file:OptIn(ExperimentalLayoutApi::class)

package com.odakkampi.app.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odakkampi.app.ads.AdManager
import com.odakkampi.app.data.Exams
import com.odakkampi.app.data.Repo
import kotlinx.coroutines.delay

private val durations = listOf(25, 45, 60, 90)

@Composable
fun FocusScreen(activity: Activity) {
    val profile by Repo.profile.collectAsState()
    val timer by Repo.timer.collectAsState()
    val sessions by Repo.sessions.collectAsState()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timer.running) {
        while (timer.running) {
            now = System.currentTimeMillis()
            Repo.checkCompletion()
            delay(500)
        }
    }

    val subjects = Exams.subjects(profile.exam)
    var subject by rememberSaveable { mutableStateOf(subjects.first()) }
    var minutes by rememberSaveable { mutableIntStateOf(25) }
    var confirmQuit by remember { mutableStateOf(false) }

    val daysLeft = Repo.daysUntil(profile.examDate)
    val today = Repo.todayMinutes(sessions)
    val streak = Repo.streak(sessions)
    val weekTotal = Repo.weekByDay(sessions).sum()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Üst bilgi
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (profile.name.isNotBlank()) "Merhaba, ${profile.name}" else "Merhaba",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Bugün de başarırız", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            if (daysLeft >= 0) {
                Column(
                    Modifier
                        .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("$daysLeft", color = MaterialTheme.colorScheme.background, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("gün kaldı · ${profile.exam}", color = MaterialTheme.colorScheme.background, fontSize = 11.sp)
                }
            }
        }

        // Sayaç kartı
        AppCard {
            if (timer.running) {
                val total = (timer.endAt - timer.startAt).coerceAtLeast(1L)
                val remaining = (timer.endAt - now).coerceAtLeast(0L)
                val progress = 1f - remaining.toFloat() / total
                val mm = remaining / 60_000
                val ss = (remaining / 1000) % 60
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${timer.subject} · ${timer.minutes} dk", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Box(contentAlignment = Alignment.BottomCenter) {
                        PlantRing(progress, withered = false, modifier = Modifier.size(200.dp))
                        Text(
                            String.format(TR, "%02d:%02d", mm, ss),
                            fontSize = 34.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(bottom = 30.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Telefonu bırak. Ekranı kapatabilirsin; ama başka uygulamaya geçersen fidan solar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { confirmQuit = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Vazgeç")
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    PlantRing(0f, withered = false, modifier = Modifier.size(150.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Ne çalışacaksın?", fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { s ->
                            FilterChip(selected = s == subject, onClick = { subject = s }, label = { Text(s) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Süre", fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        durations.forEach { d ->
                            FilterChip(selected = d == minutes, onClick = { minutes = d }, label = { Text("$d dk") })
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { Repo.startTimer(minutes, subject) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Odaklanmaya başla", fontSize = 16.sp) }
                }
            }
        }

        // Günlük özet
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("Bugün", formatMinutes(today), Modifier.weight(1f))
            StatTile("Bu hafta", formatMinutes(weekTotal), Modifier.weight(1f))
            StatTile("Seri", "$streak gün", Modifier.weight(1f), highlight = true)
        }

        // Haftalık hedef
        AppCard {
            val goalMin = profile.weeklyGoalHours * 60
            val ratio = if (goalMin == 0) 0f else (weekTotal.toFloat() / goalMin).coerceIn(0f, 1f)
            Row {
                Text("Haftalık hedef", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${formatMinutes(weekTotal)} / ${profile.weeklyGoalHours} sa", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text("Vazgeçmek istiyor musun?") },
            text = { Text("Bu oturum sayılmaz ve fidan solar.") },
            confirmButton = {
                TextButton(onClick = { confirmQuit = false; Repo.failTimer() }) { Text("Vazgeç") }
            },
            dismissButton = {
                TextButton(onClick = { confirmQuit = false }) { Text("Devam et") }
            }
        )
    }

    timer.lastResult?.let { result ->
        val done = result == "done"
        AlertDialog(
            onDismissRequest = { },
            icon = { PlantRing(if (done) 1f else 0.5f, withered = !done, modifier = Modifier.size(96.dp)) },
            title = { Text(if (done) "Tebrikler! 🌱" else "Fidan soldu 🥀") },
            text = {
                Text(
                    if (done) "${timer.lastMinutes} dakikalık ${timer.subject} oturumunu tamamladın. Böyle devam!"
                    else "Oturum yarıda kaldı. Bir dahaki sefere telefonu bırakmayı dene, başarabilirsin."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.clearResult()
                    if (done) AdManager.maybeShowInterstitial(activity)
                }) { Text("Tamam") }
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    val bg = if (highlight) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer
    val fg = if (highlight) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    Column(
        modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, color = if (highlight) fg else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
    }
}
