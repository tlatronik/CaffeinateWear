package com.tlatronik.caffeinate.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.tlatronik.caffeinate.data.CaffeineSession
import com.tlatronik.caffeinate.data.KeepAwakeOptions
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen(onPick = { minutes ->
                    startActivity(
                        Intent(this, KeepAwakeActivity::class.java)
                            .putExtra(KeepAwakeActivity.EXTRA_MINUTES, minutes),
                    )
                })
            }
        }
    }

    @Composable
    private fun MainScreen(onPick: (Int) -> Unit) {
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

        LaunchedEffect(Unit) {
            while (true) {
                delay(1_000)
                now = System.currentTimeMillis()
            }
        }

        val session = CaffeineSession.current(this)

        ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    text = session?.endAt?.let { end ->
                        val total = ((end - now).coerceAtLeast(0) / 1000).toInt()
                        "Awake %d:%02d".format(total / 60, total % 60)
                    } ?: if (session != null) "Awake, no timeout" else "Not running",
                    style = MaterialTheme.typography.caption1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Button(
                    onClick = {
                        CaffeineSession.stop(this@MainActivity)
                        recreate()
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                ) {
                    Text("Stop", style = MaterialTheme.typography.button, textAlign = TextAlign.Center)
                }
            }
            items(count = KeepAwakeOptions.size) { index ->
                val option = KeepAwakeOptions[index]
                Button(
                    onClick = { onPick(option.minutes) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                ) {
                    Text(option.label, style = MaterialTheme.typography.caption1, textAlign = TextAlign.Center)
                }
            }
        }
    }
}


