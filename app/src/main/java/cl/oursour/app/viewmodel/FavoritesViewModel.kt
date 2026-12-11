package cl.oursour.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.repository.FavoritesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: FavoritesRepository
) : ViewModel() {

    companion object {
        const val GUEST_USER_ID = 0L
    }

    private val _favoriteCocktailIds =
        MutableStateFlow<Set<Int>>(emptySet())

    val favoriteCocktailIds =
        _favoriteCocktailIds.asStateFlow()

    private var currentUserId = GUEST_USER_ID
    private var observationJob: Job? = null

    init {
        seleccionarUsuario(null)
    }

    fun seleccionarUsuario(userId: Long?) {
        val selectedUserId = userId ?: GUEST_USER_ID

        if (currentUserId == selectedUserId &&
            observationJob?.isActive == true
        ) {
            return
        }

        observationJob?.cancel()
        currentUserId = selectedUserId
        _favoriteCocktailIds.value = emptySet()

        observationJob = viewModelScope.launch {
            repository.getFavoritesByUser(selectedUserId)
                .collect { favorites ->
                    _favoriteCocktailIds.value =
                        favorites.map { it.recipeId }.toSet()
                }
        }
    }

    fun isFavorite(cocktailId: Int): Boolean {
        return cocktailId in _favoriteCocktailIds.value
    }

    fun toggleFavorite(cocktailId: Int) {
        val userId = currentUserId
        val remove = isFavorite(cocktailId)

        viewModelScope.launch {
            if (remove) {
                repository.removeFavorite(
                    userId,
                    cocktailId
                )
            } else {
                repository.addFavorite(
                    userId,
                    cocktailId
                )
            }
        }
    }

    fun removeFavorite(cocktailId: Int) {
        val userId = currentUserId

        viewModelScope.launch {
            repository.removeFavorite(
                userId,
                cocktailId
            )
        }
    }
}