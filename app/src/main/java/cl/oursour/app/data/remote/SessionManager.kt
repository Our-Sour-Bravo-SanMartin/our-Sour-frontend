package cl.oursour.app.data.remote

import cl.oursour.app.data.dto.LoginResponse
import cl.oursour.app.data.dto.UsuarioResponse

object SessionManager {

    var token: String? = null
        private set

    var usuario: UsuarioResponse? = null
        private set

    fun guardarSesion(respuesta: LoginResponse) {
        token = respuesta.token
        usuario = respuesta.usuario
    }

    fun cerrarSesion() {
        token = null
        usuario = null
    }
}