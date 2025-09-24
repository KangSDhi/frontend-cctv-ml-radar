package com.example.mycctvradar

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.mycctvradar.ui.theme.MyCCTVRadarTheme
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0
            )
        }
        enableEdgeToEdge()
        setContent {
            MyCCTVRadarTheme {
                CCTVScreen()
            }
        }

        startCCTVService(this)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun startCCTVService(context: Context) {
    val serviceIntent = Intent(context, CCTVForegroundService::class.java)
    context.startForegroundService(serviceIntent)
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CCTVScreen(){

    var response by remember { mutableStateOf<CCTVResponse?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val newData = fetchCCTVList()
                response = newData
                error = null
            } catch (e: Exception) {
                error = e.localizedMessage
            }
            delay(2000) // interval 2 detik
        }

    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                error != null -> Text("Error: $error")
                response == null -> CircularProgressIndicator()
                else -> {
                    val list = response!!.data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(item.nama_cctv, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Objek Orang / Sepeda Motor : ${item.objek}")
                                    Text("Waktu: ${formatDate(item.waktu)}")
                                    Text("Status: ${getAnomaliStatus(item.objek, item.waktu)}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatDate(isoString: String): String {
    val zonedDateTime = ZonedDateTime.parse(isoString)
    val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy HH:mm", Locale("id", "ID"))
    return zonedDateTime.format(formatter)
}

/**
 * Menentukan apakah status "Anomali Terdeteksi" terpenuhi.
 *
 * @param objek Jumlah objek terdeteksi
 * @param isoString Tanggal & waktu dalam format ISO 8601
 * @return String status, misal "Anomali Terdeteksi" atau "Normal"
 */
@RequiresApi(Build.VERSION_CODES.O)
fun getAnomaliStatus(objek: Int, isoString: String): String {
    val dateTime = ZonedDateTime.parse(isoString)
    val day = dateTime.dayOfWeek
    val time = dateTime.toLocalTime()

    // Waktu batas
    val start = LocalTime.of(8, 30)

    // Senin–Kamis: 08:30–15:00
    val endMonThu = LocalTime.of(15, 0)

    // Jumat: 08:30–12:00
    val endFri = LocalTime.of(12, 0)

    val isWorkDay = day in DayOfWeek.MONDAY..DayOfWeek.THURSDAY
    val isFriday = day == DayOfWeek.FRIDAY

    val isInRangeMonThu = isWorkDay && time in start..endMonThu
    val isInRangeFri = isFriday && time in start..endFri

    return if (objek > 5 && (isInRangeMonThu || isInRangeFri)) {
        "Anomali Terdeteksi"
    } else {
        "Normal"
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyCCTVRadarTheme {
        Greeting("Android")
    }
}