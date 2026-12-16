package com.kasatka.alauncher.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kasatka.alauncher.data.HomeRepository

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { HomeRepository(context) }
    var wallpaperUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            wallpaperUri = uri
            repo.setWallpaperUri(uri.toString())
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0f0f1a)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("Kasatka Launcher", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text("Настройте лаунчер", color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(48.dp))

            OutlinedButton(onClick = { picker.launch("image/*") }) {
                Text(if (wallpaperUri != null) "Обои выбраны ✓" else "Выбрать обои")
            }

            Spacer(Modifier.height(32.dp))

            Button(onClick = {
                repo.setOnboardingDone()
                onFinish()
            }) {
                Text("Начать")
            }
        }
    }
}