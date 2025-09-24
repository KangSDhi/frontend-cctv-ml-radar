package com.example.mycctvradar.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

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
    val endMonThu = LocalTime.of(15, 10)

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