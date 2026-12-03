package com.odakkampi.app.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odakkampi.app.BuildConfig
import com.odakkampi.app.ads.AdManager
import com.odakkampi.app.data.Profile
import com.odakkampi.app.data.Repo
import java.util.Calendar

/** Play Store için zorunlu gizlilik politikası sayfası. Yayınlanınca bu adres güncellenecek. */
const val PRIVACY_URL = "https://eminalkan.github.io/odak-kampi/gizlilik.html"

/** İlk açılışta ve ayarlarda kullanılan profil formu */
@Composable
private fun ProfileForm(
    initial: Profile,
    buttonText: String,
    onSave: (Profile) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial.name) }
    var exam by remember { mutableStateOf(initial.exam) }
    var examDate by remember { mutableLongStateOf(initial.examDate) }
    var goal by remember { mutableFloatStateOf(initial.weeklyGoalHours.toFloat()) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
            value = name, onValueChange = { name = it.take(20) },
            label = { Text("Adın") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Text("Hangi sınava hazırlanıyorsun?", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("YKS", "KPSS").forEach { e ->
                FilterChip(selected = exam == e, onClick = { exam = e }, label = { Text(e) })
            }
        }
        Text("Sınav tarihi", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = {
            val c = Calendar.getInstance()
            if (examDate > 0) c.timeInMillis = examDate
            DatePickerDialog(context, { _, y, m, d ->
                examDate = Calendar.getInstance().apply { set(y, m, d, 9, 0, 0) }.timeInMillis
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (examDate > 0) formatDate(examDate) else "Tarih seç (ÖSYM takviminden)")
        }
        Row {
            Text("Haftalık hedef", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${goal.toInt()} saat", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = goal, onValueChange = { goal = it }, valueRange = 5f..60f, steps = 10)
        Button(
            onClick = {
                onSave(initial.copy(
                    name = name.trim(), exam = exam, examDate = examDate,
                    weeklyGoalHours = goal.toInt(), onboarded = true
                ))
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text(buttonText, fontSize = 16.sp) }
    }
}

@Composable
fun OnboardingScreen() {
    val profile by Repo.profile.collectAsState()
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PlantRing(0.6f, withered = false, modifier = Modifier.size(120.dp).align(Alignment.CenterHorizontally))
        Text("Odak Kampı'na hoş geldin", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Telefonu bırak, fidanını büyüt. Çalışma sürelerini ve deneme netlerini tek yerde takip et.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ProfileForm(profile, "Başlayalım") { Repo.saveProfile(it) }
    }
}

@Composable
fun SettingsScreen(activity: Activity) {
    val profile by Repo.profile.collectAsState()
    val context = LocalContext.current
    var saved by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profil", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        AppCard {
            ProfileForm(profile, if (saved) "Kaydedildi ✓" else "Kaydet") {
                Repo.saveProfile(it); saved = true
            }
        }

        // Ödüllü reklam: isteğe bağlı
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B1A2E), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.SmartDisplay, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Reklamsız gün kazan", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    if (Repo.isAdFree()) "Şu an reklamsız kullanıyorsun"
                    else "Kısa bir video izle, 24 saat reklam görme",
                    color = Color(0xFFC9C8D8), fontSize = 12.sp
                )
            }
            Button(onClick = { AdManager.showRewarded(activity) }) { Text("İzle") }
        }

        AppCard {
            TextButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)))
            }) { Text("Gizlilik politikası") }
            Text(
                "Tüm verilerin yalnızca bu telefonda saklanır. Sürüm ${BuildConfig.VERSION_NAME}",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
    }
}
