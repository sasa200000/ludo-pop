package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.GameStats
import com.example.model.LocalChatMessage
import com.example.model.OpponentType
import com.example.model.PlayerCount
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.ludoDataStore by preferencesDataStore(name = "ludo_pop_prefs")

class StatsRepository(private val context: Context) {

    private object Keys {
        val WINS = intPreferencesKey("wins")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_CAPTURES = intPreferencesKey("total_captures")
        val SNAKE_BEST = intPreferencesKey("snake_best")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DISCO_ENABLED = booleanPreferencesKey("disco_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QUICK_MODE = booleanPreferencesKey("quick_mode")
        val FOUR_PLAYERS = booleanPreferencesKey("four_players")
        val VS_BOT = booleanPreferencesKey("vs_bot")
        val LOCAL_CHAT_JSON = stringPreferencesKey("local_chat_json")
    }

    val statsFlow: Flow<GameStats> = context.ludoDataStore.data.map { prefs ->
        GameStats(
            wins = prefs[Keys.WINS] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            totalCaptures = prefs[Keys.TOTAL_CAPTURES] ?: 0,
            snakeHighScore = prefs[Keys.SNAKE_BEST] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            discoModeEnabled = prefs[Keys.DISCO_ENABLED] ?: true,
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            preferredQuickMode = prefs[Keys.QUICK_MODE] ?: true,
            preferredFourPlayers = prefs[Keys.FOUR_PLAYERS] ?: false,
            preferredVsBot = prefs[Keys.VS_BOT] ?: true
        )
    }

    val chatMessagesFlow: Flow<List<LocalChatMessage>> = context.ludoDataStore.data.map { prefs ->
        val raw = prefs[Keys.LOCAL_CHAT_JSON] ?: return@map emptyList()
        decodeMessages(raw)
    }

    suspend fun recordMatchResult(humanWon: Boolean, humanCaptures: Int) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.TOTAL_CAPTURES] = (prefs[Keys.TOTAL_CAPTURES] ?: 0) + humanCaptures
            if (humanWon) {
                val newWins = (prefs[Keys.WINS] ?: 0) + 1
                val newStreak = (prefs[Keys.CURRENT_STREAK] ?: 0) + 1
                val best = maxOf(prefs[Keys.BEST_STREAK] ?: 0, newStreak)
                prefs[Keys.WINS] = newWins
                prefs[Keys.CURRENT_STREAK] = newStreak
                prefs[Keys.BEST_STREAK] = best
            } else {
                prefs[Keys.CURRENT_STREAK] = 0
            }
        }
    }

    suspend fun updateSnakeHighScore(score: Int) {
        context.ludoDataStore.edit { prefs ->
            val current = prefs[Keys.SNAKE_BEST] ?: 0
            if (score > current) {
                prefs[Keys.SNAKE_BEST] = score
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setDiscoModeEnabled(enabled: Boolean) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.DISCO_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }

    suspend fun savePreferredConfig(config: GameConfig) {
        context.ludoDataStore.edit { prefs ->
            prefs[Keys.QUICK_MODE] = config.mode == GameMode.QUICK
            prefs[Keys.FOUR_PLAYERS] = config.playerCount == PlayerCount.FOUR
            prefs[Keys.VS_BOT] = config.opponentType == OpponentType.BOT
        }
    }

    suspend fun saveChatMessages(messages: List<LocalChatMessage>) {
        context.ludoDataStore.edit { prefs ->
            val array = JSONArray()
            messages.takeLast(40).forEach { msg ->
                val obj = JSONObject().apply {
                    put("id", msg.id)
                    put("text", msg.text)
                    put("time", msg.timeText)
                }
                array.put(obj)
            }
            prefs[Keys.LOCAL_CHAT_JSON] = array.toString()
        }
    }

    private fun decodeMessages(raw: String): List<LocalChatMessage> {
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val text = obj.optString("text", "")
                    if (text.isNotBlank()) {
                        add(
                            LocalChatMessage(
                                id = obj.optLong("id", i.toLong()),
                                text = text,
                                timeText = obj.optString("time", "")
                            )
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun configFromStats(stats: GameStats): GameConfig = GameConfig(
        mode = if (stats.preferredQuickMode) GameMode.QUICK else GameMode.CLASSIC,
        playerCount = if (stats.preferredFourPlayers) PlayerCount.FOUR else PlayerCount.TWO,
        opponentType = if (stats.preferredVsBot) OpponentType.BOT else OpponentType.LOCAL
    )
}
