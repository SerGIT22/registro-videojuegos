package com.sergit22.registrovideojuegos

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Persistencia sencilla sin base de datos: un JSON en filesDir y las
 * carátulas como archivos en filesDir/covers.
 */
object GameStore {

    private const val DATA_FILE = "juegos.json"
    private const val SEEDED_FILE = ".sembrado"
    private const val COVERS_DIR = "covers"

    fun coversDir(context: Context): File =
        File(context.filesDir, COVERS_DIR).apply { mkdirs() }

    fun coverFile(context: Context, game: Game): File? =
        game.coverFile?.let { File(coversDir(context), it) }?.takeIf { it.exists() }

    fun deleteCover(context: Context, fileName: String?) {
        if (fileName.isNullOrBlank()) return
        runCatching { File(coversDir(context), fileName).delete() }
    }

    /**
     * Carga los juegos. En el primer arranque siembra los dos que Sergio
     * ya tenía en la app interna y deja marca para no resembrar nunca,
     * aunque luego borre todos.
     *
     * Devuelve la lista y si se acaba de sembrar (para buscar la carátula
     * automática de Monster Hunter Wilds solo esa vez).
     */
    fun load(context: Context): Pair<List<Game>, Boolean> {
        val dataFile = File(context.filesDir, DATA_FILE)
        val seededFile = File(context.filesDir, SEEDED_FILE)
        if (!seededFile.exists()) {
            val seed = listOf(
                Game(
                    id = 1L,
                    title = "Monster Hunter Wilds",
                    platform = "PS5",
                    genre = "",
                    tags = emptyList(),
                    review = "Mu güeno.",
                    score = 9.5,
                    recommend = true,
                    statuses = listOf(GameStatus.TERMINADO),
                    coverFile = null,
                    createdAt = 1_767_000_000_000L,
                ),
                Game(
                    id = 2L,
                    title = "God of War HD",
                    platform = "PS3",
                    genre = "Acción",
                    tags = listOf("PS3", "God of War", "Kratos"),
                    review = "Kratos plataformero en el Grand Prix.",
                    score = 8.2,
                    recommend = true,
                    statuses = listOf(GameStatus.TERMINADO),
                    // Su carátula era subida por él: placeholder hasta que la ponga.
                    coverFile = null,
                    createdAt = 1_767_100_000_000L,
                ),
            )
            save(context, seed)
            runCatching { seededFile.writeText("1") }
            return seed to true
        }
        if (!dataFile.exists()) return emptyList<Game>() to false
        val games = runCatching {
            parseGames(JSONObject(dataFile.readText()).optJSONArray("juegos") ?: JSONArray())
        }.getOrDefault(emptyList())
        return games to false
    }

    fun save(context: Context, games: List<Game>) {
        val root = JSONObject()
            .put("app", "registro-ocio")
            .put("version", 5)
            .put("juegos", gamesToJson(games))
        File(context.filesDir, DATA_FILE).writeText(root.toString())
    }

    /** Copia de seguridad: JSON con las carátulas en base64 dentro. */
    fun exportJson(context: Context, games: List<Game>): String {
        val array = JSONArray()
        games.forEach { game ->
            val obj = gameToJson(game)
            coverFile(context, game)?.let { file ->
                obj.put(
                    "caratulaBase64",
                    Base64.encodeToString(file.readBytes(), Base64.NO_WRAP),
                )
            }
            array.put(obj)
        }
        return JSONObject()
            .put("app", "registro-ocio")
            .put("version", 5)
            .put("juegos", array)
            .toString(2)
    }

    /**
     * Lee una copia de seguridad y deja las carátulas escritas en disco.
     * No toca la lista actual: quien llama decide si sustituye.
     */
    fun importJson(context: Context, text: String): List<Game> {
        val root = JSONObject(text)
        val array = root.optJSONArray("juegos")
            ?: throw IllegalArgumentException("El archivo no es una copia del registro")
        val result = mutableListOf<Game>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            var game = gameFromJson(obj)
            val base64 = obj.optString("caratulaBase64")
            if (base64.isNotBlank()) {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                val fileName = "importada-${game.id}-${System.currentTimeMillis()}.jpg"
                File(coversDir(context), fileName).writeBytes(bytes)
                game = game.copy(coverFile = fileName)
            } else if (game.coverFile != null &&
                !File(coversDir(context), game.coverFile).exists()
            ) {
                // La copia nombra una carátula que no viene dentro: sin carátula.
                game = game.copy(coverFile = null)
            }
            result += game
        }
        return result
    }

    private fun gamesToJson(games: List<Game>): JSONArray =
        JSONArray().also { array -> games.forEach { array.put(gameToJson(it)) } }

    private fun gameToJson(game: Game): JSONObject = JSONObject()
        .put("id", game.id)
        .put("titulo", game.title)
        .put("tipo", game.type.key)
        .put("plataforma", game.platform)
        .put("genero", game.genre)
        .put("etiquetas", JSONArray(game.tags))
        .put("resena", game.review)
        .put("nota", game.score)
        .put("recomendado", game.recommend)
        // Varios estados a la vez; «estado» se conserva con el primero
        // para que una versión antigua de la app aún sepa leerlo.
        .put("estados", JSONArray(game.statuses.map { it.key }))
        .put("estado", game.statuses.firstOrNull()?.key ?: GameStatus.TERMINADO.key)
        .put("servicio", game.service)
        .put("fechaFin", game.finishedDate ?: JSONObject.NULL)
        .put("caratula", game.coverFile ?: JSONObject.NULL)
        .put("creadoEn", game.createdAt)

    private fun parseStatuses(obj: JSONObject): List<GameStatus> {
        val array = obj.optJSONArray("estados")
        val fromArray = if (array == null) {
            emptyList()
        } else {
            (0 until array.length()).mapNotNull {
                GameStatus.fromKeyOrNull(array.optString(it))
            }
        }
        if (fromArray.isNotEmpty()) return normalizeStatuses(fromArray)
        return listOf(GameStatus.fromKey(obj.optString("estado")))
    }

    private fun parseGames(array: JSONArray): List<Game> =
        (0 until array.length()).map { gameFromJson(array.getJSONObject(it)) }

    private fun gameFromJson(obj: JSONObject): Game {
        val tagsArray = obj.optJSONArray("etiquetas") ?: JSONArray()
        return Game(
            id = obj.optLong("id", System.currentTimeMillis()),
            title = obj.optString("titulo"),
            // Datos y copias antiguos sin tipo: videojuego.
            type = MediaType.fromKey(obj.optString("tipo")),
            platform = obj.optString("plataforma", "Otro"),
            genre = obj.optString("genero"),
            tags = (0 until tagsArray.length()).map { tagsArray.optString(it) }
                .filter { it.isNotBlank() },
            review = obj.optString("resena"),
            score = roundToTenth(obj.optDouble("nota", 0.0)),
            recommend = obj.optBoolean("recomendado", false),
            // Varios estados en «estados»; datos y copias antiguos traen
            // un solo «estado» (o ninguno: «Terminado» por defecto).
            statuses = normalizeStatuses(
                parseStatuses(obj),
                MediaType.fromKey(obj.optString("tipo")),
            ),
            service = obj.optString("servicio"),
            // Copias y datos antiguos sin fecha: null, sin inventar ninguna.
            finishedDate = parseFinishedDate(obj.optString("fechaFin"))?.toString(),
            coverFile = obj.optString("caratula").takeIf { it.isNotBlank() && it != "null" },
            createdAt = obj.optLong("creadoEn", System.currentTimeMillis()),
        )
    }
}
