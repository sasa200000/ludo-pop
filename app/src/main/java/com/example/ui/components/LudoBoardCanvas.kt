package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LudoBoardCoords
import com.example.model.BurstEffect
import com.example.model.FloatingPopup
import com.example.model.PlayerFaction
import com.example.model.PlayerState
import com.example.model.Token
import com.example.ui.theme.DiscoColors
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopGold
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopWhite
import com.example.ui.theme.PopWhiteTrack
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class DrawableToken(
    val token: Token,
    val gridX: Float,
    val gridY: Float,
    val isLegal: Boolean,
    val isMoving: Boolean,
    val stackSize: Int,
    val stackIndex: Int
)

@Composable
fun LudoBoardCanvas(
    players: List<PlayerState>,
    activeFaction: PlayerFaction?,
    legalTokenIds: Set<Int>,
    isHumanTurnToSelect: Boolean,
    movingTokenKey: String?,
    movingGridPos: Pair<Float, Float>?,
    activePopup: FloatingPopup?,
    activeBurst: BurstEffect?,
    screenShakeTick: Int,
    discoModeEnabled: Boolean = true,
    onTokenTapped: (PlayerFaction, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val activeFactions = remember(players) { players.map { it.faction }.toSet() }

    // Disco light-show ticker changing pawn colors every 1 second (1000ms)
    var discoTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(discoModeEnabled) {
        if (discoModeEnabled) {
            while (true) {
                delay(1000L)
                discoTick++
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "board_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_value"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(screenShakeTick) {
        if (screenShakeTick > 0) {
            val sequence = listOf(-10f, 10f, -7f, 7f, -4f, 0f)
            sequence.forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 36))
            }
        }
    }

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(activeBurst?.id) {
        if (activeBurst != null) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(durationMillis = 560, easing = LinearEasing))
        }
    }

    val popupProgress = remember { Animatable(0f) }
    LaunchedEffect(activePopup?.id) {
        if (activePopup != null) {
            popupProgress.snapTo(0f)
            popupProgress.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    // Group stationary tokens on identical coordinates to offset stacks cleanly
    val drawableTokens = remember(players, activeFaction, legalTokenIds, isHumanTurnToSelect, movingTokenKey, movingGridPos) {
        val grouped = mutableMapOf<Pair<Int, Int>, MutableList<Pair<Token, Pair<Float, Float>>>>()
        val movingList = mutableListOf<DrawableToken>()

        players.forEach { player ->
            player.tokens.forEach { token ->
                val key = "${token.faction.name}_${token.id}"
                val isLegal = isHumanTurnToSelect && token.faction == activeFaction && token.id in legalTokenIds
                if (key == movingTokenKey && movingGridPos != null) {
                    movingList.add(
                        DrawableToken(
                            token = token,
                            gridX = movingGridPos.first,
                            gridY = movingGridPos.second,
                            isLegal = false,
                            isMoving = true,
                            stackSize = 1,
                            stackIndex = 0
                        )
                    )
                } else {
                    val pos = LudoBoardCoords.tokenGridPosition(token.faction, token.id, token.step)
                    val bucket = (pos.first * 10).roundToInt() to (pos.second * 10).roundToInt()
                    grouped.getOrPut(bucket) { mutableListOf() }.add(token to pos)
                }
            }
        }

        val stationary = mutableListOf<DrawableToken>()
        grouped.values.forEach { group ->
            val count = group.size
            group.forEachIndexed { idx, (token, pos) ->
                val isLegal = isHumanTurnToSelect && token.faction == activeFaction && token.id in legalTokenIds
                val spread = when {
                    count <= 1 -> 0f to 0f
                    count == 2 -> (if (idx == 0) -0.18f else 0.18f) to 0f
                    count == 3 -> when (idx) {
                        0 -> 0f to -0.18f
                        1 -> -0.18f to 0.14f
                        else -> 0.18f to 0.14f
                    }
                    else -> {
                        val angle = (idx * 2 * PI / count).toFloat()
                        cos(angle) * 0.2f to sin(angle) * 0.2f
                    }
                }
                stationary.add(
                    DrawableToken(
                        token = token,
                        gridX = pos.first + spread.first,
                        gridY = pos.second + spread.second,
                        isLegal = isLegal,
                        isMoving = false,
                        stackSize = count,
                        stackIndex = idx
                    )
                )
            }
        }

        // Draw non-legal first, legal on top, moving highest so nothing hides clickable pieces
        stationary.sortedBy { if (it.isLegal) 1 else 0 } + movingList
    }

    val boardShape = RoundedCornerShape(20.dp)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
    ) {
        val boardPx = with(LocalDensity.current) { maxWidth.toPx() }
        val cellPx = boardPx / 15f

        // Neo-brutalist hard shadow under board
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 5.dp)
                .background(palette.shadow, boardShape)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(boardShape)
                .background(PopWhite, boardShape)
                .border(3.dp, palette.border, boardShape)
                .testTag("ludo_board")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(drawableTokens, isHumanTurnToSelect, activeFaction) {
                        detectTapGestures { tapOffset ->
                            if (!isHumanTurnToSelect || activeFaction == null) return@detectTapGestures
                            val tapGx = tapOffset.x / (size.width / 15f)
                            val tapGy = tapOffset.y / (size.height / 15f)
                            val hit = drawableTokens
                                .filter { it.isLegal && it.token.faction == activeFaction }
                                .minByOrNull { hypot(it.gridX - tapGx, it.gridY - tapGy) }
                            if (hit != null && hypot(hit.gridX - tapGx, hit.gridY - tapGy) <= 1.25f) {
                                onTokenTapped(hit.token.faction, hit.token.id)
                            }
                        }
                    }
            ) {
                val cell = size.width / 15f

                // 1. Crisp white base
                drawRect(color = PopWhite)

                // 2. Draw 4 corner home yards
                drawCornerYard(
                    faction = PlayerFaction.WHITE,
                    originCol = 0,
                    originRow = 0,
                    cell = cell,
                    isActive = PlayerFaction.WHITE in activeFactions,
                    isCurrentTurn = activeFaction == PlayerFaction.WHITE,
                    pulse = pulse
                )
                drawCornerYard(
                    faction = PlayerFaction.PINK,
                    originCol = 9,
                    originRow = 0,
                    cell = cell,
                    isActive = PlayerFaction.PINK in activeFactions,
                    isCurrentTurn = activeFaction == PlayerFaction.PINK,
                    pulse = pulse
                )
                drawCornerYard(
                    faction = PlayerFaction.ORANGE,
                    originCol = 0,
                    originRow = 9,
                    cell = cell,
                    isActive = PlayerFaction.ORANGE in activeFactions,
                    isCurrentTurn = activeFaction == PlayerFaction.ORANGE,
                    pulse = pulse
                )
                drawCornerYard(
                    faction = PlayerFaction.BLACK,
                    originCol = 9,
                    originRow = 9,
                    cell = cell,
                    isActive = PlayerFaction.BLACK in activeFactions,
                    isCurrentTurn = activeFaction == PlayerFaction.BLACK,
                    pulse = pulse
                )

                // 3. Draw 52 outer track cells
                LudoBoardCoords.OUTER_PATH.forEachIndexed { index, gridCell ->
                    val startFaction = LudoBoardCoords.startFactionForIndex(index)
                    val isStar = index in LudoBoardCoords.STAR_INDICES
                    val fillColor = when (startFaction) {
                        PlayerFaction.ORANGE -> PlayerFaction.ORANGE.primary
                        PlayerFaction.PINK -> PlayerFaction.PINK.primary
                        PlayerFaction.BLACK -> PlayerFaction.BLACK.primary
                        PlayerFaction.WHITE -> PopWhiteTrack
                        null -> PopWhite
                    }
                    drawTrackTile(gridCell.col, gridCell.row, cell, fillColor)

                    if (startFaction == PlayerFaction.WHITE) {
                        drawDiagonalStripeHint(gridCell.col, gridCell.row, cell, PopBlack.copy(alpha = 0.2f))
                    }

                    if (isStar) {
                        val cx = (gridCell.col + 0.5f) * cell
                        val cy = (gridCell.row + 0.5f) * cell
                        drawFivePointStar(cx, cy, cell * 0.30f, PopOrange.copy(alpha = 0.22f), PopBlack)
                    }

                    if (startFaction != null) {
                        val cx = (gridCell.col + 0.5f) * cell
                        val cy = (gridCell.row + 0.5f) * cell
                        val ringColor = if (startFaction == PlayerFaction.WHITE) PopBlack else PopWhite
                        drawCircle(
                            color = ringColor.copy(alpha = 0.85f),
                            radius = cell * 0.24f,
                            center = Offset(cx, cy),
                            style = Stroke(width = cell * 0.08f)
                        )
                    }
                }

                // 4. Draw 4 colored home stretch lanes
                PlayerFaction.entries.forEach { faction ->
                    val lane = LudoBoardCoords.HOME_STRETCH.getValue(faction)
                    val isActive = faction in activeFactions
                    lane.forEach { gridCell ->
                        val color = when {
                            faction == PlayerFaction.WHITE -> PopWhiteTrack
                            !isActive -> faction.primary.copy(alpha = 0.35f)
                            else -> faction.primary
                        }
                        drawTrackTile(gridCell.col, gridCell.row, cell, color)
                        if (faction == PlayerFaction.WHITE) {
                            drawDiagonalStripeHint(
                                gridCell.col,
                                gridCell.row,
                                cell,
                                PopBlack.copy(alpha = if (isActive) 0.24f else 0.1f)
                            )
                        }
                    }

                    // Tiny entrance chevron arrow pointing into home lane
                    val ent = LudoBoardCoords.entranceCell(faction)
                    drawEntranceChevron(ent.col, ent.row, cell, faction)
                }

                // 5. Center 3x3 Finish Crown Triangles
                drawCenterCrown(cell)

                // 6. Draw yard tokens & active tokens (with optional 1s disco color-changing lights!)
                drawableTokens.forEach { item ->
                    drawPawn(item, cell, pulse, discoModeEnabled, discoTick)
                }

                // 7. Capture / Goal Burst Particles
                if (activeBurst != null && burstProgress.value in 0.01f..0.99f) {
                    val p = burstProgress.value
                    val cx = activeBurst.gridX * cell
                    val cy = activeBurst.gridY * cell
                    // Expanding impact ring
                    drawCircle(
                        color = activeBurst.color.copy(alpha = (1f - p) * 0.9f),
                        radius = cell * (0.4f + p * 1.9f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (1f - p) * cell * 0.22f)
                    )
                    // 10 radiating confetti sparks
                    val sparkCount = 10
                    for (i in 0 until sparkCount) {
                        val angle = (i * 2 * PI / sparkCount).toFloat() + p * 0.4f
                        val dist = cell * (0.25f + p * 1.65f)
                        val sx = cx + cos(angle) * dist
                        val sy = cy + sin(angle) * dist
                        val sColor = when (i % 4) {
                            0 -> PopOrange
                            1 -> PopPink
                            2 -> PopBlack
                            else -> PopGold
                        }
                        drawCircle(
                            color = sColor.copy(alpha = 1f - p),
                            radius = cell * 0.15f * (1f - p * 0.5f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }

            // Floating popup badge anchored near the event cell
            if (activePopup != null) {
                val clampedX = activePopup.gridX.coerceIn(2.6f, 12.4f)
                val clampedY = (activePopup.gridY - 0.85f).coerceIn(1.5f, 13.5f)
                val liftPx = popupProgress.value * 26f
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (clampedX * cellPx - 56f).roundToInt(),
                                y = (clampedY * cellPx - liftPx - 28f).roundToInt()
                            )
                        }
                        .scale(0.65f + 0.35f * popupProgress.value.coerceIn(0f, 1.15f))
                        .background(activePopup.color, RoundedCornerShape(12.dp))
                        .border(2.dp, PopBlack, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(activePopup.textResId),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        ),
                        color = activePopup.inkColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
    }
}

private fun DrawScope.drawCornerYard(
    faction: PlayerFaction,
    originCol: Int,
    originRow: Int,
    cell: Float,
    isActive: Boolean,
    isCurrentTurn: Boolean,
    pulse: Float
) {
    val x = originCol * cell
    val y = originRow * cell
    val yardSize = cell * 6f

    val bg = when {
        faction == PlayerFaction.WHITE -> PopWhiteTrack
        !isActive -> faction.softSurface
        else -> faction.primary
    }

    drawRect(
        color = bg,
        topLeft = Offset(x, y),
        size = Size(yardSize, yardSize)
    )

    // White faction gets subtle halftone dots to feel intentional & high-fashion
    if (faction == PlayerFaction.WHITE) {
        val dotColor = PopBlack.copy(alpha = if (isActive) 0.14f else 0.06f)
        for (dc in 0 until 12) {
            for (dr in 0 until 12) {
                if ((dc + dr) % 2 == 0) {
                    drawCircle(
                        color = dotColor,
                        radius = cell * 0.06f,
                        center = Offset(x + (dc + 0.5f) * cell * 0.5f, y + (dr + 0.5f) * cell * 0.5f)
                    )
                }
            }
        }
    }

    // Active turn glowing border inside the yard
    if (isCurrentTurn) {
        val glowColor = if (faction == PlayerFaction.BLACK) PopOrange else PopWhite
        drawRect(
            color = glowColor.copy(alpha = 0.45f + pulse * 0.45f),
            topLeft = Offset(x + cell * 0.18f, y + cell * 0.18f),
            size = Size(yardSize - cell * 0.36f, yardSize - cell * 0.36f),
            style = Stroke(width = cell * 0.22f)
        )
    }

    // Bold black separator around yard
    drawRect(
        color = PopBlack,
        topLeft = Offset(x, y),
        size = Size(yardSize, yardSize),
        style = Stroke(width = 1.6.dp.toPx())
    )

    // Inner white rounded tray holding the 4 pawn circles
    val trayPad = cell * 0.9f
    val traySize = yardSize - trayPad * 2f
    val trayCorner = CornerRadius(cell * 0.72f, cell * 0.72f)
    drawRoundRect(
        color = PopBlack.copy(alpha = if (faction == PlayerFaction.BLACK) 0.0f else 0.18f),
        topLeft = Offset(x + trayPad, y + trayPad + cell * 0.1f),
        size = Size(traySize, traySize),
        cornerRadius = trayCorner
    )
    drawRoundRect(
        color = PopWhite,
        topLeft = Offset(x + trayPad, y + trayPad),
        size = Size(traySize, traySize),
        cornerRadius = trayCorner
    )
    drawRoundRect(
        color = PopBlack,
        topLeft = Offset(x + trayPad, y + trayPad),
        size = Size(traySize, traySize),
        cornerRadius = trayCorner,
        style = Stroke(width = 1.8.dp.toPx())
    )

    // 4 spawn circle pads
    val padOffsets = listOf(2.1f to 2.1f, 3.9f to 2.1f, 2.1f to 3.9f, 3.9f to 3.9f)
    padOffsets.forEach { (ox, oy) ->
        val cx = x + ox * cell
        val cy = y + oy * cell
        val padColor = when {
            faction == PlayerFaction.WHITE -> PopWhiteTrack
            !isActive -> faction.softSurface
            else -> faction.softSurface
        }
        drawCircle(
            color = padColor,
            radius = cell * 0.56f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = if (isActive) faction.deepAccent else PopBlack.copy(alpha = 0.25f),
            radius = cell * 0.56f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

private fun DrawScope.drawTrackTile(col: Int, row: Int, cell: Float, fillColor: Color) {
    val left = col * cell
    val top = row * cell
    drawRect(
        color = fillColor,
        topLeft = Offset(left, top),
        size = Size(cell, cell)
    )
    drawRect(
        color = PopBlack.copy(alpha = 0.72f),
        topLeft = Offset(left, top),
        size = Size(cell, cell),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawDiagonalStripeHint(col: Int, row: Int, cell: Float, color: Color) {
    val left = col * cell
    val top = row * cell
    drawLine(
        color = color,
        start = Offset(left + cell * 0.15f, top + cell * 0.85f),
        end = Offset(left + cell * 0.85f, top + cell * 0.15f),
        strokeWidth = cell * 0.11f
    )
}

private fun DrawScope.drawEntranceChevron(col: Int, row: Int, cell: Float, faction: PlayerFaction) {
    val cx = (col + 0.5f) * cell
    val cy = (row + 0.5f) * cell
    val d = cell * 0.22f
    val path = Path().apply {
        when (faction) {
            PlayerFaction.ORANGE -> { // points UP
                moveTo(cx, cy - d)
                lineTo(cx - d, cy + d * 0.7f)
                lineTo(cx + d, cy + d * 0.7f)
            }
            PlayerFaction.WHITE -> { // points RIGHT
                moveTo(cx + d, cy)
                lineTo(cx - d * 0.7f, cy - d)
                lineTo(cx - d * 0.7f, cy + d)
            }
            PlayerFaction.PINK -> { // points DOWN
                moveTo(cx, cy + d)
                lineTo(cx - d, cy - d * 0.7f)
                lineTo(cx + d, cy - d * 0.7f)
            }
            PlayerFaction.BLACK -> { // points LEFT
                moveTo(cx - d, cy)
                lineTo(cx + d * 0.7f, cy - d)
                lineTo(cx + d * 0.7f, cy + d)
            }
        }
        close()
    }
    drawPath(
        path = path,
        color = if (faction == PlayerFaction.WHITE) PopBlack else faction.primary
    )
}

private fun DrawScope.drawCenterCrown(cell: Float) {
    val left = 6f * cell
    val top = 6f * cell
    val right = 9f * cell
    val bottom = 9f * cell
    val cx = 7.5f * cell
    val cy = 7.5f * cell

    val triangles = listOf(
        // Bottom -> ORANGE
        Path().apply { moveTo(left, bottom); lineTo(right, bottom); lineTo(cx, cy); close() } to PlayerFaction.ORANGE.primary,
        // Left -> WHITE
        Path().apply { moveTo(left, top); lineTo(left, bottom); lineTo(cx, cy); close() } to PopWhiteTrack,
        // Top -> PINK
        Path().apply { moveTo(left, top); lineTo(right, top); lineTo(cx, cy); close() } to PlayerFaction.PINK.primary,
        // Right -> BLACK
        Path().apply { moveTo(right, top); lineTo(right, bottom); lineTo(cx, cy); close() } to PlayerFaction.BLACK.primary
    )

    triangles.forEach { (path, color) ->
        drawPath(path = path, color = color)
        drawPath(path = path, color = PopBlack, style = Stroke(width = 1.6.dp.toPx()))
    }

    // Center glossy mini crown badge
    drawCircle(color = PopBlack, radius = cell * 0.56f, center = Offset(cx, cy + cell * 0.05f))
    drawCircle(color = PopWhite, radius = cell * 0.52f, center = Offset(cx, cy))
    drawCircle(color = PopBlack, radius = cell * 0.52f, center = Offset(cx, cy), style = Stroke(width = 1.6.dp.toPx()))
    drawFivePointStar(cx, cy, cell * 0.34f, PopGold, PopBlack)
}

private fun DrawScope.drawFivePointStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    fillColor: Color,
    strokeColor: Color
) {
    val innerR = outerR * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-PI / 2.0 + i * PI / 5.0).toFloat()
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + cos(angle) * r
        val y = cy + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = fillColor)
    drawPath(path = path, color = strokeColor, style = Stroke(width = 1.2.dp.toPx()))
}

private fun DrawScope.drawPawn(
    item: DrawableToken,
    cell: Float,
    pulse: Float,
    discoModeEnabled: Boolean,
    discoTick: Int
) {
    val cx = item.gridX * cell
    val cy = item.gridY * cell
    val baseRadius = when {
        item.isMoving -> cell * 0.46f
        item.stackSize >= 2 -> cell * 0.34f
        else -> cell * 0.40f
    }
    val bounceScale = if (item.isLegal) 1f + pulse * 0.16f else 1f
    val r = baseRadius * bounceScale
    val faction = item.token.faction

    // Disco color changes smoothly every 1 second per faction + token offset!
    val discoColor = DiscoColors[(discoTick + faction.ordinal * 2 + item.token.id) % DiscoColors.size]
    val bodyColor = if (discoModeEnabled) discoColor else faction.primary

    // Disco neon aura glow ring
    if (discoModeEnabled) {
        drawCircle(
            color = discoColor.copy(alpha = 0.30f + pulse * 0.25f),
            radius = r * (1.28f + pulse * 0.14f),
            center = Offset(cx, cy)
        )
    }

    // Pulsing selectable halo ring
    if (item.isLegal) {
        val haloColor = if (faction == PlayerFaction.BLACK) PopOrange else PopPink
        drawCircle(
            color = haloColor.copy(alpha = 0.28f + (1f - pulse) * 0.35f),
            radius = r * (1.38f + pulse * 0.18f),
            center = Offset(cx, cy)
        )
        drawCircle(
            color = PopBlack,
            radius = r * 1.26f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )
    }

    // Crisp hard ground shadow
    drawCircle(
        color = PopBlack.copy(alpha = if (item.isMoving) 0.25f else 0.9f),
        radius = r * 0.96f,
        center = Offset(cx, cy + (if (item.isMoving) cell * 0.24f else cell * 0.09f))
    )

    // Pawn outer body (disco cycling color when enabled!)
    drawCircle(color = bodyColor, radius = r, center = Offset(cx, cy))
    drawCircle(
        color = PopBlack,
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
    )

    // Always preserve crisp inner faction badge ring + dot so ownership stays unmistakable even in disco mode!
    val innerRingColor = if (discoModeEnabled) PopWhite else when (faction) {
        PlayerFaction.ORANGE -> PopWhite
        PlayerFaction.PINK -> PopWhite
        PlayerFaction.BLACK -> PopOrange
        PlayerFaction.WHITE -> PopPink
    }
    drawCircle(
        color = innerRingColor,
        radius = r * 0.56f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.24f)
    )

    // Core faction identity dot (fixed faction color!)
    drawCircle(
        color = faction.primary,
        radius = r * 0.30f,
        center = Offset(cx, cy)
    )
    if (faction == PlayerFaction.WHITE) {
        drawCircle(
            color = PopBlack,
            radius = r * 0.30f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Top glossy highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = r * 0.17f,
        center = Offset(cx - r * 0.34f, cy - r * 0.36f)
    )
}
