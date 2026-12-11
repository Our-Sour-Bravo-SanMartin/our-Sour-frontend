package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProfileViewModel : ViewModel() {

    val isGuest: Boolean
        get() = SessionManager.usuario == null

    var nombre by mutableStateOf("")
        private set

    var apellido by mutableStateOf("")
        private set

    var correo by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var perfilCargado by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        if (isGuest || isLoading || isSaving) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null

            try {
                val usuario = ProfileRepository.obtenerPerfil()

                nombre = usuario.nombre
                apellido = usuario.apellido
                correo = usuario.correo
                perfilCargado = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourPerfil",
                    "Error al cargar el perfil",
                    e
                )

                errorMessage = mensajeError(
                    e,
                    "No se pudo cargar el perfil"
                )
            } finally {
                isLoading = false
            }
        }
    }

    fun actualizarNombre(valor: String) {
        nombre = valor
        errorMessage = null
        successMessage = null
    }

    fun actualizarApellido(valor: String) {
        apellido = valor
        errorMessage = null
        successMessage = null
    }

    fun guardarPerfil() {
        if (isGuest || isLoading || isSaving || !perfilCargado) return

        val nombreLimpio = nombre.trim()
        val apellidoLimpio = apellido.trim()

        errorMessage = null
        successMessage = null

        if (nombreLimpio.isBlank() || apellidoLimpio.isBlank()) {
            errorMessage = "Nombre y apellido son obligatorios"
            return
        }

        if (nombreLimpio.length > 100 || apellidoLimpio.length > 100) {
            errorMessage =
                "Nombre y apellido deben tener como máximo 100 caracteres"
            return
        }

        viewModelScope.launch {
            isSaving = true

            try {
                val usuario = ProfileRepository.actualizarPerfil(
                    nombre = nombreLimpio,
                    apellido = apellidoLimpio
                )

                nombre = usuario.nombre
                apellido = usuario.apellido
                correo = usuario.correo

                successMessage = "Perfil actualizado correctamente"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourPerfil",
                    "Error al actualizar el perfil",
                    e
                )

                errorMessage = mensajeError(
                    e,
                    "No se pudo actualizar el perfil"
                )
            } finally {
                isSaving = false
            }
        }
    }

    private fun mensajeError(
        error: Exception,
        mensajeGeneral: String
    ): String {
        return if (error is HttpException && error.code() == 401) {
            "Tu sesión venció. Vuelve a iniciar sesión"
        } else {
            mensajeGeneral
        }
    }
}