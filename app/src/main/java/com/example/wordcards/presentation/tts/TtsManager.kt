package com.example.wordcards.presentation.tts

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

data class TtsStatus(
    val isReady: Boolean = false,
    val errorMessage: String? = null
)

@Singleton
class TtsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var tts: TextToSpeech? = null
    private val pendingUtterances = ConcurrentHashMap<String, CompletableDeferred<Unit>>()

    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        val googleEngine = "com.google.android.tts"
        val hasGoogleTts = isPackageInstalled(googleEngine)

        val listener = TextToSpeech.OnInitListener { initStatus ->
            if (initStatus == TextToSpeech.SUCCESS) {
                setupProgressListener()
                checkLanguages()
            } else {
                _status.value = TtsStatus(
                    isReady = false,
                    errorMessage = "Не удалось запустить голосовой движок. Проверьте настройки синтеза речи."
                )
            }
        }

        tts = if (hasGoogleTts) {
            TextToSpeech(context, listener, googleEngine)
        } else {
            TextToSpeech(context, listener)
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                utteranceId?.let { pendingUtterances.remove(it)?.complete(Unit) }
            }
        })
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun checkLanguages() {
        val engine = tts ?: return
        val enResult = engine.isLanguageAvailable(Locale.US)
        val ruResult = engine.isLanguageAvailable(Locale("ru", "RU"))

        val enMissing = enResult == TextToSpeech.LANG_MISSING_DATA || enResult == TextToSpeech.LANG_NOT_SUPPORTED
        val ruMissing = ruResult == TextToSpeech.LANG_MISSING_DATA || ruResult == TextToSpeech.LANG_NOT_SUPPORTED

        if (enMissing || ruMissing) {
            val missingList = buildList {
                if (enMissing) add("английский")
                if (ruMissing) add("русский")
            }.joinToString(" и ")

            _status.value = TtsStatus(
                isReady = true,
                errorMessage = "Для оффлайн-озвучки не загружен $missingList языковой пакет в Google TTS."
            )
        } else {
            _status.value = TtsStatus(isReady = true, errorMessage = null)
        }
    }

    fun speakEnglish(text: String) {
        val engine = tts ?: return
        if (!_status.value.isReady || text.isBlank()) return
        engine.language = Locale.US
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "en_${System.nanoTime()}")
    }

    suspend fun speakEnglishAndAwait(text: String) {
        speakAndAwait(text, Locale.US)
    }

    suspend fun speakRussianAndAwait(text: String) {
        speakAndAwait(text, Locale("ru", "RU"))
    }

    private suspend fun speakAndAwait(text: String, locale: Locale) {
        val engine = tts ?: return
        if (!_status.value.isReady || text.isBlank()) return

        val utteranceId = "utt_${System.nanoTime()}"
        val deferred = CompletableDeferred<Unit>()
        pendingUtterances[utteranceId] = deferred

        engine.language = locale
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            pendingUtterances.remove(utteranceId)
            return
        }

        // Ждём завершения озвучки (с защитным таймаутом 6 секунд на случай сбоя TTS)
        withTimeoutOrNull(6000L) {
            deferred.await()
        }
        pendingUtterances.remove(utteranceId)
    }

    fun stop() {
        tts?.stop()
        pendingUtterances.values.forEach { it.complete(Unit) }
        pendingUtterances.clear()
    }

    fun openTtsSettings() {
        try {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}
