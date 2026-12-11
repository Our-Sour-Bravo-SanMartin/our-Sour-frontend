package cl.oursour.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.app.data.local.entity.SearchHistoryEntity
import cl.oursour.app.data.repository.SearchHistoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchHistoryViewModel(
    private val repository: SearchHistoryRepository
) : ViewModel() {

    private val _searchHistory =
        MutableStateFlow<List<SearchHistoryEntity>>(emptyList())

    val searchHistory = _searchHistory.asStateFlow()

    private var currentUserId: Long? = null
    private var observationJob: Job? = null

    init {
        seleccionarUsuario(null)
    }

    fun seleccionarUsuario(userId: Long?) {
        if (currentUserId == userId && observationJob?.isActive == true) {
            return
        }

        observationJob?.cancel()
        currentUserId = userId
        _searchHistory.value = emptyList()

        observationJob = viewModelScope.launch {
            val historial = if (userId == null) {
                repository.getGuestSearchHistory()
            } else {
                repository.getSearchHistoryByUser(userId)
            }

            historial.collect { searches ->
                _searchHistory.value = searches
            }
        }
    }

    fun addSearch(
        searchTerm: String,
        searchType: String
    ) {
        val term = searchTerm.trim()

        if (term.isBlank()) return

        val validTypes = setOf(
            "RECETA",
            "INGREDIENTE",
            "CATEGORIA"
        )

        if (searchType !in validTypes) return

        val userId = currentUserId

        viewModelScope.launch {
            repository.addSearch(
                userId = userId,
                searchTerm = term,
                searchType = searchType
            )
        }
    }

    fun deleteSearch(searchId: Long) {
        if (_searchHistory.value.none { it.searchId == searchId }) {
            return
        }

        viewModelScope.launch {
            repository.deleteSearch(searchId)
        }
    }

    fun clearHistory() {
        val userId = currentUserId

        viewModelScope.launch {
            repository.clearSearchHistory(userId)
        }
    }
}