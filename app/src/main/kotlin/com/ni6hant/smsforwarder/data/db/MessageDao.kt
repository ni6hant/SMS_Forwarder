package com.ni6hant.smsforwarder.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert
    suspend fun insert(message: Message): Long

    @Update
    suspend fun update(message: Message)

    @Query("SELECT * FROM messages WHERE folder = :folder ORDER BY receivedAt DESC")
    fun observeByFolder(folder: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getById(id: Long): Message?

    @Query("SELECT * FROM messages WHERE sender = :sender ORDER BY receivedAt DESC")
    suspend fun getBySender(sender: String): List<Message>

    @Delete
    suspend fun delete(message: Message)

    @Query("DELETE FROM messages WHERE folder = :folder")
    suspend fun deleteAllInFolder(folder: String)

    @Query("SELECT COUNT(*) FROM messages WHERE folder = :folder")
    suspend fun countFolder(folder: String): Int
}