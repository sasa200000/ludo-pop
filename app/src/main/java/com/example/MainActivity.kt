package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.ui.LudoViewModel
import com.example.ui.components.ExitGameDialog
import com.example.ui.components.PopBottomBar
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SnakeScreen
import com.example.ui.theme.LudoPopTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LudoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LudoPopTheme(themeMode = state.stats.themeMode) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Crossfade(
                            targetState = state.screen,
                            animationSpec = tween(durationMillis = 220),
                            modifier = Modifier.fillMaxSize(),
                            label = "screen_crossfade"
                        ) { screen ->
                            when (screen) {
                                AppScreen.HOME -> {
                                    HomeScreen(
                                        state = state,
                                        onSelectMode = viewModel::selectMode,
                                        onSelectPlayers = viewModel::selectPlayerCount,
                                        onSelectOpponent = viewModel::selectOpponent,
                                        onSelectTheme = viewModel::setTheme,
                                        onToggleDisco = viewModel::toggleDiscoMode,
                                        onStartGame = viewModel::startNewGame,
                                        onResumeGame = viewModel::resumeGame,
                                        onToggleSound = viewModel::toggleSound,
                                        onOpenRules = { viewModel.toggleRulesSheet(true) }
                                    )
                                }
                                AppScreen.GAME -> {
                                    GameScreen(
                                        state = state,
                                        onBack = viewModel::requestBackFromGame,
                                        onDiceClick = viewModel::onDiceClicked,
                                        onTokenTapped = viewModel::onTokenTapped,
                                        onToggleSound = viewModel::toggleSound,
                                        onToggleDisco = viewModel::toggleDiscoMode,
                                        onOpenRules = { viewModel.toggleRulesSheet(true) },
                                        onSendReaction = viewModel::sendReaction,
                                        onRematch = viewModel::startNewGame,
                                        onGoHome = viewModel::confirmExitToHome
                                    )
                                }
                                AppScreen.SNAKE -> {
                                    SnakeScreen(
                                        highScore = state.stats.snakeHighScore,
                                        discoModeEnabled = state.stats.discoModeEnabled,
                                        onToggleDisco = viewModel::toggleDiscoMode,
                                        onGameEvent = viewModel::onSnakesLaddersEvent
                                    )
                                }
                                AppScreen.CHAT -> {
                                    ChatScreen(
                                        messages = state.chatMessages,
                                        onSendMessage = viewModel::sendLocalChatMessage,
                                        onClearMessages = viewModel::clearLocalChatMessages
                                    )
                                }
                            }
                        }

                        // Show 3-tab bottom bar on Lobby, Snake, and Chat (hidden in active Ludo board for max space)
                        if (state.screen != AppScreen.GAME) {
                            PopBottomBar(
                                currentScreen = state.screen,
                                onNavigate = viewModel::navigateTo,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }

                    if (state.showRulesSheet) {
                        RulesBottomSheet(onDismiss = { viewModel.toggleRulesSheet(false) })
                    }

                    if (state.showExitDialog) {
                        ExitGameDialog(
                            onConfirmExit = viewModel::confirmExitToHome,
                            onDismiss = viewModel::dismissExitDialog
                        )
                    }
                }
            }
        }
    }
}
