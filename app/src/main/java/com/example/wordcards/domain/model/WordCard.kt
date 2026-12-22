package com.example.wordcards.domain.model

data class WordCard(
    val id: Long,
    val deckId: Long,
    val english: String,
    val russian: String,
    val example: String?,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Float,
    val nextReviewAt: Long,
    val isLearned: Boolean
)
