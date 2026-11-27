package com.ni6hant.smsforwarder.data.repository

import com.ni6hant.smsforwarder.data.db.AppDatabase
import com.ni6hant.smsforwarder.data.db.BlockedSender
import com.ni6hant.smsforwarder.domain.PhoneNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockListRepository(private val db: AppDatabase) {
    fun observeNormalized(): Flow<Set<String>> =
        db.blockedSenderDao().observeAll().map { list -> list.map { it.normalizedNumber }.toSet() }

    suspend fun isBlocked(normalizedOrRaw: String): Boolean {
        val norm = PhoneNormalizer.normalize(normalizedOrRaw)
        return db.blockedSenderDao().isBlocked(norm) ||
            db.blockedSenderDao().getAll().any { PhoneNormalizer.equalsNormalized(it.normalizedNumber, norm) }
    }

    suspend fun block(raw: String) {
        val norm = PhoneNormalizer.normalize(raw)
        if (norm.isBlank()) return
        db.blockedSenderDao().upsert(BlockedSender(norm, System.currentTimeMillis()))
    }

    suspend fun unblock(raw: String) {
        val norm = PhoneNormalizer.normalize(raw)
        db.blockedSenderDao().remove(norm)
    }

    suspend fun getAllRaw(): List<String> = db.blockedSenderDao().getAll().map { it.normalizedNumber }
}