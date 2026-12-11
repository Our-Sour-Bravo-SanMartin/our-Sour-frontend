package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.repository.RecommendationRepository
import cl.oursour.app.data.repository.UserIngredientRepository
import cl.oursour.app.data.remote.SessionManager
import cl.oursour.app.domain.CocktailRecommendation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RecommendedViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var recommendations by mutableStateOf(
        emptyList<CocktailRecommendation>()
    )
        private set

    val selectedIngredientIds: Set<Int>
        get() = UserIngredientRepository.selectedIngredientIds.toSet()

    init {
        cargarRecomendaciones()
    }

    fun cargarRecomendaciones() {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                // Recuperar la selección guardada si hay sesión.
                // Para invitados se conserva la selección temporal.
                if (SessionManager.usuario != null) {
                    UserIngredientRepository.cargarSeleccion()
                }

                recommendations = RecommendationRepository.cargar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourRecomendaciones",
                    "Error al cargar las recomendaciones",
                    e
                )

                errorMessage =
                    if (e is HttpException && e.code() == 401) {
                        "Tu sesión venció. Vuelve a iniciar sesión"
                    } else {
                        "No se pudieron cargar las recomendaciones"
                    }
            } finally {
                isLoading = false
            }
        }
    }
}