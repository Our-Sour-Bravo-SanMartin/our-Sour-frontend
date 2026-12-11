package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.dto.ProductoResponse
import cl.oursour.app.data.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ProductsViewModel : ViewModel() {

    var products by mutableStateOf<List<ProductoResponse>>(
        emptyList()
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var carga: Job? = null
    private var recetaActual: Int? = null

    fun cargarProductos(idReceta: Int? = null) {
        if (isLoading && recetaActual == idReceta) return

        carga?.cancel()
        recetaActual = idReceta
        products = emptyList()
        errorMessage = null
        isLoading = true

        carga = viewModelScope.launch {
            try {
                products = if (idReceta == null) {
                    ProductRepository.cargar()
                } else {
                    ProductRepository.cargarPorReceta(idReceta)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourProductos",
                    "Error al cargar productos",
                    e
                )

                errorMessage = "No se pudieron cargar los productos"
            } finally {
                if (recetaActual == idReceta) {
                    isLoading = false
                }
            }
        }
    }
}