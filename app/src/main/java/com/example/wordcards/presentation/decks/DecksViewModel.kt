package com.example.wordcards.presentation.decks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcards.domain.model.DeckWithStats
import com.example.wordcards.domain.repository.WordCardsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DecksUiState(
    val decks: List<DeckWithStats> = emptyList(),
    val flipIntervalSeconds: Int = 2,
    val isLoading: Boolean = true
)

@HiltViewModel
class DecksViewModel @Inject constructor(
    private val repository: WordCardsRepository
) : ViewModel() {

    val uiState: StateFlow<DecksUiState> = combine(
        repository.observeDecksWithStats(),
        repository.observeFlipIntervalSeconds()
    ) { decks, interval ->
        DecksUiState(
            decks = decks,
            flipIntervalSeconds = interval,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DecksUiState()
    )

    fun onIntervalChanged(seconds: Int) {
        viewModelScope.launch {
            repository.updateFlipIntervalSeconds(seconds)
        }
    }

    fun onCreateDeck(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createDeck(name)
        }
    }

    fun onDeleteDeck(deckId: Long) {
        viewModelScope.launch {
            repository.deleteDeck(deckId)
        }
    }
}
