package com.example.wordcards.domain.model

data class DeckWithStats(
    val id: Long,
    val name: String,
    val totalWords: Int,
    val learnedWords: Int,
    val dueWords: Int
)
