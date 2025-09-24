package com.example.mycctvradar.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale


@RequiresApi(Build.VERSION_CODES.O)
fun formatDate(isoString: String): String {
    val zonedDateTime = ZonedDateTime.parse(isoString)
    val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy HH:mm", Locale("id", "ID"))
    return zonedDateTime.format(formatter)
}