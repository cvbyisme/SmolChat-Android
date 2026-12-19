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

package com.cvby.chat.ui.components

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import compose.icons.FeatherIcons
import compose.icons.feathericons.Calendar
import compose.icons.feathericons.Cpu
import compose.icons.feathericons.Plus
import compose.icons.feathericons.Trash
import compose.icons.feathericons.Type
import com.cvby.chat.R
import com.cvby.chat.data.LLMModel
import com.cvby.chat.ui.preview.dummyLLMModels
import com.cvby.chat.ui.screens.model_download.DownloadModelActivity
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.io.File

private enum class SortOrder {
    NAME,
    DATE_ADDED,
}

@Preview
@Composable
private fun PreviewSelectModelsList() {
    SelectModelsList(
        onDismissRequest = {},
        modelsList = dummyLLMModels.toImmutableList(),
        onModelListItemClick = {},
        onModelDeleteClick = {},
        showModelDeleteIcon = false,
    )
}

/**
 * Material 3 dialog that lets the user pick one of the locally available GGUF models.
 * Optionally supports deleting models and importing a new one.
 */
@Composable
fun SelectModelsList(
    onDismissRequest: () -> Unit,
    modelsList: ImmutableList<LLMModel>,
    onModelListItemClick: (LLMModel) -> Unit,
    onModelDeleteClick: (LLMModel) -> Unit,
    showModelDeleteIcon: Boolean = true,
) {
    val context = LocalContext.current
    var sortOrder by remember { mutableStateOf(SortOrder.NAME) }

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(bottom = 12.dp)) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = FeatherIcons.Cpu,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.chat_model_list_screen_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.chat_model_list_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = sortOrder == SortOrder.NAME,
                        onClick = { sortOrder = SortOrder.NAME },
                        label = { Text(stringResource(R.string.chat_model_list_sort_name)) },
                        leadingIcon = {
                            Icon(
                                imageVector = FeatherIcons.Type,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize),
                            )
                        },
                    )
                    FilterChip(
                        selected = sortOrder == SortOrder.DATE_ADDED,
                        onClick = { sortOrder = SortOrder.DATE_ADDED },
                        label = { Text(stringResource(R.string.chat_model_list_sort_date)) },
                        leadingIcon = {
                            Icon(
                                imageVector = FeatherIcons.Calendar,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize),
                            )
                        },
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (modelsList.isEmpty()) {
                    Text(
                        text = stringResource(R.string.chat_select_model),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        if (sortOrder == SortOrder.NAME) {
                            items(modelsList.sortedBy { it.name }, key = { it.id }) {
                                ModelListItem(
                                    model = it,
                                    onModelListItemClick = onModelListItemClick,
                                    onModelDeleteClick = onModelDeleteClick,
                                    showModelDeleteIcon = showModelDeleteIcon,
                                )
                            }
                        } else {
                            items(modelsList.reversed(), key = { it.id }) {
                                ModelListItem(
                                    model = it,
                                    onModelListItemClick = onModelListItemClick,
                                    onModelDeleteClick = onModelDeleteClick,
                                    showModelDeleteIcon = showModelDeleteIcon,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                FilledTonalButton(
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 12.dp),
                    onClick = {
                        Intent(context, DownloadModelActivity::class.java).also {
                            it.putExtra("openChatScreen", false)
                            context.startActivity(it)
                        }
                    },
                ) {
                    Icon(
                        imageVector = FeatherIcons.Plus,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.chat_model_list_add_model),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelListItem(
    model: LLMModel,
    onModelListItemClick: (LLMModel) -> Unit,
    onModelDeleteClick: (LLMModel) -> Unit,
    showModelDeleteIcon: Boolean,
) {
    val context = LocalContext.current
    ListItem(
        headlineContent = {
            Text(
                text = model.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = "%.1f GB".format(File(model.path).length() / (1e+9)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingContent = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = FeatherIcons.Cpu,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        trailingContent = {
            if (showModelDeleteIcon) {
                IconButton(
                    onClick = {
                        createAlertDialog(
                            dialogTitle = context.getString(R.string.dialog_title_delete_chat),
                            dialogText =
                                context
                                    .getString(R.string.dialog_text_delete_chat)
                                    .format(model.name),
                            dialogPositiveButtonText =
                                context.getString(R.string.dialog_pos_delete),
                            dialogNegativeButtonText =
                                context.getString(R.string.dialog_neg_cancel),
                            onPositiveButtonClick = { onModelDeleteClick(model) },
                            onNegativeButtonClick = {},
                        )
                    }
                ) {
                    Icon(
                        imageVector = FeatherIcons.Trash,
                        contentDescription = stringResource(R.string.dialog_pos_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier =
            Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onModelListItemClick(model) },
    )
}
