package com.sergit22.registrovideojuegos

import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

/**
 * Segunda sección: Recomendaciones de videojuegos poco conocidos pero
 * muy bien valorados («joyas ocultas»), con fuentes públicas sin
 * claves ni cuentas, probadas el 30-12-2026:
 *
 * - Steam: su buscador ordenado por reseñas devuelve primero juegos
 *   con un porcentaje altísimo de reseñas positivas y un número
 *   modesto de reseñas (A Short Hike 99 % · 12.892, TOEM 99 % ·
 *   3.599, Patrick's Parabox…). El resumen de reseñas viene en el
 *   HTML de resultados; en inglés los conteos son globales.
 * - GOG: su catálogo ordenado por valoración trae `reviewsRating`
 *   (0–50) y `reviewsCount`; filtrando ≥4,5 con 80–4.000 reseñas
 *   salen joyas como Into the Breach (4,6 · 1.149) o Las Crónicas
 *   de Myrtana: Archolos (4,8 · 721), sin los AAA de siempre.
 *
 * Se guarda en caché en el móvil y se renueva una vez por semana
 * (o a mano con el botón de actualizar). Sin conexión se enseña la
 * caché. Marcar favorita mete el juego en el registro con la
 * etiqueta «Favorito» para buscarlo luego.
 */

data class Recommendation(
    val title: String,
    /** Género para enseñar (puede ser «Indie»). */
    val genre: String,
    /** Género del selector de la app, para crear el registro. */
    val appGenre: String,
    /** Señal de calidad en llano: «99 % de reseñas positivas · 3.599 reseñas». */
    val signal: String,
    val source: String,
    val platform: String = "PC",
    val coverUrls: List<String> = emptyList(),
)

/** Título normalizado para comparar sin acentos ni símbolos. */
fun normalizeTitle(text: String): String =
    Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^a-z0-9ñ ]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

private const val CACHE_FILE = "recomendaciones.json"
private const val WEEK_MS = 7L * 24 * 60 * 60 * 1000

private data class RecCache(val updatedAt: Long, val items: List<Recommendation>)

private fun loadCache(context: Context): RecCache? = runCatching {
    val file = File(context.filesDir, CACHE_FILE)
    if (!file.exists()) return null
    val root = JSONObject(file.readText())
    val array = root.optJSONArray("items") ?: JSONArray()
    val items = (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        val urls = o.optJSONArray("covers") ?: JSONArray()
        Recommendation(
            title = o.optString("title"),
            genre = o.optString("genre"),
            appGenre = o.optString("appGenre"),
            signal = o.optString("signal"),
            source = o.optString("source"),
            platform = o.optString("platform", "PC"),
            coverUrls = (0 until urls.length()).map { urls.optString(it) }
                .filter { it.isNotBlank() },
        )
    }.filter { it.title.isNotBlank() }
    RecCache(root.optLong("updatedAt", 0L), items)
}.getOrNull()

private fun saveCache(context: Context, cache: RecCache) {
    runCatching {
        val array = JSONArray()
        cache.items.forEach { rec ->
            array.put(
                JSONObject()
                    .put("title", rec.title)
                    .put("genre", rec.genre)
                    .put("appGenre", rec.appGenre)
                    .put("signal", rec.signal)
                    .put("source", rec.source)
                    .put("platform", rec.platform)
                    .put("covers", JSONArray(rec.coverUrls)),
            )
        }
        File(context.filesDir, CACHE_FILE).writeText(
            JSONObject()
                .put("updatedAt", cache.updatedAt)
                .put("items", array)
                .toString(),
        )
    }
}

@Composable
fun RecommendationsTab(
    games: List<Game>,
    onToggleFavorite: (Recommendation) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hapticTick = rememberHapticTick()
    var items by remember { mutableStateOf<List<Recommendation>>(emptyList()) }
    var updatedAt by remember { mutableStateOf(0L) }
    var loading by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("Todo") }

    val favoriteTitles = remember(games) {
        games.filter { game ->
            game.tags.any { normalizeTitle(it) == "favorito" }
        }.map { normalizeTitle(it.title) }.toSet()
    }
    val registeredTitles = remember(games) {
        games.map { normalizeTitle(it.title) }.toSet()
    }

    fun refresh(manual: Boolean) {
        if (refreshing) return
        refreshing = true
        val excluded = registeredTitles - favoriteTitles
        val previousFavorites = items.filter {
            normalizeTitle(it.title) in favoriteTitles
        }
        scope.launch(Dispatchers.IO) {
            val fetched = runCatching {
                fetchRecommendations(excluded)
            }.getOrNull()
            withContext(Dispatchers.Main) {
                refreshing = false
                loading = false
                if (fetched.isNullOrEmpty()) {
                    notice = if (items.isEmpty()) {
                        "Sin conexión no puedo traer recomendaciones. " +
                            "Cuando tengas internet, toca actualizar."
                    } else {
                        "Sin conexión: te enseño las de la última vez."
                    }
                    if (manual && items.isNotEmpty()) {
                        Toast.makeText(
                            context,
                            "No se pudo actualizar. ¿Hay conexión?",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                } else {
                    // Las favoritas no desaparecen al renovar, aunque
                    // ya estén registradas y la fuente no las traiga.
                    val merged = (fetched + previousFavorites)
                        .distinctBy { normalizeTitle(it.title) }
                    items = merged
                    updatedAt = System.currentTimeMillis()
                    notice = null
                    saveCache(context, RecCache(updatedAt, merged))
                    if (manual) {
                        Toast.makeText(
                            context,
                            "Recomendaciones actualizadas.",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val cache = withContext(Dispatchers.IO) { loadCache(context) }
        if (cache != null && cache.items.isNotEmpty()) {
            items = cache.items
            updatedAt = cache.updatedAt
            loading = false
        }
        val stale = cache == null || cache.items.isEmpty() ||
            System.currentTimeMillis() - cache.updatedAt > WEEK_MS
        if (stale) refresh(manual = false) else loading = false
    }

    // Lo ya registrado no se recomienda, salvo las favoritas, que se
    // quedan marcadas para poder verlas y desmarcarlas.
    val visibleAll = items.filter { rec ->
        val key = normalizeTitle(rec.title)
        key in favoriteTitles || key !in registeredTitles
    }
    val genres = remember(visibleAll) {
        listOf("Todo", "Favoritos") +
            visibleAll.map { it.genre }.filter { it.isNotBlank() }
                .distinct().sorted()
    }
    val visible = when (filter) {
        "Todo" -> visibleAll
        "Favoritos" -> visibleAll.filter {
            normalizeTitle(it.title) in favoriteTitles
        }
        else -> visibleAll.filter { it.genre == filter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                when {
                    loading && items.isEmpty() -> "Buscando joyas…"
                    updatedAt > 0L -> "Actualizado el " +
                        Instant.ofEpochMilli(updatedAt)
                            .atZone(ZoneId.systemDefault()).toLocalDate()
                            .format(
                                DateTimeFormatter.ofPattern(
                                    "d MMM yyyy", Locale("es", "ES"),
                                ),
                            ) + " · se renueva cada semana"
                    else -> "Joyas poco conocidas, muy bien valoradas"
                },
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { hapticTick(); refresh(manual = true) },
                enabled = !refreshing,
                modifier = Modifier.size(40.dp),
            ) {
                if (refreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = "Actualizar recomendaciones",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (visibleAll.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                genres.forEach { genre ->
                    val selected = genre == filter
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.clickable {
                            if (!selected) hapticTick()
                            filter = genre
                        },
                    ) {
                        Text(
                            genre,
                            fontSize = 13.sp,
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            maxLines = 1,
                            modifier = Modifier.padding(
                                horizontal = 12.dp, vertical = 7.dp,
                            ),
                        )
                    }
                }
            }
        }

        notice?.let { text ->
            Text(
                text,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }

        when {
            loading && items.isEmpty() -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            visible.isEmpty() -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when {
                        filter == "Favoritos" ->
                            "Todavía no tienes favoritas. Toca el corazón " +
                                "de una recomendación y quedará guardada " +
                                "en tu registro con la etiqueta «Favorito»."
                        items.isEmpty() ->
                            "Todavía no hay recomendaciones. Cuando " +
                                "tengas conexión, toca actualizar."
                        else -> "Con este filtro no sale ninguna joya. " +
                            "Prueba con otro género."
                    },
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visible, key = { normalizeTitle(it.title) }) { rec ->
                    RecommendationCard(
                        rec = rec,
                        favorite = normalizeTitle(rec.title) in favoriteTitles,
                        onToggleFavorite = {
                            hapticTick()
                            onToggleFavorite(rec)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    rec: Recommendation,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecommendationCover(rec)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    rec.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    listOf(rec.genre, rec.platform, rec.source)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    rec.signal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (favorite) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "En tu registro · etiqueta «Favorito»",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (favorite) Icons.Filled.Favorite
                    else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favorite) {
                        "Quitar de favoritos"
                    } else {
                        "Marcar favorita y guardarla en el registro"
                    },
                    tint = if (favorite) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun RecommendationCover(rec: Recommendation) {
    val bitmap by produceState<Bitmap?>(
        initialValue = null, rec.title, rec.coverUrls,
    ) {
        value = withContext(Dispatchers.IO) {
            Covers.loadRemoteBitmap(
                CoverCandidate(rec.title, rec.source, rec.coverUrls),
            )
        }
    }
    Box(
        modifier = Modifier
            .width(72.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "Carátula de ${rec.title}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Text(
                rec.title.trim().firstOrNull()?.uppercase() ?: "?",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ---------- fuentes ----------

private val JUNK_WORDS = listOf(
    "demo", "prologue", "prólogo", "soundtrack", "banda sonora",
    "playtest", "dlc", "season pass", "artbook", "wallpaper",
)

private fun isJunk(title: String): Boolean {
    val normalized = normalizeTitle(title)
    if (JUNK_WORDS.any { normalized.contains(it) }) return true
    // Títulos sin letras latinas: no se entienden y suelen ser ruido.
    val letters = title.count { it.isLetter() }
    val latin = title.count { it in 'a'..'z' || it in 'A'..'Z' || it.code in 192..255 }
    return letters == 0 || latin * 2 < letters
}

/**
 * Trae joyas de Steam y GOG, fuera lo ya registrado y la morralla.
 * La página/offset rota cada semana para que la lista se renueve.
 */
fun fetchRecommendations(excludedTitles: Set<String>): List<Recommendation> {
    val week = LocalDate.now().toEpochDay() / 7
    val steam = runCatching { fetchSteamGems(week) }.getOrDefault(emptyList())
    val gog = runCatching { fetchGogGems(week) }.getOrDefault(emptyList())
    // Intercaladas: ni todo Steam ni todo GOG.
    val mixed = mutableListOf<Recommendation>()
    val maxSize = maxOf(steam.size, gog.size)
    for (i in 0 until maxSize) {
        steam.getOrNull(i)?.let { mixed += it }
        gog.getOrNull(i)?.let { mixed += it }
    }
    return mixed
        .filter { normalizeTitle(it.title) !in excludedTitles }
        .filter { !isJunk(it.title) }
        .distinctBy { normalizeTitle(it.title) }
        .shuffled(Random(week))
        .take(30)
}

private fun httpGetText(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 8_000
    connection.readTimeout = 15_000
    connection.instanceFollowRedirects = true
    connection.setRequestProperty(
        "User-Agent",
        "Mozilla/5.0 (Linux; Android 14) RegistroOcio/2.3",
    )
    connection.setRequestProperty("Accept", "application/json,text/html,*/*")
    try {
        val code = connection.responseCode
        if (code !in 200..299) throw IllegalStateException("HTTP $code")
        return connection.inputStream.use { it.readBytes() }
            .toString(Charsets.UTF_8)
    } finally {
        connection.disconnect()
    }
}

// Géneros de Steam por id de etiqueta, del más concreto al genérico.
private val STEAM_TAG_GENRES = listOf(
    1628 to ("Plataformas" to "Plataformas"), // Metroidvania
    1667 to ("Terror" to "Terror"),
    1664 to ("Puzzle" to "Puzzle"),
    1743 to ("Lucha" to "Lucha"),
    699 to ("Carreras" to "Carreras"),
    701 to ("Deportes" to "Deportes"),
    1663 to ("Shooter" to "Shooter"),
    122 to ("RPG" to "RPG"),
    9 to ("Estrategia" to "Estrategia"),
    599 to ("Simulación" to "Simulación"),
    19 to ("Acción" to "Acción"),
    21 to ("Aventura" to "Aventura"),
    597 to ("Casual" to "Puzzle"),
    492 to ("Indie" to "Otro"),
)

/**
 * Steam ordenado por reseñas: primero salen los de porcentaje
 * altísimo con pocas reseñas, justo la señal de joya oculta.
 * Se filtra ≥95 % positivas y 300–20.000 reseñas globales.
 */
private fun fetchSteamGems(week: Long): List<Recommendation> {
    val baseOffset = ((week % 4) * 100).toInt()
    val gems = mutableListOf<Recommendation>()
    for (start in listOf(baseOffset, baseOffset + 50)) {
        val url = "https://store.steampowered.com/search/results/" +
            "?query=&start=$start&count=50&sort_by=Reviews_DESC" +
            "&category1=998&cc=ES&l=english&infinite=1"
        val html = JSONObject(httpGetText(url)).optString("results_html")
        if (html.isBlank()) continue
        // Cada fila: appid, título, resumen de reseñas y etiquetas.
        val rows = html.split("data-ds-appid=\"").drop(1)
        for (row in rows) {
            val appId = row.substringBefore('"').toLongOrNull() ?: continue
            val title = Regex("<span class=\"title\">([^<]+)</span>")
                .find(row)?.groupValues?.get(1)
                ?.let { unescapeHtml(it) }?.trim() ?: continue
            val tooltip = Regex("data-tooltip-html=\"([^\"]*)\"")
                .find(row)?.groupValues?.get(1)
                ?.let { unescapeHtml(it) } ?: continue
            val match = Regex("(\\d+)% of the ([\\d,]+) user reviews")
                .find(tooltip) ?: continue
            val percent = match.groupValues[1].toIntOrNull() ?: continue
            val reviews = match.groupValues[2].replace(",", "")
                .toIntOrNull() ?: continue
            if (percent < 95 || reviews !in 300..20_000) continue
            val tagIds = Regex("data-ds-tagids=\"\\[([0-9,]+)\\]\"")
                .find(row)?.groupValues?.get(1)
                ?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?: emptyList()
            val (genre, appGenre) = STEAM_TAG_GENRES
                .firstOrNull { it.first in tagIds }?.second
                ?: ("Indie" to "Otro")
            val capsule = Regex("<img src=\"([^\"]+)\"")
                .find(row)?.groupValues?.get(1)
            gems += Recommendation(
                title = title,
                genre = genre,
                appGenre = appGenre,
                signal = "$percent % de reseñas positivas · " +
                    "${formatCount(reviews)} reseñas",
                source = "Steam",
                platform = "PC",
                coverUrls = listOfNotNull(
                    "https://shared.fastly.steamstatic.com/store_item_assets" +
                        "/steam/apps/$appId/library_600x900_2x.jpg",
                    "https://shared.fastly.steamstatic.com/store_item_assets" +
                        "/steam/apps/$appId/library_600x900.jpg",
                    capsule,
                ),
            )
        }
    }
    return gems
}

private fun unescapeHtml(text: String): String = text
    .replace("&amp;", "&")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("<br>", " ")

/** 3599 -> «3.599», como se escribe en España. */
private fun formatCount(count: Int): String =
    String.format(Locale("es", "ES"), "%,d", count)

/**
 * GOG ordenado por valoración: ≥4,5 sobre 5 con 80–4.000 reseñas.
 * Las páginas rotan cada semana para renovar la lista.
 */
private fun fetchGogGems(week: Long): List<Recommendation> {
    val allPages = listOf(1, 5, 10, 20, 40, 80)
    val startIndex = (week % allPages.size).toInt()
    val pages = (0 until 3).map { allPages[(startIndex + it) % allPages.size] }
    val gems = mutableListOf<Recommendation>()
    for (page in pages) {
        val url = "https://catalog.gog.com/v1/catalog?limit=48" +
            "&order=desc%3Arating&productType=in%3Agame&page=$page" +
            "&countryCode=ES&locale=es-ES&currencyCode=EUR"
        val products = JSONObject(httpGetText(url))
            .optJSONArray("products") ?: continue
        for (i in 0 until products.length()) {
            val product = products.getJSONObject(i)
            val rating = product.optInt("reviewsRating", 0)
            val reviews = product.optInt("reviewsCount", 0)
            if (rating < 45 || reviews !in 80..4_000) continue
            val title = product.optString("title").trim()
            if (title.isBlank()) continue
            val genres = product.optJSONArray("genres")
            val genreName = genres?.optJSONObject(0)?.optString("name")
                .orEmpty()
            val cover = product.optString("coverVertical")
            gems += Recommendation(
                title = title,
                genre = gogGenreLabel(genreName),
                appGenre = gogAppGenre(genreName),
                signal = "${formatScore(rating / 10.0)} en GOG · " +
                    "${formatCount(reviews)} reseñas",
                source = "GOG",
                platform = "PC",
                coverUrls = listOfNotNull(
                    cover.takeIf { it.isNotBlank() },
                    product.optString("coverHorizontal")
                        .takeIf { it.isNotBlank() },
                ),
            )
        }
    }
    return gems
}

private fun gogGenreLabel(name: String): String = when (name) {
    "Juego de rol" -> "RPG"
    "" -> "Indie"
    else -> name
}

private fun gogAppGenre(name: String): String = when (name) {
    "Juego de rol" -> "RPG"
    "Acción" -> "Acción"
    "Aventura" -> "Aventura"
    "Estrategia" -> "Estrategia"
    "Carreras" -> "Carreras"
    "Deportes" -> "Deportes"
    "Terror" -> "Terror"
    "Simulación" -> "Simulación"
    "Plataformas" -> "Plataformas"
    "Disparos", "Shooter" -> "Shooter"
    "Puzles", "Puzzle" -> "Puzzle"
    "Lucha" -> "Lucha"
    else -> "Otro"
}
