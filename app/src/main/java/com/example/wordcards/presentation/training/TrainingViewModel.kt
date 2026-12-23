package com.example.wordcards.presentation.training

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcards.domain.model.WordCard
import com.example.wordcards.domain.repository.WordCardsRepository
import com.example.wordcards.presentation.tts.TtsManager
import com.example.wordcards.presentation.tts.TtsStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrainingUiState(
    val deckName: String = "",
    val currentWord: WordCard? = null,
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val isTranslationVisible: Boolean = false,
    val timerProgress: Float = 0f,
    val isPaused: Boolean = false,
    val shouldExitToMain: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class TrainingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WordCardsRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val deckId: Long = checkNotNull(savedStateHandle["deckId"])

    private val _uiState = MutableStateFlow(TrainingUiState())
    val uiState: StateFlow<TrainingUiState> = _uiState.asStateFlow()

    val ttsStatus: StateFlow<TtsStatus> = ttsManager.status

    private var sessionJob: Job? = null
    private var skipCountdownRequested = false

    init {
        startTrainingLoop()
    }

    private fun startTrainingLoop() {
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            val name = repository.getDeckName(deckId)
            val flipIntervalSeconds = repository.observeFlipIntervalSeconds().first()
            val words = repository.observeWordsByDeck(deckId).first()

            if (words.isEmpty()) {
                _uiState.update { it.copy(shouldExitToMain = true, isLoading = false) }
                return@launch
            }

            _uiState.update {
                it.copy(
                    deckName = name,
                    totalCount = words.size,
                    isLoading = false
                )
            }

            for (index in words.indices) {
                waitWhilePaused()

                val word = words[index]
                skipCountdownRequested = false

                // 1. Показываем английское слово и озвучиваем его
                _uiState.update {
                    it.copy(
                        currentWord = word,
                        currentIndex = index,
                        isTranslationVisible = false,
                        timerProgress = 0f
                    )
                }
                ttsManager.speakEnglishAndAwait(word.english)

                // Если нажали "Пауза" во время озвучки английского слова — ждём снятия паузы
                if (_uiState.value.isPaused) {
                    waitWhilePaused()
                    ttsManager.speakEnglishAndAwait(word.english)
                }

                // 2. Обратный отсчёт заданной паузы
                val totalMillis = flipIntervalSeconds * 1000L
                val stepMillis = 50L
                var elapsed = 0L

                while (elapsed < totalMillis && !skipCountdownRequested) {
                    waitWhilePaused()
                    if (skipCountdownRequested) break
                    delay(stepMillis)
                    elapsed += stepMillis
                    _uiState.update {
                        it.copy(
                            timerProgress = (elapsed.toFloat() / totalMillis).coerceIn(0f, 1f)
                        )
                    }
                }

                waitWhilePaused()

                // 3. Открываем русский перевод и озвучиваем его
                _uiState.update {
                    it.copy(
                        isTranslationVisible = true,
                        timerProgress = 1f
                    )
                }
                ttsManager.speakRussianAndAwait(word.russian)

                // 4. Если нажали "Пауза" прямо во время показа/озвучки русского перевода —
                // остаёмся на этой карточке до нажатия "Продолжить", затем дослушиваем перевод
                if (_uiState.value.isPaused) {
                    waitWhilePaused()
                    ttsManager.speakRussianAndAwait(word.russian)
                }
            }

            // 5. После окончания всех слов возвращаемся на главный экран
            _uiState.update { it.copy(shouldExitToMain = true) }
        }
    }

    private suspend fun waitWhilePaused() {
        while (_uiState.value.isPaused) {
            delay(100L)
        }
    }

    fun revealTranslationEarly() {
        if (!_uiState.value.isTranslationVisible) {
            skipCountdownRequested = true
        }
    }

    fun togglePause() {
        val nextPaused = !_uiState.value.isPaused
        if (nextPaused) {
            ttsManager.stop()
        }
        _uiState.update { it.copy(isPaused = nextPaused) }
    }

    fun stopTraining() {
        sessionJob?.cancel()
        ttsManager.stop()
        _uiState.update { it.copy(shouldExitToMain = true) }
    }

    fun replayCurrentAudio() {
        val state = _uiState.value
        val word = state.currentWord ?: return
        viewModelScope.launch {
            if (state.isTranslationVisible) {
                ttsManager.speakRussianAndAwait(word.russian)
            } else {
                ttsManager.speakEnglishAndAwait(word.english)
            }
        }
    }

    fun openTtsSettings() {
        ttsManager.openTtsSettings()
    }

    override fun onCleared() {
        sessionJob?.cancel()
        ttsManager.stop()
        super.onCleared()
    }
}
