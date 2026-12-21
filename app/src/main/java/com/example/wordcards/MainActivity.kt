package com.example.wordcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.wordcards.presentation.decks.DecksScreen
import com.example.wordcards.presentation.theme.WordCardsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WordCardsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DecksScreen(
                        onDeckClick = { /* Подключим экран списка слов на Шаге 2 */ },
                        onStartTrainingClick = { /* Подключим тренировку на Шаге 3 */ }
                    )
                }
            }
        }
    }
}
