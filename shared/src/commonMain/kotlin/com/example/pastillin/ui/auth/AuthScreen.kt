package com.example.pastillin.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pastillin.data.datasource.LocalUserDataSource
import com.example.pastillin.data.model.UserDto

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Login, 1 = Register, 2 = Eliminar Cuentas

    // Registered users list for quick access and deletion
    var registeredUsers by remember { mutableStateOf(LocalUserDataSource.getUsers()) }
    var userToDelete by remember { mutableStateOf<UserDto?>(null) }

    // Login Form Fields
    var loginUser by remember { mutableStateOf("roberto") }
    var loginPass by remember { mutableStateOf("roberto123") }

    // Registration Form Fields (With Clinical Data)
    var regFullName by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regAge by remember { mutableStateOf("") }
    var regBloodType by remember { mutableStateOf("") }
    var regAllergies by remember { mutableStateOf("") }
    var regConditions by remember { mutableStateOf("") }
    var regEmergencyContact by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onAuthSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEBF3FA))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // App Title & Tagline
                Text(
                    text = "💊 Pastillín",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1)
                )
                Text(
                    text = "Gestión de Medicamentos (Máximo 2 Cuentas)",
                    fontSize = 13.sp,
                    color = Color(0xFF546E7A)
                )

                // 3 TABS: Iniciar Sesión | Crear Cuenta | Eliminar Cuentas
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFFE3F2FD),
                    contentColor = Color(0xFF0D47A1)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            registeredUsers = LocalUserDataSource.getUsers()
                            authViewModel.clearError()
                        },
                        text = { Text("Iniciar Sesión", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            registeredUsers = LocalUserDataSource.getUsers()
                            authViewModel.clearError()
                        },
                        text = { Text("Crear Cuenta", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = {
                            selectedTab = 2
                            registeredUsers = LocalUserDataSource.getUsers()
                            authViewModel.clearError()
                        },
                        text = { Text("🗑️ Eliminar", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC62828)) }
                    )
                }

                // Global Error Message Banner
                if (uiState is AuthUiState.Error) {
                    val errorMsg = (uiState as AuthUiState.Error).message
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp
                        )
                    }
                }

                if (selectedTab == 0) {
                    // --- TAB 1: INICIAR SESIÓN ---
                    OutlinedTextField(
                        value = loginUser,
                        onValueChange = {
                            loginUser = it
                            authViewModel.clearError()
                        },
                        label = { Text("Usuario") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = loginPass,
                        onValueChange = {
                            loginPass = it
                            authViewModel.clearError()
                        },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = { authViewModel.login(loginUser, loginPass) },
                        enabled = uiState !is AuthUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState is AuthUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text("ENTRAR", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Cuentas Registradas en el Sistema (Selección Rápida):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF546E7A)
                    )

                    registeredUsers.forEach { u ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("👤 ${u.fullName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1B5E20))
                                    Text("(@${u.username}) | Clave: ${u.passwordHash}", fontSize = 11.sp, color = Color(0xFF2E7D32))
                                }
                                Button(
                                    onClick = {
                                        loginUser = u.username
                                        loginPass = u.passwordHash
                                        authViewModel.login(u.username, u.passwordHash)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("ENTRAR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                } else if (selectedTab == 1) {
                    // --- TAB 2: CREAR CUENTA (DATOS CLÍNICOS) ---
                    if (registeredUsers.size >= 2) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ Límite de 2 cuentas alcanzado. Elimina una cuenta existente en la pestaña '🗑️ Eliminar' para registrar un nuevo usuario.",
                                color = Color(0xFFE65100),
                                modifier = Modifier.padding(12.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Completa tus datos personales y clínicos:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0D47A1)
                    )

                    OutlinedTextField(
                        value = regFullName,
                        onValueChange = { regFullName = it; authViewModel.clearError() },
                        label = { Text("Nombre Completo *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = regUsername,
                            onValueChange = { regUsername = it; authViewModel.clearError() },
                            label = { Text("Usuario *") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it; authViewModel.clearError() },
                            label = { Text("Contraseña *") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = regAge,
                            onValueChange = { regAge = it },
                            label = { Text("Edad (años)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Text("🩸 Tipo de Sangre (Selecciona una opción):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+").forEach { bType ->
                            FilterChip(
                                selected = (regBloodType == bType),
                                onClick = { regBloodType = bType },
                                label = { Text(bType, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = regAllergies,
                        onValueChange = { regAllergies = it },
                        label = { Text("Alergias Conocidas") },
                        placeholder = { Text("ej: Penicilina, Sulfa") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = regConditions,
                        onValueChange = { regConditions = it },
                        label = { Text("Padecimientos / Diagnósticos Clínicos") },
                        placeholder = { Text("ej: Hipertensión, Diabetes") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text("📞 Parentesco / Contacto de Emergencia:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Hijo(a)", "Esposo(a)", "Padre/Madre", "Cuidador(a)", "Médico").forEach { contactType ->
                            FilterChip(
                                selected = regEmergencyContact.contains(contactType),
                                onClick = { regEmergencyContact = "555-0192 ($contactType)" },
                                label = { Text(contactType, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = regEmergencyContact,
                        onValueChange = { regEmergencyContact = it },
                        label = { Text("Número / Detalle de Contacto") },
                        placeholder = { Text("ej: 555-0192 (Carlos - Hijo)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            authViewModel.register(
                                fullName = regFullName,
                                username = regUsername,
                                passwordHash = regPassword,
                                age = regAge,
                                bloodType = regBloodType,
                                allergies = regAllergies,
                                medicalConditions = regConditions,
                                emergencyContact = regEmergencyContact
                            )
                        },
                        enabled = uiState !is AuthUiState.Loading && registeredUsers.size < 2,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (uiState is AuthUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text("CREAR MI CUENTA Y CONTINUAR", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                } else {
                    // --- TAB 3: ELIMINAR CUENTAS DE USUARIO ---
                    Text(
                        text = "🗑️ Gestión y Eliminación de Cuentas:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                    Text(
                        text = "Selecciona la cuenta que deseas borrar para liberar espacio en el sistema:",
                        fontSize = 12.sp,
                        color = Color(0xFF546E7A)
                    )

                    if (registeredUsers.isEmpty()) {
                        Text("No hay cuentas registradas actualmente.", fontSize = 13.sp, color = Color(0xFF78909C))
                    } else {
                        registeredUsers.forEach { u ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF9A9A)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("👤 ${u.fullName}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFB71C1C))
                                        Text("Usuario: @${u.username}", fontSize = 12.sp, color = Color(0xFFC62828))
                                    }
                                    Button(
                                        onClick = { userToDelete = u },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("🗑️ ELIMINAR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CONFIRMATION DIALOG FOR ACCOUNT DELETION ---
    userToDelete?.let { u ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("🗑️ Eliminar Cuenta de Usuario", fontWeight = FontWeight.Bold, color = Color(0xFFC62828)) },
            text = {
                Text("¿Estás seguro de que deseas eliminar permanentemente la cuenta de '${u.fullName}' (@${u.username})? Esta acción eliminará la cuenta y todos sus medicamentos, permitiendo registrar un nuevo usuario.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        LocalUserDataSource.deleteUser(u.id)
                        registeredUsers = LocalUserDataSource.getUsers()
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Sí, Eliminar Cuenta", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
