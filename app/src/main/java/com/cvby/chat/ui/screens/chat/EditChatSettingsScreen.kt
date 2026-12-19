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

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowLeft
import compose.icons.feathericons.Zap
import compose.icons.feathericons.Type
import compose.icons.feathericons.Sliders
import compose.icons.feathericons.Layout
import compose.icons.feathericons.Cpu
import compose.icons.feathericons.Check
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Search
import compose.icons.feathericons.Trash2
import com.cvby.chat.R
import com.cvby.chat.data.Chat
import com.cvby.chat.data.GlobalChatSettings
import com.cvby.chat.data.SystemPrompt
import com.cvby.chat.ui.components.AppBarTitleText
import com.cvby.chat.ui.components.SettingsSection
import com.cvby.chat.ui.components.SettingsSliderRow
import com.cvby.chat.ui.components.SettingsSwitchRow
import com.cvby.chat.ui.theme.SmolLMAndroidTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable

@Serializable
data class EditableChatSettings(
    val name: String,
    val systemPrompt: String,
    val minP: Float,
    val temperature: Float,
    val contextSize: Int,
    val nThreads: Int,
    val chatTemplate: String,
    val useMmap: Boolean,
    val useMlock: Boolean,
    val nGpuLayers: Int,
    val enableCpuInference: Boolean,
    val isTask: Boolean,
) {
    companion object {
        fun fromChat(chat: Chat): EditableChatSettings {
            return EditableChatSettings(
                name = chat.name,
                systemPrompt = chat.systemPrompt,
                minP = chat.minP,
                temperature = chat.temperature,
                contextSize = chat.contextSize,
                nThreads = chat.nThreads,
                chatTemplate = chat.chatTemplate,
                useMmap = chat.useMmap,
                useMlock = chat.useMlock,
                nGpuLayers = chat.nGpuLayers,
                enableCpuInference = chat.enableCpuInference,
                isTask = chat.isTask,
            )
        }
    }

    fun toChat(existingChat: Chat): Chat {
        existingChat.name = name
        existingChat.systemPrompt = systemPrompt
        existingChat.minP = minP
        existingChat.temperature = temperature
        existingChat.contextSize = contextSize
        existingChat.nThreads = nThreads
        existingChat.chatTemplate = chatTemplate
        existingChat.useMmap = useMmap
        existingChat.useMlock = useMlock
        existingChat.nGpuLayers = nGpuLayers
        existingChat.enableCpuInference = enableCpuInference
        return existingChat
    }
}

@Preview
@Composable
private fun PreviewEditChatSettingsScreen() {
    EditChatSettingsScreen(
        settings = EditableChatSettings.fromChat(Chat()),
        llmModelContextSize = 2048,
        systemPrompts = persistentListOf(),
        onUpdateChat = {},
        onAddSystemPrompt = { _, _ -> },
        onDeleteSystemPrompt = {},
        onBackClicked = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditChatSettingsScreen(
    settings: EditableChatSettings,
    llmModelContextSize: Int,
    systemPrompts: ImmutableList<SystemPrompt>,
    onUpdateChat: (EditableChatSettings) -> Unit,
    onAddSystemPrompt: (String, String) -> Unit,
    onDeleteSystemPrompt: (Long) -> Unit,
    onBackClicked: () -> Unit,
    globalSettings: GlobalChatSettings = GlobalChatSettings(),
    modelChatTemplate: String = "",
) {
    var chatName by remember { mutableStateOf(settings.name) }
    var systemPrompt by remember { mutableStateOf(settings.systemPrompt) }
    var chatTemplate by remember { mutableStateOf(settings.chatTemplate) }
    var minP by remember { mutableFloatStateOf(settings.minP) }
    var temperature by remember { mutableFloatStateOf(settings.temperature) }
    var contextSize by remember { mutableIntStateOf(settings.contextSize) }
    var nThreads by remember { mutableIntStateOf(settings.nThreads) }
    var takeContextSizeFromModel by remember { mutableStateOf(false) }
    var chatTemplate by remember { mutableStateOf(settings.chatTemplate) }
    var useMmap by remember { mutableStateOf(settings.useMmap) }
    var useMlock by remember { mutableStateOf(settings.useMlock) }
    var nGpuLayers by remember { mutableIntStateOf(settings.nGpuLayers) }
    var enableCpuInference by remember { mutableStateOf(settings.enableCpuInference) }

    var showSystemPromptsDialog by remember { mutableStateOf(false) }
    var showAddSystemPromptDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val totalThreads = Runtime.getRuntime().availableProcessors()

    SmolLMAndroidTheme {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { AppBarTitleText(stringResource(R.string.edit_chat_screen_title)) },
                    navigationIcon = {
                        IconButton(onClick = { onBackClicked() }) {
                            Icon(FeatherIcons.ArrowLeft, contentDescription = "返回")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val updatedChat =
                                    settings.copy(
                                        name = chatName,
                                        systemPrompt = systemPrompt,
                                        minP = minP,
                                        temperature = temperature,
                                        contextSize = contextSize,
                                        chatTemplate = chatTemplate,
                                        nThreads = nThreads,
                                        useMmap = useMmap,
                                        useMlock = useMlock,
                                        nGpuLayers = nGpuLayers,
                                        enableCpuInference = enableCpuInference,
                                    )
                                if (settings != updatedChat) {
                                    onUpdateChat(updatedChat)
                                    // viewModel.updateChat()
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            R.string.edit_chat_new_settings_applied,
                                        ),
                                        Toast.LENGTH_LONG,
                                    )
                                        .show()
                                }
                                onBackClicked()
                            },
                        ) {
                            Icon(FeatherIcons.Check, contentDescription = "保存设置")
                        }
                    },
                )
            },
        ) { paddingValues ->
            Column(
                modifier =
                    Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
            ) {
                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_basic),
                    icon = FeatherIcons.Sliders,
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = chatName,
                        onValueChange = { chatName = it },
                        label = { Text(stringResource(R.string.chat_settings_label_chat_name)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions =
                            KeyboardOptions.Default.copy(
                                capitalization = KeyboardCapitalization.Words,
                            ),
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_template_title),
                    icon = FeatherIcons.Layout,
                ) {
                    Text(
                        text = stringResource(R.string.global_chat_settings_template_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                    )
                    ChatTemplateCard(
                        chatTemplate = chatTemplate,
                        onChatTemplateChange = { chatTemplate = it },
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_sampling),
                    icon = FeatherIcons.Zap,
                ) {
                    SettingsSliderRow(
                        title = stringResource(R.string.chat_settings_label_minp),
                        value = minP,
                        valueRange = 0.0f..1.0f,
                        valueText = "%.2f".format(minP),
                        onValueChange = { minP = it },
                        description = stringResource(R.string.chat_settings_desc_minp),
                        steps = 100,
                    )
                    SettingsSliderRow(
                        title = stringResource(R.string.chat_settings_label_temp),
                        value = temperature,
                        valueRange = 0.0f..5.0f,
                        valueText = "%.1f".format(temperature),
                        onValueChange = { temperature = it },
                        description = stringResource(R.string.chat_settings_desc_temp),
                        steps = 50,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        enabled = !takeContextSizeFromModel,
                        modifier = Modifier.fillMaxWidth(),
                        value =
                            if (takeContextSizeFromModel) {
                                contextSize = llmModelContextSize
                                contextSize.toString()
                            } else {
                                contextSize.toString()
                            },
                        onValueChange = {
                            contextSize =
                                if (it.isNotEmpty()) {
                                    it.toIntOrNull() ?: 0
                                } else {
                                    0
                                }
                        },
                        isError = contextSize == 0,
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            if (contextSize == 0) {
                                Text(stringResource(R.string.chat_settings_err_min_ctx_size))
                            } else {
                                if (takeContextSizeFromModel) {
                                    Text(stringResource(R.string.context_size_taken_from_model))
                                } else {
                                    Text(stringResource(R.string.chat_settings_title_num_tokens))
                                }
                            }
                        },
                        keyboardOptions =
                            KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Number,
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                    )
                    Text(
                        text = stringResource(R.string.chat_settings_desc_ctx_length),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.chat_settings_take_from_gguf),
                        checked = takeContextSizeFromModel,
                        onCheckedChange = { takeContextSizeFromModel = it },
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_prompt),
                    icon = FeatherIcons.Type,
                    subtitle =
                        if (settings.isTask) {
                            stringResource(R.string.chat_settings_desc_task_update)
                        } else {
                            null
                        },
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = systemPrompt,
                        onValueChange = { systemPrompt = it },
                        label = { Text(stringResource(R.string.chat_settings_label_sys_prompt)) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions =
                            KeyboardOptions.Default.copy(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                        maxLines = 5,
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showSystemPromptsDialog = true }) {
                                    Icon(
                                        FeatherIcons.Search,
                                        contentDescription = "选择系统提示词",
                                    )
                                }
                                IconButton(onClick = { showAddSystemPromptDialog = true }) {
                                    Icon(FeatherIcons.Plus, contentDescription = "添加系统提示词")
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ChatTemplateCard(
                        chatTemplate = chatTemplate,
                        modelChatTemplate = modelChatTemplate,
                        onChatTemplateChange = { chatTemplate = it },
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_performance),
                    icon = FeatherIcons.Cpu,
                ) {
                    SettingsSliderRow(
                        title = "线程数",
                        value = nThreads.toFloat(),
                        valueRange = 0.0f..totalThreads.toFloat(),
                        valueText = "$nThreads",
                        onValueChange = { nThreads = it.toInt() },
                        description = stringResource(R.string.chat_settings_desc_n_threads),
                        steps = totalThreads,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GpuLayersSetting(
                        enableCpuInference = enableCpuInference,
                        onEnableCpuInferenceChange = { enableCpuInference = it },
                        nGpuLayers = nGpuLayers,
                        onNGpuLayersChange = { nGpuLayers = it },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSwitchRow(
                        title = "使用 mmap",
                        checked = useMmap,
                        onCheckedChange = { useMmap = it },
                        description =
                            "禁用内存映射 (mmap)：可能减少页换出、在低内存设备上更流畅，但加载更慢，并可能导致大模型无法加载。",
                    )
                    SettingsSwitchRow(
                        title = "使用 mlock",
                        checked = useMlock,
                        onCheckedChange = { useMlock = it },
                        description = "将模型锁定在 RAM 中：速度更快，但占用更多内存，加载可能变慢。若系统不允许锁定大量内存，将自动回退为普通加载方式。",
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_actions),
                ) {
                    OutlinedButton(
                        onClick = {
                            systemPrompt = globalSettings.systemPrompt
                            minP = globalSettings.minP
                            temperature = globalSettings.temperature
                            contextSize = globalSettings.contextSize
                            nThreads = globalSettings.nThreads
                            useMmap = globalSettings.useMmap
                            useMlock = globalSettings.useMlock
                            nGpuLayers = globalSettings.nGpuLayers
                            enableCpuInference = globalSettings.enableCpuInference
                            takeContextSizeFromModel = false
                            Toast.makeText(
                                context,
                                context.getString(R.string.chat_settings_reset_to_global_toast),
                                Toast.LENGTH_SHORT,
                            )
                                .show()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.chat_settings_reset_to_global))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showSystemPromptsDialog) {
            SystemPromptsDialog(
                systemPrompts = systemPrompts,
                onPromptSelected = {
                    systemPrompt = it
                    showSystemPromptsDialog = false
                },
                onDeletePrompt = onDeleteSystemPrompt,
                onDismissRequest = { showSystemPromptsDialog = false },
            )
        }

        if (showAddSystemPromptDialog) {
            AddSystemPromptDialog(
                systemPrompt = systemPrompt,
                onAddSystemPrompt = onAddSystemPrompt,
                onDismissRequest = { showAddSystemPromptDialog = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalChatSettingsScreen(
    settings: GlobalChatSettings,
    systemPrompts: ImmutableList<SystemPrompt>,
    onUpdateGlobalSettings: (GlobalChatSettings) -> Unit,
    onAddSystemPrompt: (String, String) -> Unit,
    onDeleteSystemPrompt: (Long) -> Unit,
    onBackClicked: () -> Unit,
) {
    var systemPrompt by remember { mutableStateOf(settings.systemPrompt) }
    var minP by remember { mutableFloatStateOf(settings.minP) }
    var temperature by remember { mutableFloatStateOf(settings.temperature) }
    var contextSize by remember { mutableIntStateOf(settings.contextSize) }
    var nThreads by remember { mutableIntStateOf(settings.nThreads) }
    var useMmap by remember { mutableStateOf(settings.useMmap) }
    var useMlock by remember { mutableStateOf(settings.useMlock) }
    var nGpuLayers by remember { mutableIntStateOf(settings.nGpuLayers) }
    var enableCpuInference by remember { mutableStateOf(settings.enableCpuInference) }

    var showSystemPromptsDialog by remember { mutableStateOf(false) }
    var showAddSystemPromptDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val totalThreads = Runtime.getRuntime().availableProcessors()

    SmolLMAndroidTheme {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        AppBarTitleText(stringResource(R.string.global_chat_settings_screen_title))
                    },
                    navigationIcon = {
                        IconButton(onClick = { onBackClicked() }) {
                            Icon(FeatherIcons.ArrowLeft, contentDescription = "返回")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val updatedSettings =
                                    settings.copy(
                                        systemPrompt = systemPrompt,
                                        chatTemplate = chatTemplate,
                                        minP = minP,
                                        temperature = temperature,
                                        contextSize = contextSize,
                                        nThreads = nThreads,
                                        useMmap = useMmap,
                                        useMlock = useMlock,
                                        nGpuLayers = nGpuLayers,
                                        enableCpuInference = enableCpuInference,
                                    )
                                if (settings != updatedSettings) {
                                    onUpdateGlobalSettings(updatedSettings)
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.global_chat_settings_applied),
                                        Toast.LENGTH_LONG,
                                    )
                                        .show()
                                }
                                onBackClicked()
                            },
                        ) {
                            Icon(FeatherIcons.Check, contentDescription = "保存全局设置")
                        }
                    },
                )
            },
        ) { paddingValues ->
            Column(
                modifier =
                    Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.global_chat_settings_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_prompt),
                    icon = FeatherIcons.Type,
                ) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = systemPrompt,
                        onValueChange = { systemPrompt = it },
                        label = { Text(stringResource(R.string.chat_settings_label_sys_prompt)) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions =
                            KeyboardOptions.Default.copy(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                        maxLines = 5,
                        trailingIcon = {
                            Row {
                                IconButton(onClick = { showSystemPromptsDialog = true }) {
                                    Icon(
                                        FeatherIcons.Search,
                                        contentDescription = "选择系统提示词",
                                    )
                                }
                                IconButton(onClick = { showAddSystemPromptDialog = true }) {
                                    Icon(FeatherIcons.Plus, contentDescription = "添加系统提示词")
                                }
                            }
                        },
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_sampling),
                    icon = FeatherIcons.Zap,
                ) {
                    SettingsSliderRow(
                        title = stringResource(R.string.chat_settings_label_minp),
                        value = minP,
                        valueRange = 0.0f..1.0f,
                        valueText = "%.2f".format(minP),
                        onValueChange = { minP = it },
                        description = stringResource(R.string.chat_settings_desc_minp),
                        steps = 100,
                    )
                    SettingsSliderRow(
                        title = stringResource(R.string.chat_settings_label_temp),
                        value = temperature,
                        valueRange = 0.0f..5.0f,
                        valueText = "%.1f".format(temperature),
                        onValueChange = { temperature = it },
                        description = stringResource(R.string.chat_settings_desc_temp),
                        steps = 50,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = contextSize.toString(),
                        onValueChange = {
                            contextSize =
                                if (it.isNotEmpty()) {
                                    it.toIntOrNull() ?: 0
                                } else {
                                    0
                                }
                        },
                        isError = contextSize == 0,
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            if (contextSize == 0) {
                                Text(stringResource(R.string.chat_settings_err_min_ctx_size))
                            } else {
                                Text(stringResource(R.string.chat_settings_title_num_tokens))
                            }
                        },
                        keyboardOptions =
                            KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Number,
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                    )
                    Text(
                        text = stringResource(R.string.chat_settings_desc_ctx_length),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.chat_settings_section_performance),
                    icon = FeatherIcons.Cpu,
                ) {
                    SettingsSliderRow(
                        title = "线程数",
                        value = nThreads.toFloat(),
                        valueRange = 0.0f..totalThreads.toFloat(),
                        valueText = "$nThreads",
                        onValueChange = { nThreads = it.toInt() },
                        description = stringResource(R.string.chat_settings_desc_n_threads),
                        steps = totalThreads,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GpuLayersSetting(
                        enableCpuInference = enableCpuInference,
                        onEnableCpuInferenceChange = { enableCpuInference = it },
                        nGpuLayers = nGpuLayers,
                        onNGpuLayersChange = { nGpuLayers = it },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsSwitchRow(
                        title = "使用 mmap",
                        checked = useMmap,
                        onCheckedChange = { useMmap = it },
                        description =
                            "禁用内存映射 (mmap)：可能减少页换出、在低内存设备上更流畅，但加载更慢，并可能导致大模型无法加载。",
                    )
                    SettingsSwitchRow(
                        title = "使用 mlock",
                        checked = useMlock,
                        onCheckedChange = { useMlock = it },
                        description = "将模型锁定在 RAM 中：速度更快，但占用更多内存，加载可能变慢。若系统不允许锁定大量内存，将自动回退为普通加载方式。",
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showSystemPromptsDialog) {
            SystemPromptsDialog(
                systemPrompts = systemPrompts,
                onPromptSelected = {
                    systemPrompt = it
                    showSystemPromptsDialog = false
                },
                onDeletePrompt = onDeleteSystemPrompt,
                onDismissRequest = { showSystemPromptsDialog = false },
            )
        }

        if (showAddSystemPromptDialog) {
            AddSystemPromptDialog(
                systemPrompt = systemPrompt,
                onAddSystemPrompt = onAddSystemPrompt,
                onDismissRequest = { showAddSystemPromptDialog = false },
            )
        }
    }
}

@Composable
private fun AddSystemPromptDialog(
    systemPrompt: String,
    onAddSystemPrompt: (String, String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var promptName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("保存系统提示词") },
        text = {
            Column {
                Text("请输入该系统提示词的名称：")
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = promptName,
                    onValueChange = { promptName = it },
                    placeholder = { Text("提示词名称") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (promptName.isNotBlank()) {
                        onAddSystemPrompt(promptName, systemPrompt)
                        onDismissRequest()
                    }
                },
            ) {
                Text("保存")
            }
        },
        dismissButton = { TextButton(onClick = onDismissRequest) { Text("取消") } },
    )
}

@Composable
private fun SystemPromptsDialog(
    systemPrompts: ImmutableList<SystemPrompt>,
    onPromptSelected: (String) -> Unit,
    onDeletePrompt: (Long) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("选择系统提示词") },
        text = {
            if (systemPrompts.isEmpty()) {
                Text("暂无已保存的系统提示词。")
            } else {
                LazyColumn {
                    items(systemPrompts) { prompt ->
                        ListItem(
                            headlineContent = { Text(prompt.name) },
                            supportingContent = { Text(prompt.body, maxLines = 1) },
                            trailingContent = {
                                IconButton(onClick = { onDeletePrompt(prompt.id) }) {
                                    Icon(FeatherIcons.Trash2, contentDescription = "删除提示词")
                                }
                            },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onPromptSelected(prompt.body) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismissRequest) { Text("关闭") } },
    )
}

@Composable
private fun GpuLayersSetting(
    enableCpuInference: Boolean,
    onEnableCpuInferenceChange: (Boolean) -> Unit,
    nGpuLayers: Int,
    onNGpuLayersChange: (Int) -> Unit,
) {
    var text by remember { mutableStateOf(nGpuLayers.toString()) }

    LaunchedEffect(nGpuLayers) {
        if (text.toIntOrNull() != nGpuLayers) {
            text = nGpuLayers.toString()
        }
    }

    SettingsSwitchRow(
        title = stringResource(R.string.chat_settings_label_enable_cpu_inference),
        description = stringResource(R.string.chat_settings_desc_enable_cpu_inference),
        checked = enableCpuInference,
        onCheckedChange = onEnableCpuInferenceChange,
    )

    if (!enableCpuInference) {
        Spacer(modifier = Modifier.height(16.dp))
        val parsed = text.toIntOrNull()
        val isError = text.isNotEmpty() && (parsed == null || parsed < -1)
        Text(
            text = stringResource(R.string.chat_settings_label_n_gpu_layers),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.chat_settings_desc_n_gpu_layers),
            style = MaterialTheme.typography.labelSmall,
        )
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = text,
            onValueChange = { input ->
                text = input
                val value = input.toIntOrNull()
                if (value != null && value >= -1) {
                    onNGpuLayersChange(value)
                }
            },
            isError = isError,
            label = {
                if (isError) {
                    Text(stringResource(R.string.chat_settings_err_n_gpu_layers))
                } else {
                    Text(stringResource(R.string.chat_settings_hint_n_gpu_layers))
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
        )
    }
}


@Composable
private fun ChatTemplateCard(
    chatTemplate: String,
    modelChatTemplate: String = "",
    onChatTemplateChange: (String) -> Unit,
) {
    val context = LocalContext.current
    var showViewer by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    // The template bundled inside the imported GGUF file is the default one. A chat template
    // that is empty, or identical to the model template, is therefore treated as "default".
    val effectiveModelTemplate = modelChatTemplate.trim()
    val isCustom =
        chatTemplate.isNotBlank() && chatTemplate.trim() != effectiveModelTemplate

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.chat_template_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text =
                    stringResource(
                        if (isCustom) R.string.chat_template_desc_custom
                        else R.string.chat_template_desc_default,
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (isCustom) {
                Text(
                    text =
                        stringResource(
                            R.string.chat_template_stats,
                            chatTemplate.lines().size,
                            chatTemplate.length,
                        ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isCustom || effectiveModelTemplate.isNotBlank()) {
                    TextButton(onClick = { showViewer = true }) {
                        Text(stringResource(R.string.chat_template_preview))
                    }
                }
                TextButton(onClick = { showEditor = true }) {
                    Text(stringResource(R.string.chat_template_edit))
                }
                if (isCustom) {
                    TextButton(
                        onClick = {
                            Toast.makeText(
                                    context,
                                    context.getString(R.string.chat_template_updated),
                                    Toast.LENGTH_SHORT,
                                )
                                .show()
                        },
                    ) {
                        Text(stringResource(R.string.chat_template_reset))
                    }
                }
            }
        }
    }

    if (showViewer) {
        AlertDialog(
            onDismissRequest = { showViewer = false },
            title = { Text(stringResource(R.string.chat_template_viewer_title)) },
            text = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text =
                            if (isCustom) chatTemplate
                            else effectiveModelTemplate.ifBlank { chatTemplate },
                        style =
                            MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showViewer = false }) {
                    Text(stringResource(R.string.dialog_ctx_usage_close))
                }
            },
        )
    }

    if (showEditor) {
        var draft by remember {
            mutableStateOf(
                if (isCustom) chatTemplate
                else effectiveModelTemplate.ifBlank { chatTemplate }
            )
        }
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(R.string.chat_template_editor_title)) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 320.dp),
                    textStyle =
                        MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    placeholder = { Text(stringResource(R.string.chat_template_editor_hint)) },
                    shape = RoundedCornerShape(12.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChatTemplateChange(draft)
                        showEditor = false
                        Toast.makeText(
                                context,
                                context.getString(R.string.chat_template_updated),
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    },
                ) {
                    Text(stringResource(R.string.dialog_edit_folder_button_text))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text(stringResource(R.string.dialog_neg_cancel))
                }
            },
        )
    }
}
