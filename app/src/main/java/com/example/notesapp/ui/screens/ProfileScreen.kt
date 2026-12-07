package com.example.notesapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.notesapp.ui.theme.AppBackground
import com.example.notesapp.ui.theme.GoldBorder
import com.example.notesapp.ui.theme.GradientButton
import com.example.notesapp.ui.theme.PillOutlineButton
import com.example.notesapp.ui.theme.TextGold
import com.example.notesapp.ui.theme.goldFieldColors
import com.example.notesapp.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onLoggedOut: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(authViewModel.currentUserName) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var nameMessage by remember { mutableStateOf<String?>(null) }
    var passwordMessage by remember { mutableStateOf<String?>(null) }

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Профіль", color = TextGold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = TextGold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("Ім'я користувача", color = TextGold, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    colors = goldFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                nameMessage?.let {
                    Text(it, color = TextGold, modifier = Modifier.padding(top = 4.dp))
                }
                GradientButton(
                    text = "Оновити ім'я",
                    onClick = { authViewModel.updateName(name) { message -> nameMessage = message } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))
                HorizontalDivider(color = GoldBorder)
                Spacer(modifier = Modifier.height(28.dp))

                Text("Зміна пароля", color = TextGold, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Поточний пароль") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = goldFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Новий пароль") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = goldFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                passwordMessage?.let {
                    Text(it, color = TextGold, modifier = Modifier.padding(top = 4.dp))
                }
                GradientButton(
                    text = "Змінити пароль",
                    onClick = {
                        authViewModel.changePassword(currentPassword, newPassword) { message ->
                            passwordMessage = message
                            if (message == "Пароль успішно змінено.") {
                                currentPassword = ""
                                newPassword = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                PillOutlineButton(
                    text = "Вийти з акаунту",
                    onClick = {
                        authViewModel.logout()
                        onLoggedOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
