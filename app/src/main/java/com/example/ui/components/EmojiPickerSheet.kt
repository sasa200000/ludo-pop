package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalPopPalette

private data class EmojiCategory(
    val titleRes: Int,
    val icon: String,
    val emojis: List<String>
)

private val EMOJI_CATEGORIES = listOf(
    EmojiCategory(
        titleRes = R.string.emoji_cat_smileys,
        icon = "😀",
        emojis = listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
            "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
            "😘", "😋", "😛", "😜", "🤪", "😝", "🤑", "🤗",
            "🤭", "🤫", "🤔", "🫡", "🤐", "🤨", "😐", "😏",
            "😒", "🙄", "😬", "😌", "😴", "🤤", "🤢", "🤧",
            "🥵", "🥶", "🥴", "😵", "🤯", "🤠", "🥳", "😎",
            "🤓", "🧐", "😕", "😮", "😲", "😳", "🥺", "😭",
            "😱", "😖", "😫", "😤", "😡", "🤬", "😈", "💀",
            "👻", "🤡", "🤖", "👽", "🙈", "🙉", "🙊"
        )
    ),
    EmojiCategory(
        titleRes = R.string.emoji_cat_games,
        icon = "🎲",
        emojis = listOf(
            "🎲", "👑", "🏆", "🥇", "🥈", "🥉", "🏅", "🎖️",
            "🎮", "🕹️", "🎯", "♟️", "🃏", "🀄", "🎴", "🧩",
            "🐍", "🪜", "🚀", "⚡", "💥", "🔥", "💣", "⚔️",
            "🛡️", "💎", "💰", "🪙", "🎰", "🎪", "🎭", "🎨",
            "🎬", "🎤", "🎧", "🎵", "🎶", "⚽", "🏀", "🏎️"
        )
    ),
    EmojiCategory(
        titleRes = R.string.emoji_cat_hearts,
        icon = "❤️",
        emojis = listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
            "🩷", "🩵", "🤎", "❤️‍🔥", "💔", "💕", "💞", "💓",
            "💗", "💖", "💘", "💝", "💯", "✨", "🌟", "⭐",
            "💫", "🌈", "☀️", "🌙", "❄️", "💧", "🍀", "🌹",
            "🌸", "🌺", "🌻", "🦋", "🦚", "🐯", "🦁", "🦄"
        )
    ),
    EmojiCategory(
        titleRes = R.string.emoji_cat_hands,
        icon = "👍",
        emojis = listOf(
            "👍", "👎", "👌", "🤌", "🤏", "✌️", "🤞", "🫰",
            "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️",
            "👋", "🤚", "🖐️", "✋", "👏", "🙌", "🫶", "👐",
            "🤲", "🤝", "🙏", "💪", "🦾", "👀", "👁️", "🧠",
            "🇮🇷", "🏁", "🚩", "🏳️", "✅", "❌", "⚠️", "🔔"
        )
    ),
    EmojiCategory(
        titleRes = R.string.emoji_cat_party,
        icon = "🎉",
        emojis = listOf(
            "🎉", "🎊", "🎈", "🎁", "🎂", "🍰", "🧁", "🍭",
            "🍬", "🍫", "🍿", "🍕", "🍔", "🍟", "🌮", "🍣",
            "🍩", "🍪", "🍓", "🍉", "🍒", "🍋", "☕", "🧋",
            "🥤", "🥂", "🍾", "🪩", "🎇", "🎆", "🎄", "🎃"
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiPickerSheet(
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    dismissOnSelect: Boolean = true
) {
    val palette = LocalPopPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCatIdx by remember { mutableIntStateOf(0) }
    var customEmojiInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.emoji_picker_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = palette.ink
                )
                NeoCircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.btn_cancel),
                    onClick = onDismiss
                )
            }

            // Custom Emoji / Keyboard Input Row (supports literally every Unicode emoji!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customEmojiInput,
                    onValueChange = { customEmojiInput = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.emoji_custom_hint),
                            color = palette.inkMuted,
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceAlt,
                        unfocusedContainerColor = palette.surfaceAlt,
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.border,
                        focusedTextColor = palette.ink,
                        unfocusedTextColor = palette.ink
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_emoji_input")
                )
                NeoCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.chat_send),
                    onClick = {
                        val trimmed = customEmojiInput.trim()
                        if (trimmed.isNotEmpty()) {
                            onEmojiSelected(trimmed)
                            customEmojiInput = ""
                            if (dismissOnSelect) onDismiss()
                        }
                    },
                    containerColor = palette.primary,
                    iconTint = palette.onPrimary,
                    testTag = "custom_emoji_send"
                )
            }

            // Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EMOJI_CATEGORIES.forEachIndexed { idx, cat ->
                    val selected = selectedCatIdx == idx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.primary else palette.surfaceAlt,
                        border = BorderStroke(if (selected) 2.dp else 1.5.dp, palette.border),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("emoji_tab_$idx"),
                        onClick = { selectedCatIdx = idx }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = cat.icon, fontSize = 16.sp, fontFamily = FontFamily.Default)
                            Text(
                                text = stringResource(cat.titleRes),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                                ),
                                color = if (selected) palette.onPrimary else palette.ink,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Emoji Grid (48dp touch target per emoji!)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(palette.surfaceAlt, RoundedCornerShape(18.dp)),
                contentPadding = PaddingValues(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(EMOJI_CATEGORIES[selectedCatIdx].emojis) { emoji ->
                    val cd = stringResource(R.string.cd_reaction, emoji)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .semantics { contentDescription = cd }
                            .clickable(
                                indication = ripple(bounded = true),
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            ) {
                                onEmojiSelected(emoji)
                                if (dismissOnSelect) onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 26.sp,
                            fontFamily = FontFamily.Default
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
