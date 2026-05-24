package com.example.mosquefinder.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MosqueDao {

    @Query("SELECT * FROM mosques ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Mosque>>

    @Query("SELECT * FROM mosques WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Mosque?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mosque: Mosque): Long

    @Update
    suspend fun update(mosque: Mosque)

    @Delete
    suspend fun delete(mosque: Mosque)
}
