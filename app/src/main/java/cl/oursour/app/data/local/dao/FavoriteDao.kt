package cl.oursour.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.oursour.app.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("""
        DELETE FROM FAVORITOS
        WHERE Id_Usuario = :userId
        AND Id_Receta = :recipeId
    """)
    suspend fun deleteFavorite(
        userId: Long,
        recipeId: Int
    )

    @Query("""
        SELECT * FROM FAVORITOS
        WHERE Id_Usuario = :userId
    """)
    fun getFavoritesByUser(
        userId: Long
    ): Flow<List<FavoriteEntity>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM FAVORITOS
            WHERE Id_Usuario = :userId
            AND Id_Receta = :recipeId
        )
    """)
    fun isFavorite(
        userId: Long,
        recipeId: Int
    ): Flow<Boolean>
}