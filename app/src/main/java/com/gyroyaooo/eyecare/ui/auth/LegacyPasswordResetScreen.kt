package com.gyroyaooo.eyecare.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyroyaooo.eyecare.ui.theme.*
import com.gyroyaooo.eyecare.ui.i18n.LocalStrings

@Composable
fun LegacyPasswordResetScreen(
    resetPassword: String,
    resetConfirmPassword: String,
    resetError: AuthError?,
    resetLoading: Boolean,
    onResetPasswordChange: (String) -> Unit,
    onResetConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    val strings = LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    strings.resetTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    strings.resetSubtitle,
                    fontSize = 14.sp,
                    color = Gray500,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // New password field
                OutlinedTextField(
                    value = resetPassword,
                    onValueChange = onResetPasswordChange,
                    label = { Text(strings.resetNewPassword) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(if (passwordVisible) strings.loginHide else strings.loginShow, fontSize = 12.sp)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    shape = SmallChipShape
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Confirm password field
                OutlinedTextField(
                    value = resetConfirmPassword,
                    onValueChange = onResetConfirmPasswordChange,
                    label = { Text(strings.resetConfirmNewPassword) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (confirmVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { confirmVisible = !confirmVisible }) {
                            Text(if (confirmVisible) strings.loginHide else strings.loginShow, fontSize = 12.sp)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    shape = SmallChipShape
                )

                // Error message
                if (resetError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        resetError.toMessage(strings),
                        color = DangerCoral,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Submit button
                Button(
                    onClick = onSubmit,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = SmallChipShape,
                    enabled = !resetLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) {
                    if (resetLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(strings.resetSetPasswordAndSignIn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onDismiss) {
                    Text(strings.cancel, color = Gray500)
                }
            }
        }
    }
}
