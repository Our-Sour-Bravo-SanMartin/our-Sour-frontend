package cl.oursour.app.data.repository

import cl.oursour.app.data.local.dao.SearchHistoryDao
import cl.oursour.app.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

class SearchHistoryRepository(
    private val searchHistoryDao: SearchHistoryDao
) {

    fun getSearchHistoryByUser(
        userId: Long
    ): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.getSearchHistoryByUser(userId)
    }

    fun getGuestSearchHistory(): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.getGuestSearchHistory()
    }

    suspend fun addSearch(
        userId: Long?,
        searchTerm: String,
        searchType: String
    ) {
        val search = SearchHistoryEntity(
            userId = userId,
            searchTerm = searchTerm,
            searchType = searchType
        )

        searchHistoryDao.insertSearch(search)
    }

    suspend fun deleteSearch(searchId: Long) {
        searchHistoryDao.deleteSearch(searchId)
    }

    suspend fun clearSearchHistory(userId: Long?) {
        if (userId == null) {
            searchHistoryDao.clearGuestSearchHistory()
        } else {
            searchHistoryDao.clearSearchHistory(userId)
        }
    }
}