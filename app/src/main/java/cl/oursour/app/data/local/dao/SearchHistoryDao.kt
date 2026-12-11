package cl.oursour.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.oursour.app.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {

    @Insert
    suspend fun insertSearch(
        search: SearchHistoryEntity
    )

    @Query("""
        SELECT * FROM HISTORIAL_BUSQUEDAS
        WHERE Id_Usuario = :userId
        ORDER BY Fecha_Hora DESC, Id_Busqueda DESC
    """)
    fun getSearchHistoryByUser(
        userId: Long
    ): Flow<List<SearchHistoryEntity>>

    @Query("""
        SELECT * FROM HISTORIAL_BUSQUEDAS
        WHERE Id_Usuario IS NULL
        ORDER BY Fecha_Hora DESC, Id_Busqueda DESC
    """)
    fun getGuestSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Query("""
        DELETE FROM HISTORIAL_BUSQUEDAS
        WHERE Id_Busqueda = :searchId
    """)
    suspend fun deleteSearch(
        searchId: Long
    )

    @Query("""
        DELETE FROM HISTORIAL_BUSQUEDAS
        WHERE Id_Usuario = :userId
    """)
    suspend fun clearSearchHistory(
        userId: Long
    )

    @Query("""
        DELETE FROM HISTORIAL_BUSQUEDAS
        WHERE Id_Usuario IS NULL
    """)
    suspend fun clearGuestSearchHistory()
}