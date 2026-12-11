package cl.oursour.app.data.repository

import cl.oursour.app.data.model.Ingredient
import cl.oursour.app.data.model.RecipeIngredient
import cl.oursour.app.data.remote.ApiClient
import retrofit2.HttpException

data class IngredientDetail(
    val ingredient: Ingredient,
    val quantity: String?,
    val isOptional: Boolean
)

object IngredientRepository {

    var ingredients: List<Ingredient> = emptyList()
        private set

    var recipeIngredients: List<RecipeIngredient> = emptyList()
        private set

    suspend fun cargar(): List<Ingredient> {
        val respuestaIngredientes =
            ApiClient.recetasApi.listarIngredientes()

        if (!respuestaIngredientes.isSuccessful) {
            throw HttpException(respuestaIngredientes)
        }

        val datosIngredientes = respuestaIngredientes.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía de ingredientes"
            )

        val respuestaRecetas = ApiClient.recetasApi.listar()

        if (!respuestaRecetas.isSuccessful) {
            throw HttpException(respuestaRecetas)
        }

        val recetas = respuestaRecetas.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía de recetas"
            )

        val nuevosIngredientes = datosIngredientes.map { dato ->
            Ingredient(
                id = dato.idIngrediente,
                name = dato.nombre,
                category = dato.categoria
            )
        }

        val nuevasRelaciones = recetas.flatMap { receta ->
            receta.ingredientes.map { detalle ->
                RecipeIngredient(
                    recipeId = receta.idReceta,
                    ingredientId = detalle.ingrediente.idIngrediente,
                    quantity = detalle.cantidad,
                    isOptional = detalle.esOpcional
                )
            }
        }

        ingredients = nuevosIngredientes
        recipeIngredients = nuevasRelaciones

        return nuevosIngredientes
    }

    fun getIngredientsForRecipe(
        recipeId: Int
    ): List<IngredientDetail> {
        return recipeIngredients
            .filter { it.recipeId == recipeId }
            .mapNotNull { relation ->
                val ingredient = ingredients.find {
                    it.id == relation.ingredientId
                }

                ingredient?.let {
                    IngredientDetail(
                        ingredient = it,
                        quantity = relation.quantity,
                        isOptional = relation.isOptional
                    )
                }
            }
    }
}
