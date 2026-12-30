package com.sergit22.registrovideojuegos

import android.content.ContentValues
import android.content.Context
import android.content.Intent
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
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/**
 * Segunda sección: Galería. Un mosaico enmarcado con las carátulas de
 * lo jugado y visto, exportable como foto (PNG) a la galería del
 * móvil o para compartir. Sustituye al antiguo Listado, que se
 * parecía demasiado a la Biblioteca de la tercera sección.
 */

/** Qué entra en el mosaico de la Galería. */
enum class GalleryFilter(val label: String) {
    TODO("Todo"),
    TERMINADOS("Terminados y vistas"),
    ESTE_ANO("Este año"),
    JUEGOS("Juegos"),
    CINE_SERIES("Películas y series"),
}

/** Título por defecto de la foto según el filtro. */
private fun defaultGalleryTitle(filter: GalleryFilter): String =
    when (filter) {
        GalleryFilter.TODO -> "Mi ocio"
        GalleryFilter.TERMINADOS -> "Lo que he terminado y visto"
        GalleryFilter.ESTE_ANO -> "Mi ocio ${LocalDate.now().year}"
        GalleryFilter.JUEGOS -> "Mis juegos"
        GalleryFilter.CINE_SERIES -> "Mis películas y series"
    }

/**
 * Registros que entran en el mosaico, ordenados contando la historia:
 * primero los de fecha de finalización más reciente y, sin fecha,
 * por nota. Así lo último que terminó o vio abre la foto.
 */
fun galleryGames(games: List<Game>, filter: GalleryFilter): List<Game> {
    val year = LocalDate.now().year
    val visible = games.filter { game ->
        when (filter) {
            GalleryFilter.TODO -> true
            GalleryFilter.TERMINADOS ->
                game.hasStatus(GameStatus.TERMINADO) ||
                    game.hasStatus(GameStatus.PLATINADO)
            GalleryFilter.ESTE_ANO ->
                parseFinishedDate(game.finishedDate)?.year == year
            GalleryFilter.JUEGOS -> game.type == MediaType.VIDEOJUEGO
            GalleryFilter.CINE_SERIES -> game.type != MediaType.VIDEOJUEGO
        }
    }
    return visible.sortedWith(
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

// Marco minimalista: blanco roto y grises, fijo para que la foto
// se vea bien compartida en cualquier sitio, sin depender del
// color dinámico del móvil.
private val FrameBackground = Color(0xFFFAFAF7)
private val FrameTitle = Color(0xFF1A1A1A)
private val FrameMuted = Color(0xFF8A8A85)
private val FramePlaceholder = Color(0xFFECECE8)
private val FramePlaceholderText = Color(0xFF55554F)

@Composable
fun GalleryTab(games: List<Game>, onOpenGame: (Game) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf(GalleryFilter.TODO) }
    var title by remember(filter) {
        mutableStateOf(defaultGalleryTitle(filter))
    }
    var working by remember { mutableStateOf(false) }
    var editingTitle by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }
    val hapticTick = rememberHapticTick()

    val visible = remember(games, filter) { galleryGames(games, filter) }
    val stats = remember(visible) { galleryStats(visible) }

    fun toast(message: String) =
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()

    fun export(share: Boolean) {
        if (visible.isEmpty() || working) return
        working = true
        val photoTitle = title.ifBlank { defaultGalleryTitle(filter) }
        scope.launch(Dispatchers.IO) {
            val bitmap = runCatching {
                drawGalleryPhoto(context, visible, photoTitle, stats)
            }.getOrNull()
            val ok = bitmap != null && if (share) {
                shareGalleryPhoto(context, bitmap)
            } else {
                saveGalleryPhoto(context, bitmap)
            }
            withContext(Dispatchers.Main) {
                working = false
                toast(
                    when {
                        !ok -> "No se pudo crear la foto. Prueba otra vez."
                        share -> "Elige dónde compartir tu galería."
                        else -> "Foto guardada en tu galería, en Pictures/Registro de ocio."
                    },
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
    ) {
        // Una sola fila de controles: chips con desplazamiento
        // horizontal a la izquierda y exportar/compartir como iconos
        // a la derecha. La foto manda; nada más compite con ella.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GalleryFilter.entries.forEach { option ->
                    val selected = option == filter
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
                            filter = option
                        },
                    ) {
                        Text(
                            option.label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            maxLines = 1,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp,
                            ),
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row {
                    IconButton(
                        onClick = { export(share = false) },
                        enabled = visible.isNotEmpty() && !working,
                        modifier = Modifier.size(40.dp),
                    ) {
                        if (working) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = "Exportar foto",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = { export(share = true) },
                        enabled = visible.isNotEmpty() && !working,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Compartir foto",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (visible.isEmpty()) {
            Text(
                when {
                    games.isEmpty() ->
                        "Todavía no hay registros. Añade el primero desde otra sección y tu galería empezará a llenarse."
                    filter == GalleryFilter.ESTE_ANO ->
                        "Nada con fecha de este año todavía. Pon la fecha en que terminaste o viste algo, o elige otro filtro."
                    else ->
                        "Con este filtro no entra ningún registro. Prueba con otro."
                },
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 16.dp),
            )
        } else {
            GalleryFramePreview(
                games = visible,
                title = title.ifBlank { defaultGalleryTitle(filter) },
                stats = stats,
                onTitleClick = {
                    titleDraft = title
                    editingTitle = true
                },
                onOpenGame = onOpenGame,
            )
        }
    }

    // El título se edita tocándolo en la propia foto; sin caja de
    // texto permanente ocupando pantalla.
    if (editingTitle) {
        AlertDialog(
            onDismissRequest = { editingTitle = false },
            title = { Text("Título de la foto") },
            text = {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    title = titleDraft
                    editingTitle = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editingTitle = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

/** Vista previa del marco tal como saldrá en la foto. */
@Composable
private fun GalleryFramePreview(
    games: List<Game>,
    title: String,
    stats: String,
    onTitleClick: () -> Unit,
    onOpenGame: (Game) -> Unit,
) {
    val columns = galleryColumns(games.size)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = FrameBackground,
        contentColor = FrameTitle,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onTitleClick() },
            ) {
                Text(
                    title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FrameTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Editar título de la foto",
                    tint = FrameMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                stats,
                fontSize = 13.sp,
                color = FrameMuted,
            )
            Spacer(Modifier.height(20.dp))
            games.chunked(columns).forEachIndexed { rowIndex, rowGames ->
                if (rowIndex > 0) Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowGames.forEach { game ->
                        GalleryCoverImage(
                            game = game,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenGame(game) },
                        )
                    }
                    // Huecos de la última fila para que no se estiren.
                    repeat(columns - rowGames.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Carátula en la galería; sin carátula, marcador gris minimalista. */
@Composable
private fun GalleryCoverImage(game: Game, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val file = remember(game.coverFile) { GameStore.coverFile(context, game) }
    val bitmap by produceState<Bitmap?>(initialValue = null, file?.absolutePath, file?.length()) {
        value = if (file == null) null
        else withContext(Dispatchers.IO) { Covers.loadFileBitmap(file) }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Carátula de ${game.title}",
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(FramePlaceholder),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    game.title.trim().firstOrNull()?.uppercase() ?: "?",
                    color = FramePlaceholderText,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    game.title,
                    color = FrameMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
    }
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

/** Comparte el PNG con el selector del sistema. */
fun shareGalleryPhoto(context: Context, bitmap: Bitmap): Boolean =
    runCatching {
        val file = File(context.cacheDir, "registro-ocio-galeria.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, "Compartir galería")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        true
    }.getOrDefault(false)
