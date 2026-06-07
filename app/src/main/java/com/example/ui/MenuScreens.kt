package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.MatchHistoryEntity
import com.example.model.*
import com.example.viewmodel.GameViewModel

// Reusable Deep Space background brush
val spaceBackgroundBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF0F0B1E), Color(0xFF040308))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    viewModel: GameViewModel,
    p1: Player,
    p2: Player,
    onNavigateToConfig: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onStartTournament: () -> Unit,
    onStartQuickPlay: (GameType) -> Unit
) {
    var showQuickPlayDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(spaceBackgroundBrush)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic decorative grid lines in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = Color(0x0E00E5FF)
            val lineSpacing = 60.dp.toPx()
            var currentX = 0f
            while (currentX < size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(currentX, 0f),
                    end = Offset(currentX, size.height),
                    strokeWidth = 1f
                )
                currentX += lineSpacing
            }
            var currentY = 0f
            while (currentY < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, currentY),
                    end = Offset(size.width, currentY),
                    strokeWidth = 1f
                )
                currentY += lineSpacing
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Epic Glowing Retro Logo
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .drawBehind {
                        drawCircle(
                            color = Color(0x1F7A00FF),
                            radius = 180f,
                            center = center
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "DUELO ARCADE",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        style = LocalTextStyle.current.copy(
                            shadow = Shadow(
                                color = Color(0xFF00E5FF),
                                offset = Offset(0f, 4f),
                                blurRadius = 15f
                            )
                        )
                    )
                    Text(
                        text = "COMBATE LOCAL 2P",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFFF1744),
                        letterSpacing = 4.sp,
                        style = LocalTextStyle.current.copy(
                            shadow = Shadow(
                                color = Color(0xFFFF1744),
                                offset = Offset(0f, 0f),
                                blurRadius = 10f
                            )
                        )
                    )
                }
            }

            // Quick display of current connected players config
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PlayerSummaryCard(player = p1, label = "RIVAL AZUL")
                Text(
                    text = "VS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                PlayerSummaryCard(player = p2, label = "RIVAL ROJO")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // BUTTON 1: Tournament Mode
                Button(
                    onClick = onStartTournament,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("tournament_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF8F00)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Torneo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "MODO TORNEO",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "¡Juega los 4 minijuegos en fila!",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // BUTTON 2: Quick Play Game Select
                Button(
                    onClick = { showQuickPlayDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("quickplay_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00E5FF)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Partida Rápida",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "PARTIDA RÁPIDA",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // BUTTON 3: Config Players
                    Button(
                        onClick = onNavigateToConfig,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("config_players_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF37474F)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Configurar",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PERFILES",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // BUTTON 4: History log
                    Button(
                        onClick = onNavigateToHistory,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("history_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF37474F)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Historial",
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HISTORIAL",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Quick Play Selector Dialog
    if (showQuickPlayDialog) {
        AlertDialog(
            onDismissRequest = { showQuickPlayDialog = false },
            containerColor = Color(0xFF161320),
            title = {
                Text(
                    text = "SELECCIONA MINIJUEGO",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GameType.values().forEach { game ->
                        Card(
                            onClick = {
                                showQuickPlayDialog = false
                                onStartQuickPlay(game)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_game_${game.name}"),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF231F32)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF3B3550))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val bubbleColor = when (game) {
                                        GameType.TAP_WAR -> Color(0xFFFF1744)
                                        GameType.NEON_REFLEX -> Color(0xFF39FF14)
                                        GameType.SPACE_DUEL -> Color(0xFFFF8F00)
                                        GameType.FINGER_TENNIS -> Color(0xFF00E5FF)
                                        GameType.GEM_HUNTER -> Color(0xFFFFD600)
                                        GameType.METEOR_SHIELD -> Color(0xFFFF5722)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(bubbleColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = game.displayName,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = game.description,
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showQuickPlayDialog = false },
                    modifier = Modifier.testTag("dismiss_dialog")
                ) {
                    Text(
                        "CERRAR",
                        color = Color(0xFFFF1744),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
fun PlayerSummaryCard(player: Player, label: String) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .border(2.dp, Color(android.graphics.Color.parseColor(player.colorHex)), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E192E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.5f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C2542)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = player.avatar, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = player.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Player Configuration Screen (Flipped 180 respectively)
@Composable
fun PlayerConfigScreen(
    p1: Player,
    p2: Player,
    onSaveConfig: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var p1Name by remember { mutableStateOf(p1.name) }
    var p2Name by remember { mutableStateOf(p2.name) }

    var p1Color by remember { mutableStateOf(p1.colorHex) }
    var p2Color by remember { mutableStateOf(p2.colorHex) }

    var p1Icon by remember { mutableStateOf(p1.avatar) }
    var p2Icon by remember { mutableStateOf(p2.avatar) }

    val presetColors = listOf("#00E5FF", "#39FF14", "#FF1744", "#FF8F00", "#D500F3")
    val presetIcons = listOf("⚡", "🔥", "🎮", "👾", "🦊", "🤖", "🚀", "👑")

    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(spaceBackgroundBrush)
            .clickable(onClick = { focusManager.clearFocus() }) // dismiss keyboard on click empty areas
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Player 1 Config Zone (TOP - ROTATED 180)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0x05FFFFFF))
                    .drawBehind {
                        drawLine(
                            color = Color(0x3B3550),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // Rotate canvas 180 degrees for Player 1 sitting on the other side!
                        }
                        .graphicsLayer {
                            rotationZ = 180f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "AJUSTES RIVAL 1 (TOP)",
                        fontSize = 12.sp,
                        color = Color(android.graphics.Color.parseColor(p1Color)),
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = p1Name,
                        onValueChange = { p1Name = it },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .testTag("p1_name_input"),
                        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color.White),
                        placeholder = { Text("Nombre Rival 1", color = Color.Gray, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(android.graphics.Color.parseColor(p1Color)),
                            unfocusedBorderColor = Color(0xFF3B3550)
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Color row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetColors.forEach { colorStr ->
                            val colorVal = Color(android.graphics.Color.parseColor(colorStr))
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(colorVal)
                                    .border(
                                        width = if (p1Color == colorStr) 2.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { p1Color = colorStr }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Avatar row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetIcons.take(6).forEach { iconStr ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (p1Icon == iconStr) Color(android.graphics.Color.parseColor(p1Color)) else Color(0xFF1E192E))
                                    .clickable { p1Icon = iconStr },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(iconStr, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            // Player 2 Config Zone (BOTTOM)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "AJUSTES RIVAL 2 (BOTTOM)",
                        fontSize = 12.sp,
                        color = Color(android.graphics.Color.parseColor(p2Color)),
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = p2Name,
                        onValueChange = { p2Name = it },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .testTag("p2_name_input"),
                        textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color.White),
                        placeholder = { Text("Nombre Rival 2", color = Color.Gray, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(android.graphics.Color.parseColor(p2Color)),
                            unfocusedBorderColor = Color(0xFF3B3550)
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Color row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetColors.forEach { colorStr ->
                            val colorVal = Color(android.graphics.Color.parseColor(colorStr))
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(colorVal)
                                    .border(
                                        width = if (p2Color == colorStr) 2.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { p2Color = colorStr }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Avatar row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetIcons.take(6).forEach { iconStr ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (p2Icon == iconStr) Color(android.graphics.Color.parseColor(p2Color)) else Color(0xFF1E192E))
                                    .clickable { p2Icon = iconStr },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(iconStr, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }

        // Action Floating Bar at the absolute center horizontally (not rotated, shared access)
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .background(Color(0xFF13101E), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFF3B3550), RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_config_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Cancelar",
                    tint = Color.White
                )
            }

            Button(
                onClick = {
                    onSaveConfig(p1Name, p1Color, p1Icon, p2Name, p2Color, p2Icon)
                },
                modifier = Modifier.testTag("save_config_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Guardar", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("CERRAR & GUARDAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// History of Match scores
@Composable
fun HistoryScreen(
    matches: List<MatchHistoryEntity>,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(spaceBackgroundBrush)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(Color(0xFF25203A), CircleShape)
                        .testTag("back_history_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }

                Text(
                    text = "HISTORIAL 2P",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                )

                IconButton(
                    onClick = onClearHistory,
                    enabled = matches.isNotEmpty(),
                    modifier = Modifier
                        .background(
                            if (matches.isNotEmpty()) Color(0x27FF1744) else Color(0x0CFF1744),
                            CircleShape
                        )
                        .testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Limpiar Todo",
                        tint = if (matches.isNotEmpty()) Color(0xFFFF1744) else Color.White.copy(alpha = 0.3f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Vacio",
                            tint = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aún no se han disputado duelos.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.4f),
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "¡Juega una partida para registrar resultados!",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.3f),
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matches) { match ->
                        MatchLogCard(match = match)
                    }
                }
            }
        }
    }
}

@Composable
fun MatchLogCard(match: MatchHistoryEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B172A)),
        border = BorderStroke(1.dp, Color(0xFF2C2642))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF332A4E), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = match.gamePlayed.uppercase(),
                        fontSize = 9.sp,
                        color = Color(0xFF00E5FF),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Date stamp helper
                val dateStr = try {
                    val date = java.util.Date(match.timestamp)
                    val format = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault())
                    format.format(date)
                } catch (e: Exception) {
                    ""
                }
                Text(
                    text = dateStr,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.4f),
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Player 1 Name
                Text(
                    text = match.player1Name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                    maxLines = 1
                )

                // Scores
                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .background(Color(0xFF2E2746), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${match.player1Score}  -  ${match.player2Score}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Player 2 Name
                Text(
                    text = match.player2Name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Winner line
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (match.winnerName == "Empate") "EMPATE" else "Cofre Ganador: ${match.winnerName}",
                    fontSize = 10.sp,
                    color = if (match.winnerName == "Empate") Color.White.copy(alpha = 0.5f) else Color(0xFFFF8F00),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
