package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.model.RecipeIngredientDetail
import cl.oursour.app.data.repository.CocktailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CocktailDetailViewModel : ViewModel() {

    private var currentCocktailId: Int? = null
    private var carga: Job? = null

    private val vistasRegistradas = mutableSetOf<Int>()

    private val checkedIngredients =
        mutableStateMapOf<Int, Boolean>()

    private val _ingredients =
        MutableStateFlow<List<RecipeIngredientDetail>>(emptyList())
    val ingredients = _ingredients.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    fun selectCocktail(cocktailId: Int) {
        if (currentCocktailId == cocktailId) return

        currentCocktailId = cocktailId
        checkedIngredients.clear()
        _ingredients.value = emptyList()

        cargarIngredientes()
    }

    fun cargarIngredientes() {
        val cocktailId = currentCocktailId ?: return

        carga?.cancel()

        carga = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _ingredients.value =
                    CocktailRepository.cargarIngredientes(cocktailId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourDetalle",
                    "Error al cargar los ingredientes",
                    e
                )

                _errorMessage.value =
                    "No se pudieron cargar los ingredientes"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun isIngredientChecked(ingredientId: Int): Boolean {
        return checkedIngredients[ingredientId] ?: false
    }

    fun setIngredientChecked(
        ingredientId: Int,
        checked: Boolean
    ) {
        checkedIngredients[ingredientId] = checked
    }

    fun registrarVista(cocktailId: Int) {
        if (!vistasRegistradas.add(cocktailId)) return

        viewModelScope.launch {
            try {
                CocktailRepository.registrarVista(cocktailId)
            } catch (e: CancellationException) {
                vistasRegistradas.remove(cocktailId)
                throw e
            } catch (e: Exception) {
                vistasRegistradas.remove(cocktailId)

                Log.e(
                    "OurSourVistas",
                    "No se pudo registrar la vista de la receta",
                    e
                )
            }
        }
    }
}