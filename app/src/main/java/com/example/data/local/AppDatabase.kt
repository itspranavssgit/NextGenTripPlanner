package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.BookingDao
import com.example.data.local.dao.SavedPlaceDao
import com.example.data.local.dao.TripDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entities.BookingEntity
import com.example.data.local.entities.SavedPlaceEntity
import com.example.data.local.entities.TripEntity
import com.example.data.local.entities.UserEntity

@Database(
    entities = [UserEntity::class, TripEntity::class, SavedPlaceEntity::class, BookingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tripDao(): TripDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nextgen_trip_planner.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
