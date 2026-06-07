package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.AppDatabase
import com.example.database.MatchHistoryEntity
import com.example.model.*
import com.example.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.abs

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.matchHistoryDao())
    }

    // --- Database Exposure ---
    val matchHistory: StateFlow<List<MatchHistoryEntity>> = repository.allMatches
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Game Navigation States ---
    private val _currentScreen = MutableStateFlow(Screen.MAIN_MENU)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentGameMode = MutableStateFlow(GameMode.QUICK_PLAY)
    val currentGameMode: StateFlow<GameMode> = _currentGameMode.asStateFlow()

    private val _activeGame = MutableStateFlow<GameType?>(null)
    val activeGame: StateFlow<GameType?> = _activeGame.asStateFlow()

    // --- Player Session States ---
    private val _player1 = MutableStateFlow(Player(id = 1, name = "Jugador 1", colorHex = "#00E5FF", avatar = "⚡"))
    val player1: StateFlow<Player> = _player1.asStateFlow()

    private val _player2 = MutableStateFlow(Player(id = 2, name = "Jugador 2", colorHex = "#FF1744", avatar = "🔥"))
    val player2: StateFlow<Player> = _player2.asStateFlow()

    // Tournament sequence tracking
    private val tournamentGames = listOf(
        GameType.TAP_WAR,
        GameType.NEON_REFLEX,
        GameType.SPACE_DUEL,
        GameType.FINGER_TENNIS,
        GameType.GEM_HUNTER,
        GameType.METEOR_SHIELD
    )
    private var currentTournamentGameIndex = 0

    // General game loading / ready countdown
    private val _countdownState = MutableStateFlow(-1) // -1 means inactive, 0 means GO, 1-3 counts
    val countdownState: StateFlow<Int> = _countdownState.asStateFlow()

    private val _isGameRunning = MutableStateFlow(false)
    val isGameRunning: StateFlow<Boolean> = _isGameRunning.asStateFlow()

    // --- Minigame Specific State Data ---

    // 1. Tap War State
    private val _tapBalance = MutableStateFlow(0.5f) // 0.5f is middle
    val tapBalance: StateFlow<Float> = _tapBalance.asStateFlow()

    // 2. Reflex Neon State
    private val _reflexCenterColor = MutableStateFlow("#37474F")
    val reflexCenterColor: StateFlow<String> = _reflexCenterColor.asStateFlow()

    private val _reflexPromptText = MutableStateFlow("¡PREPÁRATE!")
    val reflexPromptText: StateFlow<String> = _reflexPromptText.asStateFlow()

    private val _reflexTargetActive = MutableStateFlow(false)
    val reflexTargetActive: StateFlow<Boolean> = _reflexTargetActive.asStateFlow()

    // List of colors for selection: first is target color, others are decoy
    private val targetColors = listOf("#39FF14" to "¡TOCA EL VERDE! 🟢", "#FF1744" to "¡ROJO NO! 🔴", "#00E5FF" to "¡CELESTE NO! 🔵", "#FF8F00" to "¡AMARILLO NO! 🟡")

    // 3. Space Duel State Classes
    data class Projectile(var x: Float, var y: Float, val isFromPlayer1: Boolean)

    private val _ship1X = MutableStateFlow(50f)
    val ship1X: StateFlow<Float> = _ship1X.asStateFlow()

    private val _ship2X = MutableStateFlow(50f)
    val ship2X: StateFlow<Float> = _ship2X.asStateFlow()

    private val _ship1Dir = MutableStateFlow(1f) // 1f = right, -1f = left
    private val _ship2Dir = MutableStateFlow(-1f)

    private val _p1Health = MutableStateFlow(3)
    val p1Health: StateFlow<Int> = _p1Health.asStateFlow()

    private val _p2Health = MutableStateFlow(3)
    val p2Health: StateFlow<Int> = _p2Health.asStateFlow()

    private val _projectiles = MutableStateFlow<List<Projectile>>(emptyList())
    val projectiles: StateFlow<List<Projectile>> = _projectiles.asStateFlow()

    // 4. Finger Tennis / Pong State
    private val _ballX = MutableStateFlow(50f)
    val ballX: StateFlow<Float> = _ballX.asStateFlow()

    private val _ballY = MutableStateFlow(50f)
    val ballY: StateFlow<Float> = _ballY.asStateFlow()

    private val _p1PaddleX = MutableStateFlow(50f)
    val p1PaddleX: StateFlow<Float> = _p1PaddleX.asStateFlow()

    private val _p2PaddleX = MutableStateFlow(50f)
    val p2PaddleX: StateFlow<Float> = _p2PaddleX.asStateFlow()

    private var ballVx = 1.0f
    private var ballVy = 1.2f
    private var ballSpeedMultiplier = 1.0f

    // 5. Gem Hunter State
    data class SpaceGem(
        val id: Int,
        var x: Float,
        var y: Float,
        var vx: Float,
        val type: Int, // 1 = Small cyan, 2 = Medium gold, 3 = Large pink
        val points: Int,
        val radius: Float,
        var isCaught: Boolean = false
    )

    private val _gems = MutableStateFlow<List<SpaceGem>>(emptyList())
    val gems: StateFlow<List<SpaceGem>> = _gems.asStateFlow()

    private val _p1HookAngle = MutableStateFlow(0f)
    val p1HookAngle: StateFlow<Float> = _p1HookAngle.asStateFlow()

    private val _p2HookAngle = MutableStateFlow(0f)
    val p2HookAngle: StateFlow<Float> = _p2HookAngle.asStateFlow()

    private val _p1HookLength = MutableStateFlow(6f)
    val p1HookLength: StateFlow<Float> = _p1HookLength.asStateFlow()

    private val _p2HookLength = MutableStateFlow(6f)
    val p2HookLength: StateFlow<Float> = _p2HookLength.asStateFlow()

    private val _p1HookState = MutableStateFlow(0) // 0=swinging, 1=extending, 2=retracting caught, 3=retracting empty
    val p1HookState: StateFlow<Int> = _p1HookState.asStateFlow()

    private val _p2HookState = MutableStateFlow(0)
    val p2HookState: StateFlow<Int> = _p2HookState.asStateFlow()

    private var p1CaughtGemId = -1
    private var p2CaughtGemId = -1

    private var p1SwingDir = 1f
    private var p2SwingDir = -1f

    // 6. Meteor Shield State
    data class SpaceMeteor(
        val id: Int,
        var x: Float,
        var y: Float,
        val vy: Float,
        val vx: Float,
        val isTargetP1: Boolean,
        val radius: Float
    )

    private val _meteors = MutableStateFlow<List<SpaceMeteor>>(emptyList())
    val meteors: StateFlow<List<SpaceMeteor>> = _meteors.asStateFlow()

    // --- Active Ticker Job ---
    private var gameLoopJob: Job? = null


    // --- Setup Navigation & Players ---

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun configurePlayers(name1: String, color1: String, icon1: String, name2: String, color2: String, icon2: String) {
        _player1.value = Player(id = 1, name = name1.ifBlank { "Jugador 1" }, colorHex = color1, avatar = icon1)
        _player2.value = Player(id = 2, name = name2.ifBlank { "Jugador 2" }, colorHex = color2, avatar = icon2)
        navigateTo(Screen.MAIN_MENU)
    }

    fun startQuickPlay(game: GameType) {
        _currentGameMode.value = GameMode.QUICK_PLAY
        _activeGame.value = game
        resetRoundScores()
        navigateTo(Screen.GAME_PLAY)
        triggerCountdown()
    }

    fun startTournament() {
        _currentGameMode.value = GameMode.TOURNAMENT
        currentTournamentGameIndex = 0
        _activeGame.value = tournamentGames[currentTournamentGameIndex]

        // Reset tournament standings
        _player1.update { it.copy(tournamentScore = 0, currentRoundScore = 0) }
        _player2.update { it.copy(tournamentScore = 0, currentRoundScore = 0) }

        navigateTo(Screen.GAME_PLAY)
        triggerCountdown()
    }

    private fun nextTournamentGame() {
        currentTournamentGameIndex++
        if (currentTournamentGameIndex < tournamentGames.size) {
            _activeGame.value = tournamentGames[currentTournamentGameIndex]
            resetRoundScores()
            navigateTo(Screen.GAME_PLAY)
            triggerCountdown()
        } else {
            // Finished all tournament matches! Log aggregate to history
            saveMatchToHistory(
                gameName = "Torneo Completo",
                p1FinalScore = _player1.value.tournamentScore,
                p2FinalScore = _player2.value.tournamentScore
            )
            navigateTo(Screen.MAIN_MENU)
        }
    }

    private fun resetRoundScores() {
        _player1.update { it.copy(currentRoundScore = 0) }
        _player2.update { it.copy(currentRoundScore = 0) }
        _isGameRunning.value = false

        // Reset state mechanics
        _tapBalance.value = 0.5f

        _p1Health.value = 3
        _p2Health.value = 3
        _projectiles.value = emptyList()
        _ship1X.value = 50f
        _ship2X.value = 50f
        _ship1Dir.value = 1f
        _ship2Dir.value = -1f

        _ballX.value = 50f
        _ballY.value = 50f
        _p1PaddleX.value = 50f
        _p2PaddleX.value = 50f
        val randomDirX = if (Math.random() > 0.5) 1.2f else -1.2f
        val randomDirY = if (Math.random() > 0.5) 1.4f else -1.4f
        ballVx = randomDirX
        ballVy = randomDirY
        ballSpeedMultiplier = 1.0f

        // Reset Gem Hunter states
        _p1HookAngle.value = 0f
        _p2HookAngle.value = 0f
        _p1HookLength.value = 6f
        _p2HookLength.value = 6f
        _p1HookState.value = 0
        _p2HookState.value = 0
        p1CaughtGemId = -1
        p2CaughtGemId = -1
        _gems.value = listOf(
            SpaceGem(id = 1, x = 20f, y = 43f, vx = 0.25f, type = 1, points = 1, radius = 3.5f),
            SpaceGem(id = 2, x = 45f, y = 50f, vx = -0.15f, type = 2, points = 2, radius = 5.0f),
            SpaceGem(id = 3, x = 70f, y = 57f, vx = 0.12f, type = 3, points = 3, radius = 6.5f),
            SpaceGem(id = 4, x = 85f, y = 47f, vx = -0.2f, type = 2, points = 2, radius = 5.0f)
        )

        // Reset Meteor Shield states
        _meteors.value = emptyList()
    }

    private fun triggerCountdown() {
        viewModelScope.launch {
            _isGameRunning.value = false
            _countdownState.value = 3
            delay(800)
            _countdownState.value = 2
            delay(800)
            _countdownState.value = 1
            delay(800)
            _countdownState.value = 0 // GO!
            delay(600)
            _countdownState.value = -1 // Inactive
            _isGameRunning.value = true

            // Launch respective game engine loop
            startGameEngine(_activeGame.value)
        }
    }

    // --- GAME ENGINE SELECTION ---

    private fun startGameEngine(game: GameType?) {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            when (game) {
                GameType.TAP_WAR -> runTapWarLoop()
                GameType.NEON_REFLEX -> runNeonReflexLoop()
                GameType.SPACE_DUEL -> runSpaceDuelLoop()
                GameType.FINGER_TENNIS -> runFingerTennisLoop()
                GameType.GEM_HUNTER -> runGemHunterLoop()
                GameType.METEOR_SHIELD -> runMeteorShieldLoop()
                null -> {}
            }
        }
    }

    // 1. TAP WAR LOGIC
    fun registerPlayerTap(playerId: Int) {
        if (!_isGameRunning.value) return
        val currentBalance = _tapBalance.value
        val step = 0.045f // Tap strength adjustment

        if (playerId == 1) {
            // Player 1 (top) taps: pushes line to the bottom (increases value towards 1.0f)
            val nextBalance = (currentBalance + step).coerceAtMost(1.0f)
            _tapBalance.value = nextBalance
            checkTapWarWin(nextBalance)
        } else {
            // Player 2 (bottom) taps: pushes line to the top (decreases value towards 0.0f)
            val nextBalance = (currentBalance - step).coerceAtLeast(0.0f)
            _tapBalance.value = nextBalance
            checkTapWarWin(nextBalance)
        }
    }

    private fun checkTapWarWin(balance: Float) {
        if (balance >= 1.0f) {
            _isGameRunning.value = false
            endRound(winnerId = 1)
        } else if (balance <= 0.0f) {
            _isGameRunning.value = false
            endRound(winnerId = 2)
        }
    }

    private suspend fun runTapWarLoop() {
        // Tap war uses event-driven taps rather than continuous frame animation,
        // but let's keep a slight heartbeat animation for neon pulsing.
        while (_isGameRunning.value) {
            delay(100)
        }
    }

    // 2. NEON REFLEX LOGIC
    private suspend fun runNeonReflexLoop() {
        while (_isGameRunning.value) {
            // Set decoy/starting state
            _reflexTargetActive.value = false
            _reflexCenterColor.value = "#37474F" // Dim Slate gray
            _reflexPromptText.value = "¡ATENTOS!"

            // Random delay between colors
            val idleTime = (1200 + Math.random() * 2000).toLong()
            delay(idleTime)

            if (!_isGameRunning.value) break

            // Randomly pick a color state
            val randomChoice = targetColors.random()
            _reflexCenterColor.value = randomChoice.first
            _reflexPromptText.value = randomChoice.second

            // Green color is the TARGET to tap!
            val isTarget = randomChoice.first == "#39FF14"
            _reflexTargetActive.value = isTarget

            // Let target remain on screen for a short time max 1.5 seconds, or until someone triggers.
            val targetSpawnTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - targetSpawnTime < 1300 && _isGameRunning.value) {
                // If the target is NOT tapped, it changes.
                delay(30)
            }
        }
    }

    fun playerReflexTap(playerId: Int) {
        if (!_isGameRunning.value) return

        val isGreenTarget = _reflexTargetActive.value

        if (isGreenTarget) {
            // Hit! Tap was correct!
            _reflexTargetActive.value = false // prevent double triggering
            _reflexCenterColor.value = "#37474F" // dim out
            _reflexPromptText.value = "¡ACIERTO!"

            incrementReflexPulse(playerId, points = 1)
        } else {
            // Fault! Wrong color or tapped empty screen!
            _reflexCenterColor.value = "#FF1744" // angry red error flash
            _reflexPromptText.value = "¡FALLO!"

            // Opponent gains point on fault to avoid spamming tap!
            val opponentId = if (playerId == 1) 2 else 1
            incrementReflexPulse(opponentId, points = 1)
        }
    }

    private fun incrementReflexPulse(playerId: Int, points: Int) {
        if (playerId == 1) {
            val current = _player1.value.currentRoundScore + points
            _player1.update { it.copy(currentRoundScore = current) }
            if (current >= 5) {
                _isGameRunning.value = false
                endRound(winnerId = 1)
            }
        } else {
            val current = _player2.value.currentRoundScore + points
            _player2.update { it.copy(currentRoundScore = current) }
            if (current >= 5) {
                _isGameRunning.value = false
                endRound(winnerId = 2)
            }
        }
    }

    // 3. SPACE DUEL LOGIC
    fun playerSpaceShoot(playerId: Int) {
        if (!_isGameRunning.value) return

        val currentProj = _projectiles.value.toMutableList()

        if (playerId == 1) {
            // Player 1 fires: bullet spawns at Ship 1 (X) at high-Y pointing down (moving down)
            currentProj.add(Projectile(x = _ship1X.value, y = 14f, isFromPlayer1 = true))
            _ship1Dir.value = -_ship1Dir.value // Reverse motion layout
        } else {
            // Player 2 fires: bullet spawns at Ship 2 (X) at low-Y pointing up (moving up)
            currentProj.add(Projectile(x = _ship2X.value, y = 86f, isFromPlayer1 = false))
            _ship2Dir.value = -_ship2Dir.value // Reverse motion layout
        }

        _projectiles.value = currentProj
    }

    private suspend fun runSpaceDuelLoop() {
        while (_isGameRunning.value) {
            // 1. Move ships
            val s1Speed = 1.3f
            val s2Speed = 1.3f

            var nextS1X = _ship1X.value + (_ship1Dir.value * s1Speed)
            if (nextS1X <= 8f) {
                nextS1X = 8f
                _ship1Dir.value = 1f
            } else if (nextS1X >= 92f) {
                nextS1X = 92f
                _ship1Dir.value = -1f
            }
            _ship1X.value = nextS1X

            var nextS2X = _ship2X.value + (_ship2Dir.value * s2Speed)
            if (nextS2X <= 8f) {
                nextS2X = 8f
                _ship2Dir.value = 1f
            } else if (nextS2X >= 92f) {
                nextS2X = 92f
                _ship2Dir.value = -1f
            }
            _ship2X.value = nextS2X

            // 2. Move projectiles & clean stale ones
            val currentProj = _projectiles.value.toMutableList()
            val iterator = currentProj.iterator()
            val bulletSpeed = 2.4f

            while (iterator.hasNext()) {
                val proj = iterator.next()
                if (proj.isFromPlayer1) {
                    proj.y += bulletSpeed
                    // Check hitting Ship 2 (Bottom)
                    if (proj.y >= 88f && proj.y <= 92f && abs(proj.x - _ship2X.value) <= 10f) {
                        // Impact!
                        iterator.remove()
                        _p2Health.value = (_p2Health.value - 1).coerceAtLeast(0)
                        if (_p2Health.value <= 0) {
                            _isGameRunning.value = false
                            endRound(winnerId = 1)
                            break
                        }
                    } else if (proj.y > 100f) {
                        iterator.remove()
                    }
                } else {
                    proj.y -= bulletSpeed
                    // Check hitting Ship 1 (Top)
                    if (proj.y >= 8f && proj.y <= 12f && abs(proj.x - _ship1X.value) <= 10f) {
                        // Impact!
                        iterator.remove()
                        _p1Health.value = (_p1Health.value - 1).coerceAtLeast(0)
                        if (_p1Health.value <= 0) {
                            _isGameRunning.value = false
                            endRound(winnerId = 2)
                            break
                        }
                    } else if (proj.y < 0f) {
                        iterator.remove()
                    }
                }
            }

            _projectiles.value = currentProj
            delay(16) // tick heartbeat (approx 60 Hz)
        }
    }

    // 4. FINGER TENNIS (PONG) LOGIC
    fun movePaddle(playerId: Int, dragPercent: Float) {
        // dragPercent represents direct X coordinate on 0..100 boundary.
        val clampedX = dragPercent.coerceIn(10f, 90f)
        if (playerId == 1) {
            _p1PaddleX.value = clampedX
        } else {
            _p2PaddleX.value = clampedX
        }
    }

    private suspend fun runFingerTennisLoop() {
        while (_isGameRunning.value) {
            // Move Ball
            var x = _ballX.value + (ballVx * ballSpeedMultiplier)
            var y = _ballY.value + (ballVy * ballSpeedMultiplier)

            // Left/right wall bounce
            if (x <= 4f) {
                x = 4f
                ballVx = abs(ballVx)
            } else if (x >= 96f) {
                x = 96f
                ballVx = -abs(ballVx)
            }

            // Paddle 1 (Top) Collision - y is near 5f
            if (y <= 7f && y >= 3f) {
                // Ball heading top
                if (ballVy < 0f && abs(x - _p1PaddleX.value) <= 12f) {
                    ballVy = abs(ballVy)
                    // Apply extra horizontal deflection based on where on paddle it hit
                    val offset = (x - _p1PaddleX.value) / 12f
                    ballVx += offset * 0.4f
                    ballSpeedMultiplier = (ballSpeedMultiplier + 0.05f).coerceAtMost(1.8f) // Speed increase
                }
            }

            // Paddle 2 (Bottom) Collision - y is near 95f
            if (y >= 93f && y <= 97f) {
                // Ball heading bottom
                if (ballVy > 0f && abs(x - _p2PaddleX.value) <= 12f) {
                    ballVy = -abs(ballVy)
                    val offset = (x - _p2PaddleX.value) / 12f
                    ballVx += offset * 0.4f
                    ballSpeedMultiplier = (ballSpeedMultiplier + 0.05f).coerceAtMost(1.8f) // Speed increase
                }
            }

            // Check misses / goal
            if (y < 0f) {
                // Player 2 scores!
                incrementTennisScore(2)
                resetBallState(servesToPlayer = 1)
            } else if (y > 100f) {
                // Player 1 scores!
                incrementTennisScore(1)
                resetBallState(servesToPlayer = 2)
            } else {
                _ballX.value = x
                _ballY.value = y
            }

            delay(16) // ~60fps layout loop
        }
    }

    private fun resetBallState(servesToPlayer: Int) {
        _ballX.value = 50f
        _ballY.value = 50f
        ballSpeedMultiplier = 1.0f
        ballVx = if (Math.random() > 0.5) 1.2f else -1.2f
        ballVy = if (servesToPlayer == 1) -1.4f else 1.4f
    }

    private fun incrementTennisScore(playerId: Int) {
        if (playerId == 1) {
            val current = _player1.value.currentRoundScore + 1
            _player1.update { it.copy(currentRoundScore = current) }
            if (current >= 3) {
                _isGameRunning.value = false
                endRound(winnerId = 1)
            }
        } else {
            val current = _player2.value.currentRoundScore + 1
            _player2.update { it.copy(currentRoundScore = current) }
            if (current >= 3) {
                _isGameRunning.value = false
                endRound(winnerId = 2)
            }
        }
    }

    // 5. GEM HUNTER LOGIC
    fun triggerClaw(playerId: Int) {
        if (!_isGameRunning.value) return
        if (playerId == 1) {
            if (_p1HookState.value == 0) {
                _p1HookState.value = 1
            }
        } else {
            if (_p2HookState.value == 0) {
                _p2HookState.value = 1
            }
        }
    }

    private suspend fun runGemHunterLoop() {
        p1SwingDir = 1f
        p2SwingDir = -1f
        _p1HookLength.value = 6f
        _p2HookLength.value = 6f
        _p1HookState.value = 0
        _p2HookState.value = 0
        p1CaughtGemId = -1
        p2CaughtGemId = -1

        while (_isGameRunning.value) {
            // Move Gems (Drift and bounce on borders)
            val currentGemsList = _gems.value.map { gem ->
                if (!gem.isCaught) {
                    var nx = gem.x + gem.vx
                    if (nx <= 5f) {
                        nx = 5f
                        gem.vx = -gem.vx
                    } else if (nx >= 95f) {
                        nx = 95f
                        gem.vx = -gem.vx
                    }
                    gem.copy(x = nx)
                } else gem
            }
            _gems.value = currentGemsList

            // Top Claw (P1)
            val hState1 = _p1HookState.value
            if (hState1 == 0) {
                var angle = _p1HookAngle.value + (p1SwingDir * 2.2f)
                if (angle >= 65f) {
                    angle = 65f
                    p1SwingDir = -1f
                } else if (angle <= -65f) {
                    angle = -65f
                    p1SwingDir = 1f
                }
                _p1HookAngle.value = angle
            } else if (hState1 == 1) {
                val nextLen = _p1HookLength.value + 2.5f
                _p1HookLength.value = nextLen

                val rad = Math.toRadians(_p1HookAngle.value.toDouble())
                val tipX = 50f + nextLen * kotlin.math.sin(rad).toFloat()
                val tipY = 2f + nextLen * kotlin.math.cos(rad).toFloat()

                var hitGem: SpaceGem? = null
                for (gem in _gems.value) {
                    if (!gem.isCaught) {
                        val dx = tipX - gem.x
                        val dy = tipY - gem.y
                        val dist = kotlin.math.sqrt(dx*dx + dy*dy)
                        if (dist <= gem.radius + 2.5f) {
                            hitGem = gem
                            break
                        }
                    }
                }

                if (hitGem != null) {
                    p1CaughtGemId = hitGem.id
                    _p1HookState.value = 2 // retracting caught gem
                    _gems.update { gList ->
                        gList.map { g -> if (g.id == hitGem.id) g.copy(isCaught = true) else g }
                    }
                } else if (nextLen >= 46f || tipX < 0f || tipX > 100f || tipY > 50f) {
                    _p1HookState.value = 3 // retracting empty
                }
            } else if (hState1 == 2) {
                val gem = _gems.value.firstOrNull { g -> g.id == p1CaughtGemId }
                val pullSpeed = if (gem != null) {
                    when (gem.type) {
                        1 -> 2.0f
                        2 -> 1.3f
                        else -> 0.7f
                    }
                } else 2.0f

                val nextLen = (_p1HookLength.value - pullSpeed).coerceAtLeast(6f)
                _p1HookLength.value = nextLen

                val rad = Math.toRadians(_p1HookAngle.value.toDouble())
                val tipX = 50f + nextLen * kotlin.math.sin(rad).toFloat()
                val tipY = 2f + nextLen * kotlin.math.cos(rad).toFloat()

                _gems.update { gList ->
                    gList.map { g ->
                        if (g.id == p1CaughtGemId) {
                            g.copy(x = tipX, y = tipY)
                        } else g
                    }
                }

                if (nextLen <= 6f) {
                    val pts = gem?.points ?: 1
                    incrementGemHunterScore(1, pts)

                    val spawnX = if (Math.random() > 0.5) 10f else 90f
                    val spawnY = 40f + (Math.random() * 18f).toFloat()
                    val newVx = (if (spawnX < 50f) 0.15f else -0.15f) + (Math.random() * 0.1f - 0.05f).toFloat()

                    _gems.update { gList ->
                        gList.map { g ->
                            if (g.id == p1CaughtGemId) {
                                g.copy(x = spawnX, y = spawnY, vx = newVx, isCaught = false)
                            } else g
                        }
                    }

                    p1CaughtGemId = -1
                    _p1HookState.value = 0
                }
            } else if (hState1 == 3) {
                val nextLen = (_p1HookLength.value - 3.2f).coerceAtLeast(6f)
                _p1HookLength.value = nextLen
                if (nextLen <= 6f) {
                    _p1HookState.value = 0
                }
            }

            // Bottom Claw (P2)
            val hState2 = _p2HookState.value
            if (hState2 == 0) {
                var angle = _p2HookAngle.value + (p2SwingDir * 2.2f)
                if (angle >= 65f) {
                    angle = 65f
                    p2SwingDir = -1f
                } else if (angle <= -65f) {
                    angle = -65f
                    p2SwingDir = 1f
                }
                _p2HookAngle.value = angle
            } else if (hState2 == 1) {
                val nextLen = _p2HookLength.value + 2.5f
                _p2HookLength.value = nextLen

                val rad = Math.toRadians(_p2HookAngle.value.toDouble())
                val tipX = 50f + nextLen * kotlin.math.sin(rad).toFloat()
                val tipY = 98f - nextLen * kotlin.math.cos(rad).toFloat()

                var hitGem: SpaceGem? = null
                for (gem in _gems.value) {
                    if (!gem.isCaught) {
                        val dx = tipX - gem.x
                        val dy = tipY - gem.y
                        val dist = kotlin.math.sqrt(dx*dx + dy*dy)
                        if (dist <= gem.radius + 2.5f) {
                            hitGem = gem
                            break
                        }
                    }
                }

                if (hitGem != null) {
                    p2CaughtGemId = hitGem.id
                    _p2HookState.value = 2 // retracting caught gem
                    _gems.update { gList ->
                        gList.map { g -> if (g.id == hitGem.id) g.copy(isCaught = true) else g }
                    }
                } else if (nextLen >= 46f || tipX < 0f || tipX > 100f || tipY < 50f) {
                    _p2HookState.value = 3 // retracting empty
                }
            } else if (hState2 == 2) {
                val gem = _gems.value.firstOrNull { g -> g.id == p2CaughtGemId }
                val pullSpeed = if (gem != null) {
                    when (gem.type) {
                        1 -> 2.0f
                        2 -> 1.3f
                        else -> 0.7f
                    }
                } else 2.0f

                val nextLen = (_p2HookLength.value - pullSpeed).coerceAtLeast(6f)
                _p2HookLength.value = nextLen

                val rad = Math.toRadians(_p2HookAngle.value.toDouble())
                val tipX = 50f + nextLen * kotlin.math.sin(rad).toFloat()
                val tipY = 98f - nextLen * kotlin.math.cos(rad).toFloat()

                _gems.update { gList ->
                    gList.map { g ->
                        if (g.id == p2CaughtGemId) {
                            g.copy(x = tipX, y = tipY)
                        } else g
                    }
                }

                if (nextLen <= 6f) {
                    val pts = gem?.points ?: 1
                    incrementGemHunterScore(2, pts)

                    val spawnX = if (Math.random() > 0.5) 10f else 90f
                    val spawnY = 40f + (Math.random() * 18f).toFloat()
                    val newVx = (if (spawnX < 50f) 0.15f else -0.15f) + (Math.random() * 0.1f - 0.05f).toFloat()

                    _gems.update { gList ->
                        gList.map { g ->
                            if (g.id == p2CaughtGemId) {
                                g.copy(x = spawnX, y = spawnY, vx = newVx, isCaught = false)
                            } else g
                        }
                    }

                    p2CaughtGemId = -1
                    _p2HookState.value = 0
                }
            } else if (hState2 == 3) {
                val nextLen = (_p2HookLength.value - 3.2f).coerceAtLeast(6f)
                _p2HookLength.value = nextLen
                if (nextLen <= 6f) {
                    _p2HookState.value = 0
                }
            }

            delay(16)
        }
    }

    private fun incrementGemHunterScore(playerId: Int, points: Int) {
        if (playerId == 1) {
            val current = _player1.value.currentRoundScore + points
            _player1.update { it.copy(currentRoundScore = current) }
            if (current >= 5) {
                _isGameRunning.value = false
                endRound(winnerId = 1)
            }
        } else {
            val current = _player2.value.currentRoundScore + points
            _player2.update { it.copy(currentRoundScore = current) }
            if (current >= 5) {
                _isGameRunning.value = false
                endRound(winnerId = 2)
            }
        }
    }

    // 6. METEOR SHIELD LOGIC
    private suspend fun runMeteorShieldLoop() {
        _p1Health.value = 3
        _p2Health.value = 3
        _p1PaddleX.value = 50f
        _p2PaddleX.value = 50f
        _meteors.value = emptyList()

        var lastSpawnTime = 0L
        var meteorIdCounter = 1

        while (_isGameRunning.value) {
            val now = System.currentTimeMillis()
            if (now - lastSpawnTime >= 650) {
                lastSpawnTime = now
                val isP1 = Math.random() > 0.5
                val spawnX = 15f + (Math.random() * 70f).toFloat()
                val vy = if (isP1) {
                    -(0.75f + (Math.random() * 0.75f).toFloat())
                } else {
                    (0.75f + (Math.random() * 0.75f).toFloat())
                }
                val vx = ((Math.random() * 1.0 - 0.5) * 0.65f).toFloat()

                _meteors.update { current ->
                    current + SpaceMeteor(
                        id = meteorIdCounter++,
                        x = spawnX,
                        y = 50f,
                        vy = vy,
                        vx = vx,
                        isTargetP1 = isP1,
                        radius = 3.0f
                    )
                }
            }

            val currentMeteors = _meteors.value
            val remainingMeteors = mutableListOf<SpaceMeteor>()

            for (m in currentMeteors) {
                m.x += m.vx
                m.y += m.vy

                if (m.x < 0f || m.x > 100f || m.y < 0f || m.y > 100f) {
                    continue
                }

                if (m.isTargetP1 && m.y <= 9f && m.y >= 3f) {
                    val p1X = _p1PaddleX.value
                    if (abs(m.x - p1X) <= 10f) {
                        val nextH = (_p1Health.value - 1).coerceAtLeast(0)
                        _p1Health.value = nextH
                        if (nextH <= 0) {
                            _isGameRunning.value = false
                            endRound(winnerId = 2)
                        }
                        continue
                    }
                }

                if (!m.isTargetP1 && m.y >= 91f && m.y <= 97f) {
                    val p2X = _p2PaddleX.value
                    if (abs(m.x - p2X) <= 10f) {
                        val nextH = (_p2Health.value - 1).coerceAtLeast(0)
                        _p2Health.value = nextH
                        if (nextH <= 0) {
                            _isGameRunning.value = false
                            endRound(winnerId = 1)
                        }
                        continue
                    }
                }

                remainingMeteors.add(m)
            }

            _meteors.value = remainingMeteors
            delay(16)
        }
    }

    // --- ROUND COMPLETED HANDLING ---

    data class RoundOutcome(
        val winner: Player,
        val loser: Player,
        val p1FinalScore: Int,
        val p2FinalScore: Int,
        val minigame: GameType
    )

    private val _roundOutcome = MutableStateFlow<RoundOutcome?>(null)
    val roundOutcome: StateFlow<RoundOutcome?> = _roundOutcome.asStateFlow()

    private fun endRound(winnerId: Int) {
        gameLoopJob?.cancel()
        val p1 = _player1.value
        val p2 = _player2.value
        val game = _activeGame.value ?: GameType.TAP_WAR

        // Update scores
        if (winnerId == 1) {
            _player1.update { it.copy(tournamentScore = p1.tournamentScore + 1) }
            _roundOutcome.value = RoundOutcome(
                winner = _player1.value,
                loser = _player2.value,
                p1FinalScore = p1.currentRoundScore + if (game == GameType.TAP_WAR) 1 else 0,
                p2FinalScore = p2.currentRoundScore,
                minigame = game
            )
        } else {
            _player2.update { it.copy(tournamentScore = p2.tournamentScore + 1) }
            _roundOutcome.value = RoundOutcome(
                winner = _player2.value,
                loser = _player1.value,
                p1FinalScore = p1.currentRoundScore,
                p2FinalScore = p2.currentRoundScore + if (game == GameType.TAP_WAR) 1 else 0,
                minigame = game
            )
        }

        // Save round score instantly if QUICK_PLAY
        if (_currentGameMode.value == GameMode.QUICK_PLAY) {
            saveMatchToHistory(
                gameName = game.displayName,
                p1FinalScore = if (winnerId == 1 && game == GameType.TAP_WAR) 1 else p1.currentRoundScore,
                p2FinalScore = if (winnerId == 2 && game == GameType.TAP_WAR) 1 else p2.currentRoundScore
            )
        }

        navigateTo(Screen.ROUND_COMPLETE)
    }

    fun continueAfterRound() {
        if (_currentGameMode.value == GameMode.QUICK_PLAY) {
            navigateTo(Screen.MAIN_MENU)
        } else {
            nextTournamentGame()
        }
    }

    private fun saveMatchToHistory(gameName: String, p1FinalScore: Int, p2FinalScore: Int) {
        viewModelScope.launch {
            val winner = if (p1FinalScore > p2FinalScore) _player1.value.name else if (p2FinalScore > p1FinalScore) _player2.value.name else "Empate"
            val entity = MatchHistoryEntity(
                player1Name = _player1.value.name,
                player2Name = _player2.value.name,
                player1Score = p1FinalScore,
                player2Score = p2FinalScore,
                winnerName = winner,
                gamePlayed = gameName
            )
            repository.insertMatch(entity)
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
    }
}
