package com.example.ui

import androidx.compose.animation.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.viewmodel.GameViewModel
import kotlin.math.abs

@Composable
fun GamePlayScreen(
    viewModel: GameViewModel,
    p1: Player,
    p2: Player,
    activeGame: GameType,
    onBackToMenu: () -> Unit
) {
    val isRunning by viewModel.isGameRunning.collectAsState()
    val countdown by viewModel.countdownState.collectAsState()

    // Interactive states mapped to ViewModel flows
    val tapBalance by viewModel.tapBalance.collectAsState()

    val reflexCenterColorHex by viewModel.reflexCenterColor.collectAsState()
    val reflexPrompt by viewModel.reflexPromptText.collectAsState()

    val ship1X by viewModel.ship1X.collectAsState()
    val ship2X by viewModel.ship2X.collectAsState()
    val p1Health by viewModel.p1Health.collectAsState()
    val p2Health by viewModel.p2Health.collectAsState()
    val projectiles by viewModel.projectiles.collectAsState()

    val ballX by viewModel.ballX.collectAsState()
    val ballY by viewModel.ballY.collectAsState()
    val p1PaddleX by viewModel.p1PaddleX.collectAsState()
    val p2PaddleX by viewModel.p2PaddleX.collectAsState()

    var showMenuPrompt by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07050F))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Player 1 Status Panel (Top, Rotated 180)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(Color(0xFF0F0B1C))
                    .drawBehind {
                        drawLine(
                            color = Color(0xFF231A35),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .graphicsLayer { rotationZ = 180f }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(p1.colorHex))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p1.avatar, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = p1.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "PUNTOS: ${p1.currentRoundScore}",
                                fontSize = 10.sp,
                                color = Color.LightGray,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Score summary in Match or lives helper
                    if (activeGame == GameType.SPACE_DUEL || activeGame == GameType.METEOR_SHIELD) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) { index ->
                                val active = index < p1Health
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Vida",
                                    tint = if (active) Color(0xFFFF1744) else Color.DarkGray,
                                    modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = 45f }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "METAS: ${if (activeGame == GameType.FINGER_TENNIS) "3" else "5"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // PRIMARY GAME ARENA
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (activeGame) {
                    GameType.TAP_WAR -> {
                        TapWarArena(
                            viewModel = viewModel,
                            balance = tapBalance,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                    GameType.NEON_REFLEX -> {
                        NeonReflexArena(
                            viewModel = viewModel,
                            centerColorHex = reflexCenterColorHex,
                            promptText = reflexPrompt,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                    GameType.SPACE_DUEL -> {
                        SpaceDuelArena(
                            viewModel = viewModel,
                            ship1X = ship1X,
                            ship2X = ship2X,
                            projectiles = projectiles,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                    GameType.FINGER_TENNIS -> {
                        FingerTennisArena(
                            viewModel = viewModel,
                            ballX = ballX,
                            ballY = ballY,
                            p1PaddleX = p1PaddleX,
                            p2PaddleX = p2PaddleX,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                    GameType.GEM_HUNTER -> {
                        GemHunterArena(
                            viewModel = viewModel,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                    GameType.METEOR_SHIELD -> {
                        MeteorShieldArena(
                            viewModel = viewModel,
                            p1Color = p1.colorHex,
                            p2Color = p2.colorHex
                        )
                    }
                }

                // Floating pause button exactly at the center of screen (side-shared access)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF13101E))
                        .border(1.dp, Color(0xFF3B3550), CircleShape)
                        .clickable { showMenuPrompt = true }
                        .testTag("pause_game_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "⏸",
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Player 2 Status Panel (Bottom, Oriented normally 0)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(Color(0xFF0F0B1C))
                    .drawBehind {
                        drawLine(
                            color = Color(0xFF231A35),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(p2.colorHex))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p2.avatar, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = p2.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "PUNTOS: ${p2.currentRoundScore}",
                                fontSize = 10.sp,
                                color = Color.LightGray,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Score summary in Match or lives helper
                    if (activeGame == GameType.SPACE_DUEL || activeGame == GameType.METEOR_SHIELD) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) { index ->
                                val active = index < p2Health
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Vida",
                                    tint = if (active) Color(0xFFFF1744) else Color.DarkGray,
                                    modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = 45f }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "METAS: ${if (activeGame == GameType.FINGER_TENNIS) "3" else "5"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Animated Startup countdown overlay
        if (countdown > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCD040308)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activeGame.displayName.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontSize = 16.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "$countdown",
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFF8F00),
                        fontSize = 72.sp,
                        style = LocalTextStyle.current.copy(
                            shadow = Shadow(
                                color = Color(0xFFFF8F00),
                                offset = Offset(0f, 0f),
                                blurRadius = 20f
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "¡PREPARA TUS DEDOS!",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        } else if (countdown == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x7D040308)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "¡YA!",
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF39FF14),
                    fontSize = 80.sp,
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(
                            color = Color(0xFF39FF14),
                            offset = Offset(0f, 0f),
                            blurRadius = 30f
                        )
                    )
                )
            }
        }

        // Pause Menu Dialog
        if (showMenuPrompt) {
            AlertDialog(
                onDismissRequest = { showMenuPrompt = false },
                containerColor = Color(0xFF1E192E),
                title = {
                    Text(
                        "JUEGO EN PAUSA",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        "¿Deseas renunciar a este duelo y volver al menú principal?",
                        fontFamily = FontFamily.Monospace,
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showMenuPrompt = false
                            onBackToMenu()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                        modifier = Modifier.testTag("confirm_quit_button")
                    ) {
                        Text("SÍ, SALIR", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showMenuPrompt = false },
                        modifier = Modifier.testTag("cancel_quit_button")
                    ) {
                        Text("SEGUIR JUGANDO", color = Color.White, fontFamily = FontFamily.Monospace)
                    }
                }
            )
        }
    }
}

// 1. TAP WAR ARENA COMPOSABLE
@Composable
fun TapWarArena(
    viewModel: GameViewModel,
    balance: Float,
    p1Color: String,
    p2Color: String
) {
    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))

    Column(modifier = Modifier.fillMaxSize()) {
        // TOP HALF - PLAYER 1 tap field (rotated 180 coordinate balance)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(balance)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(p1ColorVal.copy(alpha = 0.5f), p1ColorVal.copy(alpha = 0.2f))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { viewModel.registerPlayerTap(1) },
                    indication = LocalIndication.current
                )
                .testTag("p1_tap_war_field"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "¡TOCA!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.graphicsLayer { rotationZ = 180f }
            )
        }

        // Center line dividing indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Color.White)
        )

        // BOTTOM HALF - PLAYER 2 tap field
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.0f - balance)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(p2ColorVal.copy(alpha = 0.2f), p2ColorVal.copy(alpha = 0.5f))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { viewModel.registerPlayerTap(2) },
                    indication = LocalIndication.current
                )
                .testTag("p2_tap_war_field"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "¡TOCA!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

// 2. NEON REFLEX ARENA COMPOSABLE
@Composable
fun NeonReflexArena(
    viewModel: GameViewModel,
    centerColorHex: String,
    promptText: String,
    p1Color: String,
    p2Color: String
) {
    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))
    val centerColorVal = Color(android.graphics.Color.parseColor(centerColorHex))

    Column(modifier = Modifier.fillMaxSize()) {
        // TOP Player 1 Button (Rotated 180)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { viewModel.playerReflexTap(1) },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = 180f }
                    .testTag("p1_reflex_button"),
                colors = ButtonDefaults.buttonColors(containerColor = p1ColorVal),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "¡PRESIONA!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black
                )
            }
        }

        // Center visual indicator area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color(0xFF13101E))
                .drawBehind {
                    drawLine(
                        color = Color(0xFF2E2644),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFF2E2644),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(centerColorVal)
                )
                Spacer(modifier = Modifier.height(10.dp))
                // Flipped prompt for player 1, and duplicate prompt for player 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = promptText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.graphicsLayer { rotationZ = 180f }
                    )
                    Text(
                        text = promptText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // BOTTOM Player 2 Button (Oriented normally 0)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { viewModel.playerReflexTap(2) },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("p2_reflex_button"),
                colors = ButtonDefaults.buttonColors(containerColor = p2ColorVal),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "¡PRESIONA!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black
                )
            }
        }
    }
}

// 3. SPACE DUEL ARENA COMPOSABLE
@Composable
fun SpaceDuelArena(
    viewModel: GameViewModel,
    ship1X: Float,
    ship2X: Float,
    projectiles: List<GameViewModel.Projectile>,
    p1Color: String,
    p2Color: String
) {
    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))

    Column(modifier = Modifier.fillMaxSize()) {
        // TOP Attack control (P1)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color(0xFF0C0916))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { viewModel.playerSpaceShoot(1) },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight()
                    .graphicsLayer { rotationZ = 180f }
                    .testTag("p1_space_shoot"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p1ColorVal)
            ) {
                Text("⚡ DISPARAR & GIRO ⚡", fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }

        // Center Arena drawing
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF030107))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Draw some decorative scrolling outer stars (Static positions for frame simplicity)
                val stars = listOf(
                    Offset(canvasWidth * 0.2f, canvasHeight * 0.15f),
                    Offset(canvasWidth * 0.8f, canvasHeight * 0.25f),
                    Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                    Offset(canvasWidth * 0.15f, canvasHeight * 0.7f),
                    Offset(canvasWidth * 0.75f, canvasHeight * 0.8f),
                    Offset(canvasWidth * 0.35f, canvasHeight * 0.85f)
                )
                stars.forEach {
                    drawCircle(Color.White.copy(alpha = 0.5f), radius = 2f, center = it)
                }

                // 1. Draw Player 1 Spacecraft (Facing DOWN, top side, y = 10%)
                val p1XReal = (ship1X / 100f) * canvasWidth
                val p1YReal = 0.10f * canvasHeight
                val shipSize = 35f

                // Draw Triangle for Player 1 pointing DOWN
                val p1Path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(p1XReal, p1YReal + shipSize) // tip downwards
                    lineTo(p1XReal - shipSize, p1YReal - shipSize)
                    lineTo(p1XReal + shipSize, p1YReal - shipSize)
                    close()
                }
                drawPath(p1Path, color = p1ColorVal)
                // Draw trust fire
                drawCircle(Color(0xFFFF8F00), radius = 8f, center = Offset(p1XReal, p1YReal - shipSize - 2f))

                // 2. Draw Player 2 Spacecraft (Facing UP, bottom side, y = 90%)
                val p2XReal = (ship2X / 100f) * canvasWidth
                val p2YReal = 0.90f * canvasHeight

                // Draw Triangle for Player 2 pointing UP
                val p2Path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(p2XReal, p2YReal - shipSize) // tip upwards
                    lineTo(p2XReal - shipSize, p2YReal + shipSize)
                    lineTo(p2XReal + shipSize, p2YReal + shipSize)
                    close()
                }
                drawPath(p2Path, color = p2ColorVal)
                // Draw trust fire
                drawCircle(Color(0xFFFF8F00), radius = 8f, center = Offset(p2XReal, p2YReal + shipSize + 2f))

                // 3. Draw Projectiles
                projectiles.forEach { proj ->
                    val projXReal = (proj.x / 100f) * canvasWidth
                    val projYReal = (proj.y / 100f) * canvasHeight
                    val color = if (proj.isFromPlayer1) p1ColorVal else p2ColorVal
                    val glowColor = if (proj.isFromPlayer1) Color(0xA900E5FF) else Color(0xA9FF1744)

                    // Glow particle
                    drawCircle(color = glowColor, radius = 9f, center = Offset(projXReal, projYReal))
                    drawCircle(color = color, radius = 5f, center = Offset(projXReal, projYReal))
                }
            }
        }

        // BOTTOM Attack control (P2)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color(0xFF0C0916))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { viewModel.playerSpaceShoot(2) },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight()
                    .testTag("p2_space_shoot"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p2ColorVal)
            ) {
                Text("⚡ DISPARAR & GIRO ⚡", fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

// 4. FINGER TENNIS ARENA COMPOSABLE
@Composable
fun FingerTennisArena(
    viewModel: GameViewModel,
    ballX: Float,
    ballY: Float,
    p1PaddleX: Float,
    p2PaddleX: Float,
    p1Color: String,
    p2Color: String
) {
    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030108))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.A -> {
                            val nextPos = (p1PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                            true
                        }
                        Key.D -> {
                            val nextPos = (p1PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                            true
                        }
                        Key.DirectionLeft, Key.J -> {
                            val nextPos = (p2PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                            true
                        }
                        Key.DirectionRight, Key.L -> {
                            val nextPos = (p2PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // Draw the full hockey/pong stadium
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Center network line
            drawLine(
                color = Color.White.copy(alpha = 0.15f),
                start = Offset(0f, h / 2f),
                end = Offset(w, h / 2f),
                strokeWidth = 3f,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
            )

            // Stadium borders
            drawRect(
                color = Color(0xFF2E2644),
                style = Stroke(width = 4f)
            )

            // --- Draw Player 1 paddle (Top, y = 5%) ---
            val p1PaddleXReal = (p1PaddleX / 100f) * w
            val paddleWidthPx = 0.18f * w // 18% width
            val strokeRadius = 14f
            drawLine(
                color = p1ColorVal,
                start = Offset(p1PaddleXReal - paddleWidthPx/2f, 0.05f * h),
                end = Offset(p1PaddleXReal + paddleWidthPx/2f, 0.05f * h),
                strokeWidth = strokeRadius,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            // Paddle core bullet glow
            drawCircle(color = Color.White, radius = 5f, center = Offset(p1PaddleXReal, 0.05f * h))

            // --- Draw Player 2 paddle (Bottom, y = 95%) ---
            val p2PaddleXReal = (p2PaddleX / 100f) * w
            val p2PaddleYReal = 0.95f * h
            drawLine(
                color = p2ColorVal,
                start = Offset(p2PaddleXReal - paddleWidthPx/2f, p2PaddleYReal),
                end = Offset(p2PaddleXReal + paddleWidthPx/2f, p2PaddleYReal),
                strokeWidth = strokeRadius,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawCircle(color = Color.White, radius = 5f, center = Offset(p2PaddleXReal, p2PaddleYReal))

            // --- Draw Bouncing Hockey Puck (Ball) ---
            val ballXReal = (ballX / 100f) * w
            val ballYReal = (ballY / 100f) * h
            val ballRadiusPx = 20f

            // Neon glows puck
            drawCircle(
                color = Color(0x3B00E5FF),
                radius = ballRadiusPx + 16f,
                center = Offset(ballXReal, ballYReal)
            )
            drawCircle(
                color = Color(0xFF00E5FF),
                radius = ballRadiusPx,
                center = Offset(ballXReal, ballYReal)
            )
            drawCircle(
                color = Color.White,
                radius = ballRadiusPx * 0.4f,
                center = Offset(ballXReal, ballYReal)
            )
        }

        // Overlay horizontal overlay strips with drag gestures to change paddle X position
        Column(modifier = Modifier.fillMaxSize()) {
            // Player 1 controller pad (rotated top half)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            // Calculate current touch X as percentage of total screen width
                            val dragPercent = (change.position.x / size.width) * 100f
                            viewModel.movePaddle(1, dragPercent)
                        }
                    }
                    .testTag("p1_tennis_pad"),
                contentAlignment = Alignment.TopCenter
            ) {
                // Subtle overlay helper lines for dragging and tapping
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left button (rotated visually for top player; physical right on Canvas moves it leftwards from P1 perspective)
                    IconButton(
                        onClick = {
                            val nextPos = (p1PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0x2200E5FF), CircleShape)
                            .border(1.dp, Color(0x5500E5FF), CircleShape)
                            .testTag("p1_left_btn")
                    ) {
                        Text(
                            text = "◀",
                            color = p1ColorVal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .background(Color(0x0E00E5FF), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0x1F00E5FF), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "◀ TECLADO A/D O DESLIZA ▶",
                            fontSize = 8.sp,
                            color = p1ColorVal.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }

                    // Right button (rotated visually for top player; physical left on Canvas moves it rightwards from P1 perspective)
                    IconButton(
                        onClick = {
                            val nextPos = (p1PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0x2200E5FF), CircleShape)
                            .border(1.dp, Color(0x5500E5FF), CircleShape)
                            .testTag("p1_right_btn")
                    ) {
                        Text(
                            text = "▶",
                            color = p1ColorVal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Player 2 controller pad
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val dragPercent = (change.position.x / size.width) * 100f
                            viewModel.movePaddle(2, dragPercent)
                        }
                    }
                    .testTag("p2_tennis_pad"),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Drag helper
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left button
                    IconButton(
                        onClick = {
                            val nextPos = (p2PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0x22FF1744), CircleShape)
                            .border(1.dp, Color(0x55FF1744), CircleShape)
                            .testTag("p2_left_btn")
                    ) {
                        Text("◀", color = p2ColorVal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .background(Color(0x0EFF1744), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0x1FFF1744), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "◀ TECLAS ◀/▶ O DESLIZA ▶",
                            fontSize = 8.sp,
                            color = p2ColorVal.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Right button
                    IconButton(
                        onClick = {
                            val nextPos = (p2PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0x22FF1744), CircleShape)
                            .border(1.dp, Color(0x55FF1744), CircleShape)
                            .testTag("p2_right_btn")
                    ) {
                        Text("▶", color = p2ColorVal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Round and Game Completed celebratory screen (flipped 180 respectively)
@Composable
fun RoundCompleteScreen(
    outcome: GameViewModel.RoundOutcome,
    gameMode: GameMode,
    p1: Player,
    p2: Player,
    onContinue: () -> Unit
) {
    val winnerHex = outcome.winner.colorHex
    val winnerColorVal = Color(android.graphics.Color.parseColor(winnerHex))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(spaceBackgroundBrush)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Player 1 Screen Half (Rotated 180)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer { rotationZ = 180f }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (outcome.winner.id == 1) {
                        Text("🏆 ¡GANASTE!", fontSize = 34.sp, fontWeight = FontWeight.Black, color = winnerColorVal, fontFamily = FontFamily.Monospace)
                        Text("Tus reflejos reinan en ${outcome.minigame.displayName}", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center, fontFamily = FontFamily.Monospace)
                    } else {
                        Text("💀 ¡PERDISTE!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF1744), fontFamily = FontFamily.Monospace)
                        Text("Sigue practicando duro...", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f), fontFamily = FontFamily.Monospace)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "TU MARCADOR: ${outcome.p1FinalScore}    RIVAL: ${outcome.p2FinalScore}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    if (gameMode == GameMode.TOURNAMENT) {
                        Text(
                            text = "CAMPEONATO ACUMULADO: ${p1.tournamentScore} ESTRELLAS",
                            fontSize = 10.sp,
                            color = Color(0xFFFF8F00),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Central control button (Shared space)
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E192E)),
                border = BorderStroke(1.dp, Color(0xFF3B3550)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = outcome.minigame.displayName.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "RESULTADO DE LA RONDA",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("continue_after_round_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39FF14)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (gameMode == GameMode.TOURNAMENT) "Siguiente Minijuego ➔" else "REGRESAR AL MENÚ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Player 2 Screen Half (Upright 0)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (outcome.winner.id == 2) {
                        Text("🏆 ¡GANASTE!", fontSize = 34.sp, fontWeight = FontWeight.Black, color = winnerColorVal, fontFamily = FontFamily.Monospace)
                        Text("Tus reflejos reinan en ${outcome.minigame.displayName}", fontSize = 11.sp, color = Color.White, textAlign = TextAlign.Center, fontFamily = FontFamily.Monospace)
                    } else {
                        Text("💀 ¡PERDISTE!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF1744), fontFamily = FontFamily.Monospace)
                        Text("Sigue practicando duro...", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f), fontFamily = FontFamily.Monospace)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "TU MARCADOR: ${outcome.p2FinalScore}    RIVAL: ${outcome.p1FinalScore}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    if (gameMode == GameMode.TOURNAMENT) {
                        Text(
                            text = "CAMPEONATO ACUMULADO: ${p2.tournamentScore} ESTRELLAS",
                            fontSize = 10.sp,
                            color = Color(0xFFFF8F00),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GemHunterArena(
    viewModel: GameViewModel,
    p1Color: String,
    p2Color: String
) {
    val gems by viewModel.gems.collectAsState()
    val p1Angle by viewModel.p1HookAngle.collectAsState()
    val p2Angle by viewModel.p2HookAngle.collectAsState()
    val p1Len by viewModel.p1HookLength.collectAsState()
    val p2Len by viewModel.p2HookLength.collectAsState()
    val p1State by viewModel.p1HookState.collectAsState()
    val p2State by viewModel.p2HookState.collectAsState()

    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07050E))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.W, Key.S, Key.A, Key.D, Key.Spacebar -> {
                            viewModel.triggerClaw(1)
                            true
                        }
                        Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight, Key.I, Key.K, Key.L, Key.J, Key.Enter -> {
                            viewModel.triggerClaw(2)
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // Starfield background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color(0x05FFFFFF))
            // Center separator belt
            drawLine(
                color = Color(0x3B3550),
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Active game drawing
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Draw Gems
            for (gem in gems) {
                val gx = (gem.x / 100f) * w
                val gy = (gem.y / 100f) * h
                val radiusPx = (gem.radius / 100f) * h

                val gemColor = when (gem.type) {
                    1 -> Color(0xFF00E5FF) // Small cyan star
                    2 -> Color(0xFFFFD600) // Medium Gold
                    else -> Color(0xFFFF1744) // Large Red Ruby
                }

                drawCircle(
                    color = gemColor.copy(alpha = 0.25f),
                    radius = radiusPx * 1.6f,
                    center = Offset(gx, gy)
                )
                drawCircle(
                    color = gemColor,
                    radius = radiusPx,
                    center = Offset(gx, gy)
                )
                drawCircle(
                    color = Color.White,
                    radius = radiusPx * 0.4f,
                    center = Offset(gx, gy)
                )
            }

            // 2. Player 1 Hook (Top)
            val rad1 = Math.toRadians(p1Angle.toDouble())
            val lenPx1 = (p1Len / 100f) * h
            val originX1 = 0.5f * w
            val originY1 = 0.02f * h
            val tipX1 = originX1 + lenPx1 * kotlin.math.sin(rad1).toFloat()
            val tipY1 = originY1 + lenPx1 * kotlin.math.cos(rad1).toFloat()

            drawLine(
                color = p1ColorVal.copy(alpha = 0.7f),
                start = Offset(originX1, originY1),
                end = Offset(tipX1, tipY1),
                strokeWidth = 3.dp.toPx()
            )
            drawCircle(
                color = p1ColorVal,
                radius = 7.dp.toPx(),
                center = Offset(originX1, originY1)
            )
            drawCircle(
                color = p1ColorVal,
                radius = 9.dp.toPx(),
                center = Offset(tipX1, tipY1)
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(tipX1, tipY1)
            )

            // 3. Player 2 Hook (Bottom)
            val rad2 = Math.toRadians(p2Angle.toDouble())
            val lenPx2 = (p2Len / 100f) * h
            val originX2 = 0.5f * w
            val originY2 = 0.98f * h
            val tipX2 = originX2 + lenPx2 * kotlin.math.sin(rad2).toFloat()
            val tipY2 = originY2 - lenPx2 * kotlin.math.cos(rad2).toFloat()

            drawLine(
                color = p2ColorVal.copy(alpha = 0.7f),
                start = Offset(originX2, originY2),
                end = Offset(tipX2, tipY2),
                strokeWidth = 3.dp.toPx()
            )
            drawCircle(
                color = p2ColorVal,
                radius = 7.dp.toPx(),
                center = Offset(originX2, originY2)
            )
            drawCircle(
                color = p2ColorVal,
                radius = 9.dp.toPx(),
                center = Offset(tipX2, tipY2)
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(tipX2, tipY2)
            )
        }

        // Overlay Triggers
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        viewModel.triggerClaw(1)
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Text(
                        text = "¡TOCA AQUÍ PARA LANZAR EL GANCHO!",
                        color = p1ColorVal.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.graphicsLayer { rotationZ = 180f }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Apunta a las gemas estelares",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.graphicsLayer { rotationZ = 180f }
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        viewModel.triggerClaw(2)
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    Text(
                        text = "¡TOCA AQUÍ PARA LANZAR EL GANCHO!",
                        color = p2ColorVal.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "La gema de color de neón vale según tamaño",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun MeteorShieldArena(
    viewModel: GameViewModel,
    p1Color: String,
    p2Color: String
) {
    val meteors by viewModel.meteors.collectAsState()
    val p1PaddleX by viewModel.p1PaddleX.collectAsState()
    val p2PaddleX by viewModel.p2PaddleX.collectAsState()

    val p1ColorVal = Color(android.graphics.Color.parseColor(p1Color))
    val p2ColorVal = Color(android.graphics.Color.parseColor(p2Color))

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040209))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.A -> {
                            val nextPos = (p1PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                            true
                        }
                        Key.D -> {
                            val nextPos = (p1PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                            true
                        }
                        Key.DirectionLeft, Key.J -> {
                            val nextPos = (p2PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                            true
                        }
                        Key.DirectionRight, Key.L -> {
                            val nextPos = (p2PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawLine(
                color = Color(0x2BFF5722),
                start = Offset(0f, h / 2f),
                end = Offset(w, h / 2f),
                strokeWidth = 3f,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
            )

            // 1. Draw Player 1 Defense Ship (Top, y = 6%)
            val p1XReal = (p1PaddleX / 100f) * w
            val p1YReal = 0.06f * h
            val shipWidthPx = 0.16f * w

            drawRoundRect(
                color = p1ColorVal,
                topLeft = Offset(p1XReal - shipWidthPx/2f, p1YReal - 8f),
                size = androidx.compose.ui.geometry.Size(shipWidthPx, 16f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )
            drawRoundRect(
                color = p1ColorVal.copy(alpha = 0.4f),
                topLeft = Offset(p1XReal - shipWidthPx/2f + 4f, p1YReal - 4f),
                size = androidx.compose.ui.geometry.Size(shipWidthPx - 8f, 8f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // 2. Draw Player 2 Defense Ship (Bottom, y = 94%)
            val p2XReal = (p2PaddleX / 100f) * w
            val p2YReal = 0.94f * h

            drawRoundRect(
                color = p2ColorVal,
                topLeft = Offset(p2XReal - shipWidthPx/2f, p2YReal - 8f),
                size = androidx.compose.ui.geometry.Size(shipWidthPx, 16f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )
            drawRoundRect(
                color = p2ColorVal.copy(alpha = 0.4f),
                topLeft = Offset(p2XReal - shipWidthPx/2f + 4f, p2YReal - 4f),
                size = androidx.compose.ui.geometry.Size(shipWidthPx - 8f, 8f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // 3. Draw Meteors
            for (m in meteors) {
                val mx = (m.x / 100f) * w
                val my = (m.y / 100f) * h
                val r = m.radius * 7f
                val mColor = Color(0xFFFF5722)

                drawLine(
                    color = mColor.copy(alpha = 0.3f),
                    start = Offset(mx - m.vx * 32f, my - m.vy * 32f),
                    end = Offset(mx, my),
                    strokeWidth = r * 0.9f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawCircle(
                    color = mColor.copy(alpha = 0.25f),
                    radius = r * 1.7f,
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = mColor,
                    radius = r,
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = Color.White,
                    radius = r * 0.45f,
                    center = Offset(mx, my)
                )
            }
        }

        // Control overlays
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val dragPercent = (change.position.x / size.width) * 100f
                            viewModel.movePaddle(1, dragPercent)
                        }
                    }
                    .testTag("p1_meteor_pad"),
                contentAlignment = Alignment.TopCenter
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val nextPos = (p1PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(p1ColorVal.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, p1ColorVal.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Text(
                            "◀",
                            color = p1ColorVal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .background(p1ColorVal.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .border(1.dp, p1ColorVal.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "ESQUIVA LOS METEORITOS ☄️",
                            fontSize = 8.sp,
                            color = p1ColorVal.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }

                    IconButton(
                        onClick = {
                            val nextPos = (p1PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(1, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(p1ColorVal.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, p1ColorVal.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Text(
                            "▶",
                            color = p1ColorVal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.graphicsLayer { rotationZ = 180f }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val dragPercent = (change.position.x / size.width) * 100f
                            viewModel.movePaddle(2, dragPercent)
                        }
                    }
                    .testTag("p2_meteor_pad"),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val nextPos = (p2PaddleX - 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(p2ColorVal.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, p2ColorVal.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Text("◀", color = p2ColorVal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .background(p2ColorVal.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .border(1.dp, p2ColorVal.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "☄️ ¡ESQUIVA LOS METEORITOS!",
                            fontSize = 8.sp,
                            color = p2ColorVal.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    IconButton(
                        onClick = {
                            val nextPos = (p2PaddleX + 6f).coerceIn(10f, 90f)
                            viewModel.movePaddle(2, nextPos)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(p2ColorVal.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, p2ColorVal.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Text("▶", color = p2ColorVal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
