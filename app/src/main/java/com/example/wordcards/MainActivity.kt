package com.example.wordcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wordcards.presentation.addword.AddWordScreen
import com.example.wordcards.presentation.decks.DecksScreen
import com.example.wordcards.presentation.theme.WordCardsTheme
import com.example.wordcards.presentation.training.TrainingScreen
import com.example.wordcards.presentation.words.WordListScreen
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
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "decks"
                    ) {
                        composable("decks") {
                            DecksScreen(
                                onDeckClick = { deckId ->
                                    navController.navigate("words/$deckId")
                                },
                                onStartTrainingClick = { deckId ->
                                    navController.navigate("training/$deckId")
                                }
                            )
                        }

                        composable(
                            route = "words/{deckId}",
                            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
                        ) {
                            WordListScreen(
                                onBackClick = { navController.popBackStack() },
                                onAddWordClick = { deckId ->
                                    navController.navigate("add_word/$deckId")
                                },
                                onStartTrainingClick = { deckId ->
                                    navController.navigate("training/$deckId")
                                }
                            )
                        }

                        composable(
                            route = "add_word/{deckId}",
                            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
                        ) {
                            AddWordScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "training/{deckId}",
                            arguments = listOf(navArgument("deckId") { type = NavType.LongType })
                        ) {
                            TrainingScreen(
                                onExitToMain = {
                                    navController.popBackStack(
                                        route = "decks",
                                        inclusive = false
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
