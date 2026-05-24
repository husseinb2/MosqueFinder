package com.example.mosquefinder.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Mosque::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MosqueDatabase : RoomDatabase() {

    abstract fun mosqueDao(): MosqueDao

    companion object {
        @Volatile
        private var INSTANCE: MosqueDatabase? = null

        fun getInstance(context: Context): MosqueDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MosqueDatabase::class.java,
                    "mosques.db"
                ).build().also { INSTANCE = it }
            }
    }
}
