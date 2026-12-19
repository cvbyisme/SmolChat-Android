package com.cvby.chat.ui.screens.chat.messages

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Cpu
import com.cvby.chat.R
import com.cvby.chat.data.ChatMessage
import com.cvby.chat.ui.screens.chat.ChatScreenUIEvent
import com.cvby.chat.ui.screens.chat.MessageSegment
import com.cvby.chat.ui.screens.chat.dialogs.showCodeSnippetsListDialog
import com.cvby.chat.ui.screens.chat.stripThinkingForClipboard
import kotlinx.collections.immutable.ImmutableList

@Composable
fun ColumnScope.MessagesList(
    messages: ImmutableList<ChatMessage>,
    isGeneratingResponse: Boolean,
    renderedPartialResponse: List<MessageSegment>?,
    chatId: Long,
    responseGenerationsSpeed: Float? = null,
    responseGenerationTimeSecs: Int? = null,
    timeToFirstTokenSecs: Float? = null,
    onEvent: (ChatScreenUIEvent) -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val lastUserMessageIndex = messages.indexOfLast { it.isUserMessage }
    val reversedMessages = remember(messages) { messages.reversed() }

    // Scroll to the bottom when the number of messages changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    // Auto-scroll during generation only if the user is already at the bottom
    LaunchedEffect(renderedPartialResponse) {
        if (isGeneratingResponse && !listState.isScrollInProgress) {
            if (listState.firstVisibleItemIndex <= 1) {
                listState.scrollToItem(0)
            }
        }
    }

    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize().weight(1f),
    ) {
        if (isGeneratingResponse) {
            item(key = "generating_response") {
                if (renderedPartialResponse != null) {
                    MessageListItem(
                        ChatMessage(renderedSegments = renderedPartialResponse),
                        responseGenerationSpeed = null,
                        responseGenerationTimeSecs = null,
                        timeToFirstTokenSecs = null,
                        false,
                        {},
                        {},
                        onMessageEdited = {
                            // Not applicable as allowEditing is set to False
                        },
                        allowEditing = false,
                        onCodeSnippetCopyClicked = {
                            // Not applicable as partial messages (may) not have code snippets
                        },
                    )
                } else {
                    TypingIndicator()
                }
            }
        }
        itemsIndexed(reversedMessages, key = { _, message -> message.id }) { i, chatMessage ->
            val originalIndex = messages.size - 1 - i
            MessageListItem(
                chatMessage,
                responseGenerationSpeed =
                    if (originalIndex == messages.size - 1) responseGenerationsSpeed else null,
                responseGenerationTimeSecs =
                    if (originalIndex == messages.size - 1) responseGenerationTimeSecs else null,
                timeToFirstTokenSecs =
                    if (originalIndex == messages.size - 1) timeToFirstTokenSecs else null,
                chatMessage.isUserMessage,
                onCopyClicked = {
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val plain =
                        if (chatMessage.isUserMessage) {
                            chatMessage.message
                        } else {
                            chatMessage.message.stripThinkingForClipboard()
                        }
                    val clip = ClipData.newPlainText("已复制消息", plain)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(
                        context,
                        context.getString(R.string.chat_message_copied),
                        Toast.LENGTH_SHORT,
                    )
                        .show()
                },
                onShareClicked = {
                    val plain =
                        if (chatMessage.isUserMessage) {
                            chatMessage.message
                        } else {
                            chatMessage.message.stripThinkingForClipboard()
                        }
                    context.startActivity(
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, plain)
                        }
                    )
                },
                onMessageEdited = { newMessage ->
                    onEvent(
                        ChatScreenUIEvent.ChatEvents.OnMessageEdited(
                            chatId,
                            chatMessage,
                            messages.last(),
                            newMessage,
                        )
                    )
                },
                // allow editing the message only if it is the last message in the list
                allowEditing = (originalIndex == lastUserMessageIndex),
                onCodeSnippetCopyClicked = {
                    showCodeSnippetsListDialog(it)
                },
            )
        }
    }
}

/** A subtle three-dot typing indicator displayed while the first token is being produced. */
@Composable
private fun TypingIndicator() {
    val transition = rememberInfiniteTransition(label = "typing_indicator")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            modifier = Modifier.size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.material3.Icon(
                    imageVector = FeatherIcons.Cpu,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) { index ->
                    val alpha =
                        transition.animateFloat(
                            initialValue = 0.25f,
                            targetValue = 1f,
                            animationSpec =
                                infiniteRepeatable(
                                    animation = tween(durationMillis = 700, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse,
                                ),
                            label = "typing_dot_$index",
                        )
                    Box(
                        modifier =
                            Modifier.size(6.dp)
                                .clip(CircleShape)
                                .alpha(alpha.value)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
            }
        }
    }
}
