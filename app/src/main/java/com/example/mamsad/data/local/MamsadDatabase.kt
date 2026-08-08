package com.example.mamsad.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        KindergartenEntity::class,
        ReviewEntity::class,
        UserApplicationEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MamsadDatabase : RoomDatabase() {
    abstract fun mamsadDao(): MamsadDao

    companion object {
        @Volatile
        private var INSTANCE: MamsadDatabase? = null

        fun getDatabase(context: Context): MamsadDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MamsadDatabase::class.java,
                    "mamsad_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
