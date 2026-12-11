package cl.oursour.app.data.dto

data class LoginRequest(
    val correo: String,
    val password: String
)

data class UsuarioResponse(
    val idUsuario: Long,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: String,
    val activo: Boolean,
    val fechaRegistro: String
)

data class LoginResponse(
    val token: String,
    val tipo: String,
    val expiresIn: Long,
    val usuario: UsuarioResponse
)

data class RegistroRequest(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val password: String
)