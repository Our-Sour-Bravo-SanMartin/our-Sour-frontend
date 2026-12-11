package cl.oursour.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ChangePasswordViewModel : ViewModel() {

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successful by mutableStateOf(false)
        private set

    fun cambiarPassword(
        actual: String,
        nueva: String,
        confirmacion: String
    ) {
        if (isSaving) return

        errorMessage = null
        successful = false

        val error = when {
            actual.isBlank() ->
                "Ingresa tu contraseña actual"

            nueva.isBlank() || nueva.length < 8 ->
                "La nueva contraseña debe tener al menos 8 caracteres"

            nueva.toByteArray(Charsets.UTF_8).size > 72 ->
                "La nueva contraseña no puede superar 72 bytes"

            nueva != confirmacion ->
                "Las contraseñas nuevas no coinciden"

            nueva == actual ->
                "La nueva contraseña debe ser distinta de la actual"

            else -> null
        }

        if (error != null) {
            errorMessage = error
            return
        }

        isSaving = true

        viewModelScope.launch {
            try {
                ProfileRepository.cambiarPassword(
                    passwordActual = actual,
                    passwordNueva = nueva,
                    confirmacionPassword = confirmacion
                )

                successful = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = when ((e as? HttpException)?.code()) {
                    400 -> "No se pudo cambiar la contraseña. " +
                            "Verifica que la contraseña actual sea correcta"

                    401 -> "Tu sesión venció. Vuelve a iniciar sesión"

                    else -> "No se pudo cambiar la contraseña. " +
                            "Inténtalo nuevamente"
                }
            } finally {
                isSaving = false
            }
        }
    }

    fun limpiarResultado() {
        errorMessage = null
        successful = false
    }
}