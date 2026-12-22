package com.example.wordcards.presentation.words

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcards.domain.model.WordCard
import com.example.wordcards.domain.repository.WordCardsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WordListUiState(
    val deckName: String = "",
    val words: List<WordCard> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class WordListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WordCardsRepository
) : ViewModel() {

    val deckId: Long = checkNotNull(savedStateHandle["deckId"])

    private val deckNameFlow = flow {
        emit(repository.getDeckName(deckId))
    }

    val uiState: StateFlow<WordListUiState> = combine(
        deckNameFlow,
        repository.observeWordsByDeck(deckId)
    ) { name, words ->
        WordListUiState(
            deckName = name,
            words = words,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WordListUiState()
    )

    fun onDeleteWord(wordId: Long) {
        viewModelScope.launch {
            repository.deleteWord(wordId)
        }
    }
}
