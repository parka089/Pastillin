package com.example.pastillin.data.datasource

import com.example.pastillin.data.model.UserDto
import com.example.pastillin.ui.home.MedicationItem
import kotlinx.serialization.json.Json

object LocalUserDataSource {

    val initialUsersJson = """
        [
            {
                "id": "u1",
                "username": "roberto",
                "passwordHash": "roberto123",
                "fullName": "Don Roberto Pérez",
                "age": "72",
                "bloodType": "O+",
                "allergies": "Penicilina, Sulfa",
                "medicalConditions": "Hipertensión Arterial, Diabetes Tipo 2",
                "emergencyContact": "555-0192 (Hijo - Carlos)"
            },
            {
                "id": "u2",
                "username": "maria",
                "passwordHash": "maria123",
                "fullName": "Doña María López",
                "age": "68",
                "bloodType": "A+",
                "allergies": "Aspirina",
                "medicalConditions": "Artritis Reumatoide",
                "emergencyContact": "555-0482 (Hija - Ana)"
            }
        ]
    """.trimIndent()

    private val jsonFormatter = Json {
        ignoreUnknownKeys = true
    }

    private val mutableUsersList: MutableList<UserDto> by lazy {
        jsonFormatter.decodeFromString<List<UserDto>>(initialUsersJson).toMutableList()
    }

    val persistentMedications: MutableList<MedicationItem> = mutableListOf(
        MedicationItem("m1", userId = "u1", patientName = "Don Roberto Pérez", name = "Paracetamol", dose = "1 Pastilla (500mg)", scheduleTime = "08:00 AM", frequencyHours = "Cada 8 horas", durationDays = "7 Días", imageEmoji = "💊", photoCaptured = true),
        MedicationItem("m2", userId = "u1", patientName = "Don Roberto Pérez", name = "Losartán", dose = "1 Pastilla (50mg)", scheduleTime = "10:00 AM", frequencyHours = "Hora fija (Diaria)", durationDays = "30 Días", imageEmoji = "⚪", photoCaptured = true),
        MedicationItem("m3", userId = "u2", patientName = "Doña María López", name = "Omeprazol", dose = "1 Cápsula (20mg)", scheduleTime = "08:00 PM", frequencyHours = "Cada 12 horas", durationDays = "14 Días", imageEmoji = "💊", photoCaptured = true),
        MedicationItem("m4", userId = "u2", patientName = "Doña María López", name = "Calcio + VitD", dose = "1 Pastilla", scheduleTime = "09:00 AM", frequencyHours = "Hora fija (Diaria)", durationDays = "60 Días", imageEmoji = "⚪", photoCaptured = true)
    )

    fun getUsers(): List<UserDto> {
        return mutableUsersList
    }

    fun addUser(user: UserDto) {
        if (mutableUsersList.size >= 2) {
            throw IllegalStateException("Se ha alcanzado el límite máximo de 2 cuentas registradas en esta aplicación.")
        }
        mutableUsersList.add(user)
    }

    fun getMedications(): List<MedicationItem> {
        return persistentMedications.toList()
    }

    fun getMedicationsForUser(userId: String): List<MedicationItem> {
        return persistentMedications.filter { it.userId == userId || it.userId.isEmpty() }
    }

    fun addMedication(item: MedicationItem) {
        persistentMedications.add(item)
    }

    fun deleteMedication(id: String) {
        persistentMedications.removeAll { it.id == id }
    }
}
