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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.tlatronik.caffeinate.data.CaffeineSession
import kotlinx.coroutines.delay

class KeepAwakeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        if (intent.hasExtra(EXTRA_MINUTES)) {
            CaffeineSession.start(this, intent.getIntExtra(EXTRA_MINUTES, 0))
        }

        setContent {
            MaterialTheme {
                KeepAwakeScreen(onDone = { finish() })
            }
        }
    }

    companion object {
        const val EXTRA_MINUTES = "minutes"
    }

    @Composable
    private fun KeepAwakeScreen(onDone: () -> Unit) {
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        val session = CaffeineSession.current(this)

        LaunchedEffect(Unit) {
            while (true) {
                delay(1_000)
                now = System.currentTimeMillis()
                if (CaffeineSession.current(this@KeepAwakeActivity) == null) {
                    onDone()
                    break
                }
            }
        }

        if (session == null) {
            onDone()
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = remainingLabel(session.endAt, now),
                style = MaterialTheme.typography.title3,
            )
            Button(onClick = {
                CaffeineSession.stop(this@KeepAwakeActivity)
                onDone()
            }) {
                Text("Stop")
            }
        }
    }

    private fun remainingLabel(endAt: Long?, now: Long): String {
        if (endAt == null) return "Awake · no timeout"
        val total = ((endAt - now).coerceAtLeast(0) / 1000).toInt()
        return "Awake %d:%02d".format(total / 60, total % 60)
    }
}
