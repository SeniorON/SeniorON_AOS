package com.example.senior_on.ui.child.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.senior_on.domain.model.auth.RemoteRequestException
import com.example.senior_on.domain.repository.auth.AuthRepository
import com.example.senior_on.domain.repository.auth.SessionRepository
import com.example.senior_on.domain.repository.device.DeviceRegistrationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoggingOut: Boolean = false,
    val logoutErrorMessage: String? = null,
    val logoutCompleted: Boolean = false,
    val isWithdrawing: Boolean = false,
    val withdrawErrorMessage: String? = null,
    val withdrawRestrictionCode: String? = null,
    val withdrawCompleted: Boolean = false,
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val deviceRegistrationRepository: DeviceRegistrationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun logout(clearLocalOnFailure: Boolean = false) {
        if (_uiState.value.isLoggingOut || _uiState.value.isWithdrawing) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoggingOut = true,
                    logoutErrorMessage = null,
                    logoutCompleted = false,
                )
            }
            runCatching {
                try {
                    val deviceIdentifier = deviceRegistrationRepository.getDeviceRegistration().deviceIdentifier
                    authRepository.logout(deviceIdentifier)
                    sessionRepository.clearSession()
                } finally {
                    if (clearLocalOnFailure) sessionRepository.clearSession()
                }
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoggingOut = false,
                        logoutCompleted = true,
                    )
                }
            }.onFailure { throwable ->
                if (throwable is kotlinx.coroutines.CancellationException) throw throwable
                _uiState.update {
                    it.copy(
                        isLoggingOut = false,
                        logoutCompleted = clearLocalOnFailure,
                        logoutErrorMessage = throwable.message
                            ?: "로그아웃에 실패했습니다.",
                    )
                }
            }
        }
    }

    fun withdraw() {
        if (_uiState.value.isLoggingOut || _uiState.value.isWithdrawing) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isWithdrawing = true,
                    withdrawErrorMessage = null,
                    withdrawRestrictionCode = null,
                    withdrawCompleted = false,
                )
            }
            runCatching {
                authRepository.withdraw()
                sessionRepository.clearSession()
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isWithdrawing = false,
                        withdrawCompleted = true,
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isWithdrawing = false,
                        withdrawRestrictionCode = (throwable as? RemoteRequestException)?.code
                            ?.takeIf { it == "USER409_7" || it == "USER409_8" },
                        withdrawErrorMessage = when ((throwable as? RemoteRequestException)?.code) {
                            "USER409_7", "USER409_8" -> null
                            else -> throwable.message ?: "회원 탈퇴에 실패했습니다."
                        },
                    )
                }
            }
        }
    }

    fun consumeLogoutError() {
        _uiState.update { it.copy(logoutErrorMessage = null) }
    }

    fun consumeLogoutCompleted() {
        _uiState.update { it.copy(logoutCompleted = false) }
    }

    fun consumeWithdrawError() {
        _uiState.update { it.copy(withdrawErrorMessage = null, withdrawRestrictionCode = null) }
    }

    fun consumeWithdrawCompleted() {
        _uiState.update { it.copy(withdrawCompleted = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionRepository: SessionRepository,
            deviceRegistrationRepository: DeviceRegistrationRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(
                    authRepository = authRepository,
                    sessionRepository = sessionRepository,
                    deviceRegistrationRepository = deviceRegistrationRepository,
                ) as T
        }
    }
}
