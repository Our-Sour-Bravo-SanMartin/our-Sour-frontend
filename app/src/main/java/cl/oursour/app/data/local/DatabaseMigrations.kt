
package cl.oursour.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `USUARIOS` (
                `Id_Usuario` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `Nombre` TEXT NOT NULL,
                `Correo` TEXT NOT NULL,
                `Password_Hash` TEXT NOT NULL,
                `Password_Salt` TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
            `index_USUARIOS_Correo`
            ON `USUARIOS` (`Correo`)
            """.trimIndent()
        )
    }
}
