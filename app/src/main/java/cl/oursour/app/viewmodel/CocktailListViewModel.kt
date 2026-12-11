package cl.oursour.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.repository.CocktailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CocktailListViewModel : ViewModel() {

    private val _cocktails =
        MutableStateFlow<List<Cocktail>>(emptyList())
    val cocktails = _cocktails.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        cargarRecetas()
    }

    fun cargarRecetas() {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _cocktails.value = CocktailRepository.cargar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourRecetas",
                    "Error al cargar las recetas",
                    e
                )

                _errorMessage.value =
                    "No se pudieron cargar las recetas"
            } finally {
                _isLoading.value = false
            }
        }
    }
}