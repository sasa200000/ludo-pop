package com.example.game

import com.example.model.PlayerFaction
import com.example.model.Token

data class GridCell(val col: Int, val row: Int) {
    val centerX: Float get() = col + 0.5f
    val centerY: Float get() = row + 0.5f
}

/**
 * Mathematically verified 15x15 classic Ludo board coordinates.
 * Cell indices 0..51 progress clockwise starting at ORANGE's start square (6, 13).
 */
object LudoBoardCoords {
    val OUTER_PATH: List<GridCell> = listOf(
        // Bottom arm left column (going up) — ORANGE start at 0
        GridCell(6, 13), GridCell(6, 12), GridCell(6, 11), GridCell(6, 10), GridCell(6, 9),
        // Left arm bottom row (going left)
        GridCell(5, 8), GridCell(4, 8), GridCell(3, 8), GridCell(2, 8), GridCell(1, 8), GridCell(0, 8),
        // Left arm middle
        GridCell(0, 7),
        // Left arm top row (going right) — WHITE start at 13
        GridCell(0, 6), GridCell(1, 6), GridCell(2, 6), GridCell(3, 6), GridCell(4, 6), GridCell(5, 6),
        // Top arm left column (going up)
        GridCell(6, 5), GridCell(6, 4), GridCell(6, 3), GridCell(6, 2), GridCell(6, 1), GridCell(6, 0),
        // Top arm middle
        GridCell(7, 0),
        // Top arm right column (going down) — PINK start at 26
        GridCell(8, 0), GridCell(8, 1), GridCell(8, 2), GridCell(8, 3), GridCell(8, 4), GridCell(8, 5),
        // Right arm top row (going right)
        GridCell(9, 6), GridCell(10, 6), GridCell(11, 6), GridCell(12, 6), GridCell(13, 6), GridCell(14, 6),
        // Right arm middle
        GridCell(14, 7),
        // Right arm bottom row (going left) — BLACK start at 39
        GridCell(14, 8), GridCell(13, 8), GridCell(12, 8), GridCell(11, 8), GridCell(10, 8), GridCell(9, 8),
        // Bottom arm right column (going down)
        GridCell(8, 9), GridCell(8, 10), GridCell(8, 11), GridCell(8, 12), GridCell(8, 13), GridCell(8, 14),
        // Bottom arm middle
        GridCell(7, 14),
        // Bottom-left corner cell connecting cleanly back to index 0
        GridCell(6, 14)
    )

    // 4 start cells + 4 classic star cells spaced 8 tiles ahead of each start cell
    val START_INDICES: Map<PlayerFaction, Int> = mapOf(
        PlayerFaction.ORANGE to 0,
        PlayerFaction.WHITE to 13,
        PlayerFaction.PINK to 26,
        PlayerFaction.BLACK to 39
    )

    val STAR_INDICES: Set<Int> = setOf(8, 21, 34, 47)
    val SAFE_INDICES: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    // 5 colored home-stretch cells (steps 51..55) leading into the center 3x3 crown (step 56)
    val HOME_STRETCH: Map<PlayerFaction, List<GridCell>> = mapOf(
        PlayerFaction.ORANGE to listOf(
            GridCell(7, 13), GridCell(7, 12), GridCell(7, 11), GridCell(7, 10), GridCell(7, 9)
        ),
        PlayerFaction.WHITE to listOf(
            GridCell(1, 7), GridCell(2, 7), GridCell(3, 7), GridCell(4, 7), GridCell(5, 7)
        ),
        PlayerFaction.PINK to listOf(
            GridCell(7, 1), GridCell(7, 2), GridCell(7, 3), GridCell(7, 4), GridCell(7, 5)
        ),
        PlayerFaction.BLACK to listOf(
            GridCell(13, 7), GridCell(12, 7), GridCell(11, 7), GridCell(10, 7), GridCell(9, 7)
        )
    )

    // Exact center coordinates inside the 3x3 goal crown (cols 6..8, rows 6..8)
    val GOAL_POSITIONS: Map<PlayerFaction, Pair<Float, Float>> = mapOf(
        PlayerFaction.ORANGE to (7.5f to 8.35f),
        PlayerFaction.WHITE to (6.65f to 7.5f),
        PlayerFaction.PINK to (7.5f to 6.65f),
        PlayerFaction.BLACK to (8.35f to 7.5f)
    )

    // Home yard pawn coordinates (in 15x15 grid float units)
    fun yardSlotCenter(faction: PlayerFaction, tokenId: Int): Pair<Float, Float> {
        val (originCol, originRow) = when (faction) {
            PlayerFaction.ORANGE -> 0f to 9f
            PlayerFaction.WHITE -> 0f to 0f
            PlayerFaction.PINK -> 9f to 0f
            PlayerFaction.BLACK -> 9f to 9f
        }
        val offsets = listOf(
            2.1f to 2.1f,
            3.9f to 2.1f,
            2.1f to 3.9f,
            3.9f to 3.9f
        )
        val (ox, oy) = offsets[tokenId.coerceIn(0, 3)]
        return (originCol + ox) to (originRow + oy)
    }

    /** Returns float (gridX, gridY) center for any token step (-1..56). */
    fun tokenGridPosition(faction: PlayerFaction, tokenId: Int, step: Int): Pair<Float, Float> {
        return when {
            step == Token.YARD_STEP -> yardSlotCenter(faction, tokenId)
            step in 0..Token.LAST_OUTER_STEP -> {
                val cell = OUTER_PATH[(faction.startIndex + step) % 52]
                cell.centerX to cell.centerY
            }
            step in Token.HOME_STRETCH_START..Token.HOME_STRETCH_END -> {
                val cell = HOME_STRETCH.getValue(faction)[step - Token.HOME_STRETCH_START]
                cell.centerX to cell.centerY
            }
            else -> GOAL_POSITIONS.getValue(faction)
        }
    }

    fun entranceCell(faction: PlayerFaction): GridCell =
        OUTER_PATH[(faction.startIndex + Token.LAST_OUTER_STEP) % 52]

    fun startFactionForIndex(outerIndex: Int): PlayerFaction? =
        START_INDICES.entries.firstOrNull { it.value == outerIndex }?.key
}
