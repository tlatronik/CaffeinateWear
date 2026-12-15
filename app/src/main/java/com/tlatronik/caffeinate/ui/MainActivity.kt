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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
                MainScreen(
                    onPick = { minutes ->
                        startActivity(
                            Intent(this, KeepAwakeActivity::class.java)
                                .putExtra(KeepAwakeActivity.EXTRA_MINUTES, minutes),
                        )
                    },
                    onOpenSession = {
                        startActivity(Intent(this, KeepAwakeActivity::class.java))
                    },
                )
            }
        }
    }

    @Composable
    private fun MainScreen(onPick: (Int) -> Unit, onOpenSession: () -> Unit) {
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        val session = CaffeineSession.current(this)

        LaunchedEffect(Unit) {
            while (true) {
                delay(1_000)
                now = System.currentTimeMillis()
            }
        }

        ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
            if (session != null) {
                item {
                    Text(
                        text = session.endAt?.let { end ->
                            val total = ((end - now).coerceAtLeast(0) / 1000).toInt()
                            "Awake %d:%02d left".format(total / 60, total % 60)
                        } ?: "Awake · no timeout",
                        style = MaterialTheme.typography.body1,
                    )
                }
                item {
                    Button(
                        onClick = onOpenSession,
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        Text("View / Stop")
                    }
                }
            }
            items(count = KeepAwakeOptions.size) { index ->
                val option = KeepAwakeOptions[index]
                Button(
                    onClick = { onPick(option.minutes) },
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    Text(option.label)
                }
            }
        }
    }
}

