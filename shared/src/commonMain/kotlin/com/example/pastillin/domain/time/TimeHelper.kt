package com.example.pastillin.domain.time

expect fun getCurrentFormattedTime(): String
expect fun getCurrentTimeMs(): Long

fun isScheduledTimeMatched(nowFormatted: String, scheduleTime: String): Boolean {
    if (scheduleTime.isBlank()) return false
    val cleanSchedule = scheduleTime.trim().uppercase()
    val parts = nowFormatted.split(" | ")
    val time12 = parts.getOrNull(0)?.trim()?.uppercase() ?: ""
    val time24 = parts.getOrNull(1)?.trim()?.uppercase() ?: ""

    return cleanSchedule == time12 || cleanSchedule == time24 ||
           cleanSchedule.contains(time12) || time12.contains(cleanSchedule)
}

fun getRemainingTreatmentInfo(durationStr: String, startDateMs: Long = 0L): String {
    if (durationStr.isBlank()) return "⏳ 7 Días restantes"
    if (durationStr.contains("Continuo", ignoreCase = true)) {
        return "🔄 Tratamiento Continuo"
    }

    val totalDays = durationStr.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 7
    val currentMs = getCurrentTimeMs()
    val baseMs = if (startDateMs > 0) startDateMs else currentMs
    val daysPassed = maxOf(0, ((currentMs - baseMs) / (1000L * 60L * 60L * 24L)).toInt())
    val daysRemaining = maxOf(0, totalDays - daysPassed)

    return if (daysRemaining > 0) {
        "⏳ Quedan $daysRemaining Días (Día ${daysPassed + 1} de $totalDays)"
    } else {
        "🔴 Tratamiento Concluido"
    }
}
