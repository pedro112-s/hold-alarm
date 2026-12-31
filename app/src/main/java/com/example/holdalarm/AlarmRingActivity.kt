package com.example.holdalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class AlarmRingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmAudioPlayer.start(this)

        setContent {
            MaterialTheme {
                HoldToStopScreen(
                    holdDurationSeconds = 60,
                    onStopped = {
                        AlarmAudioPlayer.stop()
                        finish()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            AlarmAudioPlayer.stop()
        }
    }
}

@Composable
fun HoldToStopScreen(
    holdDurationSeconds: Int,
    onStopped: () -> Unit
) {
    var isHolding by remember { mutableStateOf(false) }
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    val targetMillis = holdDurationSeconds * 1000L

    LaunchedEffect(isHolding) {
        if (!isHolding) {
            elapsedMillis = 0L
            return@LaunchedEffect
        }
        val startTime = System.currentTimeMillis() - elapsedMillis
        while (isHolding && elapsedMillis < targetMillis) {
            elapsedMillis = System.currentTimeMillis() - startTime
            delay(50L)
        }
        if (elapsedMillis >= targetMillis) {
            onStopped()
        }
    }

    val progress = (elapsedMillis.toFloat() / targetMillis.toFloat()).coerceIn(0f, 1f)
    val remainingSeconds = ((targetMillis - elapsedMillis + 999L) / 1000L)
        .coerceIn(0L, holdDurationSeconds.toLong())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ALARM BERBUNYI", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text(
            if (isHolding) "Jangan lepas! Sisa $remainingSeconds detik"
            else "Tekan dan tahan tombol di bawah selama 1 menit"
        )
        Spacer(Modifier.height(24.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        )
        Spacer(Modifier.height(32.dp))

        Surface(
            color = if (isHolding) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isHolding = true
                            try {
                                tryAwaitRelease()
                            } finally {
                                isHolding = false
                            }
                        }
                    )
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (isHolding) "MENAHAN... (${(progress * 100).toInt()}%)" else "TAHAN UNTUK HENTIKAN",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

