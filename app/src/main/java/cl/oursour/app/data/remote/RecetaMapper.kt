package cl.oursour.app.data.remote

import cl.oursour.app.data.dto.RecetaResponse
import cl.oursour.app.data.model.Cocktail

fun RecetaResponse.toCocktail(): Cocktail {
    return Cocktail(
        id = idReceta,
        categoryId = categoria.idCategoria,
        name = nombre,
        description = descripcion.orEmpty(),
        type = when (tipo) {
            "COCTEL" -> "Con alcohol"
            "MOCKTAIL" -> "Sin alcohol"
            else -> tipo
        },
        difficulty = when (dificultad) {
            "FACIL" -> "Baja"
            "MEDIA" -> "Media"
            "DIFICIL" -> "Alta"
            else -> dificultad
        },
        preparationTemperature = temperatura.orEmpty(),
        instructions = preparacion.orEmpty()
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        imageUrl = imagenUrl
    )
}