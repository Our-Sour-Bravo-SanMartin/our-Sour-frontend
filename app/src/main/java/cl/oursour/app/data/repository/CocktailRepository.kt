package cl.oursour.app.data.repository

import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.model.Ingredient
import cl.oursour.app.data.model.RecipeIngredientDetail
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.toCocktail
import retrofit2.HttpException
import cl.oursour.app.data.remote.SessionManager

object CocktailRepository {

    var cocktails: List<Cocktail> = emptyList()
        private set

    suspend fun cargar(): List<Cocktail> {
        val respuesta = ApiClient.recetasApi.listar()

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val recetas = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        val resultado = recetas.map { it.toCocktail() }

        cocktails = resultado

        return resultado
    }

    suspend fun cargarIngredientes(
        cocktailId: Int
    ): List<RecipeIngredientDetail> {
        val respuesta = ApiClient.recetasApi.buscarPorId(cocktailId)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val receta = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        return receta.ingredientes.map { detalle ->
            RecipeIngredientDetail(
                ingredient = Ingredient(
                    id = detalle.ingrediente.idIngrediente,
                    name = detalle.ingrediente.nombre,
                    category = detalle.ingrediente.categoria
                ),
                quantity = detalle.cantidad,
                isOptional = detalle.esOpcional
            )
        }
    }

    fun getByCategory(categoryId: Int): List<Cocktail> {
        return cocktails.filter {
            it.categoryId == categoryId
        }
    }

    fun getById(id: Int): Cocktail? {
        return cocktails.find {
            it.id == id
        }
    }

    suspend fun buscarPorId(id: Int): Cocktail {
        val respuesta = ApiClient.recetasApi.buscarPorId(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val receta = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        return receta.toCocktail()
    }

    suspend fun registrarVista(cocktailId: Int) {
        if (SessionManager.usuario == null) return

        val token = SessionManager.token
            ?: throw IllegalStateException(
                "Debes iniciar sesión nuevamente"
            )

        val respuesta = ApiClient.recetasApi.registrarVista(
            authorization = "Bearer $token",
            idReceta = cocktailId
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}