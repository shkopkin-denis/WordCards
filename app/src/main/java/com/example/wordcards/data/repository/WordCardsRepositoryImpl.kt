package com.example.wordcards.data.repository

import com.example.wordcards.data.local.dao.WordCardsDao
import com.example.wordcards.data.local.entity.AppSettingsEntity
import com.example.wordcards.data.local.entity.DeckEntity
import com.example.wordcards.data.local.entity.WordEntity
import com.example.wordcards.domain.model.DeckWithStats
import com.example.wordcards.domain.model.WordCard
import com.example.wordcards.domain.repository.WordCardsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WordCardsRepositoryImpl @Inject constructor(
    private val dao: WordCardsDao
) : WordCardsRepository {

    override fun observeDecksWithStats(): Flow<List<DeckWithStats>> {
        return dao.observeDecksWithStats(System.currentTimeMillis()).map { list ->
            list.map { tuple ->
                DeckWithStats(
                    id = tuple.id,
                    name = tuple.name,
                    totalWords = tuple.totalWords,
                    learnedWords = tuple.learnedWords,
                    dueWords = tuple.dueWords
                )
            }
        }
    }

    override suspend fun createDeck(name: String): Long {
        return dao.insertDeck(DeckEntity(name = name.trim()))
    }

    override suspend fun deleteDeck(deckId: Long) {
        dao.deleteDeckById(deckId)
    }

    override suspend fun getDeckName(deckId: Long): String {
        return dao.getDeckName(deckId) ?: "Колода"
    }

    override fun observeWordsByDeck(deckId: Long): Flow<List<WordCard>> {
        return dao.observeWordsByDeck(deckId).map { entities ->
            entities.map { entity ->
                WordCard(
                    id = entity.id,
                    deckId = entity.deckId,
                    english = entity.english,
                    russian = entity.russian,
                    example = entity.example,
                    repetitions = entity.repetitions,
                    intervalDays = entity.intervalDays,
                    easeFactor = entity.easeFactor,
                    nextReviewAt = entity.nextReviewAt,
                    isLearned = entity.isLearned
                )
            }
        }
    }

    override suspend fun addWord(
        deckId: Long,
        english: String,
        russian: String,
        example: String?
    ) {
        val cleanExample = example?.trim()?.takeIf { it.isNotEmpty() }
        dao.insertWord(
            WordEntity(
                deckId = deckId,
                english = english.trim(),
                russian = russian.trim(),
                example = cleanExample,
                nextReviewAt = 0L
            )
        )
    }

    override suspend fun deleteWord(wordId: Long) {
        dao.deleteWordById(wordId)
    }

    override fun observeFlipIntervalSeconds(): Flow<Int> {
        return dao.observeSettings().map { settings ->
            (settings?.flipIntervalSeconds ?: 2).coerceIn(1, 10)
        }
    }

    override suspend fun updateFlipIntervalSeconds(seconds: Int) {
        val validSeconds = seconds.coerceIn(1, 10)
        dao.saveSettings(AppSettingsEntity(id = 1, flipIntervalSeconds = validSeconds))
    }
}
