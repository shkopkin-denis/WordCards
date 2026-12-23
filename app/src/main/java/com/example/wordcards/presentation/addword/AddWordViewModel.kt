package com.example.wordcards.presentation.addword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcards.domain.repository.WordCardsRepository
import com.example.wordcards.presentation.tts.TtsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddWordUiState(
    val english: String = "",
    val russian: String = "",
    val example: String = "",
    val isSaved: Boolean = false
)

@HiltViewModel
class AddWordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WordCardsRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val deckId: Long = checkNotNull(savedStateHandle["deckId"])

    private val _uiState = MutableStateFlow(AddWordUiState())
    val uiState: StateFlow<AddWordUiState> = _uiState.asStateFlow()

    fun onEnglishChange(value: String) {
        _uiState.update { it.copy(english = value) }
    }

    fun onRussianChange(value: String) {
        _uiState.update { it.copy(russian = value) }
    }

    fun onExampleChange(value: String) {
        _uiState.update { it.copy(example = value) }
    }
    fun onSpeakEnglishClick() {
        ttsManager.speakEnglish(_uiState.value.english)
    }

    fun onSaveClick() {
        val current = _uiState.value
        if (current.english.isBlank() || current.russian.isBlank()) return

        ttsManager.speakEnglish(current.english)

        viewModelScope.launch {
            repository.addWord(
                deckId = deckId,
                english = current.english,
                russian = current.russian,
                example = current.example
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
