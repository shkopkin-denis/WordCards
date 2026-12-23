package com.example.wordcards.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.wordcards.data.local.entity.AppSettingsEntity
import com.example.wordcards.data.local.entity.DeckEntity
import com.example.wordcards.data.local.entity.WordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WordCardsDao {

    @Query("""
        SELECT 
            d.id AS id,
            d.name AS name,
            COUNT(w.id) AS totalWords,
            COALESCE(SUM(CASE WHEN w.isLearned = 1 THEN 1 ELSE 0 END), 0) AS learnedWords,
            COALESCE(SUM(CASE WHEN w.nextReviewAt <= :now THEN 1 ELSE 0 END), 0) AS dueWords
        FROM decks d
        LEFT JOIN words w ON d.id = w.deckId
        GROUP BY d.id
        ORDER BY d.id ASC
    """)
    fun observeDecksWithStats(now: Long): Flow<List<DeckStatsTuple>>

    @Query("SELECT name FROM decks WHERE id = :deckId LIMIT 1")
    suspend fun getDeckName(deckId: Long): String?

    @Query("SELECT * FROM words WHERE deckId = :deckId ORDER BY id ASC")
    fun observeWordsByDeck(deckId: Long): Flow<List<WordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity): Long

    @Query("DELETE FROM decks WHERE id = :deckId")
    suspend fun deleteDeckById(deckId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Query("DELETE FROM words WHERE id = :wordId")
    suspend fun deleteWordById(wordId: Long)

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}
