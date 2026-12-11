package cl.oursour.app.data.repository

import cl.oursour.app.data.dto.ActualizarPerfilRequest
import cl.oursour.app.data.dto.UsuarioResponse
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import retrofit2.HttpException
import retrofit2.Response
import cl.oursour.app.data.dto.CambiarPasswordRequest

object ProfileRepository {

    suspend fun obtenerPerfil(): UsuarioResponse {
        val respuesta = ApiClient.authApi.obtenerPerfil(
            authorization = authorization()
        )

        return obtenerRespuesta(respuesta)
    }

    suspend fun actualizarPerfil(
        nombre: String,
        apellido: String
    ): UsuarioResponse {
        val respuesta = ApiClient.authApi.actualizarPerfil(
            authorization = authorization(),
            datos = ActualizarPerfilRequest(
                nombre = nombre.trim(),
                apellido = apellido.trim()
            )
        )

        return obtenerRespuesta(respuesta)
    }

    private fun authorization(): String {
        val token = SessionManager.token

        if (SessionManager.usuario == null || token.isNullOrBlank()) {
            throw IllegalStateException(
                "Debes iniciar sesión para consultar tu perfil"
            )
        }

        return "Bearer $token"
    }

    private fun obtenerRespuesta(
        respuesta: Response<UsuarioResponse>
    ): UsuarioResponse {
        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }

    suspend fun cambiarPassword(
        passwordActual: String,
        passwordNueva: String,
        confirmacionPassword: String
    ) {
        val token = SessionManager.token

        if (SessionManager.usuario == null || token.isNullOrBlank()) {
            throw IllegalStateException(
                "Debes iniciar sesión para cambiar tu contraseña"
            )
        }

        val respuesta = ApiClient.authApi.cambiarPassword(
            authorization = "Bearer $token",
            datos = CambiarPasswordRequest(
                passwordActual = passwordActual,
                passwordNueva = passwordNueva,
                confirmacionPassword = confirmacionPassword
            )
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}