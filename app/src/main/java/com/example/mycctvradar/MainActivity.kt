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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import com.example.mycctvradar.services.CCTVForegroundService
import com.example.mycctvradar.ui.screen.CCTVScreen
import com.example.mycctvradar.ui.theme.MyCCTVRadarTheme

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
        startCCTVService(this)
        enableEdgeToEdge()
        setContent {
            MyCCTVRadarTheme {
                CCTVScreen()
            }
        }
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

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyCCTVRadarTheme {
        Greeting("Android")
    }
}