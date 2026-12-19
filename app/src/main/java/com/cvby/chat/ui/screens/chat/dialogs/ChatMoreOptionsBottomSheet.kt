/*
 * Copyright (C) 2024 Shubham Panchal
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.cvby.chat.ui.screens.chat.dialogs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Cpu
import compose.icons.feathericons.Delete
import compose.icons.feathericons.Download
import compose.icons.feathericons.Folder
import compose.icons.feathericons.Layout
import compose.icons.feathericons.Package
import compose.icons.feathericons.Settings
import compose.icons.feathericons.Upload
import compose.icons.feathericons.XCircle
import compose.icons.feathericons.Zap
import com.cvby.chat.R
import com.cvby.chat.data.Chat
import com.cvby.chat.services.ImportExportChatService
import com.cvby.chat.ui.preview.dummyChats
import com.cvby.chat.ui.screens.chat.ChatScreenUIEvent

@Preview
@Composable
private fun PreviewChatMoreOptionsBottomSheet() {
    ChatMoreOptionsBottomSheet(
        chat = dummyChats[0],
        isExpanded = true,
        showRAMUsageLabel = true,
        onEditChatSettingsClick = {},
        onBenchmarkModelClick = {},
        onEvent = {},
    )
}

/**
 * Material 3 bottom sheet shown from the top-right "more" action of the chat screen.
 *
 * The sheet state is remembered and the sheet stays composed until its hide animation finishes,
 * so that both the enter and the exit transition are animated instead of appearing/disappearing
 * instantly.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMoreOptionsBottomSheet(
    chat: Chat,
    isExpanded: Boolean,
    showRAMUsageLabel: Boolean,
    onEditChatSettingsClick: () -> Unit,
    onBenchmarkModelClick: () -> Unit,
    onEvent: (ChatScreenUIEvent) -> Unit,
) {
    val createFileLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json"),
        ) { jsonFileUri ->
            if (jsonFileUri == null) return@rememberLauncherForActivityResult
            onEvent(ChatScreenUIEvent.DialogEvents.ExportChat(chat, jsonFileUri))
        }
    val openChatJsonFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { jsonFileUri ->
            if (jsonFileUri == null) return@rememberLauncherForActivityResult
            onEvent(ChatScreenUIEvent.DialogEvents.ImportChat(jsonFileUri))
        }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sheetVisible by remember { mutableStateOf(isExpanded) }

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            sheetVisible = true
        } else if (sheetVisible) {
            // Let the sheet slide away before removing it from the composition
            sheetState.hide()
            sheetVisible = false
        }
    }

    val dismiss = {
        onEvent(ChatScreenUIEvent.DialogEvents.ToggleMoreOptionsPopup(visible = false))
    }

    if (sheetVisible) {
        ModalBottomSheet(
            onDismissRequest = dismiss,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { BottomSheetDefaults.DragHandle() },
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text(
                    text = chat.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
                )

                MoreOptionsSectionTitle(stringResource(R.string.chat_options_section_chat))
                MoreOptionsItem(
                    icon = FeatherIcons.Settings,
                    title = stringResource(R.string.chat_options_edit_settings),
                    onClick = {
                        onEditChatSettingsClick()
                        dismiss()
                    },
                )
                MoreOptionsItem(
                    icon = FeatherIcons.Folder,
                    title = stringResource(R.string.chat_options_change_folder),
                    onClick = {
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleChangeFolderDialog(visible = true),
                        )
                        dismiss()
                    },
                )
                MoreOptionsItem(
                    icon = FeatherIcons.Package,
                    title = stringResource(R.string.chat_options_change_model),
                    onClick = {
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleSelectModelListDialog(
                                visible = true,
                            ),
                        )
                        dismiss()
                    },
                )
                MoreOptionsItem(
                    icon = FeatherIcons.Zap,
                    title = stringResource(R.string.chat_options_benchmark_model),
                    onClick = {
                        onBenchmarkModelClick()
                        dismiss()
                    },
                )

                MoreOptionsSectionTitle(stringResource(R.string.chat_options_section_context))
                MoreOptionsItem(
                    icon = FeatherIcons.Layout,
                    title = stringResource(R.string.chat_options_ctx_length_usage),
                    supportingText =
                        stringResource(
                            R.string.dialog_ctx_usage_text,
                            chat.contextSizeConsumed,
                            chat.contextSize,
                        ),
                )
                MoreOptionsItem(
                    icon = FeatherIcons.Cpu,
                    title =
                        stringResource(
                            if (showRAMUsageLabel) R.string.chat_options_hide_ram
                            else R.string.chat_options_show_ram,
                        ),
                    onClick = {
                        onEvent(ChatScreenUIEvent.DialogEvents.ToggleRAMUsageLabel)
                        dismiss()
                    },
                )

                MoreOptionsSectionTitle(stringResource(R.string.chat_options_section_data))
                MoreOptionsItem(
                    icon = FeatherIcons.Download,
                    title = stringResource(R.string.chat_options_import_chat),
                    onClick = {
                        openChatJsonFileLauncher.launch(arrayOf("application/json"))
                        dismiss()
                    },
                )
                MoreOptionsItem(
                    icon = FeatherIcons.Upload,
                    title = stringResource(R.string.chat_options_export_chat),
                    onClick = {
                        createFileLauncher.launch(
                            "${ImportExportChatService.getJsonFileName(chat.name)}.json",
                        )
                        dismiss()
                    },
                )

                MoreOptionsSectionTitle(stringResource(R.string.chat_options_section_danger))
                MoreOptionsItem(
                    icon = FeatherIcons.Delete,
                    title = stringResource(R.string.dialog_title_delete_chat),
                    isDestructive = true,
                    onClick = {
                        onEvent(ChatScreenUIEvent.ChatEvents.OnDeleteChat(chat))
                        dismiss()
                    },
                )
                MoreOptionsItem(
                    icon = FeatherIcons.XCircle,
                    title = stringResource(R.string.chat_options_clear_messages),
                    isDestructive = true,
                    onClick = {
                        onEvent(ChatScreenUIEvent.ChatEvents.OnDeleteChatMessages(chat))
                        dismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun MoreOptionsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 2.dp),
    )
}

@Composable
private fun MoreOptionsItem(
    icon: ImageVector,
    title: String,
    supportingText: String? = null,
    isDestructive: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val iconContainerColor =
        if (isDestructive) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.secondaryContainer
    val iconContentColor =
        if (isDestructive) MaterialTheme.colorScheme.onErrorContainer
        else MaterialTheme.colorScheme.onSecondaryContainer

    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Box(
                modifier =
                    Modifier.size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconContentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color =
                    if (isDestructive) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface,
            )
        },
        supportingContent =
            if (supportingText != null) {
                {
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                null
            },
        modifier =
            Modifier.fillMaxWidth().then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
    )
}
