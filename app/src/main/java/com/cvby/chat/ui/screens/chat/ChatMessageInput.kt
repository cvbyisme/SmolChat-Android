package com.cvby.chat.ui.screens.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowUp
import compose.icons.feathericons.Mic
import compose.icons.feathericons.MicOff
import compose.icons.feathericons.Square
import com.cvby.chat.R
import com.cvby.chat.data.Chat
import com.cvby.chat.ui.screens.chat.ChatScreenViewModel.ModelLoadingState

@Composable
fun MessageInput(
    currChat: Chat,
    modelLoadingState: ModelLoadingState,
    audioTranscriptionUIState: AudioTranscriptionUIState,
    isGeneratingResponse: Boolean,
    onEvent: (ChatScreenUIEvent) -> Unit,
    defaultQuestion: String? = null,
) {
    if (currChat.llmModelId == -1L) {
        Text(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            text = stringResource(R.string.chat_select_model),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        var questionText by rememberSaveable { mutableStateOf(defaultQuestion ?: "") }
        val keyboardController = LocalSoftwareKeyboardController.current
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(modelLoadingState == ModelLoadingState.IN_PROGRESS) {
                Text(
                    modifier = Modifier.padding(bottom = 6.dp),
                    text = stringResource(R.string.chat_loading_model),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(modelLoadingState == ModelLoadingState.FAILURE) {
                Text(
                    modifier = Modifier.padding(bottom = 6.dp),
                    text = stringResource(R.string.chat_model_cannot_be_loaded),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            AnimatedVisibility(modelLoadingState == ModelLoadingState.SUCCESS) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (audioTranscriptionUIState.isAvailable) {
                            FilledTonalIconButton(
                                onClick = {
                                    if (audioTranscriptionUIState.isRecording) {
                                        onEvent(
                                            ChatScreenUIEvent.ChatEvents.StopAudioTranscription,
                                        )
                                    } else {
                                        onEvent(
                                            ChatScreenUIEvent.ChatEvents.StartAudioTranscription {
                                                questionText = it
                                            },
                                        )
                                    }
                                },
                                colors =
                                    IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                            ) {
                                Icon(
                                    if (audioTranscriptionUIState.isRecording) {
                                        FeatherIcons.MicOff
                                    } else {
                                        FeatherIcons.Mic
                                    },
                                    contentDescription =
                                        if (audioTranscriptionUIState.isRecording) {
                                            "停止语音转写"
                                        } else {
                                            "开始语音转写"
                                        },
                                )
                            }
                        }
                        TextField(
                            modifier = Modifier.weight(1f),
                            value = questionText,
                            onValueChange = { questionText = it },
                            maxLines = 5,
                            shape = RoundedCornerShape(24.dp),
                            colors =
                                TextFieldDefaults.colors(
                                    disabledTextColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                ),
                            placeholder = {
                                Text(
                                    text =
                                        if (audioTranscriptionUIState.isRecording) {
                                            stringResource(R.string.chat_listening)
                                        } else {
                                            stringResource(R.string.chat_ask_question)
                                        },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                        )
                        Box(
                            modifier = Modifier.padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isGeneratingResponse) {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(44.dp),
                                        strokeWidth = 3.dp,
                                    )
                                    FilledTonalIconButton(
                                        onClick = {
                                            onEvent(ChatScreenUIEvent.ChatEvents.StopGeneration)
                                        },
                                        colors =
                                            IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = Color.Transparent,
                                                contentColor =
                                                    MaterialTheme.colorScheme.onSurface,
                                            ),
                                    ) {
                                        Icon(
                                            FeatherIcons.Square,
                                            contentDescription = "停止生成",
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            } else {
                                FilledIconButton(
                                    enabled = questionText.isNotEmpty(),
                                    onClick = {
                                        keyboardController?.hide()
                                        onEvent(
                                            ChatScreenUIEvent.ChatEvents.SendUserQuery(questionText),
                                        )
                                        questionText = ""
                                    },
                                ) {
                                    Icon(
                                        imageVector = FeatherIcons.ArrowUp,
                                        contentDescription = "发送",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
