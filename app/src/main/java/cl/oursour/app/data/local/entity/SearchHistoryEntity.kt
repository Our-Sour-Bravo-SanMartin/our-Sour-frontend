package cl.oursour.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "HISTORIAL_BUSQUEDAS")
data class SearchHistoryEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id_Busqueda")
    val searchId: Long = 0,

    @ColumnInfo(name = "Id_Usuario")
    val userId: Long? = null,

    @ColumnInfo(name = "Termino_Busqueda")
    val searchTerm: String,

    @ColumnInfo(name = "Tipo_Busqueda")
    val searchType: String,

    @ColumnInfo(name = "Fecha_Hora")
    val timestamp: Long = System.currentTimeMillis()
)