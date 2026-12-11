package cl.oursour.app.data.repository

import cl.oursour.app.data.local.dao.FavoriteDao
import cl.oursour.app.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(
    private val favoriteDao: FavoriteDao
) {

    fun getFavoritesByUser(
        userId: Long
    ): Flow<List<FavoriteEntity>> {
        return favoriteDao.getFavoritesByUser(userId)
    }

    fun isFavorite(
        userId: Long,
        recipeId: Int
    ): Flow<Boolean> {
        return favoriteDao.isFavorite(userId, recipeId)
    }

    suspend fun addFavorite(
        userId: Long,
        recipeId: Int
    ) {
        val favorite = FavoriteEntity(
            userId = userId,
            recipeId = recipeId
        )

        favoriteDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(
        userId: Long,
        recipeId: Int
    ) {
        favoriteDao.deleteFavorite(
            userId = userId,
            recipeId = recipeId
        )
    }
}