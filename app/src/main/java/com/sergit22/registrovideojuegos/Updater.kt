package com.sergit22.registrovideojuegos

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Una versión nueva publicada en GitHub Releases. */
data class UpdateInfo(
    val version: String,
    val tag: String,
    val apkUrl: String,
    val apkName: String,
    val notes: String,
)

/**
 * Actualizaciones desde GitHub Releases del repo público.
 * La app solo avisa y descarga; instalar siempre lo confirma Sergio
 * en el instalador del sistema, como manda Android fuera de Play Store.
 */
object Updater {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/SerGIT22/registro-videojuegos/releases/latest"

    /** Versión instalada, sin sufijos de depuración. */
    val currentVersion: String
        get() = BuildConfig.VERSION_NAME.substringBefore("-")

    /**
     * Consulta el último release. Devuelve la actualización si es más
     * nueva que la instalada, o null si ya está al día.
     * Lanza excepción si no hay red o aún no hay ningún release:
     * quien llama decide si avisa o se calla.
     */
    fun check(): UpdateInfo? {
        val connection = URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("User-Agent", "RegistroVideojuegos/$currentVersion")
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        val text = try {
            val code = connection.responseCode
            if (code == 404) return null // Todavía no hay releases publicados.
            if (code !in 200..299) throw IllegalStateException("GitHub respondió HTTP $code")
            connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            connection.disconnect()
        }

        val release = JSONObject(text)
        val tag = release.optString("tag_name")
        val version = tag.removePrefix("v").trim()
        if (version.isEmpty() || !isNewer(version, currentVersion)) return null

        val assets = release.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            val name = asset.optString("name")
            if (name.endsWith(".apk", ignoreCase = true)) {
                return UpdateInfo(
                    version = version,
                    tag = tag,
                    apkUrl = asset.optString("browser_download_url"),
                    apkName = name,
                    notes = release.optString("body"),
                )
            }
        }
        return null
    }

    /** Compara versiones tipo 1.2.3 por números, no por texto. */
    fun isNewer(candidate: String, current: String): Boolean {
        val a = candidate.split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val b = current.split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = (a.getOrElse(i) { 0 }) - (b.getOrElse(i) { 0 })
            if (diff != 0) return diff > 0
        }
        return false
    }

    /** ¿Deja Android que esta app lance el instalador? */
    fun canInstall(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    /** Lleva a Sergio al ajuste donde se permite instalar desde esta app. */
    fun openInstallSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /**
     * Descarga el APK con DownloadManager y, al terminar, lanza el
     * instalador. [onError] recibe un mensaje listo para enseñar.
     */
    fun downloadAndInstall(
        context: Context,
        info: UpdateInfo,
        onError: (String) -> Unit,
    ) {
        val appContext = context.applicationContext
        val downloadDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: appContext.filesDir
        val destFile = File(downloadDir, info.apkName)
        runCatching { if (destFile.exists()) destFile.delete() }

        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("Registro de videojuegos ${info.version}")
            .setDescription("Descargando actualización")
            .setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED,
            )
            .setDestinationUri(Uri.fromFile(destFile))
            .setMimeType("application/vnd.android.package-archive")

        val manager = appContext.getSystemService(DownloadManager::class.java)
        val downloadId = runCatching { manager.enqueue(request) }.getOrElse {
            onError("No se pudo empezar la descarga de la actualización.")
            return
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                if (id != downloadId) return
                runCatching { appContext.unregisterReceiver(this) }
                if (destFile.exists() && destFile.length() > 0) {
                    installApk(appContext, destFile, onError)
                } else {
                    onError("La descarga de la actualización no se completó.")
                }
            }
        }
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED,
        )
    }

    /** Lanza el instalador del sistema con el APK ya descargado. */
    fun installApk(context: Context, apkFile: File, onError: (String) -> Unit) {
        if (!canInstall(context)) {
            onError(
                "Android aún no deja instalar desde esta app. " +
                    "Actívalo en el ajuste que se abre y vuelve a tocar Actualizar.",
            )
            openInstallSettings(context)
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { onError("No se pudo abrir el instalador de Android.") }
    }
}
