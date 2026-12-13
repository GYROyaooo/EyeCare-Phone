package com.gyroyaooo.eyecare.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

private val Emerald = Color(0xFF10B981)

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val strings = LocalStrings.current
    LaunchedEffect(Unit) {
        viewModel.onLoginSuccess = onRegisterSuccess
    }

    val name by viewModel.registerName.collectAsState()
    val password by viewModel.registerPassword.collectAsState()
    val confirmPassword by viewModel.registerConfirmPassword.collectAsState()
    val error by viewModel.registerError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 48.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Close, contentDescription = strings.settingsBack, tint = Color.DarkGray)
            }
            Text(
                text = strings.registerTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Name input
            Text(
                text = strings.registerDisplayName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.setRegisterName(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.registerNameHint, color = Color.LightGray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Emerald,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            Spacer(Modifier.height(24.dp))

            // Password input
            var registerPasswordVisible by remember { mutableStateOf(false) }
            var confirmPasswordVisible by remember { mutableStateOf(false) }

            Text(
                text = strings.registerPassword,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.setRegisterPassword(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.loginPasswordHint, color = Color.LightGray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (registerPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { registerPasswordVisible = !registerPasswordVisible }) {
                        Icon(
                            if (registerPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Emerald,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = strings.registerConfirmPassword,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { viewModel.setRegisterConfirmPassword(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.registerConfirmHint, color = Color.LightGray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            if (confirmPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Emerald,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            // Error
            error?.let { err ->
                Text(
                    text = err.toMessage(strings),
                    color = Color(0xFFEF4444),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Terms consent
            val context = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewModel.agreedToTerms.collectAsState().value,
                    onCheckedChange = { viewModel.toggleAgreedToTerms() },
                    colors = CheckboxDefaults.colors(checkedColor = Emerald)
                )
                Text(
                    text = strings.registerAgreeTerms,
                    fontSize = 13.sp,
                    color = Emerald,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, strings.registerTermsComingSoon, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // Register button
            Button(
                onClick = { viewModel.register() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text(strings.registerTitle, color = Color.White, fontSize = 16.sp)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}