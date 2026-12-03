package com.odakkampi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odakkampi.app.ads.BannerAd
import com.odakkampi.app.data.Repo
import java.util.Calendar

private val dayNames = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

@Composable
fun StatsScreen() {
    val sessions by Repo.sessions.collectAsState()
    val week = Repo.weekByDay(sessions)
    val bySubject = Repo.weekBySubject(sessions)
    val todayIndex = run {
        val d = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (d == Calendar.SUNDAY) 6 else d - Calendar.MONDAY
    }
    val completed = sessions.count { it.completed }
    val failed = sessions.count { !it.completed }
    val total = sessions.filter { it.completed }.sumOf { it.minutes }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text("İstatistik", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Bu hafta ${formatMinutes(week.sum())} çalıştın",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
                )
            }

            AppCard {
                Text("Günlük çalışma", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                WeekBars(week, todayIndex, Modifier.fillMaxWidth().height(120.dp))
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    dayNames.forEachIndexed { i, n ->
                        Text(
                            n, fontSize = 11.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                            fontWeight = if (i == todayIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (i == todayIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AppCard {
                Text("Bu hafta derslere göre", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (bySubject.isEmpty()) {
                    Text(
                        "Henüz tamamlanmış oturum yok. İlk fidanını büyüt!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp
                    )
                } else {
                    val max = bySubject.maxOf { it.second }.coerceAtLeast(1)
                    bySubject.forEach { (name, min) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Text(name, fontSize = 13.sp, modifier = Modifier.weight(0.32f))
                            LinearProgressIndicator(
                                progress = { min.toFloat() / max },
                                modifier = Modifier.weight(0.46f).padding(top = 5.dp).height(8.dp),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(formatMinutes(min), fontSize = 12.sp, textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.22f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            AppCard {
                Text("Tüm zamanlar", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row {
                    Text("Toplam odak", modifier = Modifier.weight(1f)); Text(formatMinutes(total), fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    Text("Büyüyen fidan", modifier = Modifier.weight(1f)); Text("$completed", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Row {
                    Text("Solan fidan", modifier = Modifier.weight(1f)); Text("$failed", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        BannerAd()
    }
}
