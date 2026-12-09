package com.example.pastillin.domain.model

data class Medication(
    val id: String,
    val userId: String = "u1",
    val patientName: String = "",
    val name: String,
    val dose: String,
    val scheduleTime: String,
    val frequencyHours: String = "Cada 8 horas",
    val durationDays: String = "7 Días",
    val imageEmoji: String = "💊",
    val photoCaptured: Boolean = true,
    val instructions: String = "Tomar con abundante agua después de los alimentos.",
    val nextDoseTime: String = "Hoy, 08:00 PM",
    val photoUrl: String? = null
)
