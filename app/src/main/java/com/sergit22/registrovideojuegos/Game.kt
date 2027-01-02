package com.sergit22.registrovideojuegos

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Estados del juego, cada uno con su etiqueta de color en la interfaz.
 * Un juego puede llevar varios a la vez (Terminado + Platinado,
 * Lo tengo + A medias, Suscripción + Terminado…), siempre al menos uno:
 * amarillo «Lo tengo», verde «Terminado», azul «Platinado»,
 * naranja «Suscripción», blanco «Sin empezar», rojo «A medias» y
 * rosa «Deseado».
 */
enum class GameStatus(val key: String, val label: String) {
    LO_TENGO("lo_tengo", "Lo tengo"),
    TERMINADO("terminado", "Terminado"),
    PLATINADO("platinado", "Platinado"),
    SUSCRIPCION("suscripcion", "Suscripción"),
    SIN_EMPEZAR("sin_empezar", "Sin empezar"),
    A_MEDIAS("a_medias", "A medias"),
    DESEADO("deseado", "Deseado");

    companion object {
        /**
         * Lee el estado guardado. Los juegos de la v1.0.0 no traen estado:
         * nacen «Terminado», que es lo que eran en el registro original.
         */
        fun fromKey(key: String?): GameStatus =
            fromKeyOrNull(key) ?: TERMINADO

        /** Como [fromKey], pero null si la clave no es un estado conocido. */
        fun fromKeyOrNull(key: String?): GameStatus? =
            entries.firstOrNull { it.key == key || it.label == key }
    }
}

/** Tipo de registro: videojuego, película o serie. */
enum class MediaType(val key: String, val label: String, val plural: String) {
    VIDEOJUEGO("videojuego", "Videojuego", "Juegos"),
    PELICULA("pelicula", "Película", "Películas"),
    SERIE("serie", "Serie", "Series");

    companion object {
        /** Datos y copias antiguos sin tipo: videojuego, que es lo que eran. */
        fun fromKey(key: String?): MediaType =
            entries.firstOrNull { it.key == key || it.label == key } ?: VIDEOJUEGO
    }
}

/** Etiqueta del estado adaptada al tipo (Vista, En curso, La tengo…). */
fun GameStatus.labelFor(type: MediaType): String = when (this) {
    GameStatus.LO_TENGO -> if (type == MediaType.VIDEOJUEGO) "Lo tengo" else "La tengo"
    GameStatus.TERMINADO -> when (type) {
        MediaType.VIDEOJUEGO -> "Terminado"
        MediaType.PELICULA -> "Vista"
        MediaType.SERIE -> "Terminada"
    }
    GameStatus.PLATINADO -> "Platinado"
    GameStatus.SUSCRIPCION -> "Suscripción"
    GameStatus.SIN_EMPEZAR -> if (type == MediaType.PELICULA) "Sin ver" else "Sin empezar"
    GameStatus.A_MEDIAS -> if (type == MediaType.SERIE) "En curso" else "A medias"
    GameStatus.DESEADO -> "Deseado"
}

/** Estados que puede llevar cada tipo: Platinado solo en videojuegos. */
fun statusesFor(type: MediaType): List<GameStatus> =
    GameStatus.entries.filter { type == MediaType.VIDEOJUEGO || it != GameStatus.PLATINADO }

/** Un registro de ocio: videojuego, película o serie. */
data class Game(
    val id: Long,
    val title: String,
    /** Videojuego, película o serie; los datos antiguos son videojuegos. */
    val type: MediaType = MediaType.VIDEOJUEGO,
    val platform: String,
    val genre: String = "",
    val tags: List<String> = emptyList(),
    val review: String = "",
    val score: Double = 0.0,
    val recommend: Boolean = false,
    /** Estados del juego, varios a la vez si hace falta; nunca vacío. */
    val statuses: List<GameStatus> = listOf(GameStatus.TERMINADO),
    /** Servicio de suscripción (PS Plus, Game Pass…), solo con ese estado. */
    val service: String = "",
    /** Fecha en que lo terminó, ISO yyyy-MM-dd, o null si no la ha puesto. */
    val finishedDate: String? = null,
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

/** Dónde se vio una película o serie: solo se elige, no se escribe. */
val WATCH_PLATFORMS = listOf(
    "Cine", "Netflix", "Disney+", "Max", "Prime Video", "Apple TV+",
    "Movistar Plus+", "Filmin", "SkyShowtime", "Blu-ray/DVD", "TV", "Otra",
)

/** Plataformas según el tipo: consola/PC en juegos, dónde se vio en cine y series. */
fun platformsFor(type: MediaType): List<String> =
    if (type == MediaType.VIDEOJUEGO) PLATFORMS else WATCH_PLATFORMS

/** Géneros del selector: solo se elige, no se escribe. Vacío = sin género. */
val GENRES = listOf(
    "Acción", "Aventura", "RPG", "Plataformas", "Shooter", "Estrategia",
    "Deportes", "Carreras", "Puzzle", "Terror", "Simulación", "Lucha", "Otro",
)

/** Géneros audiovisuales para películas y series: solo se elige. */
val AV_GENRES = listOf(
    "Acción", "Animación", "Aventura", "Ciencia ficción", "Comedia",
    "Crimen", "Documental", "Drama", "Fantasía", "Guerra", "Historia",
    "Misterio", "Musical", "Romance", "Suspense", "Terror", "Western", "Otro",
)

/** Géneros según el tipo. */
fun genresFor(type: MediaType): List<String> =
    if (type == MediaType.VIDEOJUEGO) GENRES else AV_GENRES

/** Lee una fecha ISO yyyy-MM-dd guardada; null si no hay o no es válida. */
fun parseFinishedDate(iso: String?): LocalDate? =
    iso?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

/** Fecha larga en español: «30 de diciembre de 2026». */
fun formatFinishedDateLong(date: LocalDate): String =
    date.format(
        DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale("es", "ES")),
    )

/** Fecha corta en español: «30 dic 2026». */
fun formatFinishedDateShort(date: LocalDate): String =
    date.format(
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES")),
    )

/** Nota con coma decimal, como se escribe en España: 8,2 */
fun formatScore(score: Double): String =
    String.format(Locale("es", "ES"), "%.1f", score)

/** Redondea a la décima exacta y limita al rango 0..10. */
fun roundToTenth(value: Double): Double =
    (Math.round(value * 10.0) / 10.0).coerceIn(0.0, 10.0)

/** True si el juego lleva ese estado entre los suyos. */
fun Game.hasStatus(status: GameStatus): Boolean = status in statuses

/**
 * Deja una lista de estados lista para guardar: sin repetidos, en el
 * orden del selector y nunca vacía (sin ninguno, «Terminado», que es
 * lo que eran los juegos del registro original).
 */
fun normalizeStatuses(
    statuses: Collection<GameStatus>,
    type: MediaType = MediaType.VIDEOJUEGO,
): List<GameStatus> =
    // Platinado solo en videojuegos: al pasar a película/serie se retira.
    statusesFor(type).filter { it in statuses }
        .ifEmpty { listOf(GameStatus.TERMINADO) }
