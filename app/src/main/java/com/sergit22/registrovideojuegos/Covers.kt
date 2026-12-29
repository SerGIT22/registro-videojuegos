package com.sergit22.registrovideojuegos

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Una carátula candidata encontrada en internet. */
data class CoverCandidate(
    val title: String,
    val source: String,
    /** URLs a probar en orden: primero la vertical grande, luego alternativas. */
    val urls: List<String>,
)

/**
 * Búsqueda de carátulas en Steam y GOG. Sin claves ni cuentas.
 * Si una fuente falla (sin red, cambio de API…), se sigue con la otra.
 * Todo esto debe llamarse fuera del hilo principal.
 */
object Covers {

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) RegistroVideojuegos/1.0"

    fun search(title: String): List<CoverCandidate> {
        val query = title.trim()
        if (query.isEmpty()) return emptyList()
        val results = mutableListOf<CoverCandidate>()
        runCatching { results += searchSteam(query) }
        runCatching { results += searchGog(query) }
        return results.distinctBy { it.urls.firstOrNull() }
    }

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
