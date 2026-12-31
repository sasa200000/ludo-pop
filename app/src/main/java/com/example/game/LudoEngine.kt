package com.example.game

import com.example.model.GameConfig
import com.example.model.OpponentType
import com.example.model.PlayerCount
import com.example.model.PlayerFaction
import com.example.model.PlayerState
import com.example.model.Token

data class MoveOutcome(
    val updatedPlayers: List<PlayerState>,
    val movedToken: Token,
    val pathSteps: List<Int>,
    val capturedCount: Int,
    val reachedGoal: Boolean,
    val landedOnSafe: Boolean,
    val grantedBonusTurn: Boolean,
    val winnerFaction: PlayerFaction?
)

object LudoEngine {

    fun createPlayers(config: GameConfig): List<PlayerState> {
        val factions = when (config.playerCount) {
            PlayerCount.TWO -> listOf(PlayerFaction.ORANGE, PlayerFaction.PINK)
            PlayerCount.FOUR -> listOf(
                PlayerFaction.ORANGE,
                PlayerFaction.WHITE,
                PlayerFaction.PINK,
                PlayerFaction.BLACK
            )
        }
        return factions.mapIndexed { index, faction ->
            val isBot = config.opponentType == OpponentType.BOT && index != 0
            val tokens = List(config.mode.tokensPerPlayer) { tokenId ->
                Token(id = tokenId, faction = faction, step = Token.YARD_STEP)
            }
            PlayerState(faction = faction, isBot = isBot, tokens = tokens)
        }
    }

    fun canMoveToken(token: Token, dice: Int): Boolean {
        if (token.isFinished) return false
        return if (token.isInYard) {
            dice == 6
        } else {
            token.step + dice <= Token.GOAL_STEP
        }
    }

    fun legalMoves(player: PlayerState, dice: Int): List<Token> =
        player.tokens.filter { canMoveToken(it, dice) }

    fun applyMove(
        players: List<PlayerState>,
        playerIndex: Int,
        tokenId: Int,
        dice: Int
    ): MoveOutcome {
        val activePlayer = players[playerIndex]
        val token = activePlayer.tokens.first { it.id == tokenId }
        val targetStep = if (token.isInYard) 0 else token.step + dice

        val pathSteps = if (token.isInYard) {
            listOf(0)
        } else {
            ((token.step + 1)..targetStep).toList()
        }

        val movedToken = token.copy(step = targetStep)
        val targetOuterIndex = movedToken.outerTrackIndex()
        val landedOnSafe = targetOuterIndex != null && targetOuterIndex in LudoBoardCoords.SAFE_INDICES
        val reachedGoal = movedToken.isFinished

        var capturedCount = 0
        val newPlayers = players.mapIndexed { idx, p ->
            if (idx == playerIndex) {
                val nextTokens = p.tokens.map { if (it.id == tokenId) movedToken else it }
                p.copy(tokens = nextTokens)
            } else {
                if (targetOuterIndex != null && !landedOnSafe) {
                    val opponentsOnCell = p.tokens.filter { it.outerTrackIndex() == targetOuterIndex }
                    if (opponentsOnCell.isNotEmpty()) {
                        capturedCount += opponentsOnCell.size
                        val knockedBack = p.tokens.map {
                            if (it.outerTrackIndex() == targetOuterIndex) {
                                it.copy(step = Token.YARD_STEP)
                            } else it
                        }
                        p.copy(tokens = knockedBack)
                    } else p
                } else p
            }
        }.let { list ->
            if (capturedCount > 0) {
                list.mapIndexed { idx, p ->
                    if (idx == playerIndex) p.copy(captures = p.captures + capturedCount) else p
                }
            } else list
        }

        val updatedActive = newPlayers[playerIndex]
        val winner = if (updatedActive.allFinished) updatedActive.faction else null
        val bonusTurn = winner == null && (dice == 6 || capturedCount > 0 || reachedGoal)

        return MoveOutcome(
            updatedPlayers = newPlayers,
            movedToken = movedToken,
            pathSteps = pathSteps,
            capturedCount = capturedCount,
            reachedGoal = reachedGoal,
            landedOnSafe = landedOnSafe,
            grantedBonusTurn = bonusTurn,
            winnerFaction = winner
        )
    }

    /**
     * Heuristic smart bot so solo games feel thrilling, fair, and alive.
     */
    fun chooseBestBotToken(
        players: List<PlayerState>,
        playerIndex: Int,
        dice: Int
    ): Int? {
        val player = players[playerIndex]
        val options = legalMoves(player, dice)
        if (options.isEmpty()) return null
        if (options.size == 1) return options.first().id

        return options.maxByOrNull { token ->
            var score = 0
            val targetStep = if (token.isInYard) 0 else token.step + dice

            // Reaching crown is highest priority
            if (targetStep == Token.GOAL_STEP) score += 2000

            // Bringing a fresh pawn out on a 6 is very valuable
            if (token.isInYard) score += 620

            // Entering home stretch protects from captures forever
            if (token.step < Token.HOME_STRETCH_START && targetStep >= Token.HOME_STRETCH_START) {
                score += 520
            }

            // Capturing an opponent pawn
            if (targetStep in 0..Token.LAST_OUTER_STEP) {
                val targetOuter = (player.faction.startIndex + targetStep) % 52
                val isSafe = targetOuter in LudoBoardCoords.SAFE_INDICES
                if (isSafe) score += 180

                val captureVictim = !isSafe && players.any { other ->
                    other.faction != player.faction && other.tokens.any { it.outerTrackIndex() == targetOuter }
                }
                if (captureVictim) score += 1200

                // Check if leaving a dangerous spot where an opponent is behind us within 6 tiles
                if (token.isOnOuterTrack) {
                    val curOuter = token.outerTrackIndex()!!
                    val currentlySafe = curOuter in LudoBoardCoords.SAFE_INDICES
                    if (!currentlySafe && isThreatened(players, player.faction, curOuter)) {
                        score += 290
                    }
                    if (!isSafe && isThreatened(players, player.faction, targetOuter)) {
                        score -= 220
                    }
                }
            }

            // Slight preference for advancing the leading pawn
            score += targetStep * 3
            score
        }?.id
    }

    private fun isThreatened(
        players: List<PlayerState>,
        myFaction: PlayerFaction,
        outerIndex: Int
    ): Boolean {
        return players.any { other ->
            other.faction != myFaction && other.tokens.any { enemy ->
                val enemyOuter = enemy.outerTrackIndex() ?: return@any false
                val dist = (outerIndex - enemyOuter + 52) % 52
                dist in 1..6
            }
        }
    }
}
