package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.GameFeedback
import com.example.data.StatsRepository
import com.example.game.LudoBoardCoords
import com.example.game.LudoEngine
import com.example.model.AppScreen
import com.example.model.BurstEffect
import com.example.model.FloatingPopup
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.LocalChatMessage
import com.example.model.OpponentType
import com.example.model.PlayerCount
import com.example.model.PlayerFaction
import com.example.model.PromptMessage
import com.example.model.ReactionBubble
import com.example.model.Token
import com.example.model.TurnPhase
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.PopBlack
import com.example.ui.theme.PopOrange
import com.example.ui.theme.PopPink
import com.example.ui.theme.PopWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class LudoViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepository = StatsRepository(application)
    private val feedback = GameFeedback(application)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var turnJob: Job? = null
    private var effectIdSeq = 0L
    private var configInitializedFromPrefs = false

    init {
        viewModelScope.launch {
            val initial = statsRepository.statsFlow.first()
            if (!configInitializedFromPrefs) {
                configInitializedFromPrefs = true
                _uiState.update { state ->
                    state.copy(
                        stats = initial,
                        config = statsRepository.configFromStats(initial)
                    )
                }
            }
            statsRepository.statsFlow.collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
        viewModelScope.launch {
            statsRepository.chatMessagesFlow.collect { msgs ->
                _uiState.update { it.copy(chatMessages = msgs) }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        tapFeedback()
        _uiState.update { it.copy(screen = screen, showExitDialog = false) }
    }

    fun setTheme(mode: AppThemeMode) {
        tapFeedback()
        viewModelScope.launch { statsRepository.setThemeMode(mode) }
    }

    fun toggleDiscoMode() {
        val next = !_uiState.value.stats.discoModeEnabled
        tapFeedback()
        viewModelScope.launch { statsRepository.setDiscoModeEnabled(next) }
    }

    fun onSnakeGameOver(score: Int) {
        feedback.playForfeit(
            soundEnabled = _uiState.value.stats.soundEnabled,
            hapticsEnabled = _uiState.value.stats.hapticsEnabled
        )
        if (score > _uiState.value.stats.snakeHighScore) {
            feedback.playGoal(
                soundEnabled = _uiState.value.stats.soundEnabled,
                hapticsEnabled = _uiState.value.stats.hapticsEnabled
            )
            viewModelScope.launch { statsRepository.updateSnakeHighScore(score) }
        }
    }

    fun onSnakesLaddersEvent(eventType: String) {
        val sound = _uiState.value.stats.soundEnabled
        val haptics = _uiState.value.stats.hapticsEnabled
        when (eventType) {
            "tick" -> feedback.playDiceTick(sound, haptics)
            "land_six" -> feedback.playDiceLand(isSix = true, sound, haptics)
            "land" -> feedback.playDiceLand(isSix = false, sound, haptics)
            "hop" -> feedback.playStepHop(stepNum = Random.nextInt(0, 6), sound)
            "ladder" -> feedback.playGoal(sound, haptics)
            "snake" -> feedback.playForfeit(sound, haptics)
            "win" -> {
                feedback.playVictory(sound, haptics)
                val nextWins = _uiState.value.stats.snakeHighScore + 1
                viewModelScope.launch { statsRepository.updateSnakeHighScore(nextWins) }
            }
            "lose" -> feedback.playForfeit(sound, haptics)
        }
    }

    fun onSnakeEat(isBonus: Boolean) {
        if (isBonus) {
            feedback.playGoal(
                soundEnabled = _uiState.value.stats.soundEnabled,
                hapticsEnabled = _uiState.value.stats.hapticsEnabled
            )
        } else {
            feedback.playStepHop(
                stepNum = Random.nextInt(0, 6),
                soundEnabled = _uiState.value.stats.soundEnabled
            )
        }
    }

    fun sendLocalChatMessage(rawText: String) {
        val clean = rawText.trim()
        if (clean.isEmpty()) return
        tapFeedback()
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val msg = LocalChatMessage(
            id = System.currentTimeMillis(),
            text = clean,
            timeText = timeText
        )
        val updated = (_uiState.value.chatMessages + msg).takeLast(40)
        _uiState.update { it.copy(chatMessages = updated) }
        viewModelScope.launch { statsRepository.saveChatMessages(updated) }
    }

    fun clearLocalChatMessages() {
        tapFeedback()
        _uiState.update { it.copy(chatMessages = emptyList()) }
        viewModelScope.launch { statsRepository.saveChatMessages(emptyList()) }
    }

    fun selectMode(mode: GameMode) {
        tapFeedback()
        updateConfig { it.copy(mode = mode) }
    }

    fun selectPlayerCount(playerCount: PlayerCount) {
        tapFeedback()
        updateConfig { it.copy(playerCount = playerCount) }
    }

    fun selectOpponent(opponentType: OpponentType) {
        tapFeedback()
        updateConfig { it.copy(opponentType = opponentType) }
    }

    private fun updateConfig(transform: (GameConfig) -> GameConfig) {
        val next = transform(_uiState.value.config)
        _uiState.update { it.copy(config = next) }
        viewModelScope.launch { statsRepository.savePreferredConfig(next) }
    }

    fun startNewGame() {
        tapFeedback()
        turnJob?.cancel()
        val config = _uiState.value.config
        val players = LudoEngine.createPlayers(config)
        _uiState.update { state ->
            state.copy(
                screen = AppScreen.GAME,
                players = players,
                activePlayerIndex = 0,
                diceValue = 6,
                displayDiceValue = 6,
                consecutiveSixes = 0,
                turnCount = 1,
                turnPhase = TurnPhase.ROLL_DICE,
                legalTokenIds = emptySet(),
                movingTokenKey = null,
                movingGridPos = null,
                prompt = PromptMessage(R.string.prompt_roll_dice),
                winnerFaction = null,
                activePopup = null,
                activeBurst = null,
                reactionBubbles = emptyList(),
                showExitDialog = false,
                hasActiveMatch = true
            )
        }
        maybeTriggerBotTurn()
    }

    fun resumeGame() {
        tapFeedback()
        if (_uiState.value.hasActiveMatch && _uiState.value.players.isNotEmpty()) {
            _uiState.update { it.copy(screen = AppScreen.GAME, showExitDialog = false) }
            maybeTriggerBotTurn()
        } else {
            startNewGame()
        }
    }

    fun requestBackFromGame() {
        tapFeedback()
        val state = _uiState.value
        if (state.turnPhase == TurnPhase.GAME_OVER) {
            confirmExitToHome()
        } else {
            _uiState.update { it.copy(showExitDialog = true) }
        }
    }

    fun dismissExitDialog() {
        tapFeedback()
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun confirmExitToHome() {
        tapFeedback()
        turnJob?.cancel()
        val finished = _uiState.value.turnPhase == TurnPhase.GAME_OVER
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                showExitDialog = false,
                hasActiveMatch = if (finished) false else it.hasActiveMatch
            )
        }
    }

    fun toggleRulesSheet(show: Boolean) {
        tapFeedback()
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun toggleSound() {
        val next = !_uiState.value.stats.soundEnabled
        viewModelScope.launch { statsRepository.setSoundEnabled(next) }
        if (next) feedback.playTap(soundEnabled = true, hapticsEnabled = _uiState.value.stats.hapticsEnabled)
    }

    fun toggleHaptics() {
        val next = !_uiState.value.stats.hapticsEnabled
        viewModelScope.launch { statsRepository.setHapticsEnabled(next) }
        if (next) feedback.playTap(soundEnabled = false, hapticsEnabled = true)
    }

    fun sendReaction(emoji: String) {
        tapFeedback()
        val state = _uiState.value
        val activeFaction = state.activePlayer?.let {
            if (!it.isBot) it.faction else state.players.firstOrNull { p -> !p.isBot }?.faction ?: it.faction
        } ?: return
        spawnReaction(activeFaction, emoji)
    }

    private fun spawnReaction(faction: PlayerFaction, emoji: String) {
        val id = ++effectIdSeq
        val bubble = ReactionBubble(id = id, faction = faction, emoji = emoji)
        _uiState.update { state ->
            state.copy(reactionBubbles = (state.reactionBubbles + bubble).takeLast(4))
        }
        viewModelScope.launch {
            delay(1800)
            _uiState.update { state ->
                state.copy(reactionBubbles = state.reactionBubbles.filterNot { it.id == id })
            }
        }
    }

    fun onDiceClicked() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.ROLL_DICE) return
        val active = state.activePlayer ?: return
        if (active.isBot) return
        rollDiceInternal()
    }

    private fun rollDiceInternal() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.ROLLING,
                    legalTokenIds = emptySet(),
                    diceSpinTick = it.diceSpinTick + 1
                )
            }

            // Crisp tumbling frames
            repeat(7) { frame ->
                val fakeFace = Random.nextInt(1, 7)
                _uiState.update { it.copy(displayDiceValue = fakeFace) }
                feedback.playDiceTick(
                    soundEnabled = _uiState.value.stats.soundEnabled,
                    hapticsEnabled = _uiState.value.stats.hapticsEnabled && frame % 2 == 0
                )
                delay(55L + frame * 10L)
            }

            val finalDice = Random.nextInt(1, 7)
            val stateAfterRoll = _uiState.value
            val activeIdx = stateAfterRoll.activePlayerIndex
            val active = stateAfterRoll.players.getOrNull(activeIdx) ?: return@launch

            val updatedSixes = if (finalDice == 6) stateAfterRoll.consecutiveSixes + 1 else 0
            val playersWithSixCount = stateAfterRoll.players.mapIndexed { idx, p ->
                if (idx == activeIdx && finalDice == 6) p.copy(sixesRolled = p.sixesRolled + 1) else p
            }

            feedback.playDiceLand(
                isSix = finalDice == 6,
                soundEnabled = stateAfterRoll.stats.soundEnabled,
                hapticsEnabled = stateAfterRoll.stats.hapticsEnabled
            )

            _uiState.update {
                it.copy(
                    players = playersWithSixCount,
                    diceValue = finalDice,
                    displayDiceValue = finalDice,
                    consecutiveSixes = updatedSixes
                )
            }

            // Classic rule: Three 6s in a row forfeits the turn!
            if (updatedSixes >= 3) {
                feedback.playForfeit(
                    soundEnabled = _uiState.value.stats.soundEnabled,
                    hapticsEnabled = _uiState.value.stats.hapticsEnabled
                )
                showPopup(
                    textResId = R.string.popup_skip,
                    gridX = 7.5f,
                    gridY = 7.5f,
                    color = PopBlack,
                    inkColor = PopWhite
                )
                _uiState.update {
                    it.copy(prompt = PromptMessage(R.string.prompt_three_sixes))
                }
                if (active.isBot) spawnReaction(active.faction, "😅")
                delay(900)
                advanceToNextPlayer()
                return@launch
            }

            if (finalDice == 6) {
                val (gx, gy) = LudoBoardCoords.yardSlotCenter(active.faction, 0)
                showPopup(
                    textResId = R.string.popup_six,
                    gridX = gx.coerceIn(2f, 13f),
                    gridY = gy.coerceIn(2f, 13f),
                    color = active.faction.primary,
                    inkColor = active.faction.onPrimary
                )
            }

            val legal = LudoEngine.legalMoves(playersWithSixCount[activeIdx], finalDice)
            if (legal.isEmpty()) {
                _uiState.update {
                    it.copy(prompt = PromptMessage(R.string.prompt_no_moves))
                }
                delay(780)
                advanceToNextPlayer()
                return@launch
            }

            if (active.isBot) {
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.SELECT_TOKEN,
                        legalTokenIds = legal.map { t -> t.id }.toSet(),
                        prompt = PromptMessage(R.string.prompt_bot_thinking)
                    )
                }
                delay(380)
                val chosenId = LudoEngine.chooseBestBotToken(playersWithSixCount, activeIdx, finalDice)
                    ?: legal.first().id
                executeMove(chosenId)
            } else if (legal.size == 1) {
                // Zero-friction auto-move when only one token can legally move
                val solo = legal.first()
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.SELECT_TOKEN,
                        legalTokenIds = setOf(solo.id),
                        prompt = PromptMessage(R.string.prompt_select_token)
                    )
                }
                delay(260)
                executeMove(solo.id)
            } else {
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.SELECT_TOKEN,
                        legalTokenIds = legal.map { t -> t.id }.toSet(),
                        prompt = PromptMessage(R.string.prompt_select_token)
                    )
                }
            }
        }
    }

    fun onTokenTapped(faction: PlayerFaction, tokenId: Int) {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.SELECT_TOKEN) return
        val active = state.activePlayer ?: return
        if (active.isBot || active.faction != faction) return
        if (tokenId !in state.legalTokenIds) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            executeMove(tokenId)
        }
    }

    private suspend fun executeMove(tokenId: Int) {
        val state = _uiState.value
        val activeIdx = state.activePlayerIndex
        val active = state.players.getOrNull(activeIdx) ?: return
        val dice = state.diceValue
        val originalToken = active.tokens.firstOrNull { it.id == tokenId } ?: return

        val outcome = LudoEngine.applyMove(state.players, activeIdx, tokenId, dice)
        val tokenKey = "${active.faction.name}_$tokenId"

        _uiState.update {
            it.copy(
                turnPhase = TurnPhase.MOVING,
                legalTokenIds = emptySet(),
                movingTokenKey = tokenKey
            )
        }

        // Smooth hop-by-hop interpolation along exact board squares
        var prevPos = LudoBoardCoords.tokenGridPosition(active.faction, tokenId, originalToken.step)
        outcome.pathSteps.forEachIndexed { i, step ->
            val targetPos = LudoBoardCoords.tokenGridPosition(active.faction, tokenId, step)
            val subFrames = if (originalToken.isInYard && i == 0) 6 else 4
            for (f in 1..subFrames) {
                val t = f.toFloat() / subFrames
                val arcLift = kotlin.math.sin(t * kotlin.math.PI).toFloat() * 0.42f
                val ix = prevPos.first + (targetPos.first - prevPos.first) * t
                val iy = prevPos.second + (targetPos.second - prevPos.second) * t - arcLift
                _uiState.update { it.copy(movingGridPos = ix to iy) }
                delay(24)
            }
            feedback.playStepHop(stepNum = i, soundEnabled = _uiState.value.stats.soundEnabled)
            prevPos = targetPos
        }

        // Commit outcome position
        val destPos = LudoBoardCoords.tokenGridPosition(active.faction, tokenId, outcome.movedToken.step)
        _uiState.update {
            it.copy(
                players = outcome.updatedPlayers,
                movingTokenKey = null,
                movingGridPos = null
            )
        }

        // Hit effects & juicy feedback
        if (outcome.capturedCount > 0) {
            feedback.playCapture(
                soundEnabled = _uiState.value.stats.soundEnabled,
                hapticsEnabled = _uiState.value.stats.hapticsEnabled
            )
            triggerBurst(destPos.first, destPos.second, PopPink)
            showPopup(
                textResId = R.string.popup_capture,
                gridX = destPos.first,
                gridY = destPos.second,
                color = PopPink,
                inkColor = PopWhite
            )
            _uiState.update {
                it.copy(
                    screenShakeTick = it.screenShakeTick + 1,
                    prompt = PromptMessage(R.string.prompt_captured)
                )
            }
            if (active.isBot) spawnReaction(active.faction, "🔥")
            delay(650)
        } else if (outcome.reachedGoal) {
            feedback.playGoal(
                soundEnabled = _uiState.value.stats.soundEnabled,
                hapticsEnabled = _uiState.value.stats.hapticsEnabled
            )
            triggerBurst(destPos.first, destPos.second, PopOrange)
            showPopup(
                textResId = R.string.popup_goal,
                gridX = destPos.first,
                gridY = destPos.second,
                color = PopOrange,
                inkColor = PopWhite
            )
            _uiState.update { it.copy(prompt = PromptMessage(R.string.prompt_finished_token)) }
            spawnReaction(active.faction, "👑")
            delay(550)
        } else if (outcome.landedOnSafe && outcome.movedToken.step != Token.YARD_STEP && !originalToken.isInYard) {
            feedback.playSafe(soundEnabled = _uiState.value.stats.soundEnabled)
            showPopup(
                textResId = R.string.popup_safe,
                gridX = destPos.first,
                gridY = destPos.second,
                color = PopBlack,
                inkColor = PopWhite
            )
        }

        // Victory check
        if (outcome.winnerFaction != null) {
            feedback.playVictory(
                soundEnabled = _uiState.value.stats.soundEnabled,
                hapticsEnabled = _uiState.value.stats.hapticsEnabled
            )
            val humanWon = outcome.updatedPlayers.any { !it.isBot && it.faction == outcome.winnerFaction }
            val humanCaptures = outcome.updatedPlayers.firstOrNull { !it.isBot }?.captures ?: 0
            viewModelScope.launch {
                statsRepository.recordMatchResult(
                    humanWon = if (state.config.opponentType == OpponentType.BOT) humanWon else true,
                    humanCaptures = humanCaptures
                )
            }
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.GAME_OVER,
                    winnerFaction = outcome.winnerFaction,
                    hasActiveMatch = false
                )
            }
            return
        }

        if (outcome.grantedBonusTurn) {
            val bonusPrompt = if (dice == 6) R.string.prompt_bonus_six else R.string.prompt_extra_turn
            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.ROLL_DICE,
                    prompt = PromptMessage(bonusPrompt)
                )
            }
            maybeTriggerBotTurn()
        } else {
            advanceToNextPlayer()
        }
    }

    private fun advanceToNextPlayer() {
        val state = _uiState.value
        if (state.players.isEmpty()) return
        val nextIndex = (state.activePlayerIndex + 1) % state.players.size
        val nextPlayer = state.players[nextIndex]
        _uiState.update {
            it.copy(
                activePlayerIndex = nextIndex,
                consecutiveSixes = 0,
                turnCount = it.turnCount + 1,
                turnPhase = TurnPhase.ROLL_DICE,
                legalTokenIds = emptySet(),
                prompt = if (nextPlayer.isBot) {
                    PromptMessage(R.string.prompt_bot_thinking)
                } else {
                    PromptMessage(R.string.prompt_roll_dice)
                }
            )
        }
        maybeTriggerBotTurn()
    }

    private fun maybeTriggerBotTurn() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.ROLL_DICE) return
        val active = state.activePlayer ?: return
        if (!active.isBot) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            delay(520)
            rollDiceInternal()
        }
    }

    private fun showPopup(
        textResId: Int,
        gridX: Float,
        gridY: Float,
        color: androidx.compose.ui.graphics.Color,
        inkColor: androidx.compose.ui.graphics.Color
    ) {
        val id = ++effectIdSeq
        _uiState.update {
            it.copy(
                activePopup = FloatingPopup(
                    id = id,
                    textResId = textResId,
                    gridX = gridX,
                    gridY = gridY,
                    color = color,
                    inkColor = inkColor
                )
            )
        }
        viewModelScope.launch {
            delay(1050)
            _uiState.update { state ->
                if (state.activePopup?.id == id) state.copy(activePopup = null) else state
            }
        }
    }

    private fun triggerBurst(gridX: Float, gridY: Float, color: androidx.compose.ui.graphics.Color) {
        val id = ++effectIdSeq
        _uiState.update {
            it.copy(activeBurst = BurstEffect(id = id, gridX = gridX, gridY = gridY, color = color))
        }
        viewModelScope.launch {
            delay(650)
            _uiState.update { state ->
                if (state.activeBurst?.id == id) state.copy(activeBurst = null) else state
            }
        }
    }

    private fun tapFeedback() {
        val stats = _uiState.value.stats
        feedback.playTap(soundEnabled = stats.soundEnabled, hapticsEnabled = stats.hapticsEnabled)
    }

    override fun onCleared() {
        super.onCleared()
        turnJob?.cancel()
    }
}
