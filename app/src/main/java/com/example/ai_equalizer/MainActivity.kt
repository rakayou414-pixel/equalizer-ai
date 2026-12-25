package com.example.ai_equalizer

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { EqualizerScreen(this) } }
    }
}

@Composable
private fun EqualizerScreen(context: Context) {
    val bands = remember { mutableStateListOf(*DoubleArray(10) { 0.0 }.toTypedArray()) }
    var genre by remember { mutableStateOf("Belum dianalisis") }
    var confidence by remember { mutableStateOf(0) }
    var source by remember { mutableStateOf("Belum aktif") }
    var level by remember { mutableStateOf(0.0) }
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Pilih sumber analisis") }
    val scope = rememberCoroutineScope()
    var recorder by remember { mutableStateOf<AudioRecord?>(null) }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            running = true
            source = "Mikrofon"
            status = "Menganalisis suara dari mikrofon"
            scope.launch(Dispatchers.IO) {
                val sampleRate = 44100
                val minBuffer = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                if (minBuffer <= 0) { status = "Perangkat tidak mendukung perekaman"; running = false; return@launch }
                val rec = AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuffer, 8192))
                recorder = rec
                try {
                    rec.startRecording()
                    val buffer = ShortArray(2048)
                    while (isActive && running) {
                        val n = rec.read(buffer, 0, buffer.size)
                        if (n > 0) {
                            val samples = DoubleArray(n) { buffer[it] / 32768.0 }
                            val result = AudioAnalyzer.analyze(samples, sampleRate)
                            level = result.rms
                            genre = result.genre
                            confidence = result.confidence
                        }
                    }
                } catch (_: SecurityException) {
                    status = "Izin mikrofon ditolak"
                } finally {
                    try { rec.stop() } catch (_: Exception) {}
                    rec.release()
                    recorder = null
                    running = false
                }
            }
        } else status = "Izin mikrofon diperlukan"
    }

    DisposableEffect(Unit) { onDispose { try { recorder?.stop(); recorder?.release() } catch (_: Exception) {} } }

    Column(Modifier.fillMaxSize().background(Color(0xFF10111A)).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("AI EQUALIZER", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text("Smart audio analysis • Manual EQ", color = Color(0xFF9FA6C7))
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1D2030))) {
            Column(Modifier.padding(16.dp)) {
                Text("LIVE MUSIC ANALYZER", color = Color(0xFFB8A5FF))
                Spacer(Modifier.height(8.dp))
                Text(genre, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text("Keyakinan perkiraan: $confidence%  •  RMS: ${"%.3f".format(level)}", color = Color.LightGray)
                Text("Sumber: $source", color = Color.LightGray)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (!running) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                permission.launch(Manifest.permission.RECORD_AUDIO)
                            } else permission.launch(Manifest.permission.RECORD_AUDIO)
                        } else { running = false; status = "Menghentikan analisis" }
                    }) { Text(if (running) "Stop mic" else "Analisis mic") }
                    OutlinedButton(onClick = { status = "Audio internal memerlukan izin MediaProjection; belum diaktifkan pada build awal." }) { Text("Audio internal") }
                }
                Text(status, color = Color(0xFFB8C0D9), style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("10-BAND MANUAL EQUALIZER", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text("Kontrol ini menyimpan nilai gain UI; DSP output belum dirutekan ke audio aplikasi lain.", color = Color(0xFF9FA6C7), style = MaterialTheme.typography.bodySmall)
        val labels = listOf("31 Hz","62 Hz","125 Hz","250 Hz","500 Hz","1 kHz","2 kHz","4 kHz","8 kHz","16 kHz")
        labels.forEachIndexed { index, label ->
            Column(Modifier.padding(vertical = 5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = Color.White)
                    Text("${"%.1f".format(bands[index])} dB", color = Color(0xFFB8A5FF))
                }
                Slider(value = bands[index].toFloat(), onValueChange = { bands[index] = it.toDouble() }, valueRange = -12f..12f)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { for (i in bands.indices) bands[i] = 0.0 }) { Text("Flat") }
            Button(onClick = {
                val preset = AudioAnalyzer.suggestPreset(genre)
                for (i in bands.indices) bands[i] = preset[i]
            }) { Text("AI Auto EQ") }
        }
        Text("AI Auto EQ mengisi rekomendasi gain. Mode tetap manual: kamu bisa mengubah setiap band.", color = Color(0xFF9FA6C7), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(20.dp))
        Text("Genre didukung: DJ / EDM, Dangdut, Koplo, Pop, Rock, Jazz, Reggae, Classical, Unknown.", color = Color.LightGray)
    }
}

private data class Analysis(val rms: Double, val centroid: Double, val lowRatio: Double, val highRatio: Double, val genre: String, val confidence: Int)

private object AudioAnalyzer {
    fun analyze(x: DoubleArray, sampleRate: Int): Analysis {
        if (x.isEmpty()) return Analysis(0.0, 0.0, 0.0, 0.0, "Tidak ada audio", 0)
        val rms = sqrt(x.sumOf { it * it } / x.size)
        // Lightweight windowed DFT feature extraction; suitable for prototype analysis windows.
        val n = minOf(512, x.size)
        var total = 0.0; var weighted = 0.0; var low = 0.0; var high = 0.0
        for (k in 1 until n / 2) {
            var re = 0.0; var im = 0.0
            for (i in 0 until n) {
                val w = 0.5 - 0.5 * cos(2.0 * PI * i / (n - 1))
                val a = 2.0 * PI * k * i / n
                re += x[i] * w * cos(a); im -= x[i] * w * sin(a)
            }
            val power = re * re + im * im
            val hz = k * sampleRate.toDouble() / n
            total += power; weighted += hz * power
            if (hz in 40.0..180.0) low += power
            if (hz in 4000.0..10000.0) high += power
        }
        val centroid = if (total > 0) weighted / total else 0.0
        val lowRatio = if (total > 0) low / total else 0.0
        val highRatio = if (total > 0) high / total else 0.0
        // Heuristic labels only. Production-grade genre recognition needs a trained model and validation data.
        val (label, conf) = when {
            rms < 0.008 -> "Audio sangat pelan / hening" to 45
            lowRatio > 0.48 && centroid > 1800 -> "DJ / EDM (perkiraan)" to 62
            lowRatio > 0.35 && centroid in 700.0..2600.0 -> "Dangdut / Koplo (perkiraan)" to 58
            centroid > 3500 -> "Rock / Pop cerah (perkiraan)" to 52
            centroid < 1100 -> "Bass-heavy / Reggae (perkiraan)" to 48
            else -> "Pop / campuran (perkiraan)" to 45
        }
        return Analysis(rms, centroid, lowRatio, highRatio, label, conf)
    }

    fun suggestPreset(genre: String): DoubleArray {
        val values = when {
            genre.contains("DJ") -> doubleArrayOf(5.0, 4.5, 3.0, 1.0, 0.0, -1.0, 1.0, 2.0, 3.0, 3.0)
            genre.contains("Dangdut") || genre.contains("Koplo") -> doubleArrayOf(4.0, 4.0, 2.5, 1.0, 1.5, 2.0, 1.5, 2.0, 2.0, 1.5)
            genre.contains("Rock") -> doubleArrayOf(3.0, 2.0, 1.0, 0.0, -1.0, 1.0, 2.5, 3.0, 3.0, 2.0)
            genre.contains("Reggae") -> doubleArrayOf(4.0, 3.0, 1.0, 0.0, 0.5, 1.0, 0.5, 1.0, 1.0, 0.5)
            else -> doubleArrayOf(2.0, 1.5, 1.0, 0.0, 0.5, 1.0, 1.0, 1.5, 1.5, 1.0)
        }
        return values
    }
}
