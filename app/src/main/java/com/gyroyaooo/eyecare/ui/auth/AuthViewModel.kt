package com.gyroyaooo.eyecare.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gyroyaooo.eyecare.data.*
import com.gyroyaooo.eyecare.ui.i18n.AppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AuthScreen {
    LOGIN, REGISTER
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class PasswordResetRequired(val userId: String) : AuthUiState
    data class Authenticated(val user: User) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

sealed class AuthError {
    data object EmptyAccountName : AuthError()
    data object AccountNotFound : AuthError()
    data object PasswordTooShort : AuthError()
    data class WrongPin(val remainingAttempts: Int) : AuthError()
    data class LockedOut(val remainingSeconds: Int) : AuthError()
    data object PasswordMismatch : AuthError()
    data object SignInFailed : AuthError()
    data object UpdatePasswordFailed : AuthError()
    data object GenericError : AuthError()
    data object EmptyName : AuthError()
    data object NameTooLong : AuthError()
    data object NameExists : AuthError()
    data object MustAgreeTerms : AuthError()
    data object ConfirmPassword : AuthError()
    data object RegistrationFailed : AuthError()
}

fun AuthError.toMessage(strings: AppStrings): String = when (this) {
    AuthError.EmptyAccountName -> strings.errorEnterAccountName
    AuthError.AccountNotFound -> strings.errorAccountNotFound
    AuthError.PasswordTooShort -> strings.errorPasswordMinLength
    is AuthError.WrongPin -> strings.errorIncorrectPassword.replace("{0}", remainingAttempts.toString())
    is AuthError.LockedOut -> strings.errorTooManyAttempts.replace("{0}", remainingSeconds.toString())
    AuthError.PasswordMismatch -> strings.errorPasswordsNoMatch
    AuthError.SignInFailed -> strings.errorPasswordUpdatedNoSignIn
    AuthError.UpdatePasswordFailed -> strings.errorFailedUpdatePassword
    AuthError.GenericError -> strings.errorGenericTryAgain
    AuthError.EmptyName -> strings.errorEnterYourName
    AuthError.NameTooLong -> strings.errorNameTooLong
    AuthError.NameExists -> strings.errorNameExists
    AuthError.MustAgreeTerms -> strings.errorMustAgreeTerms
    AuthError.ConfirmPassword -> strings.errorConfirmPassword
    AuthError.RegistrationFailed -> strings.errorRegistrationFailed
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _currentScreen = MutableStateFlow(AuthScreen.LOGIN)
    val currentScreen: StateFlow<AuthScreen> = _currentScreen.asStateFlow()

    private val _users = MutableStateFlow(UserManager.getAllUsers())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _passwordVisible = MutableStateFlow(false)
    val passwordVisible: StateFlow<Boolean> = _passwordVisible.asStateFlow()

    private val _loginError = MutableStateFlow<AuthError?>(null)
    val loginError: StateFlow<AuthError?> = _loginError.asStateFlow()

    private val _loginLoading = MutableStateFlow(false)
    val loginLoading: StateFlow<Boolean> = _loginLoading.asStateFlow()

    private val _agreedToTerms = MutableStateFlow(false)
    val agreedToTerms: StateFlow<Boolean> = _agreedToTerms.asStateFlow()

    // ── Password reset state ──

    private val _resetUserId = MutableStateFlow<String?>(null)
    val resetUserId: StateFlow<String?> = _resetUserId.asStateFlow()

    private val _showResetScreen = MutableStateFlow(false)
    val showResetScreen: StateFlow<Boolean> = _showResetScreen.asStateFlow()

    private val _resetPassword = MutableStateFlow("")
    val resetPassword: StateFlow<String> = _resetPassword.asStateFlow()

    private val _resetConfirmPassword = MutableStateFlow("")
    val resetConfirmPassword: StateFlow<String> = _resetConfirmPassword.asStateFlow()

    private val _resetError = MutableStateFlow<AuthError?>(null)
    val resetError: StateFlow<AuthError?> = _resetError.asStateFlow()

    private val _resetLoading = MutableStateFlow(false)
    val resetLoading: StateFlow<Boolean> = _resetLoading.asStateFlow()

    // ── Register state ──

    private val _registerName = MutableStateFlow("")
    val registerName: StateFlow<String> = _registerName.asStateFlow()

    private val _registerPassword = MutableStateFlow("")
    val registerPassword: StateFlow<String> = _registerPassword.asStateFlow()

    private val _registerConfirmPassword = MutableStateFlow("")
    val registerConfirmPassword: StateFlow<String> = _registerConfirmPassword.asStateFlow()

    private val _selectedAvatarColor = MutableStateFlow(UserManager.avatarColorOptions[0])
    val selectedAvatarColor: StateFlow<Long> = _selectedAvatarColor.asStateFlow()

    private val _registerError = MutableStateFlow<AuthError?>(null)
    val registerError: StateFlow<AuthError?> = _registerError.asStateFlow()

    private val _registerLoading = MutableStateFlow(false)
    val registerLoading: StateFlow<Boolean> = _registerLoading.asStateFlow()

    var onLoginSuccess: (() -> Unit)? = null

    init {
        UserManager.initialize(context)
        _users.value = UserManager.getAllUsers()
        UserManager.migrateLegacyCredentials()
    }

    fun setEmail(value: String) {
        _email.value = value
        _loginError.value = null
    }

    fun setPassword(value: String) {
        _password.value = value
        _loginError.value = null
    }

    fun togglePasswordVisibility() {
        _passwordVisible.value = !_passwordVisible.value
    }

    fun toggleAgreedToTerms() {
        _agreedToTerms.value = !_agreedToTerms.value
    }

    fun signIn() {
        val name = _email.value.trim()
        if (name.isEmpty()) {
            _loginError.value = AuthError.EmptyAccountName
            return
        }

        // Find user by case-insensitive name match
        val users = UserManager.getAllUsers()
        val user = users.find { it.name.equals(name, ignoreCase = true) }
        if (user == null) {
            _loginError.value = AuthError.AccountNotFound
            return
        }

        // Check for legacy password reset BEFORE password verification
        if (UserManager.requiresPasswordReset(user.id)) {
            _resetUserId.value = user.id
            _showResetScreen.value = true
            _loginLoading.value = false
            _loginError.value = null
            return
        }

        val password = _password.value
        if (password.length < 8) {
            _loginError.value = AuthError.PasswordTooShort
            return
        }

        _loginLoading.value = true
        viewModelScope.launch {
            delay(300)
            when (val result = UserManager.login(user.id, password)) {
                is LoginResult.SUCCESS -> {
                    _loginLoading.value = false
                    _loginError.value = null
                    onLoginSuccess?.invoke()
                }
                is LoginResult.WRONG_PIN -> {
                    _loginLoading.value = false
                    _loginError.value = AuthError.WrongPin(result.remainingAttempts)
                    _password.value = ""
                }
                is LoginResult.LOCKED_OUT -> {
                    _loginLoading.value = false
                    _loginError.value = AuthError.LockedOut(result.remainingSeconds)
                }
                is LoginResult.USER_NOT_FOUND -> {
                    _loginLoading.value = false
                    _loginError.value = AuthError.AccountNotFound
                }
                is LoginResult.PASSWORD_RESET_REQUIRED -> {
                    _loginLoading.value = false
                    // Should not reach here with the pre-check above, but handle anyway
                    _resetUserId.value = user.id
                    _showResetScreen.value = true
                }
            }
        }
    }

    // ── Password reset ──

    fun setResetPassword(value: String) {
        _resetPassword.value = value
        _resetError.value = null
    }

    fun setResetConfirmPassword(value: String) {
        _resetConfirmPassword.value = value
        _resetError.value = null
    }

    fun submitPasswordReset() {
        val userId = _resetUserId.value ?: return
        val newPassword = _resetPassword.value
        val confirm = _resetConfirmPassword.value

        if (newPassword.length < 8) {
            _resetError.value = AuthError.PasswordTooShort
            return
        }
        if (newPassword != confirm) {
            _resetError.value = AuthError.PasswordMismatch
            _resetPassword.value = ""
            _resetConfirmPassword.value = ""
            return
        }
        if (_resetLoading.value) return

        _resetLoading.value = true
        viewModelScope.launch {
            try {
                // Run PBKDF2 off the main thread
                val success = withContext(Dispatchers.Default) {
                    UserManager.resetPassword(userId, newPassword)
                }
                if (success) {
                    val sessionResult = UserManager.establishAuthenticatedSession(userId)
                    sessionResult.fold(
                        onSuccess = {
                            _resetLoading.value = false
                            _showResetScreen.value = false
                            clearResetForm()
                            onLoginSuccess?.invoke()
                        },
                        onFailure = {
                            _resetLoading.value = false
                            _resetError.value = AuthError.SignInFailed
                        }
                    )
                } else {
                    _resetLoading.value = false
                    _resetError.value = AuthError.UpdatePasswordFailed
                }
            } catch (e: Exception) {
                _resetLoading.value = false
                _resetError.value = AuthError.GenericError
            }
        }
    }

    fun showResetScreen() {
        _showResetScreen.value = true
    }

    fun dismissResetScreen() {
        _showResetScreen.value = false
        clearResetForm()
    }

    private fun clearResetForm() {
        _resetUserId.value = null
        _resetPassword.value = ""
        _resetConfirmPassword.value = ""
        _resetError.value = null
    }

    // ── Navigation ──

    fun goToRegister() {
        _currentScreen.value = AuthScreen.REGISTER
        clearRegisterForm()
    }

    fun goToLogin() {
        _currentScreen.value = AuthScreen.LOGIN
        _users.value = UserManager.getAllUsers()
    }

    fun setRegisterName(name: String) {
        _registerName.value = name
        _registerError.value = null
    }

    fun setRegisterPassword(value: String) {
        _registerPassword.value = value
        _registerError.value = null
    }

    fun setRegisterConfirmPassword(value: String) {
        _registerConfirmPassword.value = value
        _registerError.value = null
    }

    fun selectAvatarColor(color: Long) {
        _selectedAvatarColor.value = color
    }

    fun register() {
        val name = _registerName.value.trim()
        if (name.isEmpty()) {
            _registerError.value = AuthError.EmptyName
            return
        }
        if (name.length > 20) {
            _registerError.value = AuthError.NameTooLong
            return
        }

        val existingUsers = UserManager.getAllUsers()
        val duplicate = existingUsers.any { it.name.equals(name, ignoreCase = true) }
        if (duplicate) {
            _registerError.value = AuthError.NameExists
            return
        }

        if (!_agreedToTerms.value) {
            _registerError.value = AuthError.MustAgreeTerms
            return
        }
        val password = _registerPassword.value
        if (password.length < 8) {
            _registerError.value = AuthError.PasswordTooShort
            return
        }
        if (_registerConfirmPassword.value.length < 8) {
            _registerError.value = AuthError.ConfirmPassword
            return
        }
        if (password != _registerConfirmPassword.value) {
            _registerError.value = AuthError.PasswordMismatch
            _registerPassword.value = ""
            _registerConfirmPassword.value = ""
            return
        }

        if (_registerLoading.value) return
        _registerLoading.value = true
        viewModelScope.launch {
            try {
                val user = withContext(Dispatchers.Default) {
                    UserManager.register(name, password, _selectedAvatarColor.value)
                }
                SessionManager.onLogin(user.id)
                SettingsStore(context).agreeToTerms(user.id, "1.0", "1.0")
                _registerLoading.value = false
                clearRegisterForm()
                onLoginSuccess?.invoke()
            } catch (e: Exception) {
                _registerLoading.value = false
                _registerError.value = AuthError.RegistrationFailed
            }
        }
    }

    fun confirmDeleteUser(password: String): Boolean {
        val userId = _resetUserId.value ?: return false
        val success = UserManager.deleteUser(userId, password)
        if (success) {
            viewModelScope.launch {
                UserSessionCleanupService(context).deleteAccountCompletely(userId)
            }
            _users.value = UserManager.getAllUsers()
            _resetUserId.value = null
        }
        return success
    }

    private fun clearRegisterForm() {
        _registerName.value = ""
        _registerPassword.value = ""
        _registerConfirmPassword.value = ""
        _selectedAvatarColor.value = UserManager.avatarColorOptions[0]
        _registerError.value = null
    }
}
