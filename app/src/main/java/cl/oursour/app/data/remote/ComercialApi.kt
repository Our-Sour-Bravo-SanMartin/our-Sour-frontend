package cl.oursour.app.data.remote

import cl.oursour.app.data.dto.CarritoResponse
import cl.oursour.app.data.dto.DetalleCarritoResponse
import cl.oursour.app.data.dto.ProductoResponse
import cl.oursour.app.data.dto.PedidoResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import cl.oursour.app.data.dto.RecetaProductoResponse

interface ComercialApi {

    @GET("comercial/productos")
    suspend fun listarProductos(): Response<List<ProductoResponse>>

    @GET("comercial/receta-productos/{idReceta}")
    suspend fun productosPorReceta(
        @Path("idReceta") idReceta: Int
    ): Response<List<RecetaProductoResponse>>

    @POST("comercial/carritos")
    suspend fun crearCarrito(
        @Header("Authorization") authorization: String
    ): Response<CarritoResponse>

    @GET("comercial/carritos/{id}/detalle")
    suspend fun contenido(
        @Header("Authorization") authorization: String,
        @Path("id") idCarrito: Long
    ): Response<List<DetalleCarritoResponse>>

    @POST("comercial/carritos/{id}/detalle")
    suspend fun agregar(
        @Header("Authorization") authorization: String,
        @Path("id") idCarrito: Long,
        @Query("idProducto") idProducto: Long,
        @Query("cantidad") cantidad: Int
    ): Response<DetalleCarritoResponse>

    @PUT("comercial/carritos/detalle/{id}")
    suspend fun actualizarCantidad(
        @Header("Authorization") authorization: String,
        @Path("id") idDetalle: Long,
        @Query("cantidad") cantidad: Int
    ): Response<DetalleCarritoResponse>

    @DELETE("comercial/carritos/detalle/{id}")
    suspend fun quitar(
        @Header("Authorization") authorization: String,
        @Path("id") idDetalle: Long
    ): Response<Unit>

    @POST("comercial/carritos/{id}/confirmar")
    suspend fun confirmar(
        @Header("Authorization") authorization: String,
        @Path("id") idCarrito: Long
    ): Response<PedidoResponse>

    @GET("comercial/pedidos/mios")
    suspend fun misPedidos(
        @Header("Authorization") authorization: String
    ): Response<List<PedidoResponse>>
}