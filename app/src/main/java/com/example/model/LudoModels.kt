package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopBlackSoft
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopOrangeDeep
import com.example.ui.theme.PopOrangeSoft
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopPinkDeep
import com.example.ui.theme.PopPinkSoft
import com.example.ui.theme.PopWhite
import com.example.ui.theme.PopWhiteTrack

/**
 * Four Ludo factions strictly aligned with the White, Orange, Pink, and Black aesthetic.
 * Order follows clockwise turn progression starting from Bottom-Left (Orange).
 * In 2-player mode, ORANGE (0) faces PINK (26) diagonally opposite for symmetric 26-step races.
 */
enum class PlayerFaction(
    val startIndex: Int,
    val nameResId: Int,
    val primary: Color,
    val softSurface: Color,
    val deepAccent: Color,
    val onPrimary: Color,
    val tokenTrim: Color
) {
    ORANGE(
        startIndex = 0,
        nameResId = R.string.player_orange,
        primary = PopOrange,
        softSurface = PopOrangeSoft,
        deepAccent = PopOrangeDeep,
        onPrimary = PopWhite,
        tokenTrim = PopBlack
    ),
    WHITE(
        startIndex = 13,
        nameResId = R.string.player_white,
        primary = PopWhite,
        softSurface = PopWhiteTrack,
        deepAccent = PopBlack,
        onPrimary = PopBlack,
        tokenTrim = PopPink
    ),
    PINK(
        startIndex = 26,
        nameResId = R.string.player_pink,
        primary = PopPink,
        softSurface = PopPinkSoft,
        deepAccent = PopPinkDeep,
        onPrimary = PopWhite,
        tokenTrim = PopBlack
    ),
    BLACK(
        startIndex = 39,
        nameResId = R.string.player_black,
        primary = PopBlack,
        softSurface = PopBlackSoft,
        deepAccent = PopBlack,
        onPrimary = PopWhite,
        tokenTrim = PopOrange
    )
}

enum class GameMode(val tokensPerPlayer: Int) {
    QUICK(2),
    CLASSIC(4)
}

enum class PlayerCount(val count: Int) {
    TWO(2),
    FOUR(4)
}

enum class OpponentType {
    BOT,
    LOCAL
}

data class GameConfig(
    val mode: GameMode = GameMode.QUICK,
    val playerCount: PlayerCount = PlayerCount.TWO,
    val opponentType: OpponentType = OpponentType.BOT
)

/**
 * A single pawn belonging to a faction.
 * step = -1 -> inside home yard
 * step = 0..50 -> outer clockwise track relative to faction's startIndex
 * step = 51..55 -> colored home stretch column
 * step = 56 -> finished in center goal crown
 */
data class Token(
    val id: Int,
    val faction: PlayerFaction,
    val step: Int = -1
) {
    val isInYard: Boolean get() = step == -1
    val isFinished: Boolean get() = step == GOAL_STEP
    val isOnOuterTrack: Boolean get() = step in 0..50

    fun outerTrackIndex(): Int? = if (isOnOuterTrack) (faction.startIndex + step) % 52 else null

    companion object {
        const val YARD_STEP = -1
        const val LAST_OUTER_STEP = 50
        const val HOME_STRETCH_START = 51
        const val HOME_STRETCH_END = 55
        const val GOAL_STEP = 56
    }
}

data class PlayerState(
    val faction: PlayerFaction,
    val isBot: Boolean,
    val tokens: List<Token>,
    val captures: Int = 0,
    val sixesRolled: Int = 0,
    val finishedRank: Int? = null
) {
    val finishedCount: Int get() = tokens.count { it.isFinished }
    val allFinished: Boolean get() = tokens.all { it.isFinished }
}

enum class TurnPhase {
    ROLL_DICE,
    ROLLING,
    SELECT_TOKEN,
    MOVING,
    GAME_OVER
}

data class FloatingPopup(
    val id: Long,
    val textResId: Int,
    val gridX: Float,
    val gridY: Float,
    val color: Color,
    val inkColor: Color
)

data class BurstEffect(
    val id: Long,
    val gridX: Float,
    val gridY: Float,
    val color: Color
)

data class ReactionBubble(
    val id: Long,
    val faction: PlayerFaction,
    val emoji: String
)

data class LocalChatMessage(
    val id: Long,
    val text: String,
    val timeText: String
)

data class GameStats(
    val wins: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCaptures: Int = 0,
    val snakeHighScore: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val discoModeEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.BLUE,
    val preferredQuickMode: Boolean = true,
    val preferredFourPlayers: Boolean = false,
    val preferredVsBot: Boolean = true
)

enum class AppScreen {
    HOME,
    GAME,
    SNAKE,
    CHAT
}

data class PromptMessage(
    val resId: Int,
    val argFaction: PlayerFaction? = null
)

data class GameUiState(
    val screen: AppScreen = AppScreen.HOME,
    val config: GameConfig = GameConfig(),
    val players: List<PlayerState> = emptyList(),
    val activePlayerIndex: Int = 0,
    val diceValue: Int = 6,
    val displayDiceValue: Int = 6,
    val diceSpinTick: Int = 0,
    val consecutiveSixes: Int = 0,
    val turnCount: Int = 1,
    val turnPhase: TurnPhase = TurnPhase.ROLL_DICE,
    val legalTokenIds: Set<Int> = emptySet(),
    val movingTokenKey: String? = null,
    val movingGridPos: Pair<Float, Float>? = null,
    val prompt: PromptMessage = PromptMessage(R.string.prompt_roll_dice),
    val winnerFaction: PlayerFaction? = null,
    val screenShakeTick: Int = 0,
    val activePopup: FloatingPopup? = null,
    val activeBurst: BurstEffect? = null,
    val reactionBubbles: List<ReactionBubble> = emptyList(),
    val chatMessages: List<LocalChatMessage> = emptyList(),
    val showRulesSheet: Boolean = false,
    val showExitDialog: Boolean = false,
    val stats: GameStats = GameStats(),
    val hasActiveMatch: Boolean = false
) {
    val activePlayer: PlayerState? get() = players.getOrNull(activePlayerIndex)
}
