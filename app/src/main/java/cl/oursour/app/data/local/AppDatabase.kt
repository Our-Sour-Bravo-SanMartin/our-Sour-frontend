package cl.oursour.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

import cl.oursour.app.data.local.dao.FavoriteDao
import cl.oursour.app.data.local.dao.SearchHistoryDao
import cl.oursour.app.data.local.dao.UserDao
import cl.oursour.app.data.local.entity.FavoriteEntity
import cl.oursour.app.data.local.entity.SearchHistoryEntity
import cl.oursour.app.data.local.entity.UserEntity

@Database(
    entities = [
        FavoriteEntity::class,
        SearchHistoryEntity::class,
        UserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    abstract fun searchHistoryDao(): SearchHistoryDao

    abstract fun userDao(): UserDao
}