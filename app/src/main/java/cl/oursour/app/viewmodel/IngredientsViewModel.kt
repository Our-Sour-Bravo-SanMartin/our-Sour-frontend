package cl.oursour.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.model.Ingredient
import cl.oursour.app.data.repository.IngredientRepository
import cl.oursour.app.data.repository.UserIngredientRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class IngredientsViewModel : ViewModel() {

    var searchText by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var ingredients by mutableStateOf<List<Ingredient>>(
        emptyList()
    )

    private var seleccionCargada = false

    val filteredIngredients: List<Ingredient>
        get() = ingredients.filter {
            it.name.contains(searchText, ignoreCase = true)
        }

    val selectedIngredientCount: Int
        get() = UserIngredientRepository.selectedIngredientIds.size

    init {
        cargarIngredientes()
    }

    fun cargarIngredientes() {
        if (isLoading || isSaving) return

        seleccionCargada = false

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                ingredients = IngredientRepository.cargar()
                UserIngredientRepository.cargarSeleccion()
                seleccionCargada = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourIngredientes",
                    "Error al cargar los ingredientes",
                    e
                )

                errorMessage = mensajeError(
                    e,
                    "No se pudieron cargar los ingredientes"
                )
            } finally {
                isLoading = false
            }
        }
    }

    fun isIngredientSelected(ingredientId: Int): Boolean {
        return UserIngredientRepository.hasIngredient(ingredientId)
    }

    fun updateSearchText(newText: String) {
        searchText = newText
    }

    fun toggleIngredient(ingredientId: Int) {
        if (isLoading || isSaving || !seleccionCargada) return

        val seleccionado =
            !UserIngredientRepository.hasIngredient(ingredientId)

        viewModelScope.launch {
            isSaving = true
            errorMessage = null

            try {
                UserIngredientRepository.guardarSeleccion(
                    ingredientId = ingredientId,
                    seleccionado = seleccionado
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "OurSourIngredientes",
                    "Error al guardar la selección",
                    e
                )

                errorMessage = mensajeError(
                    e,
                    "No se pudo guardar la selección"
                )
            } finally {
                isSaving = false
            }
        }
    }

    private fun mensajeError(
        error: Exception,
        mensajeGeneral: String
    ): String {
        return if (error is HttpException && error.code() == 401) {
            "Tu sesión venció. Vuelve a iniciar sesión"
        } else {
            mensajeGeneral
        }
    }
}