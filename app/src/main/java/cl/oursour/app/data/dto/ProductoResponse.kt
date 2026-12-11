package cl.oursour.app.data.dto

import java.math.BigDecimal

data class ProductoResponse(
    val idProducto: Long,
    val nombre: String,
    val descripcion: String?,
    val precio: BigDecimal,
    val stock: Int,
    val imagenUrl: String?
)