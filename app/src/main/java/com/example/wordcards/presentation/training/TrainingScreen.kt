package com.example.wordcards.presentation.training

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordcards.presentation.components.AutoSizeWordText
import com.example.wordcards.presentation.theme.LightGreenKnow
import com.example.wordcards.presentation.theme.LightPinkDontKnow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(
    onExitToMain: () -> Unit,
    viewModel: TrainingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()

    LaunchedEffect(state.shouldExitToMain) {
        if (state.shouldExitToMain) {
            onExitToMain()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.deckName, fontWeight = FontWeight.Bold)
                        if (state.totalCount > 0) {
                            Text(
                                text = "Слово ${state.currentIndex + 1} из ${state.totalCount}" +
                                        if (state.isPaused) " • ПАУЗА" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isPaused) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = viewModel::stopTraining) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (ttsStatus.errorMessage != null) {
                TtsWarningBanner(
                    message = ttsStatus.errorMessage!!,
                    onOpenSettings = viewModel::openTtsSettings
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val word = state.currentWord ?: return@Column

                ElevatedCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable {
                            if (!state.isTranslationVisible) {
                                viewModel.revealTranslationEarly()
                            } else {
                                viewModel.replayCurrentAudio()
                            }
                        },
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        IconButton(
                            onClick = viewModel::replayCurrentAudio,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Озвучить ещё раз",
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AutoSizeWordText(
                                text = word.english,
                                maxFontSize = 60.sp,
                                minFontSize = 22.sp,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (!state.isTranslationVisible) {
                                LinearProgressIndicator(
                                    progress = { state.timerProgress },
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(8.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (state.isPaused) {
                                        "Тренировка на паузе"
                                    } else {
                                        "Нажмите на карточку для быстрого перевода"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                HorizontalDivider(modifier = Modifier.fillMaxWidth(0.5f))
                                Spacer(modifier = Modifier.height(24.dp))

                                AutoSizeWordText(
                                    text = word.russian,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxFontSize = 48.sp,
                                    minFontSize = 20.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (!word.example.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text(
                                        text = word.example,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontStyle = FontStyle.Italic,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = viewModel::stopTraining,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LightPinkDontKnow,
                            contentColor = Color(0xFF880E4F)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Стоп",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = viewModel::togglePause,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
shape = RoundedCornerShape(16.dp),
colors = ButtonDefaults.buttonColors(
containerColor = LightGreenKnow,
contentColor = Color(0xFF1B5E20)
)
) {
Icon(
imageVector = if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
contentDescription = null,
modifier = Modifier.size(28.dp)
)
Spacer(modifier = Modifier.width(6.dp))
Text(
text = if (state.isPaused) "Продолжить" else "Пауза",
style = MaterialTheme.typography.titleMedium,
fontWeight = FontWeight.Bold,
maxLines = 1
    )
}
}
}
}
}
}
@Composable
private fun TtsWarningBanner(
message: String,
onOpenSettings: () -> Unit
) {
Card(
modifier = Modifier.fillMaxWidth(),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.errorContainer
)
) {
Column(modifier = Modifier.padding(12.dp)) {
Row(verticalAlignment = Alignment.CenterVertically) {
Icon(
    imageVector = Icons.Default.Warning,
contentDescription = null,
tint = MaterialTheme.colorScheme.onErrorContainer
)
Spacer(modifier = Modifier.width(8.dp))
Text(
text = message,
style = MaterialTheme.typography.bodySmall,
color = MaterialTheme.colorScheme.onErrorContainer,
modifier = Modifier.weight(1f)
)
}
Spacer(modifier = Modifier.height(6.dp))
TextButton(onClick = onOpenSettings) {
Text("Открыть настройки голоса")
}
}
}
}
