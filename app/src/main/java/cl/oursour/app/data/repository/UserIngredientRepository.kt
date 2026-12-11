package cl.oursour.app.data.repository

import androidx.compose.runtime.mutableStateListOf
import cl.oursour.app.data.remote.ApiClient
import cl.oursour.app.data.remote.SessionManager
import retrofit2.HttpException

object UserIngredientRepository {

    val selectedIngredientIds = mutableStateListOf<Int>()

    suspend fun cargarSeleccion() {
        val usuario = SessionManager.usuario ?: return

        selectedIngredientIds.clear()

        val token = SessionManager.token
            ?: throw IllegalStateException(
                "Debes iniciar sesión nuevamente"
            )

        val respuesta = ApiClient.ingredientesUsuarioApi.listar(
            authorization = "Bearer $token",
            idUsuario = usuario.idUsuario
        )

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val datos = respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )

        selectedIngredientIds.addAll(
            datos.map { it.ingrediente.idIngrediente }.distinct()
        )
    }

    suspend fun guardarSeleccion(
        ingredientId: Int,
        seleccionado: Boolean
    ) {
        val usuario = SessionManager.usuario

        if (usuario != null) {
            val token = SessionManager.token
                ?: throw IllegalStateException(
                    "Debes iniciar sesión nuevamente"
                )

            if (seleccionado) {
                val respuesta =
                    ApiClient.ingredientesUsuarioApi.agregar(
                        authorization = "Bearer $token",
                        idUsuario = usuario.idUsuario,
                        idIngrediente = ingredientId
                    )

                if (!respuesta.isSuccessful) {
                    throw HttpException(respuesta)
                }
            } else {
                val respuesta =
                    ApiClient.ingredientesUsuarioApi.quitar(
                        authorization = "Bearer $token",
                        idUsuario = usuario.idUsuario,
                        idIngrediente = ingredientId
                    )

                if (!respuesta.isSuccessful) {
                    throw HttpException(respuesta)
                }
            }
        }

        actualizarSeleccionLocal(ingredientId, seleccionado)
    }

    fun toggleIngredient(ingredientId: Int) {
        actualizarSeleccionLocal(
            ingredientId = ingredientId,
            seleccionado = !hasIngredient(ingredientId)
        )
    }

    fun hasIngredient(ingredientId: Int): Boolean {
        return ingredientId in selectedIngredientIds
    }

    private fun actualizarSeleccionLocal(
        ingredientId: Int,
        seleccionado: Boolean
    ) {
        if (seleccionado) {
            if (ingredientId !in selectedIngredientIds) {
                selectedIngredientIds.add(ingredientId)
            }
        } else {
            selectedIngredientIds.remove(ingredientId)
        }
    }
}