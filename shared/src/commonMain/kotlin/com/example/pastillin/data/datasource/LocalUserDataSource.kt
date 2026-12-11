package com.example.pastillin.data.datasource

import com.example.pastillin.data.model.UserDto
import com.example.pastillin.ui.home.MedicationItem
import kotlinx.serialization.json.Json

object LocalUserDataSource {
    const val MAX_ACCOUNTS = 2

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
            }
        ]
    """.trimIndent()

    private val jsonFormatter = Json {
        ignoreUnknownKeys = true
    }

    private val mutableUsersList: MutableList<UserDto> by lazy {
        jsonFormatter.decodeFromString<List<UserDto>>(initialUsersJson).toMutableList()
    }

    private val userMedicationsMap: MutableMap<String, MutableList<MedicationItem>> = mutableMapOf(
        "u1" to mutableListOf(
            MedicationItem(id = "m1", userId = "u1", patientName = "Don Roberto Pérez", name = "Paracetamol", dose = "1 Pastilla (500mg)", scheduleTime = "08:00 AM", frequencyHours = "Cada 8 horas", durationDays = "7 Días", imageEmoji = "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400"),
            MedicationItem(id = "m2", userId = "u1", patientName = "Don Roberto Pérez", name = "Losartán", dose = "1 Pastilla (50mg)", scheduleTime = "10:00 AM", frequencyHours = "Hora fija (Diaria)", durationDays = "30 Días", imageEmoji = "⚪", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1471864190281-a93a3070b6de?w=400"),
            MedicationItem(id = "m3", userId = "u1", patientName = "Don Roberto Pérez", name = "Omeprazol", dose = "1 Cápsula (20mg)", scheduleTime = "08:00 PM", frequencyHours = "Cada 12 horas", durationDays = "14 Días", imageEmoji = "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1550572017-edd951aa8f72?w=400")
        )
    )

    fun getUsers(): List<UserDto> {
        return mutableUsersList.toList()
    }

    fun canAddMoreAccounts(): Boolean {
        return mutableUsersList.size < MAX_ACCOUNTS
    }

    fun addUser(user: UserDto): Boolean {
        if (!canAddMoreAccounts() && mutableUsersList.none { it.id == user.id }) {
            return false
        }
        if (mutableUsersList.none { it.id == user.id }) {
            mutableUsersList.add(user)
        }
        if (!userMedicationsMap.containsKey(user.id)) {
            userMedicationsMap[user.id] = mutableListOf()
        }
        return true
    }

    fun deleteUser(userId: String) {
        mutableUsersList.removeAll { it.id == userId }
        userMedicationsMap.remove(userId)
    }

    fun getMedications(userId: String = "u1"): List<MedicationItem> {
        val userList = userMedicationsMap[userId]
        if (userList != null) return userList.toList()
        return userMedicationsMap.getOrPut(userId) { mutableListOf() }.toList()
    }

    fun addMedication(item: MedicationItem, userId: String = "u1") {
        val userList = userMedicationsMap.getOrPut(userId) { mutableListOf() }
        val newItem = item.copy(userId = userId)
        if (userList.none { it.id == newItem.id }) {
            userList.add(newItem)
        }
    }

    fun deleteMedication(id: String, userId: String = "u1") {
        userMedicationsMap[userId]?.removeAll { it.id == id }
    }
}
