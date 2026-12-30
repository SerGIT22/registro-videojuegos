package com.sergit22.registrovideojuegos

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer

/** Una carátula candidata encontrada en internet. */
data class CoverCandidate(
    val title: String,
    val source: String,
    /** URLs a probar en orden: primero la vertical grande, luego alternativas. */
    val urls: List<String>,
    /** Año de estreno si la fuente lo da, para distinguir remakes. */
    val year: Int? = null,
)

/**
 * Búsqueda de carátulas según el tipo, sin claves ni cuentas:
 * - Videojuegos: Steam y GOG.
 * - Películas: Apple/iTunes en varios países y variantes del título,
 *   más Wikipedia (resolviendo el título en español a la ficha
 *   original vía Wikidata, que es donde está el póster).
 * - Series: TVMaze, Apple/iTunes y Wikipedia igual que películas.
 *
 * Diagnóstico v2.1.3: iTunes con media=movie o entity=movie devuelve
 * cero siempre; sin filtro de medio solo trae películas si el título
 * coincide con su catálogo del país (ES casi nunca, US a veces), así
 * que un título en español como «Interestelar» no aparecía nunca.
 * TVMaze sí entiende alias en español («Juego de tronos»). Wikidata
 * resuelve «El padrino»/«Todo a la vez…» a la obra y la Wikipedia en
 * inglés sirve el póster en su resumen, cosa que pageimages no hace
 * con imágenes no libres.
 *
 * Si una fuente falla se sigue con las demás. Fuera del hilo principal.
 */
object Covers {

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) RegistroOcio/2.1"

    fun search(
        title: String,
        type: MediaType = MediaType.VIDEOJUEGO,
    ): List<CoverCandidate> {
        val query = title.trim()
        if (query.isEmpty()) return emptyList()
        // Blindaje total: ninguna fuente ni el procesado final puede
        // cerrar la app; si algo inesperado pasa, se devuelve vacío y
        // el editor enseña el mensaje en llano de siempre.
        return runCatching { searchInner(query, type) }
            .getOrDefault(emptyList())
    }

    private fun searchInner(
        query: String,
        type: MediaType,
    ): List<CoverCandidate> {
        val results = mutableListOf<CoverCandidate>()
        when (type) {
            MediaType.VIDEOJUEGO -> {
                runCatching { results += searchSteam(query) }
                runCatching { results += searchGog(query) }
            }
            MediaType.SERIE -> {
                for (variant in variants(query)) {
                    runCatching { results += searchTvMaze(variant) }
                    if (results.any { similarity(query, it.title) >= 90 }) break
                }
                runCatching { results += searchItunesTv(query) }
                runCatching { results += searchWikipedia(query, type) }
            }
            MediaType.PELICULA -> {
                runCatching { results += searchItunesMovies(query) }
                runCatching { results += searchWikipedia(query, type) }
            }
        }
        return results
            // En videojuegos, Steam/GOG devuelven ruido sin relación
            // cuando el título no es un juego («Avengers Doomsday»
            // traía Repella Fella y demás): mismo criterio de parecido
            // que descarta el ruido en películas/series. En series no
            // se aplica porque TVMaze devuelve el nombre original
            // («Juego de tronos» -> «Game of Thrones», parecido 0).
            .filter {
                type != MediaType.VIDEOJUEGO ||
                    similarity(query, it.title) >= 30
            }
            .filter { it.urls.isNotEmpty() }
            .distinctBy { normalize(it.title) + "|" + (it.year ?: "") }
            // Causa del cierre con «Daredevil» (v2.3.2): Apple devuelve
            // varias temporadas con la MISMA carátula y años distintos
            // («Daredevil, Seasons 1 – 3» 2015/2016/2018, misma URL);
            // la parrilla del selector usa la primera URL como clave y
            // Compose cierra con claves duplicadas. Una candidata por
            // carátula, además de por título+año.
            .distinctBy { it.urls.first() }
            .sortedByDescending { similarity(query, it.title) }
            .take(12)
    }

    // ---------- variantes y parecido ----------

    /** El título tal cual, sin acentos y sin artículo inicial. */
    private fun variants(query: String): List<String> {
        val out = mutableListOf(query)
        val plain = stripAccents(query)
        if (plain != query) out += plain
        val noArticle = query.replace(
            Regex("(?i)^(el|la|los|las|un|una|the|a|an)\\s+"),
            "",
        )
        if (noArticle != query) out += noArticle
        // Sin el año entre paréntesis si lo escribió: «Coco (2017)».
        val noYear = query.replace(Regex("\\s*\\(\\d{4}\\)\\s*$"), "")
        if (noYear != query) out += noYear
        return out.distinct()
    }

    private fun stripAccents(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    private fun normalize(text: String): String =
        stripAccents(text.lowercase())
            .replace(Regex("[^a-z0-9ñ ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    /** 100 = mismo título; menos según se parezca. */
    private fun similarity(query: String, candidate: String): Int {
        val q = normalize(query)
        val c = normalize(candidate)
        if (q.isEmpty() || c.isEmpty()) return 0
        if (q == c) return 100
        // «Coco (2009)» o «Game of Thrones, Season 8» cuentan como el título.
        val cBase = c.replace(Regex("\\s+(season|temporada)\\s+\\d+.*$"), "")
            .replace(Regex("\\s+\\d{4}$"), "").trim()
        if (q == cBase) return 95
        if (c.startsWith(q) || q.startsWith(c)) return 80
        val qWords = q.split(" ").toSet()
        val cWords = c.split(" ").toSet()
        val common = qWords.intersect(cWords).size
        if (common == 0) return 0
        return 30 + 40 * common / maxOf(qWords.size, cWords.size)
    }

    // ---------- películas: iTunes ----------

    /**
     * iTunes sin filtro de medio (con media=movie devuelve cero),
     * en ES y US y con variantes: el catálogo de películas de Apple
     * es por país y el título español casi nunca está en el de ES.
     */
    private fun searchItunesMovies(query: String): List<CoverCandidate> {
        val candidates = mutableListOf<CoverCandidate>()
        for (variant in variants(query).take(3)) {
            for (country in listOf("ES", "US", "MX")) {
                runCatching { candidates += itunesMovies(variant, country) }
            }
            if (candidates.any { similarity(query, it.title) >= 95 }) break
        }
        return candidates
    }

    private fun itunesMovies(query: String, country: String): List<CoverCandidate> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://itunes.apple.com/search?term=$encoded" +
            "&limit=50&country=$country"
        val results = JSONObject(httpGetText(url)).optJSONArray("results")
            ?: return emptyList()
        val candidates = mutableListOf<CoverCandidate>()
        for (i in 0 until results.length()) {
            val item = results.getJSONObject(i)
            if (item.optString("kind") != "feature-movie") continue
            val artwork = item.optString("artworkUrl100")
            if (artwork.isBlank()) continue
            val name = item.optString("trackName", query)
            // Apple devuelve mucho ruido: solo lo que se parece al título.
            if (similarity(query, name) < 30) continue
            candidates += CoverCandidate(
                title = name,
                source = "Apple",
                urls = listOf(
                    artwork.replace("100x100bb", "600x600bb"),
                    artwork,
                ).distinct(),
                year = item.optString("releaseDate").take(4).toIntOrNull(),
            )
        }
        return candidates
    }

    // ---------- series: TVMaze e iTunes ----------

    /** Series en TVMaze, sin clave: entiende alias en español. */
    private fun searchTvMaze(query: String): List<CoverCandidate> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val array = org.json.JSONArray(
            httpGetText("https://api.tvmaze.com/search/shows?q=$encoded"),
        )
        val candidates = mutableListOf<CoverCandidate>()
        for (i in 0 until minOf(array.length(), 8)) {
            val show = array.getJSONObject(i).optJSONObject("show") ?: continue
            val image = show.optJSONObject("image") ?: continue
            val urls = listOf(
                image.optString("original"),
                image.optString("medium"),
            ).filter { it.isNotBlank() }
            if (urls.isEmpty()) continue
            candidates += CoverCandidate(
                title = show.optString("name", query),
                source = "TVMaze",
                urls = urls,
                year = show.optString("premiered").take(4).toIntOrNull(),
            )
        }
        return candidates
    }

    /** Segunda fuente de series: temporadas de iTunes (sobre todo US). */
    private fun searchItunesTv(query: String): List<CoverCandidate> {
        val candidates = mutableListOf<CoverCandidate>()
        for (country in listOf("US", "ES")) {
            runCatching {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = "https://itunes.apple.com/search?term=$encoded" +
                    "&limit=50&country=$country"
                val results = JSONObject(httpGetText(url))
                    .optJSONArray("results") ?: return@runCatching
                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    if (item.optString("kind") != "tv-episode") continue
                    val artwork = item.optString("artworkUrl100")
                    if (artwork.isBlank()) continue
                    val collection = item.optString("collectionName")
                    if (collection.isBlank()) continue
                    // «Breaking Bad, Season 1» -> «Breaking Bad»;
                    // «Daredevil, Seasons 1 – 3» -> «Daredevil».
                    val name = collection
                        .replace(
                            Regex(
                                "(?i),?\\s+(seasons?|temporadas?)\\s+\\d+.*$",
                            ),
                            "",
                        )
                        .replace(Regex("(?i),?\\s+the complete series.*$"), "")
                        .trim()
                    if (similarity(query, name) < 30) continue
                    candidates += CoverCandidate(
                        title = name,
                        source = "Apple",
                        urls = listOf(
                            artwork.replace("100x100bb", "600x600bb"),
                            artwork,
                        ).distinct(),
                        year = item.optString("releaseDate")
                            .take(4).toIntOrNull(),
                    )
                }
            }
        }
        return candidates
    }

    // ---------- películas y series: Wikidata + Wikipedia ----------

    /**
     * Resuelve el título (en español si hace falta) a la obra en
     * Wikidata y trae el póster del resumen de su Wikipedia, primero
     * la inglesa (póster de verdad) y luego la española (a veces solo
     * el logo). Sin clave.
     */
    private fun searchWikipedia(
        query: String,
        type: MediaType,
    ): List<CoverCandidate> {
        val candidates = mutableListOf<CoverCandidate>()
        for (entity in wikidataEntities(query, type)) {
            for ((lang, pageTitle) in entity.pages) {
                runCatching {
                    val summary = wikipediaSummary(lang, pageTitle)
                        ?: return@runCatching
                    val urls = listOfNotNull(
                        summary.second,
                        summary.first,
                    ).distinct()
                    if (urls.isEmpty()) return@runCatching
                    candidates += CoverCandidate(
                        title = entity.label,
                        source = "Wikipedia",
                        urls = urls,
                        year = entity.year,
                    )
                }
                // Con el póster de una Wikipedia basta por obra.
                if (candidates.any { it.title == entity.label }) break
            }
        }
        return candidates
    }

    private data class WikiEntity(
        val label: String,
        val year: Int?,
        /** (idioma, título de la página) en orden de preferencia. */
        val pages: List<Pair<String, String>>,
    )

    private fun wikidataEntities(
        query: String,
        type: MediaType,
    ): List<WikiEntity> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val search = JSONObject(
            httpGetText(
                "https://www.wikidata.org/w/api.php?action=wbsearchentities" +
                    "&search=$encoded&language=es&uselang=es&type=item" +
                    "&limit=8&format=json",
            ),
        ).optJSONArray("search") ?: return emptyList()

        // Solo obras del tipo buscado, según su descripción en español.
        val wanted = when (type) {
            MediaType.PELICULA -> listOf("película", "film", "cortometraje")
            MediaType.SERIE -> listOf(
                "serie", "miniserie", "telenovela", "programa de televisión",
            )
            MediaType.VIDEOJUEGO -> listOf("videojuego")
        }
        val ids = mutableListOf<String>()
        val labels = mutableMapOf<String, String>()
        val years = mutableMapOf<String, Int?>()
        for (i in 0 until search.length()) {
            val item = search.getJSONObject(i)
            val description = item.optString("description").lowercase()
            if (wanted.none { it in description }) continue
            val id = item.optString("id")
            if (id.isBlank()) continue
            ids += id
            labels[id] = item.optString("label", query)
            years[id] = Regex("(19|20)\\d{2}")
                .find(description)?.value?.toIntOrNull()
            if (ids.size >= 4) break
        }
        if (ids.isEmpty()) return emptyList()

        val entities = JSONObject(
            httpGetText(
                "https://www.wikidata.org/w/api.php?action=wbgetentities" +
                    "&ids=${ids.joinToString("|")}" +
                    "&props=sitelinks&format=json",
            ),
        ).optJSONObject("entities") ?: return emptyList()

        return ids.mapNotNull { id ->
            val sitelinks = entities.optJSONObject(id)
                ?.optJSONObject("sitelinks") ?: return@mapNotNull null
            val pages = listOf("enwiki" to "en", "eswiki" to "es")
                .mapNotNull { (site, lang) ->
                    sitelinks.optJSONObject(site)?.optString("title")
                        ?.takeIf { it.isNotBlank() }?.let { lang to it }
                }
            if (pages.isEmpty()) null
            else WikiEntity(labels[id] ?: query, years[id], pages)
        }
    }

    /** (miniatura, original) del resumen REST de una página, o null. */
    private fun wikipediaSummary(
        lang: String,
        pageTitle: String,
    ): Pair<String?, String?>? {
        val encoded = URLEncoder.encode(pageTitle.replace(" ", "_"), "UTF-8")
            .replace("+", "%20")
        val summary = JSONObject(
            httpGetText(
                "https://$lang.wikipedia.org/api/rest_v1/page/summary/$encoded",
            ),
        )
        val thumb = summary.optJSONObject("thumbnail")
        val original = summary.optJSONObject("originalimage")
        val thumbUrl = thumb?.optString("source")?.takeIf { it.isNotBlank() }
        val originalUrl = original?.optString("source")
            ?.takeIf { it.isNotBlank() }
        if (thumbUrl == null && originalUrl == null) return null
        return thumbUrl to originalUrl
    }

    // ---------- videojuegos: Steam y GOG (sin cambios) ----------

    private fun searchSteam(query: String): List<CoverCandidate> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://store.steampowered.com/api/storesearch/" +
            "?term=$encoded&l=spanish&cc=ES"
        val items = JSONObject(httpGetText(url)).optJSONArray("items") ?: return emptyList()
        val candidates = mutableListOf<CoverCandidate>()
        for (i in 0 until minOf(items.length(), 8)) {
            val item = items.getJSONObject(i)
            val appId = item.optLong("id")
            if (appId <= 0) continue
            val tiny = item.optString("tiny_image")
            val urls = mutableListOf(
                // Carátula vertical de biblioteca, la que mejor queda en la galería.
                "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/$appId/library_600x900.jpg",
                "https://cdn.akamai.steamstatic.com/steam/apps/$appId/library_600x900.jpg",
            )
            if (tiny.isNotBlank()) {
                urls += tiny.replace("capsule_231x87", "capsule_616x353")
                urls += tiny
            }
            candidates += CoverCandidate(
                title = item.optString("name", query),
                source = "Steam",
                urls = urls,
            )
        }
        return candidates
    }

    private fun searchGog(query: String): List<CoverCandidate> {
        val encoded = URLEncoder.encode("like:$query", "UTF-8")
        val url = "https://catalog.gog.com/v1/catalog?limit=8" +
            "&order=desc%3Ascore&productType=in%3Agame&query=$encoded"
        val products = JSONObject(httpGetText(url)).optJSONArray("products")
            ?: return emptyList()
        val candidates = mutableListOf<CoverCandidate>()
        for (i in 0 until minOf(products.length(), 8)) {
            val product = products.getJSONObject(i)
            val urls = listOf(
                product.optString("coverVertical"),
                product.optString("coverHorizontal"),
            ).filter { it.isNotBlank() }.map {
                if (it.startsWith("//")) "https:$it" else it
            }
            if (urls.isEmpty()) continue
            candidates += CoverCandidate(
                title = product.optString("title", query),
                source = "GOG",
                urls = urls,
            )
        }
        return candidates
    }

    /** Descarga la primera URL que funcione y la guarda en [dest]. */
    fun download(candidate: CoverCandidate, dest: File): Boolean {
        for (url in candidate.urls) {
            val ok = runCatching {
                val bytes = httpGetBytes(url)
                // Solo se guarda si de verdad es una imagen decodificable.
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size) != null &&
                    run { dest.writeBytes(bytes); true }
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }

    /** Miniatura remota para la lista de candidatas. */
    fun loadRemoteBitmap(candidate: CoverCandidate): Bitmap? {
        for (url in candidate.urls) {
            val bitmap = runCatching {
                val bytes = httpGetBytes(url)
                decodeSampled(bytes, maxSize = 400)
            }.getOrNull()
            if (bitmap != null) return bitmap
        }
        return null
    }

    /** Carátula ya guardada en el móvil, reducida para no gastar memoria. */
    fun loadFileBitmap(file: File, maxSize: Int = 700): Bitmap? =
        runCatching { decodeSampled(file.readBytes(), maxSize) }.getOrNull()

    private fun decodeSampled(bytes: ByteArray, maxSize: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSize ||
            bounds.outHeight / (sample * 2) >= maxSize
        ) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }

    private fun httpGetText(url: String): String =
        httpGetBytes(url).toString(Charsets.UTF_8)

    private fun httpGetBytes(url: String): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 12_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept", "application/json,image/*,*/*")
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code en $url")
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }
}
