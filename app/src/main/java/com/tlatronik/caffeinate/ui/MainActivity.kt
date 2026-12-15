package com.tlatronik.caffeinate.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.tlatronik.caffeinate.data.KeepAwakeOptions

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
}

@Composable
private fun MainScreen(onPick: (Int) -> Unit) {
    ScalingLazyColumn(modifier = Modifier.fillMaxSize()) {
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


