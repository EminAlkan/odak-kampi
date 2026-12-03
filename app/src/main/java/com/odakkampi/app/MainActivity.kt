package com.odakkampi.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.odakkampi.app.ads.AdManager
import com.odakkampi.app.data.Repo
import com.odakkampi.app.ui.AddDenemeScreen
import com.odakkampi.app.ui.DenemeScreen
import com.odakkampi.app.ui.FocusScreen
import com.odakkampi.app.ui.OdakTheme
import com.odakkampi.app.ui.OnboardingScreen
import com.odakkampi.app.ui.SettingsScreen
import com.odakkampi.app.ui.StatsScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Repo.init(this)
        AdManager.init(this)
        setContent {
            OdakTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppRoot(this)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Repo.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            val pm = getSystemService(PowerManager::class.java)
            Repo.onAppBackground(screenOn = pm?.isInteractive ?: false)
        }
    }
}

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Odak", Icons.Outlined.Timer),
    Tab("İstatistik", Icons.Outlined.BarChart),
    Tab("Denemeler", Icons.AutoMirrored.Outlined.Assignment),
    Tab("Profil", Icons.Outlined.Person)
)

@Composable
private fun AppRoot(activity: MainActivity) {
    val profile by Repo.profile.collectAsState()
    val timer by Repo.timer.collectAsState()

    if (!profile.onboarded) {
        OnboardingScreen()
    } else {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var addingDeneme by rememberSaveable { mutableStateOf(false) }

        val context = LocalContext.current
        val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (addingDeneme) {
            BackHandler { addingDeneme = false }
            Box(Modifier.fillMaxSize().systemBarsPadding()) {
                AddDenemeScreen(onDone = { addingDeneme = false })
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    // Sayaç çalışırken alt menü gizlenir: odak bozulmasın
                    if (!timer.running) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                            tabs.forEachIndexed { i, t ->
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = { tab = i },
                                    icon = { Icon(t.icon, contentDescription = null) },
                                    label = { Text(t.label) }
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (if (timer.running) 0 else tab) {
                        0 -> FocusScreen(activity)
                        1 -> StatsScreen()
                        2 -> DenemeScreen(onAdd = { addingDeneme = true })
                        else -> SettingsScreen(activity)
                    }
                }
            }
        }
    }
}
