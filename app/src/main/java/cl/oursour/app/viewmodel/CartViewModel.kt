package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.dto.DetalleCarritoResponse
import cl.oursour.app.data.dto.PedidoResponse
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.data.repository.CartRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.math.BigDecimal

class CartViewModel : ViewModel() {

    var items by mutableStateOf<List<DetalleCarritoResponse>>(
        emptyList()
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var pedidoConfirmado by mutableStateOf<PedidoResponse?>(null)
        private set

    private var idCarrito: Long? = null
    private var trabajo: Job? = null

    val quantities: Map<Long, Int>
        get() = items.groupBy { it.producto.idProducto }
            .mapValues { (_, detalles) ->
                detalles.sumOf { it.cantidad }
            }

    val total: BigDecimal
        get() = items.fold(BigDecimal.ZERO) { acumulado, detalle ->
            acumulado.add(
                detalle.producto.precio.multiply(
                    BigDecimal.valueOf(detalle.cantidad.toLong())
                )
            )
        }

    fun cargarCarrito() {
        ejecutar {
            val carrito = CartRepository.obtenerCarrito()
            val contenido =
                CartRepository.cargarContenido(carrito.idCarrito)

            idCarrito = carrito.idCarrito
            items = contenido
        }
    }

    fun agregarProducto(idProducto: Long) {
        ejecutar {
            val carritoId = idCarrito
                ?: CartRepository.obtenerCarrito().idCarrito.also {
                    idCarrito = it
                }

            CartRepository.agregar(
                idCarrito = carritoId,
                idProducto = idProducto
            )

            items = CartRepository.cargarContenido(carritoId)
        }
    }

    fun aumentar(detalle: DetalleCarritoResponse) {
        cambiarCantidad(detalle, detalle.cantidad + 1)
    }

    fun disminuir(detalle: DetalleCarritoResponse) {
        if (detalle.cantidad <= 1) {
            eliminar(detalle)
        } else {
            cambiarCantidad(detalle, detalle.cantidad - 1)
        }
    }

    private fun cambiarCantidad(
        detalle: DetalleCarritoResponse,
        cantidad: Int
    ) {
        ejecutar {
            val actualizado = CartRepository.actualizarCantidad(
                idDetalle = detalle.idDetalleCarrito,
                cantidad = cantidad
            )

            items = items.map {
                if (it.idDetalleCarrito == actualizado.idDetalleCarrito) {
                    actualizado
                } else {
                    it
                }
            }
        }
    }

    fun eliminar(detalle: DetalleCarritoResponse) {
        ejecutar {
            CartRepository.quitar(detalle.idDetalleCarrito)

            items = items.filter {
                it.idDetalleCarrito != detalle.idDetalleCarrito
            }
        }
    }

    fun confirmarCompra() {
        if (items.isEmpty()) return

        ejecutar {
            val carritoId = idCarrito
                ?: throw IllegalStateException(
                    "Primero debes cargar el carrito"
                )

            val pedido = CartRepository.confirmar(carritoId)

            items = emptyList()
            pedidoConfirmado = pedido
        }
    }

    fun cerrarConfirmacion() {
        pedidoConfirmado = null
    }

    fun limpiarSesion() {
        trabajo?.cancel()
        trabajo = null
        items = emptyList()
        idCarrito = null
        errorMessage = null
        pedidoConfirmado = null
        isLoading = false
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (isLoading) return

        if (SessionManager.usuario == null ||
            SessionManager.token.isNullOrBlank()
        ) {
            items = emptyList()
            idCarrito = null
            errorMessage = "Inicia sesión para utilizar el carrito"
            return
        }

        isLoading = true
        errorMessage = null

        trabajo = viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourCarrito",
                    "Error al actualizar el carrito",
                    e
                )

                errorMessage = when ((e as? HttpException)?.code()) {
                    401 -> "Tu sesión venció. Vuelve a iniciar sesión"
                    403 -> "No tienes permiso para acceder a este carrito"
                    409 -> "Stock insuficiente. Revisa las cantidades"
                    else -> "No se pudo actualizar el carrito. Inténtalo nuevamente"
                }
            } finally {
                isLoading = false
            }
        }
    }
}