package com.cvby.chat.ui.screens.chat.messages

import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Cpu
import com.cvby.chat.R
import com.cvby.chat.data.Appearance
import com.cvby.chat.data.ChatMessage
import com.cvby.chat.ui.screens.chat.MessageSegment
import com.cvby.chat.ui.screens.chat.dialogs.createChatMessageOptionsDialog

data class ChatMessageProperties(
    val codeSnippets: List<String>,
)

fun buildMessageProperties(message: String): ChatMessageProperties {
    val codeSnippetPattern = Regex("""```(?:[a-zA-Z0-9+#-]*\n)?([\s\S]*?)```""")
    val codeSnippets = codeSnippetPattern.findAll(message).map { it.groupValues[1].trim() }.toList()
    return ChatMessageProperties(codeSnippets)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyItemScope.MessageListItem(
    message: ChatMessage,
    responseGenerationSpeed: Float?,
    responseGenerationTimeSecs: Int?,
    timeToFirstTokenSecs: Float? = null,
    isUserMessage: Boolean,
    onCopyClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onCodeSnippetCopyClicked: (List<String>) -> Unit,
    onMessageEdited: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowEditing: Boolean,
) {
    var isEditing by rememberSaveable { mutableStateOf(false) }
    if (isUserMessage) {
        UserMessageListItem(
            message,
            isEditing,
            allowEditing,
            onCopyClicked,
            onShareClicked,
            onMessageEdited,
        )
    } else {
        LLMMessageListItem(
            modifier,
            message,
            onCopyClicked,
            onShareClicked,
            onCodeSnippetCopyClicked,
            responseGenerationSpeed,
            responseGenerationTimeSecs,
            timeToFirstTokenSecs,
        )
    }
}

@Composable
private fun LazyItemScope.UserMessageListItem(
    message: ChatMessage,
    isEditing: Boolean,
    allowEditing: Boolean,
    onCopyClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onMessageEdited: (String) -> Unit,
) {
    var currentIsEditing by rememberSaveable { mutableStateOf(isEditing) }
    var draft by rememberSaveable { mutableStateOf(message.message) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.End,
    ) {
        if (currentIsEditing) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.widthIn(max = 320.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        currentIsEditing = false
                        draft = message.message
                    },
                ) {
                    Text(stringResource(R.string.dialog_neg_cancel))
                }
                TextButton(
                    onClick = {
                        currentIsEditing = false
                        onMessageEdited(draft)
                    },
                ) {
                    Text(stringResource(R.string.edit_chat_message_done))
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                modifier = Modifier.widthIn(max = 300.dp),
            ) {
                ChatMessageText(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    textColor = MaterialTheme.colorScheme.onPrimaryContainer.toArgb(),
                    textSize = 16f,
                    message = message.renderedMessage,
                    onLongClick = {
                        createChatMessageOptionsDialog(
                            showEditOption = allowEditing,
                            onEditClick = {
                                draft = message.message
                                currentIsEditing = true
                            },
                            onCopyClick = { onCopyClicked() },
                            onShareClick = { onShareClicked() },
                            showCopyCodeSnippetOption = false,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun LazyItemScope.LLMMessageListItem(
    modifier: Modifier,
    message: ChatMessage,
    onCopyClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onCodeSnippetCopyClicked: (List<String>) -> Unit,
    responseGenerationSpeed: Float?,
    responseGenerationTimeSecs: Int?,
    timeToFirstTokenSecs: Float? = null,
) {
    val onLongClickOption = {
        val messageProperties = buildMessageProperties(message.message)
        createChatMessageOptionsDialog(
            showEditOption = false,
            onEditClick = {
                /** Not applicable as showEditOption is set to false * */
            },
            onCopyClick = { onCopyClicked() },
            onShareClick = { onShareClicked() },
            onCodeSnippetCopyClick = {
                onCodeSnippetCopyClicked(messageProperties.codeSnippets)
            },
            showCopyCodeSnippetOption = messageProperties.codeSnippets.isNotEmpty(),
        )
    }
    val segments =
        message.renderedSegments.ifEmpty {
            listOf(MessageSegment.TextSegment(message.renderedMessage))
        }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        val assistantAvatar = Appearance.settings.assistantAvatar.trim()
        val assistantAvatarImage = Appearance.settings.assistantAvatarImage
        val assistantName = Appearance.settings.assistantName.trim()
        if (Appearance.settings.showAvatar) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(28.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val avatarBitmap =
                        if (assistantAvatarImage != null) {
                            remember(assistantAvatarImage) {
                                BitmapFactory.decodeFile(assistantAvatarImage)?.asImageBitmap()
                            }
                        } else {
                            null
                        }
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (assistantAvatar.isNotEmpty()) {
                        Text(
                            text = assistantAvatar,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Icon(
                            imageVector = FeatherIcons.Cpu,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.widthIn(max = 340.dp)) {
            if (assistantName.isNotEmpty()) {
                Text(
                    text = assistantName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                )
            }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
            modifier = Modifier.widthIn(max = 340.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                segments.forEach { segment ->
                    when (segment) {
                        is MessageSegment.TextSegment -> {
                            ChatMessageText(
                                modifier =
                                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                textColor = MaterialTheme.colorScheme.onSurface.toArgb(),
                                textSize = 16f,
                                message = segment.spanned,
                                onLongClick = onLongClickOption,
                            )
                        }

                        is MessageSegment.CodeSegment -> {
                            CodeBlockMessageText(
                                segment = segment,
                                onLongClick = onLongClickOption,
                            )
                        }
                    }
                }
            }
        }
        }
    }
    val hasStats =
        Appearance.settings.showStats &&
            (responseGenerationSpeed != null ||
            responseGenerationTimeSecs != null ||
                (timeToFirstTokenSecs ?: 0f) > 0f)
    if (hasStats) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(
                        start = if (Appearance.settings.showAvatar) 48.dp else 12.dp,
                        top = 2.dp,
                        bottom = 4.dp,
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            responseGenerationSpeed?.let {
                Text(
                    text = "%.2f tok/s".format(it),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            timeToFirstTokenSecs?.let { ttft ->
                if (ttft > 0f) {
                    Text(
                        text = "首字 %.2f s".format(ttft),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            responseGenerationTimeSecs?.let { timeSecs ->
                Text(
                    text = "$timeSecs s",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
