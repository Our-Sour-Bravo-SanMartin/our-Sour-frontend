package cl.oursour.app.data.repository

import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.domain.CocktailRecommendation
import retrofit2.HttpException

object RecommendationRepository {

    suspend fun cargar(): List<CocktailRecommendation> {
        val cocktails = CocktailRepository.cargar()
        val usuario = SessionManager.usuario

        val respuesta = if (usuario == null) {
            ApiClient.recetasApi.recomendar(
                idsIngredientes = UserIngredientRepository
                    .selectedIngredientIds
                    .toList()
            )
        } else {
            val token = SessionManager.token
                ?: throw IllegalStateException(
                    "Debes iniciar sesión nuevamente"
                )

            ApiClient.ingredientesUsuarioApi.recomendar(
                authorization = "Bearer $token",
                idUsuario = usuario.idUsuario
            )
        }

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val datos = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        val cocktailsPorId = cocktails.associateBy { it.id }

        return datos.map { recomendacion ->
            val cocktail = cocktailsPorId[recomendacion.idReceta]
                ?: throw IllegalStateException(
                    "No se encontró la receta recomendada"
                )

            CocktailRecommendation(
                cocktail = cocktail,
                missingIngredients =
                    recomendacion.ingredientesFaltantes,
                availableIngredients =
                    recomendacion.ingredientesDisponibles,
                totalRequiredIngredients =
                    recomendacion.totalIngredientes
            )
        }
    }
}