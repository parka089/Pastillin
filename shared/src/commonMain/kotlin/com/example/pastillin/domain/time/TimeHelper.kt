package com.example.pastillin.domain.time

expect fun getCurrentFormattedTime(): String

fun isScheduledTimeMatched(nowFormatted: String, scheduleTime: String): Boolean {
    if (scheduleTime.isBlank()) return false
    val cleanSchedule = scheduleTime.trim().uppercase()
    val parts = nowFormatted.split(" | ")
    val time12 = parts.getOrNull(0)?.trim()?.uppercase() ?: ""
    val time24 = parts.getOrNull(1)?.trim()?.uppercase() ?: ""

    return cleanSchedule == time12 || cleanSchedule == time24 ||
           cleanSchedule.contains(time12) || time12.contains(cleanSchedule)
}
