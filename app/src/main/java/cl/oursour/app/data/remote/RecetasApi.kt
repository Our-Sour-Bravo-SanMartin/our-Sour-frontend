package cl.oursour.app.data.remote

import cl.oursour.app.data.dto.CategoriaResponse
import cl.oursour.app.data.dto.IngredienteResponse
import cl.oursour.app.data.dto.RecetaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import cl.oursour.app.data.dto.RecomendacionResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Header

interface RecetasApi {

    @GET("categorias")
    suspend fun listarCategorias(): Response<List<CategoriaResponse>>

    @GET("ingredientes")
    suspend fun listarIngredientes(): Response<List<IngredienteResponse>>

    @GET("recetas")
    suspend fun listar(): Response<List<RecetaResponse>>

    @GET("recetas/{id}")
    suspend fun buscarPorId(
        @Path("id") id: Int
    ): Response<RecetaResponse>

    @POST("recetas/recomendar")
    suspend fun recomendar(
        @Body idsIngredientes: List<Int>
    ): Response<List<RecomendacionResponse>>

    @POST("metricas-recetas/{idReceta}/vistas")
    suspend fun registrarVista(
        @Header("Authorization") authorization: String,
        @Path("idReceta") idReceta: Int
    ): Response<Unit>
}