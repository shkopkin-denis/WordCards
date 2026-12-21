package com.example.wordcards.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.wordcards.data.local.InitialDataProvider
import com.example.wordcards.data.local.WordCardsDatabase
import com.example.wordcards.data.local.dao.WordCardsDao
import com.example.wordcards.data.local.entity.AppSettingsEntity
import com.example.wordcards.data.local.entity.DeckEntity
import com.example.wordcards.data.repository.WordCardsRepositoryImpl
import com.example.wordcards.domain.repository.WordCardsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        daoProvider: Provider<WordCardsDao>
    ): WordCardsDatabase {
        return Room.databaseBuilder(
            context,
            WordCardsDatabase::class.java,
            "wordcards.db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        val dao = daoProvider.get()
                        dao.saveSettings(AppSettingsEntity(id = 1, flipIntervalSeconds = 2))
                        InitialDataProvider.defaultDecks.forEach { seedDeck ->
                            val deckId = dao.insertDeck(DeckEntity(name = seedDeck.name))
                            val words = InitialDataProvider.createWordEntities(deckId, seedDeck)
                            dao.insertWords(words)
                        }
                    }
                }
            })
            .build()
    }

    @Provides
    fun provideWordCardsDao(database: WordCardsDatabase): WordCardsDao {
        return database.wordCardsDao()
    }

    @Provides
    @Singleton
    fun provideWordCardsRepository(dao: WordCardsDao): WordCardsRepository {
        return WordCardsRepositoryImpl(dao)
    }
}
