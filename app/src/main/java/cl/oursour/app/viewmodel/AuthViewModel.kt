package cl.oursour.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import cl.oursour.app.data.repository.UserIngredientRepository

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> =
        _isAuthenticated.asStateFlow()

    private val _registrationSuccessful = MutableStateFlow(false)
    val registrationSuccessful: StateFlow<Boolean> =
        _registrationSuccessful.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _isAuthenticated.value = false

            try {
                val success = repository.login(email, password)

                if (success) {
                    _isAuthenticated.value = true
                } else {
                    _errorMessage.value =
                        "Correo o contraseña incorrectos"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("OurSourLogin", "Error al iniciar sesión", e)
                _errorMessage.value = "No se pudo iniciar sesión"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(
        name: String,
        surname: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _registrationSuccessful.value = false

            try {
                val success = repository.registrar(
                    nombre = name,
                    apellido = surname,
                    correo = email,
                    password = password
                )

                if (success) {
                    _registrationSuccessful.value = true
                } else {
                    _errorMessage.value =
                        "Revisa los datos o utiliza otro correo"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("OurSourRegistro", "Error al registrar usuario", e)
                _errorMessage.value = "No se pudo crear la cuenta"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun resetRegistration() {
        _registrationSuccessful.value = false
    }

    fun logout() {
        SessionManager.cerrarSesion()

        UserIngredientRepository.selectedIngredientIds.clear()

        _isAuthenticated.value = false
        _errorMessage.value = null
        _registrationSuccessful.value = false
    }
}

class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}