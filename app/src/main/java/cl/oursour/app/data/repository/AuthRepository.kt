package cl.oursour.app.data.repository

import cl.oursour.app.data.dto.LoginRequest
import cl.oursour.app.data.dto.RegistroRequest
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import retrofit2.HttpException
import java.util.Locale

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Boolean {

        SessionManager.cerrarSesion()

        val respuesta = ApiClient.authApi.login(
            LoginRequest(
                correo = email.trim().lowercase(Locale.ROOT),
                password = password
            )
        )

        if (respuesta.code() == 401) {
            return false
        }

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val datos = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        if (datos.token.isBlank() || !datos.usuario.activo) {
            throw IllegalStateException(
                "El servidor devolvió una sesión inválida"
            )
        }

        SessionManager.guardarSesion(datos)

        return true
    }

    suspend fun registrar(
        nombre: String,
        apellido: String,
        correo: String,
        password: String
    ): Boolean {

        val respuesta = ApiClient.authApi.registrar(
            RegistroRequest(
                nombre = nombre.trim(),
                apellido = apellido.trim(),
                correo = correo.trim().lowercase(Locale.ROOT),
                password = password
            )
        )

        if (respuesta.code() == 400 || respuesta.code() == 409) {
            return false
        }

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body() != null
    }
}
