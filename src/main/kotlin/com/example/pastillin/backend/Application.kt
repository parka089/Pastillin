// " Ricardo Lopez Estrada"

package com.example.pastillin.backend

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.net.URI

@Serializable
data class ServerUser(
    val id: String,
    val username: String,
    val passwordHash: String,
    val fullName: String,
    val age: String = "",
    val bloodType: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    val emergencyContact: String = ""
)

@Serializable
data class ServerMedicationDto(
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
    val photoUrl: String = ""
)

@Serializable
data class ServerLoginRequest(
    val username: String,
    val passwordHash: String
)

@Serializable
data class ServerRegisterRequest(
    val username: String,
    val passwordHash: String,
    val fullName: String,
    val age: String = "",
    val bloodType: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    val emergencyContact: String = ""
)

@Serializable
data class ServerAuthResponse(
    val success: Boolean,
    val token: String? = null,
    val user: ServerUser? = null,
    val errorMessage: String? = null
)

// --- EXPOSED TABLES FOR MYSQL ---
object UsersTable : Table("users") {
    val id = varchar("id", 64)
    val username = varchar("username", 64).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val fullName = varchar("full_name", 255)
    val age = varchar("age", 32).default("")
    val bloodType = varchar("blood_type", 32).default("")
    val allergies = text("allergies")
    val medicalConditions = text("medical_conditions")
    val emergencyContact = varchar("emergency_contact", 255).default("")

    override val primaryKey = PrimaryKey(id)
}

object MedicationsTable : Table("medications") {
    val id = varchar("id", 64)
    val userId = varchar("user_id", 64).default("u1")
    val patientName = varchar("patient_name", 255).default("")
    val name = varchar("name", 255)
    val dose = varchar("dose", 255)
    val scheduleTime = varchar("schedule_time", 100)
    val frequencyHours = varchar("frequency_hours", 100).default("Cada 8 horas")
    val durationDays = varchar("duration_days", 100).default("7 Días")
    val imageEmoji = varchar("image_emoji", 32).default("💊")
    val photoCaptured = bool("photo_captured").default(true)
    val instructions = text("instructions")
    val nextDoseTime = varchar("next_dose_time", 100).default("Hoy, 08:00 PM")
    val photoUrl = text("photo_url").default("")

    override val primaryKey = PrimaryKey(id)
}

// In-Memory Fallback & Seeding Database
object BackendUserDatabase {
    val usersJsonContent = """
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

    private val jsonConfig = Json { ignoreUnknownKeys = true }

    val usersList: MutableList<ServerUser> = jsonConfig.decodeFromString<List<ServerUser>>(usersJsonContent).toMutableList()

    val medicationsList: MutableList<ServerMedicationDto> = mutableListOf(
        ServerMedicationDto("m1", "u1", "Don Roberto Pérez", "Paracetamol", "1 Pastilla (500mg)", "08:00 AM", "Cada 8 horas", "7 Días", "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400"),
        ServerMedicationDto("m2", "u1", "Don Roberto Pérez", "Losartán", "1 Pastilla (50mg)", "10:00 AM", "Hora fija (Diaria)", "30 Días", "⚪", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1471864190281-a93a3070b6de?w=400"),
        ServerMedicationDto("m3", "u1", "Don Roberto Pérez", "Omeprazol", "1 Cápsula (20mg)", "08:00 PM", "Cada 12 horas", "14 Días", "💊", photoCaptured = true, photoUrl = "https://images.unsplash.com/photo-1550572017-edd951aa8f72?w=400")
    )
}

// Database Manager supporting Railway MySQL environment variables
object DatabaseFactory {
    var isDatabaseConnected: Boolean = false
        private set

    fun init() {
        try {
            val (jdbcUrl, user, password) = resolveDbCredentials()
            println("🔌 Intentando conectar a MySQL en: $jdbcUrl (usuario: $user)...")

            val config = HikariConfig().apply {
                driverClassName = "com.mysql.cj.jdbc.Driver"
                this.jdbcUrl = jdbcUrl
                username = user
                this.password = password
                maximumPoolSize = 5
                isAutoCommit = false
                transactionIsolation = "TRANSACTION_REPEATABLE_READ"
                validate()
            }

            val dataSource = HikariDataSource(config)
            Database.connect(dataSource)

            transaction {
                SchemaUtils.create(UsersTable, MedicationsTable)
                seedInitialDataIfEmpty()
            }

            isDatabaseConnected = true
            println("✅ Conexión a MySQL en Railway establecida con éxito!")
        } catch (e: Exception) {
            println("⚠️ No se pudo conectar a la base de datos MySQL (${e.message}). Se utilizará el almacenamiento en memoria de respaldo.")
            isDatabaseConnected = false
        }
    }

    private fun seedInitialDataIfEmpty() {
        if (UsersTable.selectAll().count() == 0L) {
            BackendUserDatabase.usersList.forEach { u ->
                UsersTable.insert { row ->
                    row[id] = u.id
                    row[username] = u.username
                    row[passwordHash] = u.passwordHash
                    row[fullName] = u.fullName
                    row[age] = u.age
                    row[bloodType] = u.bloodType
                    row[allergies] = u.allergies
                    row[medicalConditions] = u.medicalConditions
                    row[emergencyContact] = u.emergencyContact
                }
            }
        }
        if (MedicationsTable.selectAll().count() == 0L) {
            BackendUserDatabase.medicationsList.forEach { m ->
                MedicationsTable.insert { row ->
                    row[id] = m.id
                    row[userId] = m.userId
                    row[patientName] = m.patientName
                    row[name] = m.name
                    row[dose] = m.dose
                    row[scheduleTime] = m.scheduleTime
                    row[frequencyHours] = m.frequencyHours
                    row[durationDays] = m.durationDays
                    row[imageEmoji] = m.imageEmoji
                    row[photoCaptured] = m.photoCaptured
                    row[instructions] = m.instructions
                    row[nextDoseTime] = m.nextDoseTime
                    row[photoUrl] = m.photoUrl
                }
            }
        }
    }

    private fun resolveDbCredentials(): Triple<String, String, String> {
        val rawUrl = System.getenv("MYSQL_URL")
            ?: System.getenv("MYSQLPRIVATE_URL")
            ?: System.getenv("DATABASE_URL")

        if (!rawUrl.isNullOrBlank()) {
            if (rawUrl.startsWith("jdbc:")) {
                val u = System.getenv("MYSQLUSER") ?: System.getenv("MYSQL_USER") ?: "root"
                val p = System.getenv("MYSQLPASSWORD") ?: System.getenv("MYSQL_PASSWORD") ?: ""
                return Triple(rawUrl, u, p)
            }
            if (rawUrl.startsWith("mysql://")) {
                try {
                    val uri = URI(rawUrl)
                    val userInfo = uri.userInfo?.split(":") ?: listOf("", "")
                    val dbUser = userInfo.getOrNull(0) ?: "root"
                    val dbPass = userInfo.getOrNull(1) ?: ""
                    val host = uri.host ?: "localhost"
                    val port = if (uri.port != -1) uri.port else 3306
                    val dbName = uri.path?.removePrefix("/") ?: "railway"
                    val jdbcUrl = "jdbc:mysql://$host:$port/$dbName?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
                    return Triple(jdbcUrl, dbUser, dbPass)
                } catch (e: Exception) {
                    println("⚠️ Error parseando MYSQL_URL ($rawUrl): ${e.message}")
                }
            }
        }

        val host = System.getenv("MYSQLHOST") ?: System.getenv("MYSQL_HOST") ?: "localhost"
        val port = System.getenv("MYSQLPORT") ?: System.getenv("MYSQL_PORT") ?: "3306"
        val database = System.getenv("MYSQLDATABASE") ?: System.getenv("MYSQL_DATABASE") ?: "railway"
        val user = System.getenv("MYSQLUSER") ?: System.getenv("MYSQL_USER") ?: "root"
        val password = System.getenv("MYSQLPASSWORD") ?: System.getenv("MYSQL_PASSWORD") ?: ""

        val jdbcUrl = "jdbc:mysql://$host:$port/$database?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
        return Triple(jdbcUrl, user, password)
    }

    fun getAllUsers(): List<ServerUser> {
        if (!isDatabaseConnected) return BackendUserDatabase.usersList
        return try {
            transaction {
                UsersTable.selectAll().map { row ->
                    ServerUser(
                        id = row[UsersTable.id],
                        username = row[UsersTable.username],
                        passwordHash = row[UsersTable.passwordHash],
                        fullName = row[UsersTable.fullName],
                        age = row[UsersTable.age],
                        bloodType = row[UsersTable.bloodType],
                        allergies = row[UsersTable.allergies],
                        medicalConditions = row[UsersTable.medicalConditions],
                        emergencyContact = row[UsersTable.emergencyContact]
                    )
                }
            }
        } catch (e: Exception) {
            println("⚠️ Error consultando usuarios en MySQL: ${e.message}")
            BackendUserDatabase.usersList
        }
    }

    fun findUserByUsername(uname: String): ServerUser? {
        if (!isDatabaseConnected) {
            return BackendUserDatabase.usersList.find { it.username.equals(uname, ignoreCase = true) }
        }
        return try {
            transaction {
                UsersTable.selectAll().where { UsersTable.username eq uname }.map { row ->
                    ServerUser(
                        id = row[UsersTable.id],
                        username = row[UsersTable.username],
                        passwordHash = row[UsersTable.passwordHash],
                        fullName = row[UsersTable.fullName],
                        age = row[UsersTable.age],
                        bloodType = row[UsersTable.bloodType],
                        allergies = row[UsersTable.allergies],
                        medicalConditions = row[UsersTable.medicalConditions],
                        emergencyContact = row[UsersTable.emergencyContact]
                    )
                }.singleOrNull()
            }
        } catch (e: Exception) {
            println("⚠️ Error consultando usuario por nombre en MySQL: ${e.message}")
            BackendUserDatabase.usersList.find { it.username.equals(uname, ignoreCase = true) }
        }
    }

    fun createUser(user: ServerUser): Boolean {
        if (BackendUserDatabase.usersList.none { it.id == user.id }) {
            BackendUserDatabase.usersList.add(user)
        }
        if (!isDatabaseConnected) return true
        return try {
            transaction {
                UsersTable.insert { row ->
                    row[id] = user.id
                    row[username] = user.username
                    row[passwordHash] = user.passwordHash
                    row[fullName] = user.fullName
                    row[age] = user.age
                    row[bloodType] = user.bloodType
                    row[allergies] = user.allergies
                    row[medicalConditions] = user.medicalConditions
                    row[emergencyContact] = user.emergencyContact
                }
            }
            true
        } catch (e: Exception) {
            println("⚠️ Error creando usuario en MySQL: ${e.message}")
            false
        }
    }

    fun deleteUser(userId: String): Boolean {
        BackendUserDatabase.usersList.removeAll { it.id == userId }
        BackendUserDatabase.medicationsList.removeAll { it.userId == userId }
        if (!isDatabaseConnected) return true
        return try {
            transaction {
                MedicationsTable.deleteWhere { MedicationsTable.userId eq userId }
                UsersTable.deleteWhere { UsersTable.id eq userId }
            }
            true
        } catch (e: Exception) {
            println("⚠️ Error eliminando usuario en MySQL: ${e.message}")
            false
        }
    }

    fun getAllMedications(): List<ServerMedicationDto> {
        if (!isDatabaseConnected) return BackendUserDatabase.medicationsList
        return try {
            transaction {
                MedicationsTable.selectAll().map { row ->
                    ServerMedicationDto(
                        id = row[MedicationsTable.id],
                        userId = row[MedicationsTable.userId],
                        patientName = row[MedicationsTable.patientName],
                        name = row[MedicationsTable.name],
                        dose = row[MedicationsTable.dose],
                        scheduleTime = row[MedicationsTable.scheduleTime],
                        frequencyHours = row[MedicationsTable.frequencyHours],
                        durationDays = row[MedicationsTable.durationDays],
                        imageEmoji = row[MedicationsTable.imageEmoji],
                        photoCaptured = row[MedicationsTable.photoCaptured],
                        instructions = row[MedicationsTable.instructions],
                        nextDoseTime = row[MedicationsTable.nextDoseTime],
                        photoUrl = row[MedicationsTable.photoUrl]
                    )
                }
            }
        } catch (e: Exception) {
            println("⚠️ Error consultando medicamentos en MySQL: ${e.message}")
            BackendUserDatabase.medicationsList
        }
    }

    fun getMedicationById(medId: String): ServerMedicationDto? {
        val inMemory = BackendUserDatabase.medicationsList.find { it.id == medId }
        if (!isDatabaseConnected) return inMemory
        return try {
            transaction {
                MedicationsTable.selectAll().where { MedicationsTable.id eq medId }.map { row ->
                    ServerMedicationDto(
                        id = row[MedicationsTable.id],
                        userId = row[MedicationsTable.userId],
                        patientName = row[MedicationsTable.patientName],
                        name = row[MedicationsTable.name],
                        dose = row[MedicationsTable.dose],
                        scheduleTime = row[MedicationsTable.scheduleTime],
                        frequencyHours = row[MedicationsTable.frequencyHours],
                        durationDays = row[MedicationsTable.durationDays],
                        imageEmoji = row[MedicationsTable.imageEmoji],
                        photoCaptured = row[MedicationsTable.photoCaptured],
                        instructions = row[MedicationsTable.instructions],
                        nextDoseTime = row[MedicationsTable.nextDoseTime],
                        photoUrl = row[MedicationsTable.photoUrl]
                    )
                }.singleOrNull() ?: inMemory
            }
        } catch (e: Exception) {
            println("⚠️ Error consultando medicamento por ID en MySQL: ${e.message}")
            inMemory
        }
    }

    fun addMedication(med: ServerMedicationDto): Boolean {
        if (BackendUserDatabase.medicationsList.none { it.id == med.id }) {
            BackendUserDatabase.medicationsList.add(med)
        }
        if (!isDatabaseConnected) return true
        return try {
            transaction {
                MedicationsTable.insert { row ->
                    row[id] = med.id
                    row[userId] = med.userId
                    row[patientName] = med.patientName
                    row[name] = med.name
                    row[dose] = med.dose
                    row[scheduleTime] = med.scheduleTime
                    row[frequencyHours] = med.frequencyHours
                    row[durationDays] = med.durationDays
                    row[imageEmoji] = med.imageEmoji
                    row[photoCaptured] = med.photoCaptured
                    row[instructions] = med.instructions
                    row[nextDoseTime] = med.nextDoseTime
                    row[photoUrl] = med.photoUrl
                }
            }
            true
        } catch (e: Exception) {
            println("⚠️ Error agregando medicamento en MySQL: ${e.message}")
            false
        }
    }

    fun deleteMedication(medId: String): Boolean {
        BackendUserDatabase.medicationsList.removeAll { it.id == medId }
        if (!isDatabaseConnected) return true
        return try {
            transaction {
                MedicationsTable.deleteWhere { id eq medId }
            }
            true
        } catch (e: Exception) {
            println("⚠️ Error eliminando medicamento en MySQL: ${e.message}")
            false
        }
    }
}

fun main() {
    DatabaseFactory.init()
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    println("🚀 Servidor Backend Ktor iniciando en http://0.0.0.0:$port (MySQL Conectado: ${DatabaseFactory.isDatabaseConnected}) ...")
    embeddedServer(CIO, port = port, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        })
    }

    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.AccessControlAllowOrigin)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Patch)
    }

    routing {
        staticResources("/", "static")

        get("/api/v1/users") {
            call.respond(DatabaseFactory.getAllUsers())
        }

        delete("/api/v1/users/{id}") {
            val idParam = call.parameters["id"]
            if (idParam != null) {
                DatabaseFactory.deleteUser(idParam)
                call.respond(HttpStatusCode.OK, mapOf("status" to "deleted", "id" to idParam))
            } else {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID de usuario no especificado"))
            }
        }

        post("/api/v1/login") {
            val req = call.receive<ServerLoginRequest>()
            val matchedUser = DatabaseFactory.findUserByUsername(req.username)

            if (matchedUser != null && matchedUser.passwordHash == req.passwordHash) {
                call.respond(
                    HttpStatusCode.OK,
                    ServerAuthResponse(
                        success = true,
                        token = "ktor_jwt_token_${matchedUser.id}",
                        user = matchedUser
                    )
                )
            } else {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ServerAuthResponse(
                        success = false,
                        errorMessage = "Credenciales incorrectas. Verifique usuario y contraseña."
                    )
                )
            }
        }

        post("/api/v1/register") {
            val req = call.receive<ServerRegisterRequest>()
            val currentUsersCount = DatabaseFactory.getAllUsers().size
            if (currentUsersCount >= 2) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ServerAuthResponse(
                        success = false,
                        errorMessage = "Se ha alcanzado el límite máximo de 2 cuentas simultáneas. Elimina una cuenta existente para poder registrar una nueva."
                    )
                )
                return@post
            }

            val existing = DatabaseFactory.findUserByUsername(req.username)

            if (existing != null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ServerAuthResponse(
                        success = false,
                        errorMessage = "El usuario '${req.username}' ya existe. Elige otro."
                    )
                )
            } else {
                val newUser = ServerUser(
                    id = "u_${System.currentTimeMillis()}",
                    username = req.username,
                    passwordHash = req.passwordHash,
                    fullName = req.fullName,
                    age = req.age,
                    bloodType = req.bloodType,
                    allergies = req.allergies,
                    medicalConditions = req.medicalConditions,
                    emergencyContact = req.emergencyContact
                )
                DatabaseFactory.createUser(newUser)

                call.respond(
                    HttpStatusCode.Created,
                    ServerAuthResponse(
                        success = true,
                        token = "ktor_jwt_token_${newUser.id}",
                        user = newUser
                    )
                )
            }
        }

        // --- ENDPOINTS DE MEDICAMENTOS CON PERSISTENCIA MYSQL / MEMORIA Y SOPORTE DE FOTO REAL ---
        get("/api/v1/medications") {
            val userIdParam = call.request.queryParameters["userId"]
            val list = DatabaseFactory.getAllMedications()
            if (!userIdParam.isNullOrBlank()) {
                call.respond(list.filter { it.userId == userIdParam })
            } else {
                call.respond(list)
            }
        }

        get("/api/v1/medications/{id}") {
            val idParam = call.parameters["id"]
            if (idParam != null) {
                val med = DatabaseFactory.getMedicationById(idParam)
                if (med != null) {
                    call.respond(HttpStatusCode.OK, med)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Medicamento no encontrado"))
                }
            } else {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID no especificado"))
            }
        }

        post("/api/v1/medications") {
            val med = call.receive<ServerMedicationDto>()
            DatabaseFactory.addMedication(med)
            call.respond(HttpStatusCode.Created, med)
        }

        delete("/api/v1/medications/{id}") {
            val idParam = call.parameters["id"]
            if (idParam != null) {
                DatabaseFactory.deleteMedication(idParam)
                call.respond(HttpStatusCode.OK, mapOf("status" to "deleted", "id" to idParam))
            } else {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "ID no especificado"))
            }
        }
    }
}
