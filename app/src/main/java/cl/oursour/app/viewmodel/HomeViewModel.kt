package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.model.Category
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.repository.CategoryRepository
import cl.oursour.app.data.repository.CocktailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    var categories by mutableStateOf<List<Category>>(emptyList())
        private set

    var cocktails by mutableStateOf<List<Cocktail>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        cargarHome()
    }

    fun cargarHome() {
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val nuevasCategorias = CategoryRepository.cargar()
                val nuevasRecetas = CocktailRepository.cargar()

                categories = nuevasCategorias
                cocktails = nuevasRecetas
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourHome",
                    "Error al cargar el inicio",
                    e
                )

                errorMessage =
                    "No se pudieron cargar las categorías y recetas"
            } finally {
                isLoading = false
            }
        }
    }
}