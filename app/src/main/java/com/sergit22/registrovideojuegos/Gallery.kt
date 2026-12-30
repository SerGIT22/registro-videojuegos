package com.sergit22.registrovideojuegos

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

/**
 * Foto de la galería de ocio: mosaico minimalista con las carátulas
 * de lo jugado y visto. Ya no tiene sección propia (la segunda es
 * Recomendaciones): se exporta desde el menú de tres puntos con
 * «Exportar galería», con todo el ocio y el título «Mi ocio».
 */

/**
 * Registros que entran en el mosaico, ordenados contando la historia:
 * primero los de fecha de finalización más reciente y, sin fecha,
 * por nota. Así lo último que terminó o vio abre la foto.
 */
fun galleryGames(games: List<Game>): List<Game> {
    return games.sortedWith(
        compareByDescending<Game> { parseFinishedDate(it.finishedDate) }
            .thenByDescending { it.score }
            .thenBy { it.title.lowercase() },
    )
}

/** Columnas del mosaico según cuántos entren: pocos, carátulas grandes. */
fun galleryColumns(count: Int): Int = when {
    count <= 1 -> 1
    count <= 4 -> 2
    count <= 9 -> 3
    count <= 16 -> 4
    count <= 25 -> 5
    count <= 36 -> 6
    count <= 64 -> 8
    else -> 10
}

/** Datos discretos bajo el título: total y nota media, en gris. */
fun galleryStats(games: List<Game>): String {
    if (games.isEmpty()) return ""
    val noun = if (games.size == 1) "registro" else "registros"
    val average = games.map { it.score }.average()
    return "${games.size} $noun · nota media ${formatScore(average)}"
}

// ---------- foto exportada (Canvas, sin captura de pantalla) ----------

private const val PHOTO_WIDTH = 1600

/** Dibuja el marco completo en un Bitmap de buena resolución. */
fun drawGalleryPhoto(
    context: Context,
    games: List<Game>,
    title: String,
    stats: String,
): Bitmap {
    val columns = galleryColumns(games.size)
    val rows = (games.size + columns - 1) / columns
    val framePad = 96f
    val gap = 24f
    val cellWidth = (PHOTO_WIDTH - framePad * 2 - gap * (columns - 1)) / columns
    val cellHeight = cellWidth * 1.5f
    val headerHeight = 216f
    val footerHeight = 0f
    val mosaicHeight = rows * cellHeight + gap * (rows - 1)
    val height = (framePad + headerHeight + mosaicHeight + footerHeight + framePad)
        .toInt()

    val bitmap = Bitmap.createBitmap(PHOTO_WIDTH, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Fondo blanco roto, sin borde ni adornos.
    paint.color = 0xFFFAFAF7.toInt()
    canvas.drawRect(0f, 0f, PHOTO_WIDTH.toFloat(), height.toFloat(), paint)

    // Título discreto a la izquierda y datos en gris debajo.
    paint.textAlign = Paint.Align.LEFT
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = 0xFF1A1A1A.toInt()
    paint.textSize = 76f
    canvas.drawText(
        ellipsize(paint, title, PHOTO_WIDTH - framePad * 2),
        framePad,
        framePad + 76f,
        paint,
    )
    paint.typeface = Typeface.DEFAULT
    paint.textSize = 42f
    paint.color = 0xFF8A8A85.toInt()
    canvas.drawText(stats, framePad, framePad + 144f, paint)

    // Mosaico de carátulas.
    games.forEachIndexed { index, game ->
        val col = index % columns
        val row = index / columns
        val left = framePad + col * (cellWidth + gap)
        val top = framePad + headerHeight + row * (cellHeight + gap)
        val dest = RectF(left, top, left + cellWidth, top + cellHeight)
        drawCoverCell(context, canvas, paint, game, dest)
    }

    return bitmap
}

private fun drawCoverCell(
    context: Context,
    canvas: Canvas,
    paint: Paint,
    game: Game,
    dest: RectF,
) {
    val radius = 28f
    val clip = Path().apply { addRoundRect(dest, radius, radius, Path.Direction.CW) }
    canvas.save()
    canvas.clipPath(clip)
    val file = GameStore.coverFile(context, game)
    val cover = file?.let { Covers.loadFileBitmap(it, maxSize = 600) }
    if (cover != null) {
        // Recorte centrado a la proporción de la celda (2:3).
        val targetRatio = dest.width() / dest.height()
        val srcRatio = cover.width.toFloat() / cover.height
        val src = if (srcRatio > targetRatio) {
            val w = (cover.height * targetRatio).toInt()
            val x = (cover.width - w) / 2
            Rect(x, 0, x + w, cover.height)
        } else {
            val h = (cover.width / targetRatio).toInt()
            val y = (cover.height - h) / 2
            Rect(0, y, cover.width, y + h)
        }
        canvas.drawBitmap(cover, src, dest, paint)
    } else {
        // Sin carátula: marcador gris minimalista con la inicial.
        paint.color = 0xFFECECE8.toInt()
        canvas.drawRect(dest, paint)
        paint.color = 0xFF55554F.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = dest.width() * 0.36f
        canvas.drawText(
            game.title.trim().firstOrNull()?.uppercase() ?: "?",
            dest.centerX(),
            dest.centerY() + dest.width() * 0.15f,
            paint,
        )
        if (dest.width() > 220f) {
            paint.typeface = Typeface.DEFAULT
            paint.color = 0xFF8A8A85.toInt()
            paint.textSize = 34f
            canvas.drawText(
                ellipsize(paint, game.title, dest.width() - 24f),
                dest.centerX(),
                dest.bottom - 26f,
                paint,
            )
        }
    }
    canvas.restore()
}

private fun ellipsize(paint: Paint, text: String, maxWidth: Float): String {
    if (paint.measureText(text) <= maxWidth) return text
    var cut = text
    while (cut.isNotEmpty() && paint.measureText("$cut…") > maxWidth) {
        cut = cut.dropLast(1)
    }
    return "$cut…"
}

/** Guarda el PNG en Pictures/Registro de ocio vía MediaStore. */
fun saveGalleryPhoto(context: Context, bitmap: Bitmap): Boolean {
    val name = "registro-ocio-${System.currentTimeMillis()}.png"
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Registro de ocio",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values,
            ) ?: return false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return false
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            true
        } else {
            // Android 8/9: carpeta externa de la app, sin permisos.
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "Registro de ocio",
            ).apply { mkdirs() }
            File(dir, name).outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }
    }.getOrDefault(false)
}

