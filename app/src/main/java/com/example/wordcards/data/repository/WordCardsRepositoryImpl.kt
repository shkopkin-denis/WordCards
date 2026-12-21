package com.example.wordcards.data.repository

import com.example.wordcards.data.local.dao.WordCardsDao
import com.example.wordcards.data.local.entity.AppSettingsEntity
import com.example.wordcards.data.local.entity.DeckEntity
import com.example.wordcards.domain.model.DeckWithStats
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
