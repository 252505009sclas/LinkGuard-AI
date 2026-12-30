package com.example.linkguard.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ScanRecordEntity::class,
        ProtectedAppEntity::class,
        BlockedDomainEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LinkGuardDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
    abstract fun protectedAppDao(): ProtectedAppDao
    abstract fun blockedDomainDao(): BlockedDomainDao
    abstract fun userDao(): UserDao
}
