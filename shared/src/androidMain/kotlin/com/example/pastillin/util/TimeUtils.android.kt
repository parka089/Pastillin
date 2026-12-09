package com.example.pastillin.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun getCurrentFormattedTime(): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.US)
    return sdf.format(Date()).uppercase()
}
