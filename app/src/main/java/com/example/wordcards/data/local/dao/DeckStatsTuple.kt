package com.example.wordcards.data.local.dao

data class DeckStatsTuple(
    val id: Long,
    val name: String,
    val totalWords: Int,
    val learnedWords: Int,
    val dueWords: Int
)
