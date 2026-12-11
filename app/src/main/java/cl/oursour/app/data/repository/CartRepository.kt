package cl.oursour.app.data.repository

import cl.oursour.app.data.dto.CarritoResponse
import cl.oursour.app.data.dto.DetalleCarritoResponse
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import retrofit2.HttpException
import retrofit2.Response
import cl.oursour.app.data.dto.PedidoResponse

object CartRepository {

    suspend fun obtenerCarrito(): CarritoResponse {
        val respuesta = ApiClient.comercialApi.crearCarrito(
            authorization = authorization()
        )

        return obtenerRespuesta(respuesta)
    }

    suspend fun cargarContenido(
        idCarrito: Long
    ): List<DetalleCarritoResponse> {
        val respuesta = ApiClient.comercialApi.contenido(
            authorization = authorization(),
            idCarrito = idCarrito
        )

        return obtenerRespuesta(respuesta)
    }

    suspend fun agregar(
        idCarrito: Long,
        idProducto: Long,
        cantidad: Int = 1
    ): DetalleCarritoResponse {
        val respuesta = ApiClient.comercialApi.agregar(
            authorization = authorization(),
            idCarrito = idCarrito,
            idProducto = idProducto,
            cantidad = cantidad
        )

        return obtenerRespuesta(respuesta)
    }

    suspend fun actualizarCantidad(
        idDetalle: Long,
        cantidad: Int
    ): DetalleCarritoResponse {
        val respuesta = ApiClient.comercialApi.actualizarCantidad(
            authorization = authorization(),
            idDetalle = idDetalle,
            cantidad = cantidad
        )

        return obtenerRespuesta(respuesta)
    }

    suspend fun quitar(idDetalle: Long) {
        val respuesta = ApiClient.comercialApi.quitar(
            authorization = authorization(),
            idDetalle = idDetalle
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }

    suspend fun confirmar(idCarrito: Long): PedidoResponse {
        val respuesta = ApiClient.comercialApi.confirmar(
            authorization = authorization(),
            idCarrito = idCarrito
        )

        return obtenerRespuesta(respuesta)
    }

    private fun authorization(): String {
        val token = SessionManager.token

        if (SessionManager.usuario == null || token.isNullOrBlank()) {
            throw IllegalStateException(
                "Debes iniciar sesión para utilizar el carrito"
            )
        }

        return "Bearer $token"
    }

    private fun <T> obtenerRespuesta(respuesta: Response<T>): T {
        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }
}