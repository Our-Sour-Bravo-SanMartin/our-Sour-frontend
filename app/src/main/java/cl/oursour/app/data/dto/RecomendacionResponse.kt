package cl.oursour.app.data.dto

data class RecomendacionResponse(
    val idReceta: Int,
    val nombre: String,
    val dificultad: String,
    val temperatura: String?,
    val imagenUrl: String?,
    val totalIngredientes: Int,
    val ingredientesDisponibles: Int,
    val ingredientesFaltantes: Int,
    val porcentajeCoincidencia: Double,
    val puedePreparar: Boolean,
    val faltantes: List<String>
)
