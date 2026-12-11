package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.repository.CocktailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class QrViewModel : ViewModel() {

    var cocktail by mutableStateOf<Cocktail?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun buscarReceta(texto: String) {
        if (isLoading) return

        cocktail = null
        errorMessage = null

        val contenido = texto.trim()

        val id = if (contenido.startsWith("OURSOUR:")) {
            contenido.substringAfter("OURSOUR:").toIntOrNull()
        } else {
            null
        }

        if (id == null || id <= 0) {
            errorMessage = "El código QR no corresponde a una receta"
            return
        }

        isLoading = true

        viewModelScope.launch {
            try {
                cocktail = CocktailRepository.buscarPorId(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourQR",
                    "Error al consultar la receta del QR",
                    e
                )

                errorMessage =
                    if (e is HttpException && e.code() == 404) {
                        "La receta del código QR no existe"
                    } else {
                        "No se pudo consultar la receta. Inténtalo nuevamente"
                    }
            } finally {
                isLoading = false
            }
        }
    }

    fun limpiarResultado() {
        cocktail = null
        errorMessage = null
    }
}