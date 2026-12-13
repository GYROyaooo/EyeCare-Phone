package com.gyroyaooo.eyecare.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.gyroyaooo.eyecare.ui.i18n.LocalStrings
import kotlinx.coroutines.launch
import java.util.Locale

private val BrandGreen = Color(0xFF10B981)
private val PrimaryText = Color(0xFF1F2937)
private val SecondaryText = Color(0xFF6B7280)
private val DividerColor = Color(0xFFE5E7EB)
private val SuccessGreen = Color(0xFF5BCF9D)
private val ErrorRed = Color(0xFFEF4444)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegister: () -> Unit = {},
    viewModel: AuthViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.onLoginSuccess = onLoginSuccess
    }

    val strings = LocalStrings.current

    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val passwordVisible by viewModel.passwordVisible.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val loginLoading by viewModel.loginLoading.collectAsState()
    val agreedToTerms by viewModel.agreedToTerms.collectAsState()
    val users by viewModel.users.collectAsState()

    // Password reset state
    val showResetScreen by viewModel.showResetScreen.collectAsState()
    val resetPassword by viewModel.resetPassword.collectAsState()
    val resetConfirmPassword by viewModel.resetConfirmPassword.collectAsState()
    val resetError by viewModel.resetError.collectAsState()
    val resetLoading by viewModel.resetLoading.collectAsState()

    val focusManager = LocalFocusManager.current
    var emailFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }

    // Entrance animation trigger
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    // Sign In button pressed scale
    var signInPressed by remember { mutableStateOf(false) }
    val signInScale by animateFloatAsState(
        targetValue = if (signInPressed) 0.98f else 1f,
        animationSpec = tween(100)
    )

    // Gradient fade-in animation (250ms Ease Out per spec)
    val gradientAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(250)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Gradient overlay — top 25%
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.25f)
                .alpha(gradientAlpha)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEAF7FF),
                            Color(0xFFF5FFF8),
                            Color.White
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))

            // Language switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                val ctx = LocalContext.current
                val settingsStore = remember { com.gyroyaooo.eyecare.data.SettingsStore(ctx) }
                val langFlow = settingsStore.language
                val currentLang by langFlow.collectAsState(initial = settingsStore.getLanguageSync())
                val scope = rememberCoroutineScope()

                TextButton(onClick = {
                    scope.launch {
                        val newLang = if (currentLang == "zh") "en" else "zh"
                        settingsStore.setLanguage(newLang)
                    }
                }) {
                    Text(
                        if (currentLang == "zh") "EN" else "中文",
                        color = BrandGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            // ==================== HERO SECTION ====================
            // Mascot — moves upward (separate animation per spec)
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250)) +
                        slideInVertically(tween(250)) { -40 }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = strings.appName,
                    tint = BrandGreen,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Heading + Subtitle — fades in
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 50))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.loginWelcome,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = strings.loginSubtitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(44.dp))

            // ==================== INPUT AREA ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 100)) +
                        slideInVertically(tween(250, delayMillis = 100)) { 20 }
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Email field — underline style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { emailFocused = it.isFocused },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = strings.loginAccountName,
                            tint = if (emailFocused) BrandGreen else SecondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.loginAccountName,
                                fontSize = 12.sp,
                                color = if (emailFocused) BrandGreen else SecondaryText,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(2.dp))
                            Box {
                                if (email.isEmpty() && !emailFocused) {
                                    Text(
                                        text = strings.loginAccountNameHint,
                                        fontSize = 17.sp,
                                        color = SecondaryText.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                TextField(
                                    value = email,
                                    onValueChange = { viewModel.setEmail(it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryText
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        cursorColor = BrandGreen
                                    )
                                )
                            }
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(top = 8.dp)
                            .background(
                                if (emailFocused) BrandGreen else DividerColor
                            )
                    )

                    Spacer(Modifier.height(28.dp))

                    // Password field — underline style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { passwordFocused = it.isFocused },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = strings.loginPassword,
                            tint = if (passwordFocused) BrandGreen else SecondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.loginPassword,
                                fontSize = 12.sp,
                                color = if (passwordFocused) BrandGreen else SecondaryText,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (password.isEmpty() && !passwordFocused) {
                                        Text(
                                            text = strings.loginPasswordHint,
                                            fontSize = 17.sp,
                                            color = SecondaryText.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    TextField(
                                        value = password,
                                        onValueChange = { viewModel.setPassword(it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PrimaryText
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                focusManager.clearFocus()
                                                viewModel.signIn()
                                            }
                                        ),
                                        visualTransformation = if (passwordVisible)
                                            VisualTransformation.None
                                        else
                                            PasswordVisualTransformation(),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            cursorColor = BrandGreen
                                        )
                                    )
                                }

                                // Show/Hide toggle
                                IconButton(
                                    onClick = { viewModel.togglePasswordVisibility() },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible)
                                            Icons.Rounded.Visibility
                                        else
                                            Icons.Rounded.VisibilityOff,
                                        contentDescription = if (passwordVisible) strings.loginHide else strings.loginShow,
                                        tint = SecondaryText.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(top = 8.dp)
                            .background(
                                if (passwordFocused) BrandGreen else DividerColor
                            )
                    )

                    Spacer(Modifier.height(10.dp))

                    // Forgot Password — routes to legacy reset flow
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = strings.loginForgotPassword,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BrandGreen,
                            modifier = Modifier.clickable { viewModel.showResetScreen() }
                        )
                    }

                    // Error message
                    if (loginError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = loginError!!.toMessage(strings),
                            fontSize = 13.sp,
                            color = ErrorRed,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // ==================== PRIMARY BUTTON ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 200))
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            signInPressed = true
                            viewModel.signIn()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .scale(signInScale),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = Color.White,
                            disabledContainerColor = BrandGreen.copy(alpha = 0.5f)
                        ),
                        enabled = !loginLoading,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (loginLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = strings.loginSignIn,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ==================== DIVIDER ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 300))
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(DividerColor)
                    )
                    Text(
                        text = strings.loginOr,
                        fontSize = 14.sp,
                        color = SecondaryText,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(DividerColor)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ==================== SOCIAL LOGIN ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 350))
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SocialLoginButton(
                        icon = { AppleIcon() },
                        text = strings.loginContinueApple,
                        onClick = { /* Not available in this prototype */ },
                        badge = strings.settingsComingSoon,
                        enabled = false
                    )
                    SocialLoginButton(
                        icon = { GoogleIcon() },
                        text = strings.loginContinueGoogle,
                        onClick = { /* Not available in this prototype */ },
                        badge = strings.settingsComingSoon,
                        enabled = false
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ==================== REGISTER ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 400))
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.loginNoAccount,
                        fontSize = 15.sp,
                        color = SecondaryText
                    )
                    Text(
                        text = strings.registerTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandGreen,
                        modifier = Modifier.clickable(onClick = onRegister)
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // ==================== TERMS & PRIVACY ====================
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(250, delayMillis = 450))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = agreedToTerms,
                        onCheckedChange = { viewModel.toggleAgreedToTerms() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrandGreen,
                            uncheckedColor = DividerColor
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = buildString {
                            append(strings.loginByContinuing)
                            append(strings.loginTermsOfService)
                            append(strings.loginAnd)
                            append(strings.settingsPrivacyPolicy)
                        },
                        fontSize = 13.sp,
                        color = SecondaryText,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Sign In pressed state reset
        LaunchedEffect(signInPressed) {
            if (signInPressed) {
                kotlinx.coroutines.delay(150)
                signInPressed = false
            }
        }

        // Legacy password-reset overlay
        if (showResetScreen) {
            LegacyPasswordResetScreen(
                resetPassword = resetPassword,
                resetConfirmPassword = resetConfirmPassword,
                resetError = resetError,
                resetLoading = resetLoading,
                onResetPasswordChange = { viewModel.setResetPassword(it) },
                onResetConfirmPasswordChange = { viewModel.setResetConfirmPassword(it) },
                onSubmit = { viewModel.submitPasswordReset() },
                onDismiss = { viewModel.dismissResetScreen() }
            )
        }
    }
}

// ==================== SOCIAL LOGIN BUTTON ====================

@Composable
private fun SocialLoginButton(
    icon: @Composable () -> Unit,
    text: String,
    onClick: () -> Unit,
    badge: String? = null,
    enabled: Boolean = true
) {
    val alpha = if (enabled) 1f else 0.45f
    Box(modifier = Modifier.fillMaxWidth().alpha(alpha)) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                disabledContainerColor = Color.White
            ),
            border = ButtonDefaults.outlinedButtonBorder(enabled = enabled).copy(
                brush = androidx.compose.ui.graphics.SolidColor(DividerColor)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            icon()
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = if (enabled) PrimaryText else SecondaryText
            )
        }
        badge?.let {
            Text(
                text = it,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-8).dp, y = (-6).dp)
                    .background(
                        Color(0xFF9CA3AF),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

// ==================== SIMPLE VECTOR ICONS ====================

@Composable
private fun AppleIcon() {
    Icon(
        imageVector = Icons.Rounded.Email, // placeholder
        contentDescription = null,
        tint = PrimaryText,
        modifier = Modifier.size(20.dp)
    )
    // Fallback: use a text-based Apple logo
    Text(
        text = "",
        fontSize = 20.sp,
        color = PrimaryText,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun GoogleIcon() {
    Text(
        text = "G",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4285F4)
    )
}
