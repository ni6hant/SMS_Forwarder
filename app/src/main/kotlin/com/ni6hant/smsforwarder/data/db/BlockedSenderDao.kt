package com.ni6hant.smsforwarder.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedSenderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(blocked: BlockedSender)

    @Query("DELETE FROM blocked_senders WHERE normalizedNumber = :normalized")
    suspend fun remove(normalized: String)

    @Query("SELECT * FROM blocked_senders")
    suspend fun getAll(): List<BlockedSender>

    @Query("SELECT * FROM blocked_senders")
    fun observeAll(): Flow<List<BlockedSender>>

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_senders WHERE normalizedNumber = :normalized)")
    suspend fun isBlocked(normalized: String): Boolean
}