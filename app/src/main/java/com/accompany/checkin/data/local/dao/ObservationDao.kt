package com.accompany.checkin.data.local.dao

import androidx.room.*
import com.accompany.checkin.data.local.entity.ObservationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observations ORDER BY observationDate DESC")
    fun getAllObservations(): Flow<List<ObservationEntity>>

    @Query("SELECT * FROM observations WHERE observationDate = :date LIMIT 1")
    suspend fun getObservationByDate(date: String): ObservationEntity?

    @Query("SELECT * FROM observations WHERE observationDate BETWEEN :startDate AND :endDate ORDER BY observationDate ASC")
    fun getObservationsBetweenDates(startDate: String, endDate: String): Flow<List<ObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObservation(observation: ObservationEntity): Long

    @Update
    suspend fun updateObservation(observation: ObservationEntity)

    @Delete
    suspend fun deleteObservation(observation: ObservationEntity)

    @Query("DELETE FROM observations")
    suspend fun deleteAllObservations()
}
