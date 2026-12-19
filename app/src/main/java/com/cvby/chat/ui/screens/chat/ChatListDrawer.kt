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
package com.cvby.chat.ui.screens.chat

import android.content.ClipData
import android.content.Intent
import android.text.format.DateUtils
import android.view.View
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ChevronDown
import compose.icons.feathericons.ChevronRight
import compose.icons.feathericons.FolderPlus
import compose.icons.feathericons.List
import compose.icons.feathericons.MoreVertical
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Server
import compose.icons.feathericons.Settings
import compose.icons.feathericons.Zap
import com.cvby.chat.R
import com.cvby.chat.data.Chat
import com.cvby.chat.data.Folder
import com.cvby.chat.ui.components.AppAlertDialog
import com.cvby.chat.ui.components.createAlertDialog
import com.cvby.chat.ui.components.createTextFieldDialog
import com.cvby.chat.ui.components.noRippleClickable
import com.cvby.chat.ui.preview.dummyChats
import com.cvby.chat.ui.preview.dummyFolders
import com.cvby.chat.ui.screens.chat.dialogs.createFolderOptionsDialog
import com.cvby.chat.ui.screens.manage_asr.ManageASRActivity
import com.cvby.chat.ui.screens.manage_server.ManageServerActivity
import com.cvby.chat.ui.screens.manage_tasks.ManageTasksActivity
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Preview
@Composable
private fun PreviewChatsAndFoldersList() {
    Surface(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
        ChatsAndFoldersList(
            currentChat = dummyChats[0],
            chats = dummyChats.toImmutableList(),
            folders = dummyFolders.toImmutableList(),
            onManageTasksClick = {},
            onManageServerClick = {},
            onGlobalSettingsClick = {},
            onItemClick = {},
            onDeleteFolderClick = {},
            onDeleteFolderWithChatsClick = {},
            onUpdateFolder = {},
            onAddFolder = {},
            onManageASRClick = {},
            onAddChatToFolder = { _, _ -> },
        )
    }
}

@Composable
fun DrawerUI(
    currentChat: Chat,
    chats: ImmutableList<Chat>,
    folders: ImmutableList<Folder>,
    onCloseDrawer: () -> Unit,
    onEvent: (ChatScreenUIEvent) -> Unit,
    onGlobalSettingsClick: () -> Unit = {},
    onAppearanceSettingsClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
) {
    val context = LocalContext.current
    ModalDrawerSheet(modifier = Modifier.fillMaxHeight().width(304.dp)) {
        Column(modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 12.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onCloseDrawer()
                        onEvent(ChatScreenUIEvent.ChatEvents.NewChat)
                    },
                ) {
                    Icon(FeatherIcons.Plus, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.chat_drawer_new_chat))
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onCloseDrawer()
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleTaskListBottomList(visible = true),
                        )
                    },
                ) {
                    Icon(FeatherIcons.Zap, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.chat_drawer_new_task))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
            ChatsAndFoldersList(
                currentChat,
                chats.toImmutableList(),
                folders.toImmutableList(),
                onManageTasksClick = {
                    Intent(context, ManageTasksActivity::class.java).also {
                        context.startActivity(it)
                    }
                    onCloseDrawer()
                },
                onManageASRClick = {
                    Intent(context, ManageASRActivity::class.java).also {
                        context.startActivity(it)
                    }
                    onCloseDrawer()
                },
                onManageServerClick = {
                    Intent(context, ManageServerActivity::class.java).also {
                        context.startActivity(it)
                    }
                    onCloseDrawer()
                },
                onGlobalSettingsClick = {
                    onCloseDrawer()
                    onGlobalSettingsClick()
                },
                onAppearanceSettingsClick = {
                    onCloseDrawer()
                    onAppearanceSettingsClick()
                },
                onItemClick = {
                    onEvent(ChatScreenUIEvent.ChatEvents.SwitchChat(it))
                    onCloseDrawer()
                },
                onDeleteFolderClick = {
                    onEvent(ChatScreenUIEvent.FolderEvents.DeleteFolder(it.id))
                },
                onDeleteFolderWithChatsClick = {
                    onEvent(ChatScreenUIEvent.FolderEvents.DeleteFolderWithChats(it.id))
                },
                onAddChatToFolder = { folderId, chatId ->
                    onEvent(ChatScreenUIEvent.FolderEvents.AddChatToFolder(folderId, chatId))
                },
                onUpdateFolder = { onEvent(ChatScreenUIEvent.FolderEvents.UpdateFolder(it)) },
                onAddFolder = { onEvent(ChatScreenUIEvent.FolderEvents.AddFolder(it)) },
                onRenameChat = { chat, newName ->
                    onEvent(ChatScreenUIEvent.ChatEvents.RenameChat(chat, newName))
                },
                onDeleteChats = { chats -> onEvent(ChatScreenUIEvent.ChatEvents.DeleteChats(chats)) },
                onMoveChatsToFolder = { chatIds, folderId ->
                    onEvent(ChatScreenUIEvent.ChatEvents.MoveChatsToFolder(chatIds, folderId))
                },
                onAboutClick = {
                    onCloseDrawer()
                    onAboutClick()
                },
                modifier = Modifier.weight(1f),
            )
        }
        AppAlertDialog()
    }
}

@Composable
private fun ChatsAndFoldersList(
    currentChat: Chat?,
    chats: ImmutableList<Chat>,
    folders: ImmutableList<Folder>,
    onManageTasksClick: () -> Unit,
    onManageASRClick: () -> Unit,
    onManageServerClick: () -> Unit,
    onGlobalSettingsClick: () -> Unit,
    onAppearanceSettingsClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onItemClick: (Chat) -> Unit,
    onDeleteFolderClick: (Folder) -> Unit,
    onDeleteFolderWithChatsClick: (Folder) -> Unit,
    onUpdateFolder: (Folder) -> Unit,
    onAddFolder: (String) -> Unit,
    onAddChatToFolder: (Long, Long) -> Unit,
    onRenameChat: (Chat, String) -> Unit = { _, _ -> },
    onDeleteChats: (List<Chat>) -> Unit = {},
    onMoveChatsToFolder: (List<Long>, Long) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Long-pressing any chat enters selection mode, where several chats can be operated at once.
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var chatToRename by remember { mutableStateOf<Chat?>(null) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val selectionMode = selectedIds.isNotEmpty()
    val selectedChats = chats.filter { it.id in selectedIds }

    val clearSelection = {
        selectedIds = emptySet()
        showMoveDialog = false
        showDeleteDialog = false
    }

    LaunchedEffect(chatToRename) {
        chatToRename?.let { chat ->
            createTextFieldDialog(
                dialogTitle = context.getString(R.string.chat_rename_dialog_title),
                dialogDefaultText = chat.name,
                dialogPlaceholder = context.getString(R.string.chat_rename_dialog_placeholder),
                dialogButtonText = context.getString(R.string.dialog_edit_folder_button_text),
                onButtonClick = { newName ->
                    if (newName.isNotBlank()) {
                        onRenameChat(chat, newName)
                    }
                },
            )
            chatToRename = null
        }
    }

    Column(modifier = modifier) {
        Column {
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.chat_drawer_global_settings)) },
                icon = { Icon(FeatherIcons.Settings, contentDescription = null) },
                selected = false,
                onClick = onGlobalSettingsClick,
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.chat_drawer_appearance_settings)) },
                icon = { Icon(Icons.Default.Palette, contentDescription = null) },
                selected = false,
                onClick = onAppearanceSettingsClick,
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.chat_drawer_manage_tasks)) },
                icon = { Icon(FeatherIcons.List, contentDescription = null) },
                selected = false,
                onClick = onManageTasksClick,
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.chat_drawer_manage_asr)) },
                icon = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null) },
                selected = false,
                onClick = onManageASRClick,
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.chat_drawer_openai_server)) },
                icon = { Icon(FeatherIcons.Server, contentDescription = null) },
                selected = false,
                onClick = onManageServerClick,
            )
            NavigationDrawerItem(
                label = { Text(stringResource(R.string.about_title)) },
                icon = { Icon(Icons.Default.Info, contentDescription = null) },
                selected = false,
                onClick = onAboutClick,
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            item { FoldersHeader(onAddFolder = onAddFolder) }
            items(folders) { folder ->
                FolderListItem(
                    folder = folder,
                    chatsInFolder = folder.getChats(chats).toImmutableList(),
                    onChatItemClick = onItemClick,
                    onEditFolderNameClick = { newName -> onUpdateFolder(folder.copy(name = newName)) },
                    onDeleteFolderClick = { onDeleteFolderClick(folder) },
                    onDeleteFolderWithChatsClick = { onDeleteFolderWithChatsClick(folder) },
                    onAddChatToFolder = onAddChatToFolder,
                    selectionMode = selectionMode,
                    selectedIds = selectedIds,
                    onToggleSelect = { chat ->
                        selectedIds =
                            if (chat.id in selectedIds) selectedIds - chat.id
                            else selectedIds + chat.id
                    },
                    onLongClickSelect = { chat -> selectedIds = selectedIds + chat.id },
                )
            }
            item {
                Text(
                    stringResource(R.string.chat_drawer_previous_chat),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp),
                )
            }
            items(chats) { chat ->
                ChatListItem(
                    chat = chat,
                    onItemClick = onItemClick,
                    isCurrentlySelected = currentChat?.id == chat.id,
                    onAddChatToFolder = onAddChatToFolder,
                    modifier = Modifier.animateItem(),
                    selectionMode = selectionMode,
                    isSelected = chat.id in selectedIds,
                    onToggleSelect = { selected ->
                        selectedIds =
                            if (selected.id in selectedIds) selectedIds - selected.id
                            else selectedIds + selected.id
                    },
                    onLongClick = { selected -> selectedIds = selectedIds + selected.id },
                )
            }
        }
        if (selectionMode) {
            SelectionActionBar(
                selectedCount = selectedIds.size,
                onRename = {
                    selectedChats.firstOrNull()?.let { chatToRename = it }
                },
                onMove = { showMoveDialog = true },
                onDelete = { showDeleteDialog = true },
                onSelectAll = { selectedIds = chats.map { it.id }.toSet() },
                onClear = { selectedIds = emptySet() },
            )
        }
    }

    if (showMoveDialog) {
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text(stringResource(R.string.chat_move_dialog_title)) },
            text = {
                Column(
                    modifier =
                        Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())
                ) {
                    ListItem(
                        headlineContent = {
                            Text(stringResource(R.string.chat_move_dialog_root))
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier =
                            Modifier.noRippleClickable {
                                onMoveChatsToFolder(selectedIds.toList(), -1L)
                                clearSelection()
                            },
                    )
                    folders.forEach { folder ->
                        ListItem(
                            headlineContent = { Text(folder.name) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier =
                                Modifier.noRippleClickable {
                                    onMoveChatsToFolder(selectedIds.toList(), folder.id)
                                    clearSelection()
                                },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoveDialog = false }) {
                    Text(stringResource(R.string.dialog_neg_cancel))
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.chat_batch_delete_title)) },
            text = { Text(stringResource(R.string.chat_batch_delete_text, selectedIds.size)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteChats(selectedChats)
                        clearSelection()
                    },
                ) {
                    Text(
                        stringResource(R.string.dialog_pos_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.dialog_neg_cancel))
                }
            },
        )
    }
}

@Composable
private fun SelectionActionBar(
    selectedCount: Int,
    onRename: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
            Text(
                text = stringResource(R.string.chat_selected_count, selectedCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selectedCount == 1) {
                    TextButton(onClick = onRename) {
                        Text(stringResource(R.string.chat_select_rename))
                    }
                }
                TextButton(onClick = onMove) {
                    Text(stringResource(R.string.chat_select_move))
                }
                TextButton(onClick = onDelete) {
                    Text(
                        stringResource(R.string.chat_select_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onSelectAll) {
                    Text(stringResource(R.string.chat_select_all))
                }
                TextButton(onClick = onClear) {
                    Text(stringResource(R.string.chat_select_cancel))
                }
            }
        }
    }
}

@Composable
private fun FoldersHeader(onAddFolder: (String) -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.chat_drawer_folders),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = {
                createTextFieldDialog(
                    dialogTitle = context.getString(R.string.dialog_create_folder_title),
                    dialogDefaultText = "",
                    dialogPlaceholder =
                        context.getString(R.string.dialog_create_folder_placeholder),
                    dialogButtonText = context.getString(R.string.dialog_create_folder_button_text),
                    onButtonClick = onAddFolder,
                )
            },
        ) {
            Icon(
                FeatherIcons.FolderPlus,
                contentDescription = "新建文件夹",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListItem(
    chat: Chat,
    onItemClick: (Chat) -> Unit,
    isCurrentlySelected: Boolean,
    onAddChatToFolder: (Long, Long) -> Unit,
    modifier: Modifier = Modifier,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: (Chat) -> Unit = {},
    onLongClick: (Chat) -> Unit = {},
) {
    val hapticFeedback = LocalHapticFeedback.current
    var isBeingDragged by remember(chat.id) { mutableStateOf(false) }
    var isDragHovered by remember(chat.id) { mutableStateOf(false) }

    val highlighted = isSelected || (!selectionMode && isCurrentlySelected)

    val dropBackgroundColor by
        animateColorAsState(
            targetValue =
                if (isDragHovered && !isBeingDragged) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                } else {
                    Color.Transparent
                },
            label = "chatItemDropBackground",
        )
    val dropTarget =
        rememberChatDropTarget(
            key = chat.id,
            onHoveredChange = { isDragHovered = it },
            onEnded = { isBeingDragged = false },
            onDropChat = { chatId ->
                // -1 for the folder ID indicates that the chat is not associated with any folder
                onAddChatToFolder(-1L, chatId)
            },
        )

    Surface(
        color =
            if (highlighted) MaterialTheme.colorScheme.secondaryContainer
            else Color.Transparent,
        contentColor =
            if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(28.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (isBeingDragged) 0.4f else 1f)
                .background(dropBackgroundColor, RoundedCornerShape(28.dp))
                .dragAndDropSource(
                    transferData = { _ ->
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        isBeingDragged = true
                        DragAndDropTransferData(
                            clipData =
                                ClipData.newPlainText(
                                    "chat_id",
                                    "chat_id:" + chat.id.toString(),
                                ),
                            flags = View.DRAG_FLAG_GLOBAL,
                        )
                    },
                )
                .dragAndDropTarget(
                    shouldStartDragAndDrop = { it.mimeTypes().contains("text/plain") },
                    target = dropTarget,
                )
                .combinedClickable(
                    onClick = {
                        if (selectionMode) onToggleSelect(chat) else onItemClick(chat)
                    },
                    onLongClick = { onLongClick(chat) },
                ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) {
                Checkbox(checked = isSelected, onCheckedChange = { onToggleSelect(chat) })
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = if (chat.isTask) "[任务] " + chat.name else chat.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = DateUtils.getRelativeTimeSpanString(chat.dateUsed.time).toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderListItem(
    folder: Folder,
    chatsInFolder: ImmutableList<Chat>,
    onChatItemClick: (Chat) -> Unit,
    onEditFolderNameClick: (String) -> Unit,
    onDeleteFolderClick: () -> Unit,
    onDeleteFolderWithChatsClick: () -> Unit,
    onAddChatToFolder: (Long, Long) -> Unit,
    selectionMode: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onToggleSelect: (Chat) -> Unit = {},
    onLongClickSelect: (Chat) -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }
    var isDragHovered by remember(folder.id) { mutableStateOf(false) }
    val context = LocalContext.current

    val folderBackgroundColor by
        animateColorAsState(
            targetValue =
                if (isDragHovered) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                } else {
                    Color.Transparent
                },
            label = "folderDropBackground",
        )
    val dropTarget =
        rememberChatDropTarget(
            key = folder.id,
            onHoveredChange = { isDragHovered = it },
            onDropChat = { chatId -> onAddChatToFolder(folder.id, chatId) },
        )

    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(folderBackgroundColor)
                .then(
                    if (isDragHovered) {
                        Modifier.border(
                            1.5.dp,
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(20.dp),
                        )
                    } else {
                        Modifier
                    },
                )
                .dragAndDropTarget(
                    shouldStartDragAndDrop = { it.mimeTypes().contains("text/plain") },
                    target = dropTarget,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (expanded) {
                FeatherIcons.ChevronDown
            } else {
                FeatherIcons.ChevronRight
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp).noRippleClickable { expanded = !expanded },
        )
        Text(
            folder.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier =
                Modifier.noRippleClickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .weight(1f),
        )
        IconButton(
            onClick = {
                createFolderOptionsDialog(
                    editFolderNameClick = {
                        createTextFieldDialog(
                            dialogTitle = context.getString(R.string.dialog_edit_folder_name_title),
                            dialogPlaceholder =
                                context.getString(R.string.dialog_create_folder_placeholder),
                            dialogDefaultText = folder.name,
                            dialogButtonText = context.getString(R.string.dialog_edit_folder_button_text),
                            onButtonClick = { text -> onEditFolderNameClick(text) },
                        )
                    },
                    deleteFolderClick = {
                        createAlertDialog(
                            dialogTitle =
                                context.getString(R.string.dialog_delete_folder_title),
                            dialogText =
                                context.getString(
                                    R.string.dialog_delete_folder_text,
                                    folder.name,
                                ),
                            dialogPositiveButtonText =
                                context.getString(R.string.dialog_pos_delete),
                            onPositiveButtonClick = { onDeleteFolderClick() },
                            dialogNegativeButtonText =
                                context.getString(R.string.dialog_neg_cancel),
                            onNegativeButtonClick = {},
                        )
                    },
                    deleteFolderWithChatsClick = {
                        createAlertDialog(
                            dialogTitle =
                                context.getString(
                                    R.string.dialog_delete_folder_with_chats_title,
                                ),
                            dialogText =
                                context.getString(
                                    R.string.dialog_delete_folder_with_chats_text,
                                    folder.name,
                                ),
                            dialogPositiveButtonText =
                                context.getString(R.string.dialog_pos_delete),
                            onPositiveButtonClick = { onDeleteFolderWithChatsClick() },
                            dialogNegativeButtonText =
                                context.getString(R.string.dialog_neg_cancel),
                            onNegativeButtonClick = {},
                        )
                    },
                )
            },
        ) {
            Icon(
                FeatherIcons.MoreVertical,
                contentDescription = "文件夹选项",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    AnimatedVisibility(expanded, enter = slideInVertically()) {
        Column {
            chatsInFolder.forEach { chat ->
                Row(modifier = Modifier.padding(start = 16.dp)) {
                    ChatListItem(
                        chat = chat,
                        onItemClick = onChatItemClick,
                        isCurrentlySelected = false,
                        onAddChatToFolder = onAddChatToFolder,
                        selectionMode = selectionMode,
                        isSelected = chat.id in selectedIds,
                        onToggleSelect = onToggleSelect,
                        onLongClick = onLongClickSelect,
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberChatDropTarget(
    key: Any,
    onHoveredChange: (Boolean) -> Unit,
    onEnded: () -> Unit = {},
    onDropChat: (Long) -> Unit,
): DragAndDropTarget {
    val context = LocalContext.current
    val currentOnDropChat by rememberUpdatedState(onDropChat)
    return remember(key) {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) = onHoveredChange(true)

            override fun onExited(event: DragAndDropEvent) = onHoveredChange(false)

            override fun onEnded(event: DragAndDropEvent) {
                onHoveredChange(false)
                onEnded()
            }

            override fun onDrop(event: DragAndDropEvent): Boolean {
                onHoveredChange(false)
                onEnded()
                val chatId =
                    event
                        .toAndroidDragEvent()
                        .clipData
                        ?.getItemAt(0)
                        ?.text
                        ?.toString()
                        ?.removePrefix("chat_id:")
                        ?.toLongOrNull() ?: return false
                currentOnDropChat(chatId)
                Toast.makeText(
                        context,
                        context.getString(R.string.chat_drawer_chat_added_to_folder),
                        Toast.LENGTH_SHORT,
                    )
                    .show()
                return true
            }
        }
    }
}

private fun Folder.getChats(allChats: List<Chat>): List<Chat> = allChats.filter {
    it.folderId == id
}
