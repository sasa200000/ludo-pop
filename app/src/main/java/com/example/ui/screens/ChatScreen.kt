package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LocalChatMessage
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCircleIconButton
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.OutfitFamily

/**
 * Friends Chat screen styled in the active theme.
 * Because Firebase setup was declined, this honestly discloses local-only persistence
 * (no simulated online strangers) and supports native Android Share Sheet invites to real friends.
 */
@Composable
fun ChatScreen(
    messages: List<LocalChatMessage>,
    onSendMessage: (String) -> Unit,
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var showEmojiPicker by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val inviteText = stringResource(R.string.chat_invite_text)
    val quickPrompts = listOf(
        stringResource(R.string.chat_quick_1),
        stringResource(R.string.chat_quick_2),
        stringResource(R.string.chat_quick_3),
        stringResource(R.string.chat_quick_4)
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun shareText(text: String) {
        val send = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(send, null))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .padding(bottom = 86.dp)
            .widthIn(max = 560.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.chat_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = palette.ink
                )
                Box(
                    modifier = Modifier
                        .background(palette.secondarySoft, RoundedCornerShape(10.dp))
                        .border(1.5.dp, palette.border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.chat_offline_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (messages.isNotEmpty()) {
                    NeoCircleIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.chat_cd_clear),
                        onClick = onClearMessages,
                        testTag = "chat_clear_button"
                    )
                }
                NeoCircleIconButton(
                    icon = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.chat_invite_friend),
                    onClick = { shareText(inviteText) },
                    containerColor = palette.primary,
                    iconTint = palette.onPrimary,
                    testTag = "chat_invite_button"
                )
            }
        }

        // Honest Firebase / Offline Status Notice
        NeoCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = palette.primarySoft,
            cornerRadius = 18.dp,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.chat_notice_title),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.chat_notice_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Message List
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(palette.surface, RoundedCornerShape(22.dp))
                .border(2.dp, palette.border, RoundedCornerShape(22.dp))
                .padding(12.dp)
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(palette.surfaceAlt, CircleShape)
                            .border(2.dp, palette.border, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.chat_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .background(palette.primary, RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp))
                                    .border(1.5.dp, palette.border, RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.onPrimary
                                )
                                if (msg.timeText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = msg.timeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OutfitFamily),
                                        color = palette.onPrimary.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { shareText(msg.text) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.chat_cd_share_msg),
                                    tint = palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick viral phrases strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickPrompts.forEach { phrase ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceAlt,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, palette.border),
                    onClick = { onSendMessage(phrase) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = phrase,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.ink,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Composer Row with full Emoji Picker + native keyboard emoji support
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            NeoCircleIconButton(
                icon = Icons.Rounded.EmojiEmotions,
                contentDescription = stringResource(R.string.cd_open_emoji_picker),
                onClick = { showEmojiPicker = true },
                containerColor = palette.primarySoft,
                iconTint = palette.primary,
                testTag = "chat_emoji_button"
            )
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.chat_input_hint),
                        color = palette.inkMuted,
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Default
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.border,
                    focusedTextColor = palette.ink,
                    unfocusedTextColor = palette.ink
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input")
            )
            NeoCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.Send,
                contentDescription = stringResource(R.string.chat_send),
                onClick = {
                    if (draft.isNotBlank()) {
                        onSendMessage(draft)
                        draft = ""
                    }
                },
                containerColor = palette.secondary,
                iconTint = palette.onSecondary,
                testTag = "chat_send_button"
            )
        }
    }

    if (showEmojiPicker) {
        EmojiPickerSheet(
            dismissOnSelect = false,
            onEmojiSelected = { emoji -> draft += emoji },
            onDismiss = { showEmojiPicker = false }
        )
    }
}
