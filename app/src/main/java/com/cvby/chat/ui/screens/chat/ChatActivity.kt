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

import CustomNavTypes
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import compose.icons.FeatherIcons
import compose.icons.feathericons.Menu
import compose.icons.feathericons.MoreVertical
import com.cvby.chat.R
import com.cvby.chat.data.Appearance
import com.cvby.chat.data.Chat
import com.cvby.chat.data.Task
import com.cvby.chat.ui.components.AppBarTitleText
import com.cvby.chat.ui.components.ChatWallpaper
import com.cvby.chat.ui.components.MediumLabelText
import com.cvby.chat.ui.components.SelectModelsList
import com.cvby.chat.ui.components.TasksList
import com.cvby.chat.ui.components.TextFieldDialog
import com.cvby.chat.ui.components.noRippleClickable
import com.cvby.chat.ui.preview.dummyChats
import com.cvby.chat.ui.preview.dummyFolders
import com.cvby.chat.ui.preview.dummyLLMModels
import com.cvby.chat.ui.preview.dummyTasksList
import com.cvby.chat.ui.screens.chat.dialogs.ChangeFolderDialogUI
import com.cvby.chat.ui.screens.chat.dialogs.ChatMessageOptionsDialog
import com.cvby.chat.ui.screens.chat.dialogs.ChatMoreOptionsBottomSheet
import com.cvby.chat.ui.screens.chat.dialogs.CodeSnippetsListDialog
import com.cvby.chat.ui.screens.chat.dialogs.FolderOptionsDialog
import com.cvby.chat.ui.screens.chat.messages.MessagesList
import com.cvby.chat.ui.screens.manage_tasks.ManageTasksActivity
import com.cvby.chat.ui.screens.settings.AboutScreen
import com.cvby.chat.ui.screens.settings.AppearanceSettingsScreen
import com.cvby.chat.ui.theme.SmolLMAndroidTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.reflect.typeOf

private const val LOGTAG = "[ChatActivity-Kt]"
private val LOGD: (String) -> Unit = { Log.d(LOGTAG, it) }

@Serializable
private object ChatRoute

@Serializable
private object BenchmarkModelRoute

@Serializable
private data class EditChatSettingsRoute(val chat: Chat, val modelContextSize: Int)

@Serializable
private object GlobalChatSettingsRoute

@Serializable
private object AppearanceSettingsRoute

@Serializable
private object AboutRoute

class ChatActivity : ComponentActivity() {

    private val viewModel: ChatScreenViewModel by viewModel()
    private var modelUnloaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        /**
         * Check if the activity was launched by an intent to share text with the app If yes, then,
         * extract the text and set its value to [viewModel.questionTextDefaultVal]
         */
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { text ->
                val chatCount = viewModel.appDB.getChatsCount()
                val newChat = viewModel.appDB.addChat(chatName = "未命名 ${chatCount + 1}")
                viewModel.onEvent(ChatScreenUIEvent.ChatEvents.SwitchChat(newChat))
                viewModel.questionTextDefaultVal = text
            }
        }

        /**
         * Check if the activity was launched by an intent created by a dynamic shortcut. If yes,
         * get the corresponding task (task ID is stored within the intent) and create a new chat
         * instance with the task's parameters
         */
        if (intent?.action == Intent.ACTION_VIEW && intent.getLongExtra("task_id", 0L) != 0L) {
            val taskId = intent.getLongExtra("task_id", 0L)
            viewModel.appDB.getTask(taskId).let { task ->
                viewModel.onEvent(ChatScreenUIEvent.ChatEvents.OnTaskSelected(task))
            }
        }

        setContent {
            val navController = rememberNavController()
            SmolLMAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                    navController = navController,
                    startDestination = ChatRoute,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                ) {
                    composable<BenchmarkModelRoute> {
                        BenchmarkModelScreen(
                            onBackClicked = { navController.navigateUp() },
                            viewModel::onEvent,
                        )
                    }
                    composable<EditChatSettingsRoute>(
                        typeMap = mapOf(typeOf<Chat>() to CustomNavTypes.ChatNavType),
                    ) { backStackEntry ->
                        val route: EditChatSettingsRoute = backStackEntry.toRoute()
                        val settings = EditableChatSettings.fromChat(route.chat)
                        val uiState by
                        viewModel.uiState.collectAsStateWithLifecycle(
                            LocalLifecycleOwner.current,
                        )
                        EditChatSettingsScreen(
                            settings,
                            route.modelContextSize,
                            uiState.systemPrompts,
                            onUpdateChat = { editableChatSettings ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.ChatEvents.UpdateChatSettings(
                                        editableChatSettings,
                                        route.chat,
                                    ),
                                )
                            },
                            onAddSystemPrompt = { name, body ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.SystemPromptEvents.AddSystemPrompt(name, body),
                                )
                            },
                            onDeleteSystemPrompt = { id ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.SystemPromptEvents.DeleteSystemPrompt(id),
                                )
                            },
                            onBackClicked = { navController.navigateUp() },
                            globalSettings = uiState.globalChatSettings,
                            modelChatTemplate = uiState.chat.llmModel?.chatTemplate ?: "",
                        )
                    }
                    composable<GlobalChatSettingsRoute> {
                        val uiState by
                        viewModel.uiState.collectAsStateWithLifecycle(
                            LocalLifecycleOwner.current,
                        )
                        GlobalChatSettingsScreen(
                            settings = uiState.globalChatSettings,
                            systemPrompts = uiState.systemPrompts,
                            onUpdateGlobalSettings = { globalSettings ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.ChatEvents.UpdateGlobalChatSettings(
                                        globalSettings,
                                    ),
                                )
                            },
                            onAddSystemPrompt = { name, body ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.SystemPromptEvents.AddSystemPrompt(name, body),
                                )
                            },
                            onDeleteSystemPrompt = { id ->
                                viewModel.onEvent(
                                    ChatScreenUIEvent.SystemPromptEvents.DeleteSystemPrompt(id),
                                )
                            },
                            onBackClicked = { navController.navigateUp() },
                        )
                    }
                    composable<AppearanceSettingsRoute> {
                        AppearanceSettingsScreen(onBackClicked = { navController.navigateUp() })
                    }
                    composable<AboutRoute> {
                        AboutScreen(onBackClicked = { navController.navigateUp() })
                    }
                    composable<ChatRoute> {
                        val uiState by
                        viewModel.uiState.collectAsStateWithLifecycle(
                            LocalLifecycleOwner.current,
                        )
                        ChatActivityScreenUI(
                            uiState,
                            onEditChatParamsClick = { chat, modelContextSize ->
                                navController.navigate(
                                    EditChatSettingsRoute(chat, modelContextSize),
                                )
                            },
                            onBenchmarkModelClick = { navController.navigate(BenchmarkModelRoute) },
                            onGlobalSettingsClick = {
                                navController.navigate(GlobalChatSettingsRoute)
                            },
                            onAppearanceSettingsClick = {
                                navController.navigate(AppearanceSettingsRoute)
                            },
                            onAboutClick = { navController.navigate(AboutRoute) },
                            onEvent = viewModel::onEvent,
                        )
                    }
                }
            }
        }
    }
        }
    }

    /**
     * Load the model when the activity is visible to the user and unload the model when the
     * activity is not visible to the user. see
     * https://developer.android.com/guide/components/activities/activity-lifecycle
     */
    override fun onStart() {
        super.onStart()
        if (modelUnloaded) {
            viewModel.loadModel()
            LOGD("onStart() called - model loaded")
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            modelUnloaded = viewModel.unloadModel()
            LOGD("onStop() called - model unloaded result: $modelUnloaded")
        }
    }
}

@Preview
@Composable
private fun PreviewChatActivityScreenUI() {
    ChatActivityScreenUI(
        uiState =
            ChatScreenUIState(
                chat = dummyChats[0].copy(llmModel = dummyLLMModels[1]),
                folders = dummyFolders.toImmutableList(),
                chats = dummyChats.toImmutableList(),
                models = dummyLLMModels.toImmutableList(),
                tasks = dummyTasksList.toImmutableList(),
            ),
        onEditChatParamsClick = { _, _ -> },
        onBenchmarkModelClick = {},
        onEvent = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatActivityScreenUI(
    uiState: ChatScreenUIState,
    onEditChatParamsClick: (Chat, Int) -> Unit,
    onBenchmarkModelClick: () -> Unit,
    onGlobalSettingsClick: () -> Unit = {},
    onAppearanceSettingsClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onEvent: (ChatScreenUIEvent) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    SmolLMAndroidTheme {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DrawerUI(
                    uiState.chat,
                    uiState.chats,
                    uiState.folders,
                    onCloseDrawer = { scope.launch { drawerState.close() } },
                    onEvent = onEvent,
                    onGlobalSettingsClick = onGlobalSettingsClick,
                    onAppearanceSettingsClick = onAppearanceSettingsClick,
                    onAboutClick = onAboutClick,
                )
                BackHandler(drawerState.isOpen) { scope.launch { drawerState.close() } }
            },
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                scrolledContainerColor =
                                    MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        title = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text =
                                        Appearance.settings.assistantName.ifBlank {
                                            uiState.chat.name
                                        },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (uiState.chat.llmModelId != -1L) {
                                    Text(
                                        text = uiState.chat.llmModel?.name ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier =
                                            Modifier.noRippleClickable {
                                                onEvent(
                                                    ChatScreenUIEvent.DialogEvents
                                                        .ToggleSelectModelListDialog(visible = true),
                                                )
                                            },
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    FeatherIcons.Menu,
                                    contentDescription = stringResource(R.string.chat_view_chats),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        actions = {
                            Box {
                                IconButton(
                                    onClick = {
                                        onEvent(
                                            ChatScreenUIEvent.DialogEvents.ToggleMoreOptionsPopup(
                                                visible = true,
                                            ),
                                        )
                                    },
                                ) {
                                    Icon(
                                        FeatherIcons.MoreVertical,
                                        contentDescription = "选项",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ChatMoreOptionsBottomSheet(
                                    uiState.chat,
                                    uiState.showMoreOptionsPopup,
                                    uiState.memoryUsage != null,
                                    onEditChatSettingsClick = {
                                        onEditChatParamsClick(
                                            uiState.chat,
                                            uiState.chat.llmModel?.contextSize ?: 0,
                                        )
                                    },
                                    onBenchmarkModelClick = { onBenchmarkModelClick() },
                                    onEvent = onEvent,
                                )
                            }
                        },
                    )
                },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    ChatWallpaper()
                    Column(modifier = Modifier.fillMaxSize()) {
                        ScreenUI(uiState, onEvent)
                    }
                }
            }

            if (uiState.showSelectModelListDialog) {
                SelectModelsList(
                    onDismissRequest = {
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleSelectModelListDialog(
                                visible = false,
                            ),
                        )
                    },
                    uiState.models,
                    onModelListItemClick = { model ->
                        onEvent(ChatScreenUIEvent.ChatEvents.UpdateChatModel(model))
                    },
                    onModelDeleteClick = { model ->
                        onEvent(ChatScreenUIEvent.ChatEvents.DeleteModel(model))
                    },
                )
            }
            if (uiState.showTasksBottomSheet) {
                TasksListBottomSheet(uiState.tasks, onEvent)
            }
            if (uiState.showChangeFolderDialog) {
                ChangeFolderDialogUI(
                    onDismissRequest = {
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleChangeFolderDialog(visible = false),
                        )
                    },
                    uiState.chat.folderId,
                    uiState.folders,
                    onUpdateFolderId = { folderId ->
                        onEvent(ChatScreenUIEvent.FolderEvents.UpdateChatFolder(folderId))
                    },
                )
            }
            FolderOptionsDialog()
            TextFieldDialog()
            ChatMessageOptionsDialog()
            CodeSnippetsListDialog()
        }
    }
}

@Composable
private fun ColumnScope.ScreenUI(uiState: ChatScreenUIState, onEvent: (ChatScreenUIEvent) -> Unit) {
    if (uiState.memoryUsage != null) {
        RAMUsageLabel(uiState.memoryUsage)
    }
    Spacer(modifier = Modifier.height(4.dp))
    MessagesList(
        uiState.messages,
        uiState.isGeneratingResponse,
        uiState.renderedPartialResponse,
        uiState.chat.id,
        uiState.responseGenerationsSpeed,
        uiState.responseGenerationTimeSecs,
        uiState.timeToFirstTokenSecs,
        onEvent,
    )
    MessageInput(
        uiState.chat,
        uiState.modelLoadingState,
        uiState.audioTranscriptionUIState,
        uiState.isGeneratingResponse,
        onEvent,
    )
}

@Composable
private fun RAMUsageLabel(memoryUsage: Pair<Float, Float>) {
    val context = LocalContext.current
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        context.getString(R.string.label_device_ram).format(memoryUsage.first, memoryUsage.second),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        textAlign = TextAlign.Center,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasksListBottomSheet(tasks: ImmutableList<Task>, onEvent: (ChatScreenUIEvent) -> Unit) {
    val context = LocalContext.current
    // adding bottom sheets in Compose
    // See https://developer.android.com/develop/ui/compose/components/bottom-sheets
    ModalBottomSheet(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        onDismissRequest = {
            onEvent(ChatScreenUIEvent.DialogEvents.ToggleTaskListBottomList(visible = false))
        },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer,
                        RoundedCornerShape(8.dp),
                    )
                    .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (tasks.isEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    stringResource(R.string.chat_no_task_created),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onEvent(
                            ChatScreenUIEvent.DialogEvents.ToggleTaskListBottomList(visible = true),
                        )
                        Intent(context, ManageTasksActivity::class.java).also {
                            context.startActivity(it)
                        }
                    },
                ) {
                    MediumLabelText(stringResource(R.string.chat_create_task))
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                AppBarTitleText(stringResource(R.string.chat_select_task))
                TasksList(
                    tasks,
                    onTaskSelected = { task ->
                        onEvent(ChatScreenUIEvent.ChatEvents.OnTaskSelected(task))
                    },
                    onUpdateTaskClick = { // Not applicable as showTaskOptions is set to `false`
                    },
                    onEditTaskClick = { // Not applicable as showTaskOptions is set to `false`
                    },
                    onDeleteTaskClick = { // Not applicable as showTaskOptions is set to `false`
                    },
                    enableTaskClick = true,
                    showTaskOptions = false,
                )
            }
        }
    }
}
