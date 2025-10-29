package com.example.pawstogether.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(
    onRegister: (String, String, String, String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var petExperience by remember { mutableStateOf("") }
    var interests by remember { mutableStateOf("") }
    var services by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF101820),
                        Color(0xFF182B3A)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(top = 64.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Registro",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color(0xFFADE8F4),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "Crea tu cuenta y forma parte de\nla comunidad Waggy 🐶🐱",
                    color = Color(0xFFCAF0F8),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFADE8F4),
                        unfocusedBorderColor = Color(0xFF48CAE4),
                        focusedLabelColor = Color(0xFFADE8F4),
                        unfocusedLabelColor = Color(0xFF48CAE4),
                        cursorColor = Color(0xFFADE8F4)
                    )
                )

                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { Text("Nombre de usuario") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFADE8F4),
                        unfocusedBorderColor = Color(0xFF48CAE4),
                        focusedLabelColor = Color(0xFFADE8F4),
                        unfocusedLabelColor = Color(0xFF48CAE4),
                        cursorColor = Color(0xFFADE8F4)
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña (min. 6 caracteres)") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFADE8F4),
                        unfocusedBorderColor = Color(0xFF48CAE4),
                        focusedLabelColor = Color(0xFFADE8F4),
                        unfocusedLabelColor = Color(0xFF48CAE4),
                        cursorColor = Color(0xFFADE8F4)
                    )
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirma contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFADE8F4),
                        unfocusedBorderColor = Color(0xFF48CAE4),
                        focusedLabelColor = Color(0xFFADE8F4),
                        unfocusedLabelColor = Color(0xFF48CAE4),
                        cursorColor = Color(0xFFADE8F4)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        when {
                            password.length < 6 -> error = "La contraseña debe tener al menos 6 caracteres"
                            password != confirmPassword -> error = "Las contraseñas no coinciden"
                            else -> onRegister(email, password, petExperience, interests, services)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B4D8)
                    )
                ) {
                    Text(
                        "Registrar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                if (error.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
