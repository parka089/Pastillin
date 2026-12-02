package com.example.pastillin.data.network

import com.example.pastillin.data.datasource.LocalUserDataSource
import com.example.pastillin.data.model.AuthResponse
import com.example.pastillin.data.model.LoginRequest
import com.example.pastillin.data.model.RegisterRequest
import com.example.pastillin.data.model.UserDto
import com.example.pastillin.ui.home.MedicationItem
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object KtorAuthApiClient {

    // Railway Deployed Ktor Backend URL
    const val BASE_URL = "https://pastillin-production.up.railway.app"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(jsonConfig)
        }
    }

    suspend fun performLogin(username: String, passwordHash: String): AuthResponse {
        return try {
            val requestJson = jsonConfig.encodeToString(
                LoginRequest.serializer(),
                LoginRequest(username = username, passwordHash = passwordHash)
            )
            val response = httpClient.post("$BASE_URL/api/v1/login") {
                headers.append(HttpHeaders.ContentType, "application/json")
                setBody(requestJson)
            }
            response.body<AuthResponse>()
        } catch (e: Exception) {
            // Local fallback for smooth user experience if offline
            val users = LocalUserDataSource.getUsers()
            val matchedUser = users.find {
                it.username.equals(username, ignoreCase = true) && it.passwordHash == passwordHash
            }
            if (matchedUser != null) {
                AuthResponse(success = true, token = "local_token_${matchedUser.id}", user = matchedUser)
            } else {
                AuthResponse(success = false, errorMessage = "Credenciales incorrectas: ${e.message}")
            }
        }
    }

    suspend fun performRegister(request: RegisterRequest): AuthResponse {
        return try {
            val requestJson = jsonConfig.encodeToString(
                RegisterRequest.serializer(),
                request
            )
            val response = httpClient.post("$BASE_URL/api/v1/register") {
                headers.append(HttpHeaders.ContentType, "application/json")
                setBody(requestJson)
            }
            response.body<AuthResponse>()
        } catch (e: Exception) {
            val newUser = UserDto(
                id = "u_${LocalUserDataSource.getUsers().size + 1}",
                username = request.username,
                passwordHash = request.passwordHash,
                fullName = request.fullName,
                age = request.age,
                bloodType = request.bloodType,
                allergies = request.allergies,
                medicalConditions = request.medicalConditions,
                emergencyContact = request.emergencyContact
            )
            LocalUserDataSource.addUser(newUser)
            AuthResponse(success = true, token = "local_token_${newUser.id}", user = newUser)
        }
    }

    suspend fun fetchMedications(): List<MedicationItem> {
        return try {
            val response = httpClient.get("$BASE_URL/api/v1/medications")
            response.body<List<MedicationItem>>()
        } catch (e: Exception) {
            LocalUserDataSource.getMedications()
        }
    }

    suspend fun addMedication(item: MedicationItem) {
        try {
            val requestJson = jsonConfig.encodeToString(MedicationItem.serializer(), item)
            httpClient.post("$BASE_URL/api/v1/medications") {
                headers.append(HttpHeaders.ContentType, "application/json")
                setBody(requestJson)
            }
        } catch (e: Exception) {
            LocalUserDataSource.addMedication(item)
        }
    }

    suspend fun deleteMedication(id: String) {
        try {
            httpClient.delete("$BASE_URL/api/v1/medications/$id")
        } catch (e: Exception) {
            LocalUserDataSource.deleteMedication(id)
        }
    }
}
