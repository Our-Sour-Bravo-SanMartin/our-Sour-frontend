package cl.oursour.app.data.repository

import cl.oursour.app.data.model.Category
import cl.oursour.app.data.remote.ApiClient
import retrofit2.HttpException

object CategoryRepository {

    var categories: List<Category> = emptyList()
        private set

    suspend fun cargar(): List<Category> {
        val respuesta = ApiClient.recetasApi.listarCategorias()

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val datos = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        val resultado = datos.map { categoria ->
            Category(
                id = categoria.idCategoria,
                name = categoria.nombre,
                description = categoria.descripcion.orEmpty()
            )
        }

        categories = resultado

        return resultado
    }
}
