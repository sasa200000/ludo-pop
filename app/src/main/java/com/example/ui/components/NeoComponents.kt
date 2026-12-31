package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppScreen
import com.example.ui.theme.LocalPopPalette
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopWhite

/**
 * Dynamic theme-aware Neo-Brutalist card reacting immediately to Blue/Black/Yellow/Pink/Orange themes.
 */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    shadowColor: Color? = null,
    cornerRadius: Dp = 22.dp,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val palette = LocalPopPalette.current
    val fill = containerColor ?: palette.surface
    val stroke = borderColor ?: palette.border
    val shadow = shadowColor ?: palette.shadow
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 0.dp, y = shadowOffset)
                .background(shadow, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(fill, shape)
                .border(borderWidth, stroke, shape)
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

@Composable
fun NeoActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
    shadowColor: Color? = null,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    cornerRadius: Dp = 18.dp,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val palette = LocalPopPalette.current
    val bg = containerColor ?: palette.primary
    val fg = contentColor ?: palette.onPrimary
    val sh = shadowColor ?: palette.shadow

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "neo_btn_press"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .height(height + 4.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = 4.dp)
                .background(sh, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(if (enabled) bg else bg.copy(alpha = 0.5f), shape)
                .border(2.dp, palette.border, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = fg.copy(alpha = 0.25f)),
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun NeoSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color? = null,
    selectedContentColor: Color? = null,
    testTag: String = ""
) {
    val palette = LocalPopPalette.current
    val bg = if (selected) (selectedColor ?: palette.primary) else palette.surfaceAlt
    val fg = if (selected) (selectedContentColor ?: palette.onPrimary) else palette.ink
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        shape = shape,
        color = bg,
        contentColor = fg,
        border = BorderStroke(2.dp, palette.border),
        onClick = onClick
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NeoCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    iconTint: Color? = null,
    testTag: String = ""
) {
    val palette = LocalPopPalette.current
    val bg = containerColor ?: palette.surface
    val tint = iconTint ?: palette.ink
    Box(
        modifier = modifier
            .size(48.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .offset(y = 2.dp)
                .background(palette.shadow, CircleShape)
        )
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = bg,
            border = BorderStroke(2.dp, palette.border)
        ) {
            IconButton(
                onClick = onClick,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Custom bottom navigation bar respecting WindowInsets.navigationBars.
 */
@Composable
fun PopBottomBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val items = listOf(
        Triple(AppScreen.HOME, Icons.Rounded.Casino, R.string.nav_ludo),
        Triple(AppScreen.SNAKE, Icons.Rounded.SportsEsports, R.string.nav_snake),
        Triple(AppScreen.CHAT, Icons.Rounded.Forum, R.string.nav_chat)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .offset(y = 4.dp)
                .background(palette.shadow, RoundedCornerShape(22.dp))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surface, RoundedCornerShape(22.dp))
                .border(2.dp, palette.border, RoundedCornerShape(22.dp))
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (screen, icon, labelRes) ->
                val selected = currentScreen == screen
                val pillBg = if (selected) palette.primary else Color.Transparent
                val pillFg = if (selected) palette.onPrimary else palette.inkMuted
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("nav_${screen.name.lowercase()}"),
                    shape = RoundedCornerShape(16.dp),
                    color = pillBg,
                    border = if (selected) BorderStroke(1.8.dp, palette.border) else null,
                    onClick = { onNavigate(screen) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                            ),
                            color = pillFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveDice(
    value: Int,
    spinTick: Int,
    isRolling: Boolean,
    isReadyToRoll: Boolean,
    accentColor: Color,
    pipColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPopPalette.current
    val rotation = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(spinTick) {
        if (spinTick > 0) {
            rotation.snapTo(0f)
            popScale.snapTo(1.18f)
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 480, easing = LinearEasing)
            )
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "dice_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dice_scale"
    )
    val diceCd = stringResource(R.string.cd_dice, value)
    val effectiveScale = if (isReadyToRoll && !isRolling) pulseScale else popScale.value

    Box(
        modifier = modifier
            .size(84.dp)
            .testTag("dice_button")
            .semantics { contentDescription = diceCd }
            .clickable(
                enabled = isReadyToRoll,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 44.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isReadyToRoll) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .scale(pulseScale)
                    .background(accentColor.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
            )
        }

        Box(
            modifier = Modifier
                .size(66.dp)
                .offset(y = 5.dp)
                .background(palette.shadow, RoundedCornerShape(18.dp))
        )

        Canvas(
            modifier = Modifier
                .size(66.dp)
                .scale(effectiveScale)
                .rotate(if (isRolling) rotation.value else 0f)
        ) {
            val w = size.width
            val h = size.height
            val corner = CornerRadius(w * 0.24f, h * 0.24f)

            drawRoundRect(
                color = PopWhite,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = corner
            )
            drawRoundRect(
                color = accentColor.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.08f, h * 0.08f),
                size = Size(w * 0.84f, h * 0.84f),
                cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
            )
            drawRoundRect(
                color = PopBlack,
                topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                size = Size(w - 3.dp.toPx(), h - 3.dp.toPx()),
                cornerRadius = corner,
                style = Stroke(width = 3.dp.toPx())
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.8f),
                topLeft = Offset(w * 0.15f, h * 0.12f),
                size = Size(w * 0.45f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.06f, h * 0.06f)
            )

            val pipR = w * 0.095f
            val dotColor = when (value) {
                6 -> PopOrange
                1 -> PopPink
                else -> pipColor
            }
            val c = 0.5f
            val l = 0.26f
            val r = 0.74f
            val pts: List<Pair<Float, Float>> = when (value) {
                1 -> listOf(c to c)
                2 -> listOf(l to l, r to r)
                3 -> listOf(l to l, c to c, r to r)
                4 -> listOf(l to l, r to l, l to r, r to r)
                5 -> listOf(l to l, r to l, c to c, l to r, r to r)
                else -> listOf(l to 0.24f, r to 0.24f, l to c, r to c, l to 0.76f, r to 0.76f)
            }
            pts.forEach { (px, py) ->
                val center = Offset(w * px, h * py)
                drawCircle(
                    color = dotColor,
                    radius = if (value == 1) pipR * 1.28f else pipR,
                    center = center
                )
                drawCircle(
                    color = PopBlack.copy(alpha = 0.22f),
                    radius = if (value == 1) pipR * 1.28f else pipR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(
    onDismiss: () -> Unit
) {
    val palette = LocalPopPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.rules_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.ink
                )
                NeoCircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.btn_cancel),
                    onClick = onDismiss
                )
            }

            RuleRow(Icons.Rounded.Casino, palette.primary, palette.onPrimary, stringResource(R.string.rule_1_title), stringResource(R.string.rule_1_desc))
            RuleRow(Icons.Rounded.LocalFireDepartment, palette.ink, palette.surface, stringResource(R.string.rule_2_title), stringResource(R.string.rule_2_desc))
            RuleRow(Icons.Rounded.AutoAwesome, palette.secondary, palette.onSecondary, stringResource(R.string.rule_3_title), stringResource(R.string.rule_3_desc))
            RuleRow(Icons.Rounded.Star, palette.primarySoft, palette.primary, stringResource(R.string.rule_4_title), stringResource(R.string.rule_4_desc))
            RuleRow(Icons.Rounded.EmojiEvents, palette.secondarySoft, palette.secondary, stringResource(R.string.rule_5_title), stringResource(R.string.rule_5_desc))
        }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    badgeColor: Color,
    iconTint: Color,
    title: String,
    description: String
) {
    val palette = LocalPopPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surfaceAlt, RoundedCornerShape(16.dp))
            .border(1.5.dp, palette.border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(badgeColor, RoundedCornerShape(12.dp))
                .border(1.5.dp, palette.border, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.ink)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = palette.inkMuted)
        }
    }
}

@Composable
fun ExitGameDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPopPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.ink,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(text = stringResource(R.string.exit_dialog_title), style = MaterialTheme.typography.headlineMedium)
        },
        text = {
            Text(text = stringResource(R.string.exit_dialog_message), style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmExit,
                modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_exit_button")
            ) {
                Text(text = stringResource(R.string.btn_exit), style = MaterialTheme.typography.labelLarge, color = PopPink)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(text = stringResource(R.string.btn_cancel), style = MaterialTheme.typography.labelLarge, color = palette.ink)
            }
        }
    )
}
