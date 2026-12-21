package com.example.wordcards.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.wordcards.data.local.dao.WordCardsDao
import com.example.wordcards.data.local.entity.AppSettingsEntity
import com.example.wordcards.data.local.entity.DeckEntity
import com.example.wordcards.data.local.entity.WordEntity

@Database(
    entities = [
        DeckEntity::class,
        WordEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WordCardsDatabase : RoomDatabase() {
    abstract fun wordCardsDao(): WordCardsDao
}
