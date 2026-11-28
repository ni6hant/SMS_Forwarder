package com.ni6hant.smsforwarder.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Message::class, BlockedSender::class, SettingsEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun blockedSenderDao(): BlockedSenderDao
    abstract fun settingsDao(): SettingsDao
}