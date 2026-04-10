package com.accompany.checkin.data.local.dao

import androidx.room.*
import com.accompany.checkin.data.local.entity.PhraseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhraseDao {
    @Query("SELECT * FROM phrases WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun getAllPhrases(): Flow<List<PhraseEntity>>

    @Query("SELECT * FROM phrases WHERE category = :category AND isActive = 1 ORDER BY sortOrder ASC")
    fun getPhrasesByCategory(category: String): Flow<List<PhraseEntity>>

    @Query("SELECT * FROM phrases WHERE content LIKE '%' || :keyword || '%' AND isActive = 1")
    fun searchPhrases(keyword: String): Flow<List<PhraseEntity>>

    @Query("SELECT DISTINCT category FROM phrases WHERE isActive = 1")
    fun getAllCategories(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhrase(phrase: PhraseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhrases(phrases: List<PhraseEntity>)

    @Update
    suspend fun updatePhrase(phrase: PhraseEntity)

    @Delete
    suspend fun deletePhrase(phrase: PhraseEntity)

    @Query("DELETE FROM phrases")
    suspend fun deleteAllPhrases()
}
