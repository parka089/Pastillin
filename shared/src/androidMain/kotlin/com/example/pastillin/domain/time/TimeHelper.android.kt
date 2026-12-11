package com.example.pastillin.domain.time

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun getCurrentFormattedTime(): String {
    val sdf12 = SimpleDateFormat("hh:mm a", Locale.US)
    val sdf24 = SimpleDateFormat("HH:mm", Locale.US)
    val now = Date()
    val time12 = sdf12.format(now).uppercase()
    val time24 = sdf24.format(now)
    return "$time12 | $time24"
}

actual fun getCurrentTimeMs(): Long = System.currentTimeMillis()
