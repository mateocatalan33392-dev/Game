package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Screen
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    BoxWithNavigation(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BoxWithNavigation(modifier: Modifier = Modifier) {
    val viewModel: GameViewModel = viewModel()

    // Collect flow states reactively with lifecycle tracking
    val screen by viewModel.currentScreen.collectAsState()
    val p1 by viewModel.player1.collectAsState()
    val p2 by viewModel.player2.collectAsState()
    val activeGame by viewModel.activeGame.collectAsState()
    val mode by viewModel.currentGameMode.collectAsState()
    val roundOutcome by viewModel.roundOutcome.collectAsState()
    val matchHistory by viewModel.matchHistory.collectAsState()

    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize()
    ) {
        when (screen) {
            Screen.MAIN_MENU -> {
                MainMenuScreen(
                    viewModel = viewModel,
                    p1 = p1,
                    p2 = p2,
                    onNavigateToConfig = { viewModel.navigateTo(Screen.PLAYER_CONFIG) },
                    onNavigateToHistory = { viewModel.navigateTo(Screen.HISTORY) },
                    onStartTournament = { viewModel.startTournament() },
                    onStartQuickPlay = { gameType -> viewModel.startQuickPlay(gameType) }
                )
            }
            Screen.PLAYER_CONFIG -> {
                PlayerConfigScreen(
                    p1 = p1,
                    p2 = p2,
                    onSaveConfig = { n1, c1, i1, n2, c2, i2 ->
                        viewModel.configurePlayers(n1, c1, i1, n2, c2, i2)
                    },
                    onBack = { viewModel.navigateTo(Screen.MAIN_MENU) }
                )
            }
            Screen.HISTORY -> {
                HistoryScreen(
                    matches = matchHistory,
                    onClearHistory = { viewModel.clearAllHistory() },
                    onBack = { viewModel.navigateTo(Screen.MAIN_MENU) }
                )
            }
            Screen.GAME_PLAY -> {
                activeGame?.let { game ->
                    GamePlayScreen(
                        viewModel = viewModel,
                        p1 = p1,
                        p2 = p2,
                        activeGame = game,
                        onBackToMenu = { viewModel.navigateTo(Screen.MAIN_MENU) }
                    )
                }
            }
            Screen.ROUND_COMPLETE -> {
                roundOutcome?.let { outcome ->
                    RoundCompleteScreen(
                        outcome = outcome,
                        gameMode = mode,
                        p1 = p1,
                        p2 = p2,
                        onContinue = { viewModel.continueAfterRound() }
                    )
                }
            }
        }
    }
}
