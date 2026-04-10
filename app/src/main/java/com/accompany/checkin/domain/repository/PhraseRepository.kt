package com.accompany.checkin.domain.repository

import com.accompany.checkin.domain.model.Phrase
import com.accompany.checkin.domain.model.PhraseCategory
import kotlinx.coroutines.flow.Flow

interface PhraseRepository {
    fun getAllPhrases(): Flow<List<Phrase>>
    fun getPhrasesByCategory(category: PhraseCategory): Flow<List<Phrase>>
    fun searchPhrases(keyword: String): Flow<List<Phrase>>
    fun getAllCategories(): Flow<List<PhraseCategory>>
    suspend fun initializeDefaultPhrases()
}
