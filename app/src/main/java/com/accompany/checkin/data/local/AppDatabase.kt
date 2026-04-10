package com.accompany.checkin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.accompany.checkin.data.local.dao.*
import com.accompany.checkin.data.local.entity.*

@Database(
    entities = [
        TaskEntity::class,
        CheckinEntity::class,
        PhraseEntity::class,
        PhaseEntity::class,
        ObservationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun checkinDao(): CheckinDao
    abstract fun phraseDao(): PhraseDao
    abstract fun phaseDao(): PhaseDao
    abstract fun observationDao(): ObservationDao
}
