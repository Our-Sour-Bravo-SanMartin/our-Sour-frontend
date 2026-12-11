package cl.oursour.app.data.repository

import cl.oursour.app.data.dto.ProductoResponse
import cl.oursour.app.data.remote.ApiClient
import retrofit2.HttpException

object ProductRepository {

    suspend fun cargar(): List<ProductoResponse> {
        val respuesta = ApiClient.comercialApi.listarProductos()

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }

    suspend fun cargarPorReceta(
        idReceta: Int
    ): List<ProductoResponse> {
        val respuesta = ApiClient.comercialApi.productosPorReceta(
            idReceta = idReceta
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val asociaciones = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        return asociaciones
            .map { it.producto }
            .distinctBy { it.idProducto }
    }
}