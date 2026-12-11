package cl.oursour.app.data.dto

import java.math.BigDecimal

data class PedidoResponse(
    val idPedido: Long,
    val idUsuario: Long,
    val estado: String,
    val fechaPedido: String,
    val montoTotal: BigDecimal
)