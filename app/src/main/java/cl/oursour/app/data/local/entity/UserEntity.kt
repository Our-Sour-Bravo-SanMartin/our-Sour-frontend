
package cl.oursour.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "USUARIOS",
    indices = [Index(value = ["Correo"], unique = true)]
)
data class UserEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id_Usuario")
    val userId: Long = 0,

    @ColumnInfo(name = "Nombre")
    val name: String,

    @ColumnInfo(name = "Correo")
    val email: String,

    @ColumnInfo(name = "Password_Hash")
    val passwordHash: String,

    @ColumnInfo(name = "Password_Salt")
    val passwordSalt: String
)
