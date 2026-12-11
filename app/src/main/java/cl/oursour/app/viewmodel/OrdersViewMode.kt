package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.dto.PedidoResponse
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.data.repository.OrderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class OrdersViewModel : ViewModel() {

    val isGuest: Boolean
        get() = SessionManager.usuario == null

    var orders by mutableStateOf<List<PedidoResponse>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        cargarPedidos()
    }

    fun cargarPedidos() {
        if (isGuest || isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                orders = OrderRepository.cargarMisPedidos()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourPedidos",
                    "Error al cargar los pedidos",
                    e
                )

                errorMessage =
                    if (e is HttpException && e.code() == 401) {
                        "Tu sesión venció. Vuelve a iniciar sesión"
                    } else {
                        "No se pudieron cargar los pedidos"
                    }
            } finally {
                isLoading = false
            }
        }
    }
}