package cl.oursour.app

import android.app.Application
import androidx.room.Room
import cl.oursour.app.data.local.AppDatabase
import cl.oursour.app.data.local.MIGRATION_1_2

class OurSourApplication : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "oursour_database"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }
}