package com.tlatronik.caffeinate.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import kotlinx.coroutines.delay

class KeepAwakeActivity : ComponentActivity() {

    override fun onStop() {
        super.onStop()
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        val minutes = intent.getIntExtra(EXTRA_MINUTES, 0)
        setContent {
            MaterialTheme {
                KeepAwakeScreen(
                    minutes = minutes,
                    onDone = { finish() },
                )
            }
        }
    }

    companion object {
        const val EXTRA_MINUTES = "minutes"
    }
}

@Composable
private fun KeepAwakeScreen(minutes: Int, onDone: () -> Unit) {
    val endAt = remember { System.currentTimeMillis() + minutes * 60_000L }
    var remainingMillis by remember { mutableLongStateOf(minutes * 60_000L) }
    var stopped by remember { mutableStateOf(false) }

    LaunchedEffect(minutes) {
        if (minutes == 0) return@LaunchedEffect
        while (remainingMillis > 0 && !stopped) {
            delay(1_000)
            remainingMillis = (endAt - System.currentTimeMillis()).coerceAtLeast(0)
        }
        if (!stopped) onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (minutes == 0) "Awake" else "Awake ${formatRemaining(remainingMillis)}",
            style = MaterialTheme.typography.title3,
        )
        Button(onClick = {
            stopped = true
            onDone()
        }) {
            Text("Stop")
        }
    }
}

private fun formatRemaining(millis: Long): String {
    val total = (millis / 1000).toInt()
    return "%d:%02d".format(total / 60, total % 60)
}

