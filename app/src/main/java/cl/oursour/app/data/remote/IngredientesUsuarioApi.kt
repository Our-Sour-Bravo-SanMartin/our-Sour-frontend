package cl.oursour.app.data.remote
import cl.oursour.app.data.dto.RecomendacionResponse
import cl.oursour.app.data.dto.IngredienteUsuarioResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface IngredientesUsuarioApi {

    @GET("ingredientes-usuario/{idUsuario}")
    suspend fun listar(
        @Header("Authorization") authorization: String,
        @Path("idUsuario") idUsuario: Long
    ): Response<List<IngredienteUsuarioResponse>>

    @POST("ingredientes-usuario/{idUsuario}/{idIngrediente}")
    suspend fun agregar(
        @Header("Authorization") authorization: String,
        @Path("idUsuario") idUsuario: Long,
        @Path("idIngrediente") idIngrediente: Int
    ): Response<IngredienteUsuarioResponse>

    @DELETE("ingredientes-usuario/{idUsuario}/{idIngrediente}")
    suspend fun quitar(
        @Header("Authorization") authorization: String,
        @Path("idUsuario") idUsuario: Long,
        @Path("idIngrediente") idIngrediente: Int
    ): Response<Unit>

    @GET("ingredientes-usuario/{idUsuario}/recomendaciones")
    suspend fun recomendar(
        @Header("Authorization") authorization: String,
        @Path("idUsuario") idUsuario: Long
    ): Response<List<RecomendacionResponse>>
}