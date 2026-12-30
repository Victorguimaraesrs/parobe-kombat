package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FighterDao {
    @Query("SELECT * FROM fighters ORDER BY isBuiltIn ASC, CASE WHEN photoPath IS NOT NULL THEN 0 ELSE 1 END ASC, id ASC")
    fun getAllFighters(): Flow<List<FighterEntity>>

    @Query("SELECT name FROM fighters WHERE isBuiltIn = 1")
    suspend fun getBuiltInNames(): List<String>

    @Query("UPDATE fighters SET name = :newName WHERE name = :oldName AND isBuiltIn = 1")
    suspend fun renameBuiltIn(oldName: String, newName: String)

    @Query("SELECT COUNT(*) FROM fighters")
    suspend fun countFighters(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FighterEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<FighterEntity>)

    @Query("DELETE FROM fighters WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomById(id: Long)
}
