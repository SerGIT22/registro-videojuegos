package com.sergit22.registrovideojuegos

import java.util.Locale

/** Un videojuego terminado del registro. */
data class Game(
    val id: Long,
    val title: String,
    val platform: String,
    val genre: String = "",
    val tags: List<String> = emptyList(),
    val review: String = "",
    val score: Double = 0.0,
    val recommend: Boolean = false,
    /** Nombre del archivo de carátula dentro de filesDir/covers, o null. */
    val coverFile: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Plataformas del selector: solo se elige, no se escribe. */
val PLATFORMS = listOf(
    "PS5", "PS4", "PS3", "PS2", "PS1",
    "Xbox Series", "Xbox One",
    "Nintendo Switch", "Nintendo 3DS/2DS",
    "PC", "Steam Deck", "Otro",
)

/** Géneros del selector: solo se elige, no se escribe. Vacío = sin género. */
val GENRES = listOf(
    "Acción", "Aventura", "RPG", "Plataformas", "Shooter", "Estrategia",
    "Deportes", "Carreras", "Puzzle", "Terror", "Simulación", "Lucha", "Otro",
)

/** Nota con coma decimal, como se escribe en España: 8,2 */
fun formatScore(score: Double): String =
    String.format(Locale("es", "ES"), "%.1f", score)

/** Redondea a la décima exacta y limita al rango 0..10. */
fun roundToTenth(value: Double): Double =
    (Math.round(value * 10.0) / 10.0).coerceIn(0.0, 10.0)
