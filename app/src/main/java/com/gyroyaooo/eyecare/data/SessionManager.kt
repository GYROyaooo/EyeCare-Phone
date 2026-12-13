package com.gyroyaooo.eyecare.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionManager {

    private val _activeUserId = MutableStateFlow<String?>(null)
    val activeUserId: StateFlow<String?> = _activeUserId.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    fun onLogin(userId: String) {
        _activeUserId.value = userId
        _isAuthenticated.value = true
    }

    fun onLogout() {
        _activeUserId.value = null
        _isAuthenticated.value = false
    }

    fun getUserId(): String? = _activeUserId.value

    fun requireUserId(): String {
        return checkNotNull(_activeUserId.value) {
            "No authenticated user — ensure login or session restoration completes before calling requireUserId()"
        }
    }
}
