package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.PlayerFaction
import com.example.model.PlayerState
import com.example.model.ReactionBubble
import com.example.model.TurnPhase
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.InteractiveDice
import com.example.ui.components.LudoBoardCanvas
import com.example.ui.components.NeoActionButton
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCircleIconButton
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopCanvas
import com.example.ui.theme.PopGold
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopOrangeSoft
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopPinkSoft
import com.example.ui.theme.PopWhite
import com.example.ui.theme.PopYellow
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onDiceClick: () -> Unit,
    onTokenTapped: (PlayerFaction, Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleDisco: () -> Unit,
    onOpenRules: () -> Unit,
    onSendReaction: (String) -> Unit,
    onRematch: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val palette = LocalPopPalette.current
    var showEmojiPicker by remember { mutableStateOf(false) }

    val activePlayer = state.activePlayer
    val activeFaction = activePlayer?.faction
    val isHumanTurnToRoll = state.turnPhase == TurnPhase.ROLL_DICE && activePlayer != null && !activePlayer.isBot
    val isHumanTurnToSelect = state.turnPhase == TurnPhase.SELECT_TOKEN && activePlayer != null && !activePlayer.isBot

    val topPlayers = remember(state.players) {
        listOf(PlayerFaction.WHITE, PlayerFaction.PINK).mapNotNull { f ->
            state.players.firstOrNull { it.faction == f }
        }
    }
    val bottomPlayers = remember(state.players) {
        listOf(PlayerFaction.ORANGE, PlayerFaction.BLACK).mapNotNull { f ->
            state.players.firstOrNull { it.faction == f }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NeoCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                    testTag = "game_back_button"
                )

                Row(
                    modifier = Modifier
                        .background(PopBlack, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (state.config.mode == GameMode.QUICK) {
                            stringResource(R.string.mode_quick)
                        } else {
                            stringResource(R.string.mode_classic)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = PopWhite
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(PopOrange, CircleShape)
                    )
                    Text(
                        text = "#${state.turnCount}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = OutfitFamily),
                        color = PopPink
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    NeoCircleIconButton(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_disco_toggle),
                        onClick = onToggleDisco,
                        containerColor = if (state.stats.discoModeEnabled) PopYellow else palette.surface,
                        iconTint = if (state.stats.discoModeEnabled) PopBlack else palette.ink,
                        testTag = "game_disco_button"
                    )
                    NeoCircleIconButton(
                        icon = if (state.stats.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        onClick = onToggleSound,
                        containerColor = if (state.stats.soundEnabled) palette.surface else palette.secondarySoft,
                        testTag = "game_sound_button"
                    )
                    NeoCircleIconButton(
                        icon = Icons.Rounded.HelpOutline,
                        contentDescription = stringResource(R.string.cd_rules),
                        onClick = onOpenRules,
                        containerColor = palette.primarySoft,
                        testTag = "game_rules_button"
                    )
                }
            }

            // Top Player Badges aligned with Top-Left (White) & Top-Right (Pink) yards
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    topPlayers.forEach { player ->
                        val bubble = state.reactionBubbles.lastOrNull { it.faction == player.faction }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            PlayerStatusPill(
                                player = player,
                                isActive = activeFaction == player.faction && state.turnPhase != TurnPhase.GAME_OVER,
                                reaction = bubble,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Center Responsive 15x15 Ludo Board
            LudoBoardCanvas(
                players = state.players,
                activeFaction = if (state.turnPhase != TurnPhase.GAME_OVER) activeFaction else null,
                legalTokenIds = state.legalTokenIds,
                isHumanTurnToSelect = isHumanTurnToSelect,
                movingTokenKey = state.movingTokenKey,
                movingGridPos = state.movingGridPos,
                activePopup = state.activePopup,
                activeBurst = state.activeBurst,
                screenShakeTick = state.screenShakeTick,
                discoModeEnabled = state.stats.discoModeEnabled,
                onTokenTapped = onTokenTapped,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Bottom Player Badges aligned with Bottom-Left (Orange) & Bottom-Right (Black) yards
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bottomPlayers.forEach { player ->
                        val bubble = state.reactionBubbles.lastOrNull { it.faction == player.faction }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            PlayerStatusPill(
                                player = player,
                                isActive = activeFaction == player.faction && state.turnPhase != TurnPhase.GAME_OVER,
                                reaction = bubble,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tactile Bottom Dice Control Deck
            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = activeFaction?.softSurface ?: PopWhite,
                cornerRadius = 22.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (activePlayer != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(activePlayer.faction.primary, CircleShape)
                                        .border(1.5.dp, PopBlack, CircleShape)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.prompt_turn_of,
                                        stringResource(activePlayer.faction.nameResId)
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = PopBlack
                                )
                            }
                        }

                        Text(
                            text = stringResource(state.prompt.resId),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isHumanTurnToRoll) PopOrange else PopBlack.copy(alpha = 0.8f)
                        )

                        // Quick viral reaction emojis + full Emoji Picker button
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("🔥", "😂", "👑").forEach { emoji ->
                                val cd = stringResource(R.string.cd_reaction, emoji)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(PopWhite)
                                        .border(1.5.dp, PopBlack, CircleShape)
                                        .semantics { contentDescription = cd }
                                        .clickable { onSendReaction(emoji) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 16.sp)
                                }
                            }
                            val pickerCd = stringResource(R.string.cd_open_emoji_picker)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                                    .border(1.5.dp, PopBlack, CircleShape)
                                    .testTag("game_emoji_picker_button")
                                    .semantics { contentDescription = pickerCd }
                                    .clickable { showEmojiPicker = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEmotions,
                                    contentDescription = null,
                                    tint = palette.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    InteractiveDice(
                        value = state.displayDiceValue,
                        spinTick = state.diceSpinTick,
                        isRolling = state.turnPhase == TurnPhase.ROLLING,
                        isReadyToRoll = isHumanTurnToRoll,
                        accentColor = activeFaction?.primary ?: PopOrange,
                        pipColor = if (activeFaction == PlayerFaction.PINK) PopPink else PopBlack,
                        onClick = onDiceClick
                    )
                }
            }
        }

        // Full-Screen Victory Celebration Overlay
        AnimatedVisibility(
            visible = state.turnPhase == TurnPhase.GAME_OVER && state.winnerFaction != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut()
        ) {
            state.winnerFaction?.let { winner ->
                val winnerStats = state.players.firstOrNull { it.faction == winner }
                VictoryOverlay(
                    winner = winner,
                    turns = state.turnCount,
                    sixes = winnerStats?.sixesRolled ?: 0,
                    captures = winnerStats?.captures ?: 0,
                    bestStreak = state.stats.bestStreak,
                    onRematch = onRematch,
                    onGoHome = onGoHome
                )
            }
        }

        if (showEmojiPicker) {
            EmojiPickerSheet(
                dismissOnSelect = true,
                onEmojiSelected = { emoji -> onSendReaction(emoji) },
                onDismiss = { showEmojiPicker = false }
            )
        }
    }
}

@Composable
private fun PlayerStatusPill(
    player: PlayerState,
    isActive: Boolean,
    reaction: ReactionBubble?,
    modifier: Modifier = Modifier
) {
    val faction = player.faction
    val shape = RoundedCornerShape(14.dp)
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isActive) faction.primary else PopWhite, shape)
                .border(if (isActive) 2.5.dp else 1.5.dp, PopBlack, shape)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            if (isActive) PopWhite else faction.primary,
                            CircleShape
                        )
                        .border(1.5.dp, PopBlack, CircleShape)
                )
                Column {
                    Text(
                        text = stringResource(faction.nameResId),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = if (isActive) faction.onPrimary else PopBlack,
                        maxLines = 1
                    )
                    Text(
                        text = if (player.isBot) stringResource(R.string.tag_bot) else stringResource(R.string.tag_you),
                        style = MaterialTheme.typography.labelSmall,
                        color = (if (isActive) faction.onPrimary else PopBlack).copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }

            // Finished crown progress pips
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                player.tokens.forEach { token ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(
                                color = if (token.isFinished) PopGold else Color.Transparent,
                                shape = CircleShape
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isActive) faction.onPrimary else PopBlack,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Animated floating emoji reaction bubble
        androidx.compose.animation.AnimatedVisibility(
            visible = reaction != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 6.dp)
        ) {
            if (reaction != null) {
                Box(
                    modifier = Modifier
                        .background(PopWhite, CircleShape)
                        .border(1.5.dp, PopBlack, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(text = reaction.emoji, fontSize = 18.sp)
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val sway: Float
)

@Composable
private fun VictoryOverlay(
    winner: PlayerFaction,
    turns: Int,
    sixes: Int,
    captures: Int,
    bestStreak: Int,
    onRematch: () -> Unit,
    onGoHome: () -> Unit
) {
    val context = LocalContext.current
    val winnerName = stringResource(winner.nameResId)
    val shareText = stringResource(R.string.share_message, winnerName, captures, bestStreak)

    val confetti = remember {
        val colors = listOf(PopOrange, PopPink, PopBlack, PopWhite, PopGold)
        List(44) { idx ->
            val rnd = Random(idx * 97 + 13)
            ConfettiPiece(
                xFraction = rnd.nextFloat(),
                speed = 0.35f + rnd.nextFloat() * 0.55f,
                phase = rnd.nextFloat(),
                sizeDp = 6f + rnd.nextFloat() * 7f,
                color = colors[idx % colors.size],
                sway = 14f + rnd.nextFloat() * 24f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_tick"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PopBlack.copy(alpha = 0.62f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        // Animated confetti shower
        Canvas(modifier = Modifier.fillMaxSize()) {
            confetti.forEach { piece ->
                val yProg = (piece.phase + tick * piece.speed) % 1f
                val px = piece.xFraction * size.width + sin(yProg * 12f + piece.phase * 6f) * piece.sway
                val py = yProg * (size.height + 60f) - 30f
                rotate(degrees = (yProg * 540f), pivot = Offset(px, py)) {
                    drawRect(
                        color = piece.color,
                        topLeft = Offset(px - piece.sizeDp, py - piece.sizeDp * 0.6f),
                        size = androidx.compose.ui.geometry.Size(piece.sizeDp * 2f, piece.sizeDp * 1.2f)
                    )
                }
            }
        }

        NeoCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp),
            containerColor = PopWhite,
            cornerRadius = 28.dp,
            shadowOffset = 6.dp,
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(winner.primary, CircleShape)
                        .border(3.dp, PopBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (winner == PlayerFaction.WHITE) PopOrange else PopGold,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.victory_title),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                    color = PopBlack,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.victory_subtitle, winnerName),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (winner == PlayerFaction.WHITE) PopBlack else winner.primary,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VictoryStatBox(stringResource(R.string.victory_stat_turns), turns.toString(), Modifier.weight(1f))
                    VictoryStatBox(stringResource(R.string.victory_stat_sixes), sixes.toString(), Modifier.weight(1f))
                    VictoryStatBox(stringResource(R.string.victory_stat_captures), captures.toString(), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(2.dp))

                NeoActionButton(
                    text = stringResource(R.string.btn_rematch),
                    onClick = onRematch,
                    containerColor = PopOrange,
                    contentColor = PopWhite,
                    icon = Icons.Rounded.Refresh,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "rematch_button"
                )
                NeoActionButton(
                    text = stringResource(R.string.btn_share),
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    },
                    containerColor = PopPink,
                    contentColor = PopWhite,
                    icon = Icons.Rounded.Share,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_button"
                )
                NeoActionButton(
                    text = stringResource(R.string.btn_back_home),
                    onClick = onGoHome,
                    containerColor = PopBlack,
                    contentColor = PopWhite,
                    icon = Icons.Rounded.Home,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "victory_home_button"
                )
            }
        }
    }
}

@Composable
private fun VictoryStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PopCanvas, RoundedCornerShape(14.dp))
            .border(1.5.dp, PopBlack, RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Black
            ),
            color = PopBlack
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PopBlack.copy(alpha = 0.72f),
            maxLines = 1
        )
    }
}
