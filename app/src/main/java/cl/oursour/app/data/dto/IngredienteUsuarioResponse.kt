package cl.oursour.app.data.dto

data class IngredienteUsuarioResponse(
    val id: IngredienteUsuarioIdResponse,
    val ingrediente: IngredienteResponse
)

data class IngredienteUsuarioIdResponse(
    val idIngrediente: Int,
    val idUsuario: Long
)