package cl.oursour.app.data.dto

data class CambiarPasswordRequest(
    val passwordActual: String,
    val passwordNueva: String,
    val confirmacionPassword: String
)