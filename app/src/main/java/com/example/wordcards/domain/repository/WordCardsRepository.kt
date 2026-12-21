package com.example.wordcards.domain.repository

import com.example.wordcards.domain.model.DeckWithStats
import kotlinx.coroutines.flow.Flow

interface WordCardsRepository {
    fun observeDecksWithStats(): Flow<List<DeckWithStats>>
    suspend fun createDeck(name: String): Long
    fun observeFlipIntervalSeconds(): Flow<Int>
    suspend fun updateFlipIntervalSeconds(seconds: Int)
}
