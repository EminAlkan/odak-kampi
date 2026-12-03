package com.odakkampi.app.data

data class Profile(
    val name: String = "",
    val exam: String = "YKS",          // "YKS" ya da "KPSS"
    val examDate: Long = 0L,           // sınav günü (ms), 0 = belirtilmedi
    val weeklyGoalHours: Int = 20,
    val onboarded: Boolean = false,
    val installTime: Long = 0L,
    val adFreeUntil: Long = 0L
)

data class FocusSession(
    val start: Long,
    val minutes: Int,
    val subject: String,
    val completed: Boolean
)

data class Section(
    val name: String,
    val total: Int,
    val dogru: Int,
    val yanlis: Int
) {
    /** ÖSYM kuralı: 4 yanlış 1 doğruyu götürür. */
    val net: Double get() = dogru - yanlis / 4.0
    val bos: Int get() = (total - dogru - yanlis).coerceAtLeast(0)
}

data class Deneme(
    val id: Long,
    val type: String,
    val title: String,
    val date: Long,
    val sections: List<Section>
) {
    val net: Double get() = sections.sumOf { it.net }
}

data class TimerState(
    val running: Boolean = false,
    val startAt: Long = 0L,
    val endAt: Long = 0L,
    val minutes: Int = 25,
    val subject: String = "",
    val leftAt: Long = 0L,
    /** "done", "failed" ya da null */
    val lastResult: String? = null,
    val lastMinutes: Int = 0
)

object Exams {
    /** Bölüm adı ve soru sayısı. Soru sayısı yalnızca giriş sınırı olarak kullanılır. */
    val templates: Map<String, List<Pair<String, Int>>> = linkedMapOf(
        "TYT" to listOf(
            "Türkçe" to 40, "Sosyal Bilimler" to 20,
            "Temel Matematik" to 40, "Fen Bilimleri" to 20
        ),
        "AYT Sayısal" to listOf(
            "Matematik" to 40, "Fizik" to 14, "Kimya" to 13, "Biyoloji" to 13
        ),
        "AYT Eşit Ağırlık" to listOf(
            "Matematik" to 40, "Edebiyat" to 24, "Tarih-1" to 10, "Coğrafya-1" to 6
        ),
        "AYT Sözel" to listOf(
            "Edebiyat" to 24, "Tarih-1" to 10, "Coğrafya-1" to 6, "Tarih-2" to 11,
            "Coğrafya-2" to 11, "Felsefe Grubu" to 12, "Din Kültürü" to 6
        ),
        "KPSS GY-GK" to listOf(
            "Türkçe" to 30, "Matematik" to 30, "Tarih" to 27,
            "Coğrafya" to 18, "Vatandaşlık" to 9, "Güncel Bilgiler" to 6
        )
    )

    fun denemeTypes(exam: String): List<String> =
        if (exam == "KPSS") listOf("KPSS GY-GK")
        else listOf("TYT", "AYT Sayısal", "AYT Eşit Ağırlık", "AYT Sözel")

    fun subjects(exam: String): List<String> =
        if (exam == "KPSS") listOf(
            "Türkçe", "Matematik", "Tarih", "Coğrafya", "Vatandaşlık", "Güncel", "Deneme"
        ) else listOf(
            "Matematik", "Geometri", "Türkçe", "Fizik", "Kimya", "Biyoloji",
            "Edebiyat", "Tarih", "Coğrafya", "Felsefe", "Din", "Deneme"
        )
}
