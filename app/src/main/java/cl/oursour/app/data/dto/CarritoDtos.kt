package cl.oursour.app.data.dto

data class CarritoResponse(
    val idCarrito: Long,
    val idUsuario: Long
)

data class DetalleCarritoResponse(
    val idDetalleCarrito: Long,
    val cantidad: Int,
    val carrito: CarritoResponse,
    val producto: ProductoResponse
)