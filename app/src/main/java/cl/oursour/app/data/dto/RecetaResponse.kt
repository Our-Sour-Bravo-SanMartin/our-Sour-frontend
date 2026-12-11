package cl.oursour.app.data.dto

data class RecetaResponse(
    val idReceta: Int,
    val nombre: String,
    val descripcion: String?,
    val tipo: String,
    val dificultad: String,
    val temperatura: String?,
    val preparacion: String?,
    val imagenUrl: String?,
    val categoria: CategoriaResponse,
    val ingredientes: List<RecetaIngredienteResponse> = emptyList()
)

data class CategoriaResponse(
    val idCategoria: Int,
    val nombre: String,
    val descripcion: String?
)

data class RecetaIngredienteResponse(
    val cantidad: String?,
    val esOpcional: Boolean,
    val ingrediente: IngredienteResponse
)

data class IngredienteResponse(
    val idIngrediente: Int,
    val nombre: String,
    val categoria: String
)
