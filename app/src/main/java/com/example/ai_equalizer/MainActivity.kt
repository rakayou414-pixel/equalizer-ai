
package com.example.ai_equalizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EqualizerApp()
        }
    }
}

@Composable
fun EqualizerApp() {

    val bands = remember {
        mutableStateListOf(
            0f, 0f, 0f, 0f, 0f
        )
    }

    val frequencies = listOf(
        "60 Hz",
        "230 Hz",
        "910 Hz",
        "3.6 kHz",
        "14 kHz"
    )

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10131C)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                item {
                    Spacer(modifier = Modifier.height(25.dp))

                    Text(
                        text = "AI EQUALIZER",
                        color = Color.White,
                        fontSize = 28.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Audio Sound Controller",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(35.dp))

                    Text(
                        text = "EQUALIZER",
                        color = Color.Cyan,
                        fontSize = 20.sp
                    )

                    Spacer(modifier = Modifier.height(25.dp))
                }

                items(frequencies.indices.toList()) { index ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {

                        Text(
                            text = frequencies[index],
                            color = Color.White
                        )

                        Slider(
                            value = bands[index],
                            onValueChange = {
                                bands[index] = it
                            },
                            valueRange = -12f..12f
                        )

                        Text(
                            text = "${bands[index].toInt()} dB",
                            color = Color.Cyan
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(25.dp))

                    Button(
                        onClick = {
                            for (i in bands.indices) {
                                bands[i] = 0f
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("RESET EQUALIZER")
                    }
                }
            }
        }
    }
}
