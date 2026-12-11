package cl.oursour.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "FAVORITOS",
    primaryKeys = ["Id_Usuario", "Id_Receta"]
)
data class FavoriteEntity(

    @ColumnInfo(name = "Id_Usuario")
    val userId: Long,

    @ColumnInfo(name = "Id_Receta")
    val recipeId: Int
)