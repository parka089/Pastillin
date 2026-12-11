package com.example.pastillin.domain.time

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter

actual fun getCurrentFormattedTime(): String {
    val formatter12 = NSDateFormatter().apply {
        dateFormat = "hh:mm a"
    }
    val formatter24 = NSDateFormatter().apply {
        dateFormat = "HH:mm"
    }
    val now = NSDate()
    val time12 = formatter12.stringFromDate(now).uppercase()
    val time24 = formatter24.stringFromDate(now)
    return "$time12 | $time24"
}

actual fun getCurrentTimeMs(): Long = (NSDate().timeIntervalSince1990 * 1000).toLong()
