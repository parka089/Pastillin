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
            MedicationItem("m1", "Paracetamol", "1 Pastilla (500mg)", "08:00 AM", "Cada 8 horas", "7 Días", "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400"),
            MedicationItem("m2", "Losartán", "1 Pastilla (50mg)", "10:00 AM", "Hora fija (Diaria)", "30 Días", "⚪", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1471864190281-a93a3070b6de?w=400"),
            MedicationItem("m3", "Omeprazol", "1 Cápsula (20mg)", "08:00 PM", "Cada 12 horas", "14 Días", "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1550572017-edd951aa8f72?w=400")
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

    fun getMedications(userId: String = "u1"): List<MedicationItem> {
        return userMedicationsMap[userId]?.toList()
            ?: userMedicationsMap.values.flatten().distinctBy { it.id }
    }

    fun addMedication(item: MedicationItem, userId: String = "u1") {
        val list = userMedicationsMap.getOrPut(userId) { mutableListOf() }
        if (list.none { it.id == item.id }) {
            list.add(item)
        }
    }

    fun deleteMedication(id: String, userId: String = "u1") {
        userMedicationsMap[userId]?.removeAll { it.id == id }
        userMedicationsMap.values.forEach { list ->
            list.removeAll { it.id == id }
        }
    }
}
