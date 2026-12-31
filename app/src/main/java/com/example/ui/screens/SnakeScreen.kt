package com.example.ui.screens

import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.InteractiveDice
import com.example.ui.components.NeoActionButton
import com.example.ui.components.NeoCard
import com.example.ui.components.NeoCircleIconButton
import com.example.ui.components.NeoSelectChip
import com.example.ui.theme.DiscoColors
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopBlue
import com.example.ui.theme.PopGold
import com.example.ui.theme.PopMint
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopPurple
import com.example.ui.theme.PopWhite
import com.example.ui.theme.PopYellow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// Classic iconic Snakes & Ladders jump map (10x10 board: 1..100)
private val LADDERS: Map<Int, Int> = mapOf(
    4 to 14,
    9 to 31,
    20 to 38,
    28 to 84,
    40 to 59,
    51 to 67,
    63 to 81,
    71 to 91
)

private val SNAKES: Map<Int, Int> = mapOf(
    17 to 7,
    54 to 34,
    62 to 19,
    64 to 60,
    87 to 24,
    93 to 73,
    95 to 75,
    99 to 78
)

private fun cellToGrid(square: Int): Pair<Float, Float> {
    val idx = (square.coerceIn(1, 100)) - 1
    val rowFromBottom = idx / 10
    val colInRow = idx % 10
    val col = if (rowFromBottom % 2 == 0) colInRow else 9 - colInRow
    val row = 9 - rowFromBottom
    return (col + 0.5f) to (row + 0.5f)
}

@Composable
fun SnakeScreen(
    highScore: Int,
    discoModeEnabled: Boolean,
    onToggleDisco: () -> Unit,
    onGameEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var vsBot by remember { mutableStateOf(true) }
    var p1Pos by remember { mutableIntStateOf(1) }
    var p2Pos by remember { mutableIntStateOf(1) }
    var p1AnimPos by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var p2AnimPos by remember { mutableStateOf<Pair<Float, Float>?>(null) }

    var activePlayer by remember { mutableIntStateOf(0) } // 0 = Orange (You), 1 = Pink (Bot/Friend)
    var turnToken by remember { mutableIntStateOf(0) }
    var activeTurnJob by remember { mutableStateOf<Job?>(null) }
    var diceValue by remember { mutableIntStateOf(6) }
    var displayDice by remember { mutableIntStateOf(6) }
    var spinTick by remember { mutableIntStateOf(0) }
    var isRolling by remember { mutableStateOf(false) }
    var isMoving by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<Int?>(null) }
    var promptRes by remember { mutableIntStateOf(R.string.prompt_roll_dice) }
    var popupTextRes by remember { mutableStateOf<Int?>(null) }
    var popupColor by remember { mutableStateOf(PopOrange) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var reactionEmoji by remember { mutableStateOf<String?>(null) }
    var reactionJob by remember { mutableStateOf<Job?>(null) }

    fun emitReaction(emoji: String) {
        reactionJob?.cancel()
        reactionEmoji = emoji
        reactionJob = scope.launch {
            delay(1800L)
            reactionEmoji = null
        }
    }

    val shakeOffset = remember { Animatable(0f) }
    val pulseTransition = rememberInfiniteTransition(label = "sl_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
        label = "sl_pulse_val"
    )

    // 1-second Disco light-show ticker
    var discoTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(discoModeEnabled) {
        if (discoModeEnabled) {
            while (true) {
                delay(1000L)
                discoTick++
            }
        }
    }

    fun resetGame() {
        activeTurnJob?.cancel()
        activeTurnJob = null
        p1Pos = 1
        p2Pos = 1
        p1AnimPos = null
        p2AnimPos = null
        activePlayer = 0
        turnToken++
        diceValue = 6
        displayDice = 6
        isRolling = false
        isMoving = false
        winner = null
        promptRes = R.string.prompt_roll_dice
        popupTextRes = null
    }

    suspend fun triggerShake() {
        listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach {
            shakeOffset.animateTo(it, tween(34))
        }
    }

    suspend fun animateSlide(playerIdx: Int, fromSq: Int, toSq: Int, isSnake: Boolean) {
        val start = cellToGrid(fromSq)
        val end = cellToGrid(toSq)
        val frames = 16
        for (f in 1..frames) {
            val t = f.toFloat() / frames
            val wobble = if (isSnake) sin(t * 4f * PI).toFloat() * 0.35f else 0f
            val pt = (start.first + (end.first - start.first) * t + wobble) to
                (start.second + (end.second - start.second) * t)
            if (playerIdx == 0) p1AnimPos = pt else p2AnimPos = pt
            delay(28)
        }
        if (playerIdx == 0) {
            p1AnimPos = null
            p1Pos = toSq
        } else {
            p2AnimPos = null
            p2Pos = toSq
        }
    }

    suspend fun executeTurn() {
        if (isRolling || isMoving || winner != null) return
        val roller = activePlayer
        isRolling = true
        try {
            spinTick++

            repeat(6) { idx ->
                displayDice = Random.nextInt(1, 7)
                onGameEvent("tick")
                delay(50L + idx * 10L)
            }

            val rolled = Random.nextInt(1, 7)
            diceValue = rolled
            displayDice = rolled
            onGameEvent(if (rolled == 6) "land_six" else "land")
            isRolling = false
            isMoving = true

            val currentSq = if (roller == 0) p1Pos else p2Pos
            val targetSq = currentSq + rolled

            if (targetSq > 100) {
                promptRes = R.string.snake_exact_needed
                popupTextRes = R.string.snake_exact_needed
                popupColor = PopBlack
                delay(800)
                popupTextRes = null
            } else {
                // Hop step-by-step along squares
                var prev = cellToGrid(currentSq)
                for (sq in (currentSq + 1)..targetSq) {
                    val next = cellToGrid(sq)
                    for (f in 1..3) {
                        val t = f / 3f
                        val lift = sin(t * PI).toFloat() * 0.32f
                        val pt = (prev.first + (next.first - prev.first) * t) to
                            (prev.second + (next.second - prev.second) * t - lift)
                        if (roller == 0) p1AnimPos = pt else p2AnimPos = pt
                        delay(32)
                    }
                    onGameEvent("hop")
                    prev = next
                }
                if (roller == 0) {
                    p1AnimPos = null
                    p1Pos = targetSq
                } else {
                    p2AnimPos = null
                    p2Pos = targetSq
                }

                // Check Ladder climb!
                val ladderTop = LADDERS[targetSq]
                if (ladderTop != null) {
                    onGameEvent("ladder")
                    popupTextRes = R.string.snake_ladder_popup
                    popupColor = PopMint
                    promptRes = R.string.snake_ladder_popup
                    animateSlide(roller, targetSq, ladderTop, isSnake = false)
                    delay(420)
                    popupTextRes = null
                }

                // Check Snake bite!
                val afterPos = if (roller == 0) p1Pos else p2Pos
                val snakeTail = SNAKES[afterPos]
                if (snakeTail != null) {
                    onGameEvent("snake")
                    popupTextRes = R.string.snake_bite_popup
                    popupColor = PopPink
                    promptRes = R.string.snake_bite_popup
                    scope.launch { triggerShake() }
                    animateSlide(roller, afterPos, snakeTail, isSnake = true)
                    delay(420)
                    popupTextRes = null
                }
            }

            isMoving = false
            val finalPos = if (roller == 0) p1Pos else p2Pos

            if (finalPos == 100) {
                winner = roller
                val humanWon = (roller == 0) || !vsBot
                onGameEvent(if (humanWon) "win" else "lose")
                return
            }

            if (rolled == 6) {
                promptRes = R.string.snake_six_popup
                turnToken++
            } else {
                activePlayer = 1 - roller
                promptRes = if (activePlayer == 1 && vsBot) R.string.prompt_bot_thinking else R.string.prompt_roll_dice
                turnToken++
            }
        } finally {
            isRolling = false
            isMoving = false
            p1AnimPos = null
            p2AnimPos = null
        }
    }

    fun triggerHumanRoll() {
        if (isRolling || isMoving || winner != null) return
        if (vsBot && activePlayer == 1) return
        activeTurnJob?.cancel()
        activeTurnJob = scope.launch { executeTurn() }
    }

    // Automatically run bot turn keyed ONLY on turnToken/activePlayer/vsBot/winner (never on isRolling/isMoving!)
    LaunchedEffect(turnToken, activePlayer, vsBot, winner) {
        if (vsBot && activePlayer == 1 && winner == null) {
            delay(580)
            activeTurnJob = scope.launch { executeTurn() }
        }
    }

    val isHumanRollReady = !isRolling && !isMoving && winner == null && !(vsBot && activePlayer == 1)

    Box(modifier = modifier.fillMaxSize().background(palette.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .padding(bottom = 86.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.snake_title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.snake_bonus_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NeoCircleIconButton(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_disco_toggle),
                        onClick = onToggleDisco,
                        containerColor = if (discoModeEnabled) DiscoColors[discoTick % DiscoColors.size] else palette.surface,
                        iconTint = if (discoModeEnabled) PopBlack else palette.ink,
                        testTag = "snakes_ladders_disco"
                    )
                    NeoCircleIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.btn_rematch),
                        onClick = { resetGame() },
                        testTag = "snakes_ladders_reset"
                    )
                }
            }

            // Compact Mode + Wins Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeoSelectChip(
                    label = stringResource(R.string.opponent_ai),
                    selected = vsBot,
                    onClick = { vsBot = true; resetGame() },
                    selectedColor = palette.primary,
                    selectedContentColor = palette.onPrimary,
                    modifier = Modifier.weight(1f),
                    testTag = "sl_vs_bot"
                )
                NeoSelectChip(
                    label = stringResource(R.string.opponent_local),
                    selected = !vsBot,
                    onClick = { vsBot = false; resetGame() },
                    selectedColor = palette.secondary,
                    selectedContentColor = palette.onSecondary,
                    modifier = Modifier.weight(1f),
                    testTag = "sl_vs_friend"
                )
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .background(palette.surface, RoundedCornerShape(14.dp))
                        .border(2.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PopGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = highScore.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFamily, fontWeight = FontWeight.Black),
                        color = palette.ink
                    )
                }
            }

            // Player Position Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SLPlayerChip(
                    label = stringResource(R.string.snake_p1),
                    square = p1Pos,
                    color = PopOrange,
                    isActive = activePlayer == 0 && winner == null,
                    modifier = Modifier.weight(1f)
                )
                SLPlayerChip(
                    label = stringResource(if (vsBot) R.string.snake_p2_bot else R.string.snake_p2_friend),
                    square = p2Pos,
                    color = PopPink,
                    isActive = activePlayer == 1 && winner == null,
                    modifier = Modifier.weight(1f)
                )
            }

            // 10x10 Snakes & Ladders Board Canvas centered inside weighted area so Dice Deck never hides behind bottom bar
            val boardShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .testTag("snakes_ladders_board")
                ) {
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
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cell = size.width / 10f
                            val textPaint = Paint().apply {
                                isAntiAlias = true
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.DEFAULT_BOLD
                                textSize = cell * 0.30f
                            }

                            val tileColors = if (palette.isDark) {
                                listOf(Color(0xFF1F1F30), Color(0xFF2B2340), Color(0xFF1B2838), Color(0xFF2F2134))
                            } else {
                                listOf(PopWhite, palette.primarySoft, palette.secondarySoft, Color(0xFFFFF8E5))
                            }

                            // 1. Draw 100 zigzag cells + crisp numbers
                            for (sq in 1..100) {
                                val (cxG, cyG) = cellToGrid(sq)
                                val col = (cxG - 0.5f).toInt()
                                val row = (cyG - 0.5f).toInt()
                                val bg = when {
                                    sq == 100 -> PopGold
                                    sq == 1 -> PopMint.copy(alpha = 0.45f)
                                    else -> tileColors[(col + row) % tileColors.size]
                                }
                                drawRect(
                                    color = bg,
                                    topLeft = Offset(col * cell, row * cell),
                                    size = Size(cell, cell)
                                )
                                drawRect(
                                    color = palette.border.copy(alpha = if (palette.isDark) 0.45f else 0.35f),
                                    topLeft = Offset(col * cell, row * cell),
                                    size = Size(cell, cell),
                                    style = Stroke(width = 0.9.dp.toPx())
                                )
                                textPaint.color = when {
                                    sq == 100 -> PopBlack.toArgb()
                                    palette.isDark -> PopWhite.copy(alpha = 0.85f).toArgb()
                                    else -> PopBlack.copy(alpha = 0.65f).toArgb()
                                }
                                drawContext.canvas.nativeCanvas.drawText(
                                    sq.toString(),
                                    col * cell + cell * 0.5f,
                                    row * cell + cell * 0.36f,
                                    textPaint
                                )
                            }

                            // 2. Draw Ladders (bright neon rails + rungs!)
                            val ladderPalette = listOf(PopBlue, PopMint, PopOrange, PopYellow)
                            LADDERS.entries.forEachIndexed { idx, (bottomSq, topSq) ->
                                val p1 = cellToGrid(bottomSq).let { Offset(it.first * cell, it.second * cell) }
                                val p2 = cellToGrid(topSq).let { Offset(it.first * cell, it.second * cell) }
                                drawLadder(p1, p2, cell, ladderPalette[idx % ladderPalette.size])
                            }

                            // 3. Draw Snakes (curvy glossy bezier serpents with eyes & tongue!)
                            val snakePalette = listOf(PopPink, PopPurple, PopOrange, Color(0xFF00B894))
                            SNAKES.entries.forEachIndexed { idx, (headSq, tailSq) ->
                                val head = cellToGrid(headSq).let { Offset(it.first * cell, it.second * cell) }
                                val tail = cellToGrid(tailSq).let { Offset(it.first * cell, it.second * cell) }
                                drawCurvySnake(head, tail, cell, snakePalette[idx % snakePalette.size], idx)
                            }

                            // 4. Draw Both Player Pawns (with 1-second Disco light show!)
                            val p1Coord = p1AnimPos ?: cellToGrid(p1Pos).let {
                                if (p1Pos == p2Pos && p2AnimPos == null) (it.first - 0.18f) to it.second else it
                            }
                            val p2Coord = p2AnimPos ?: cellToGrid(p2Pos).let {
                                if (p1Pos == p2Pos && p1AnimPos == null) (it.first + 0.18f) to it.second else it
                            }
                            drawSLPawn(
                                coord = p1Coord,
                                cell = cell,
                                factionColor = PopOrange,
                                discoColor = DiscoColors[(discoTick) % DiscoColors.size],
                                discoOn = discoModeEnabled,
                                isActive = activePlayer == 0 && winner == null,
                                pulse = pulse
                            )
                            drawSLPawn(
                                coord = p2Coord,
                                cell = cell,
                                factionColor = PopPink,
                                discoColor = DiscoColors[(discoTick + 3) % DiscoColors.size],
                                discoOn = discoModeEnabled,
                                isActive = activePlayer == 1 && winner == null,
                                pulse = pulse
                            )
                        }

                        // Floating feedback badge inside board
                        androidx.compose.animation.AnimatedVisibility(
                            visible = popupTextRes != null,
                            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                            exit = fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            popupTextRes?.let { resId ->
                                Box(
                                    modifier = Modifier
                                        .background(popupColor, RoundedCornerShape(16.dp))
                                        .border(2.dp, PopBlack, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = stringResource(resId),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = if (popupColor == PopMint || popupColor == PopYellow) PopBlack else PopWhite
                                    )
                                }
                            }
                        }
                        // Floating emoji reaction bubble inside board top-right
                        androidx.compose.animation.AnimatedVisibility(
                            visible = reactionEmoji != null,
                            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            reactionEmoji?.let { em ->
                                Box(
                                    modifier = Modifier
                                        .background(PopWhite, CircleShape)
                                        .border(2.dp, PopBlack, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = em, fontSize = 26.sp, fontFamily = FontFamily.Default)
                                }
                            }
                        }
                    }
                }
            }
            }

            // Bottom Interactive Dice Deck (tappable anywhere on card!)
            NeoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isHumanRollReady) { triggerHumanRoll() },
                containerColor = if (activePlayer == 0) palette.primarySoft else palette.secondarySoft,
                cornerRadius = 20.dp,
                shadowOffset = 4.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (activePlayer == 0) {
                                stringResource(R.string.snake_p1)
                            } else {
                                stringResource(if (vsBot) R.string.snake_p2_bot else R.string.snake_p2_friend)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = palette.ink
                        )
                        Text(
                            text = stringResource(promptRes),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isHumanRollReady) palette.primary else palette.inkMuted
                        )
                        // Quick emoji reactions + full Emoji Picker button
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("🔥", "😂", "🐍", "🪜").forEach { em ->
                                val cd = stringResource(R.string.cd_reaction, em)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(PopWhite)
                                        .border(1.5.dp, PopBlack, CircleShape)
                                        .semantics { contentDescription = cd }
                                        .clickable { emitReaction(em) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = em, fontSize = 15.sp, fontFamily = FontFamily.Default)
                                }
                            }
                            val pickerCd = stringResource(R.string.cd_open_emoji_picker)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                                    .border(1.5.dp, PopBlack, CircleShape)
                                    .testTag("sl_emoji_picker_button")
                                    .semantics { contentDescription = pickerCd }
                                    .clickable { showEmojiPicker = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEmotions,
                                    contentDescription = null,
                                    tint = palette.onPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    InteractiveDice(
                        value = displayDice,
                        spinTick = spinTick,
                        isRolling = isRolling,
                        isReadyToRoll = isHumanRollReady,
                        accentColor = if (activePlayer == 0) PopOrange else PopPink,
                        pipColor = if (activePlayer == 0) PopBlack else PopPink,
                        onClick = { triggerHumanRoll() }
                    )
                }
            }
        }

        // Victory Celebration Overlay
        AnimatedVisibility(
            visible = winner != null,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut()
        ) {
            winner?.let { winIdx ->
                val shareMsg = stringResource(R.string.snake_share_message, highScore)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PopBlack.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    NeoCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 380.dp)
                            .padding(horizontal = 24.dp),
                        cornerRadius = 26.dp,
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
                                    .size(68.dp)
                                    .background(if (winIdx == 0) PopOrange else PopPink, CircleShape)
                                    .border(3.dp, PopBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PopGold, modifier = Modifier.size(38.dp))
                            }
                            Text(
                                text = if (winIdx == 0 || !vsBot) stringResource(R.string.snake_game_over) else stringResource(R.string.snake_bot_won),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = palette.ink,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (winIdx == 0) stringResource(R.string.snake_p1) else stringResource(if (vsBot) R.string.snake_p2_bot else R.string.snake_p2_friend),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (winIdx == 0) PopOrange else PopPink
                            )
                            NeoActionButton(
                                text = stringResource(R.string.btn_rematch),
                                onClick = { resetGame() },
                                icon = Icons.Rounded.Refresh,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "sl_rematch_button"
                            )
                            NeoActionButton(
                                text = stringResource(R.string.btn_share),
                                onClick = {
                                    val send = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(send, null))
                                },
                                containerColor = palette.secondary,
                                contentColor = palette.onSecondary,
                                icon = Icons.Rounded.Share,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "sl_share_button"
                            )
                        }
                    }
                }
            }
        }

        if (showEmojiPicker) {
            EmojiPickerSheet(
                dismissOnSelect = true,
                onEmojiSelected = { em -> emitReaction(em) },
                onDismiss = { showEmojiPicker = false }
            )
        }
    }
}

@Composable
private fun SLPlayerChip(
    label: String,
    square: Int,
    color: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    Row(
        modifier = modifier
            .background(if (isActive) color else palette.surface, RoundedCornerShape(14.dp))
            .border(if (isActive) 2.5.dp else 1.5.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(if (isActive) PopWhite else color, CircleShape)
                    .border(1.5.dp, PopBlack, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isActive) PopWhite else palette.ink,
                maxLines = 1
            )
        }
        Text(
            text = square.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFamily, fontWeight = FontWeight.Black),
            color = if (isActive) PopWhite else palette.ink
        )
    }
}

private fun DrawScope.drawLadder(bottom: Offset, top: Offset, cell: Float, color: Color) {
    val dx = top.x - bottom.x
    val dy = top.y - bottom.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val halfW = cell * 0.22f

    val l1 = Offset(bottom.x + nx * halfW, bottom.y + ny * halfW)
    val l2 = Offset(top.x + nx * halfW, top.y + ny * halfW)
    val r1 = Offset(bottom.x - nx * halfW, bottom.y - ny * halfW)
    val r2 = Offset(top.x - nx * halfW, top.y - ny * halfW)

    val steps = (len / (cell * 0.56f)).toInt().coerceAtLeast(3)

    // Rungs dark outline + fill
    for (i in 1 until steps) {
        val t = i.toFloat() / steps
        val a = Offset(l1.x + (l2.x - l1.x) * t, l1.y + (l2.y - l1.y) * t)
        val b = Offset(r1.x + (r2.x - r1.x) * t, r1.y + (r2.y - r1.y) * t)
        drawLine(PopBlack, a, b, strokeWidth = cell * 0.14f, cap = StrokeCap.Round)
        drawLine(PopWhite, a, b, strokeWidth = cell * 0.08f, cap = StrokeCap.Round)
    }

    // Two rails outline + fill
    drawLine(PopBlack, l1, l2, strokeWidth = cell * 0.18f, cap = StrokeCap.Round)
    drawLine(PopBlack, r1, r2, strokeWidth = cell * 0.18f, cap = StrokeCap.Round)
    drawLine(color, l1, l2, strokeWidth = cell * 0.10f, cap = StrokeCap.Round)
    drawLine(color, r1, r2, strokeWidth = cell * 0.10f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCurvySnake(head: Offset, tail: Offset, cell: Float, color: Color, seed: Int) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val sway = cell * (if (seed % 2 == 0) 0.72f else -0.72f)

    val c1 = Offset(head.x + dx * 0.30f + nx * sway, head.y + dy * 0.30f + ny * sway)
    val c2 = Offset(head.x + dx * 0.70f - nx * sway, head.y + dy * 0.70f - ny * sway)

    val bodyPath = Path().apply {
        moveTo(head.x, head.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tail.x, tail.y)
    }

    // Thick black outline + vibrant body + inner highlight stripe
    drawPath(bodyPath, PopBlack, style = Stroke(width = cell * 0.34f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(bodyPath, color, style = Stroke(width = cell * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(bodyPath, PopWhite.copy(alpha = 0.45f), style = Stroke(width = cell * 0.08f, cap = StrokeCap.Round))

    // Cute forked tongue pointing up-left/down from head
    val tTip = Offset(head.x, head.y - cell * 0.34f)
    drawLine(PopPink, head, tTip, strokeWidth = cell * 0.06f, cap = StrokeCap.Round)

    // Snake Head
    drawCircle(PopBlack, cell * 0.28f, head)
    drawCircle(color, cell * 0.22f, head)
    drawCircle(PopWhite, cell * 0.075f, Offset(head.x - cell * 0.09f, head.y - cell * 0.05f))
    drawCircle(PopWhite, cell * 0.075f, Offset(head.x + cell * 0.09f, head.y - cell * 0.05f))
    drawCircle(PopBlack, cell * 0.038f, Offset(head.x - cell * 0.09f, head.y - cell * 0.05f))
    drawCircle(PopBlack, cell * 0.038f, Offset(head.x + cell * 0.09f, head.y - cell * 0.05f))
}

private fun DrawScope.drawSLPawn(
    coord: Pair<Float, Float>,
    cell: Float,
    factionColor: Color,
    discoColor: Color,
    discoOn: Boolean,
    isActive: Boolean,
    pulse: Float
) {
    val cx = coord.first * cell
    val cy = coord.second * cell
    val r = cell * 0.34f * (if (isActive) 1f + pulse * 0.14f else 1f)
    val outer = if (discoOn) discoColor else factionColor

    if (discoOn) {
        drawCircle(outer.copy(alpha = 0.35f + pulse * 0.25f), r * 1.4f, Offset(cx, cy))
    }
    drawCircle(PopBlack, r, Offset(cx, cy + cell * 0.08f))
    drawCircle(outer, r, Offset(cx, cy))
    drawCircle(PopBlack, r, Offset(cx, cy), style = Stroke(width = 1.8.dp.toPx()))
    drawCircle(PopWhite, r * 0.54f, Offset(cx, cy), style = Stroke(width = r * 0.24f))
    drawCircle(factionColor, r * 0.28f, Offset(cx, cy))
}
