package com.example.wordcards.domain.repository

import com.example.wordcards.domain.model.DeckWithStats
import com.example.wordcards.domain.model.WordCard
import kotlinx.coroutines.flow.Flow

interface WordCardsRepository {
    fun observeDecksWithStats(): Flow<List<DeckWithStats>>
    suspend fun createDeck(name: String): Long
    suspend fun deleteDeck(deckId: Long)
    suspend fun getDeckName(deckId: Long): String
    fun observeWordsByDeck(deckId: Long): Flow<List<WordCard>>
    suspend fun addWord(deckId: Long, english: String, russian: String, example: String?)
    suspend fun deleteWord(wordId: Long)
    fun observeFlipIntervalSeconds(): Flow<Int>
    suspend fun updateFlipIntervalSeconds(seconds: Int)
}
