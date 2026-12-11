package cl.oursour.app.data.repository

import cl.oursour.app.data.dto.PedidoResponse
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import retrofit2.HttpException

object OrderRepository {

    suspend fun cargarMisPedidos(): List<PedidoResponse> {
        val token = SessionManager.token

        if (SessionManager.usuario == null || token.isNullOrBlank()) {
            throw IllegalStateException(
                "Debes iniciar sesión para consultar tus pedidos"
            )
        }

        val respuesta = ApiClient.comercialApi.misPedidos(
            authorization = "Bearer $token"
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }
}