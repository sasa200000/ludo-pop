package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.OpponentType
import com.example.model.PlayerCount
import com.example.ui.components.NeoActionButton
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCircleIconButton
import com.example.ui.components.NeoSelectChip
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopWhite

@Composable
fun HomeScreen(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectPlayers: (PlayerCount) -> Unit,
    onSelectOpponent: (OpponentType) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleDisco: () -> Unit,
    onStartGame: () -> Unit,
    onResumeGame: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val scrollState = rememberScrollState()
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ludo_hero)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Subtle theme-reactive decorative background blobs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.primary.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
            drawCircle(
                color = palette.secondary.copy(alpha = if (palette.isDark) 0.14f else 0.08f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.05f, size.height * 0.85f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .padding(bottom = 96.dp) // Clearance for floating bottom nav bar
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Utility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(palette.primary, RoundedCornerShape(10.dp))
                            .border(1.5.dp, palette.border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "LUDO POP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            ),
                            color = palette.onPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(palette.secondary, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(palette.accent, CircleShape)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NeoCircleIconButton(
                        icon = if (state.stats.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        onClick = onToggleSound,
                        containerColor = if (state.stats.soundEnabled) palette.surface else palette.secondarySoft,
                        testTag = "home_sound_button"
                    )
                    NeoCircleIconButton(
                        icon = Icons.Rounded.HelpOutline,
                        contentDescription = stringResource(R.string.cd_rules),
                        onClick = onOpenRules,
                        containerColor = palette.primarySoft,
                        testTag = "home_rules_button"
                    )
                }
            }

            // Hero Art Card
            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                shadowOffset = 5.dp,
                contentPadding = PaddingValues(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = R.drawable.img_ludo_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.brand_title_persian),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp
                        ),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.secondary
                    )
                }
            }

            // Multi-Theme Switcher (Blue, Black, Yellow, Pink, Orange)
            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.label_theme),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.ink
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = state.stats.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) mode.swatchColor else palette.surfaceAlt,
                                border = BorderStroke(if (selected) 2.5.dp else 1.5.dp, palette.border),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("theme_${mode.id}"),
                                onClick = { onSelectTheme(mode) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(mode.swatchColor, CircleShape)
                                            .border(1.5.dp, if (mode == AppThemeMode.BLACK) PopWhite else PopBlack, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = if (mode == AppThemeMode.YELLOW) PopBlack else PopWhite,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = stringResource(mode.labelResId),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                                        ),
                                        color = if (selected) {
                                            if (mode == AppThemeMode.YELLOW) PopBlack else PopWhite
                                        } else {
                                            palette.ink
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Disco Light-Show 1s Toggle
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDisco() },
                containerColor = if (state.stats.discoModeEnabled) palette.secondarySoft else palette.surface,
                cornerRadius = 18.dp,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(palette.secondary, RoundedCornerShape(12.dp))
                                .border(1.5.dp, palette.border, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = palette.onSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.label_disco),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink
                            )
                            Text(
                                text = stringResource(R.string.desc_disco),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted
                            )
                        }
                    }
                    Switch(
                        checked = state.stats.discoModeEnabled,
                        onCheckedChange = { onToggleDisco() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PopWhite,
                            checkedTrackColor = palette.primary
                        ),
                        modifier = Modifier.testTag("disco_switch")
                    )
                }
            }

            // Compact Viral Stats Strip (including Snake high score!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBadge(Icons.Rounded.EmojiEvents, stringResource(R.string.stat_wins), state.stats.wins.toString(), palette.primary, Modifier.weight(1f))
                StatBadge(Icons.Rounded.LocalFireDepartment, stringResource(R.string.stat_streak), state.stats.bestStreak.toString(), palette.secondary, Modifier.weight(1f))
                StatBadge(Icons.Rounded.SportsEsports, stringResource(R.string.stat_snake_best), state.stats.snakeHighScore.toString(), palette.ink, Modifier.weight(1f))
            }

            // Game Setup Panel
            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OptionSection(stringResource(R.string.label_mode)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeoSelectChip(stringResource(R.string.mode_quick), state.config.mode == GameMode.QUICK, { onSelectMode(GameMode.QUICK) }, Modifier.weight(1f), palette.primary, palette.onPrimary, "chip_mode_quick")
                            NeoSelectChip(stringResource(R.string.mode_classic), state.config.mode == GameMode.CLASSIC, { onSelectMode(GameMode.CLASSIC) }, Modifier.weight(1f), palette.primary, palette.onPrimary, "chip_mode_classic")
                        }
                    }
                    OptionSection(stringResource(R.string.label_players)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeoSelectChip(stringResource(R.string.players_two), state.config.playerCount == PlayerCount.TWO, { onSelectPlayers(PlayerCount.TWO) }, Modifier.weight(1f), palette.secondary, palette.onSecondary, "chip_players_two")
                            NeoSelectChip(stringResource(R.string.players_four), state.config.playerCount == PlayerCount.FOUR, { onSelectPlayers(PlayerCount.FOUR) }, Modifier.weight(1f), palette.secondary, palette.onSecondary, "chip_players_four")
                        }
                    }
                    OptionSection(stringResource(R.string.label_opponent)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeoSelectChip(stringResource(R.string.opponent_ai), state.config.opponentType == OpponentType.BOT, { onSelectOpponent(OpponentType.BOT) }, Modifier.weight(1f), palette.accent, palette.onAccent, "chip_opponent_ai")
                            NeoSelectChip(stringResource(R.string.opponent_local), state.config.opponentType == OpponentType.LOCAL, { onSelectOpponent(OpponentType.LOCAL) }, Modifier.weight(1f), palette.accent, palette.onAccent, "chip_opponent_local")
                        }
                    }
                }
            }

            // Primary PLAY Button
            NeoActionButton(
                text = stringResource(R.string.btn_play),
                onClick = onStartGame,
                icon = Icons.Rounded.PlayArrow,
                height = 58.dp,
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "play_button"
            )

            if (state.hasActiveMatch) {
                NeoActionButton(
                    text = stringResource(R.string.btn_resume),
                    onClick = onResumeGame,
                    containerColor = palette.secondary,
                    contentColor = palette.onSecondary,
                    icon = Icons.Rounded.Restore,
                    height = 50.dp,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "resume_button"
                )
            }
        }
    }
}

@Composable
private fun OptionSection(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalPopPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkMuted
        )
        content()
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    Column(
        modifier = modifier
            .background(palette.surface, RoundedCornerShape(16.dp))
            .border(2.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            ),
            color = palette.ink
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkMuted,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
