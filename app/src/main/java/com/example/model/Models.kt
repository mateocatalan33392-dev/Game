package com.example.model

enum class GameType(val displayName: String, val description: String) {
    TAP_WAR("Guerra de Toques", "¡Toca rápido para empujar la línea de color y conquistar la pantalla!"),
    NEON_REFLEX("Reflejos de Neon", "¡Mantente alerta! Toca tu botón de acción solo cuando aparezca la señal de color CORRECTO."),
    SPACE_DUEL("Duelo Espacial", "Naves espaciales en movimiento automático. ¡Toca para disparar y cambiar el sentido de tu nave!"),
    FINGER_TENNIS("Tenis de Dedos", "Desliza tu raqueta y rebota el disco brillante. ¡No dejes que pase a tu portería!"),
    GEM_HUNTER("Fiebre de Joyas", "¡Apunta y lanza tu gancho de neón para atrapar gemas estelares que flotan en el centro!"),
    METEOR_SHIELD("Esquiva Meteoros", "¡Desliza tu nave de izquierda a derecha y sobrevive a la caótica lluvia de meteoritos!")
}

enum class Screen {
    MAIN_MENU,
    PLAYER_CONFIG,
    GAME_PLAY,
    ROUND_COMPLETE,
    HISTORY
}

enum class GameMode {
    QUICK_PLAY,
    TOURNAMENT
}

data class Player(
    val id: Int, // 1 or 2
    var name: String,
    val colorHex: String,
    val avatar: String, // String representation or symbol
    val currentRoundScore: Int = 0,
    val tournamentScore: Int = 0
)

data class ArcadeMatch(
    val id: Int = 0,
    val player1Name: String,
    val player2Name: String,
    val player1Score: Int,
    val player2Score: Int,
    val winnerName: String,
    val gamePlayed: String,
    val timestamp: Long
)
