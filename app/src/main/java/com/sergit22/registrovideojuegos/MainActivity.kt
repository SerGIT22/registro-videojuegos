package com.sergit22.registrovideojuegos

import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Shapes
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Pantalla completa: el color llega hasta detrás de las barras del
        // sistema y cada pantalla respeta los insets con su padding.
        enableEdgeToEdge()
        setContent {
            RegistroTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    RegistroApp()
                }
            }
        }
    }
}

/**
 * Tema Material 3 Expressive con el color dinámico del sistema
 * (Android 12+), claro u oscuro según el móvil: la app respeta el
 * color Material del fondo de pantalla, el mismo que usa el teclado.
 * Formas muy redondeadas y tipografía con peso extra; los roles
 * primary/secondary/tertiary del esquema dinámico se reparten por
 * tarjetas, buscador, chips, cabeceras y detalle. En Android anterior
 * a 12 se usa el esquema expresivo propio violeta/turquesa/rosa como
 * reserva. Los únicos colores fijos ajenos al esquema son las
 * etiquetas de estado.
 */
@Composable
fun RegistroTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        dark -> expressiveDarkScheme()
        else -> expressiveLightScheme()
    }
    val baseTypography = Typography()
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(22.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp),
        ),
        typography = Typography(
            displayLarge = baseTypography.displayLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            ),
            headlineLarge = baseTypography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            ),
            headlineMedium = baseTypography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
            ),
            titleLarge = baseTypography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
            ),
            titleMedium = baseTypography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
            ),
            labelLarge = baseTypography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
            ),
        ),
        content = content,
    )
}

/** Esquema expresivo claro de reserva (Android <12): violeta, turquesa y rosa. */
private fun expressiveLightScheme() = lightColorScheme(
    primary = Color(0xFF6C3CE9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6DEFF),
    onPrimaryContainer = Color(0xFF22005D),
    secondary = Color(0xFF006A6A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFA7EFEA),
    onSecondaryContainer = Color(0xFF00201F),
    tertiary = Color(0xFF9C004F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9E4),
    onTertiaryContainer = Color(0xFF3E001D),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F4FF),
    onBackground = Color(0xFF1D1829),
    surface = Color(0xFFF8F4FF),
    onSurface = Color(0xFF1D1829),
    surfaceVariant = Color(0xFFE7E0F2),
    onSurfaceVariant = Color(0xFF494455),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3EDFF),
    surfaceContainer = Color(0xFFEDE6FF),
    surfaceContainerHigh = Color(0xFFE7DEFF),
    surfaceContainerHighest = Color(0xFFDDD0FF),
    outline = Color(0xFF7A7488),
    outlineVariant = Color(0xFFCBC3DA),
)

/** Esquema expresivo oscuro de reserva (Android <12), superficies lavanda. */
private fun expressiveDarkScheme() = darkColorScheme(
    primary = Color(0xFFCBB8FF),
    onPrimary = Color(0xFF34107A),
    primaryContainer = Color(0xFF4F2DB3),
    onPrimaryContainer = Color(0xFFE6DEFF),
    secondary = Color(0xFF7FD8D4),
    onSecondary = Color(0xFF003735),
    secondaryContainer = Color(0xFF00504D),
    onSecondaryContainer = Color(0xFFA7EFEA),
    tertiary = Color(0xFFFFB1C8),
    onTertiary = Color(0xFF5E0030),
    tertiaryContainer = Color(0xFF7E0043),
    onTertiaryContainer = Color(0xFFFFD9E4),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1B1530),
    onBackground = Color(0xFFE9E2F5),
    surface = Color(0xFF1B1530),
    onSurface = Color(0xFFE9E2F5),
    surfaceVariant = Color(0xFF494455),
    onSurfaceVariant = Color(0xFFCFC6DE),
    surfaceContainerLowest = Color(0xFF140F24),
    surfaceContainerLow = Color(0xFF241C3D),
    surfaceContainer = Color(0xFF2D2349),
    surfaceContainerHigh = Color(0xFF372B57),
    surfaceContainerHighest = Color(0xFF443566),
    outline = Color(0xFF948DA6),
    outlineVariant = Color(0xFF494455),
)

/** Tonos de acento que se reparten por la interfaz para dar variedad. */
data class AccentColors(
    val container: Color,
    val onContainer: Color,
    val strong: Color,
    val onStrong: Color,
)

@Composable
fun accentColors(index: Int): AccentColors {
    val scheme = MaterialTheme.colorScheme
    return when (Math.floorMod(index, 3)) {
        0 -> AccentColors(
            scheme.primaryContainer, scheme.onPrimaryContainer,
            scheme.primary, scheme.onPrimary,
        )
        1 -> AccentColors(
            scheme.secondaryContainer, scheme.onSecondaryContainer,
            scheme.secondary, scheme.onSecondary,
        )
        else -> AccentColors(
            scheme.tertiaryContainer, scheme.onTertiaryContainer,
            scheme.tertiary, scheme.onTertiary,
        )
    }
}

/**
 * Acento estable de cada juego (primary, secondary o tertiary del
 * esquema según su id y título): no cambia al hacer scroll ni entre
 * pestañas.
 */
@Composable
fun gameAccent(game: Game): AccentColors =
    accentColors((game.id * 31 + game.title.hashCode()).toInt())

enum class SortOrder(val label: String) {
    RECENT("Más recientes"),
    SCORE("Mejor nota"),
    TITLE("Título A-Z"),
}

/** Pestañas de la barra inferior. */
enum class MainTab { SEARCH, LIST, LABELS, CALENDAR }

/** Visualizaciones de la pestaña Etiquetas. */
enum class LabelsView(val label: String) {
    GRANDE("Grande"),
    PEQUENA("Pequeña"),
    LISTA("Lista"),
    COMPACTA("Compacta"),
}

/**
 * Vibración háptica sutil del sistema (un toque ligero, sin permiso
 * VIBRATE): para cambios de pestaña, selección de chips/vistas, FAB y
 * guardado. Nada de vibraciones largas.
 */
@Composable
fun rememberHapticTick(): () -> Unit {
    val haptics = LocalHapticFeedback.current
    return { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
}

data class Filters(
    val platform: String = "",
    val genre: String = "",
    val tag: String = "",
    /** 0 = todos, 1 = recomendados, 2 = no recomendados */
    val recommend: Int = 0,
    /** Clave del estado (GameStatus.key) o vacío para todos. */
    val status: String = "",
    val minScore: Float = 0f,
    val sort: SortOrder = SortOrder.RECENT,
) {
    val activeCount: Int
        get() = listOf(
            platform.isNotEmpty(), genre.isNotEmpty(), tag.isNotEmpty(),
            recommend != 0, status.isNotEmpty(), minScore > 0f,
        ).count { it }
}

@Composable
fun RegistroApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val games = remember { mutableStateListOf<Game>() }
    var loaded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(MainTab.LIST) }
    var filters by remember { mutableStateOf(Filters()) }
    var showFilters by remember { mutableStateOf(false) }
    var detailId by remember { mutableStateOf<Long?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editorGame by remember { mutableStateOf<Game?>(null) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var pendingImport by remember { mutableStateOf<List<Game>?>(null) }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun persist() {
        val snapshot = games.toList()
        scope.launch(Dispatchers.IO) { GameStore.save(context, snapshot) }
    }

    // Carga inicial, siembra y comprobación silenciosa de actualización.
    LaunchedEffect(Unit) {
        val (initial, justSeeded) = withContext(Dispatchers.IO) { GameStore.load(context) }
        games.clear()
        games.addAll(initial)
        loaded = true
        if (justSeeded) {
            // Solo en el primer arranque: carátula automática de Monster
            // Hunter Wilds si hay red. Si no, queda el placeholder.
            scope.launch(Dispatchers.IO) {
                val target = games.firstOrNull { it.title == "Monster Hunter Wilds" }
                if (target != null && target.coverFile == null) {
                    val candidate = Covers.search(target.title).firstOrNull()
                    if (candidate != null) {
                        val fileName = "caratula-${target.id}.jpg"
                        val dest = File(GameStore.coversDir(context), fileName)
                        if (Covers.download(candidate, dest)) {
                            withContext(Dispatchers.Main) {
                                val index = games.indexOfFirst { it.id == target.id }
                                if (index >= 0 && games[index].coverFile == null) {
                                    games[index] = games[index].copy(coverFile = fileName)
                                    persist()
                                }
                            }
                        }
                    }
                }
            }
        }
        scope.launch(Dispatchers.IO) {
            // Sin red o sin releases: silencio, no se molesta.
            val info = runCatching { Updater.check() }.getOrNull()
            if (info != null) {
                withContext(Dispatchers.Main) { updateInfo = info }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val snapshot = games.toList()
            scope.launch(Dispatchers.IO) {
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(GameStore.exportJson(context, snapshot).toByteArray())
                    } ?: throw IllegalStateException("Sin destino")
                }.isSuccess
                withContext(Dispatchers.Main) {
                    toast(
                        if (ok) "Copia de seguridad guardada."
                        else "No se pudo guardar la copia.",
                    )
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val imported = runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.use { it.readBytes().toString(Charsets.UTF_8) }
                        ?: throw IllegalStateException("Sin origen")
                    GameStore.importJson(context, text)
                }
                withContext(Dispatchers.Main) {
                    imported.onSuccess { pendingImport = it }
                        .onFailure {
                            toast("Ese archivo no es una copia válida del registro.")
                        }
                }
            }
        }
    }

    fun checkUpdateManually() {
        toast("Buscando actualización…")
        scope.launch(Dispatchers.IO) {
            val result = runCatching { Updater.check() }
            withContext(Dispatchers.Main) {
                result.onSuccess { info ->
                    if (info != null) updateInfo = info
                    else toast("Ya tienes la última versión (${Updater.currentVersion}).")
                }.onFailure {
                    toast("No se pudo comprobar. ¿Hay conexión a internet?")
                }
            }
        }
    }

    val visibleGames = remember(games.toList(), query, filters) {
        val q = query.trim().lowercase()
        games.filter { game ->
            (q.isEmpty() || game.title.lowercase().contains(q) ||
                game.platform.lowercase().contains(q) ||
                game.genre.lowercase().contains(q) ||
                game.review.lowercase().contains(q) ||
                game.statuses.any { it.label.lowercase().contains(q) } ||
                game.service.lowercase().contains(q) ||
                (parseFinishedDate(game.finishedDate)?.let {
                    formatFinishedDateLong(it).lowercase().contains(q)
                } == true) ||
                game.tags.any { it.lowercase().contains(q) }) &&
                (filters.platform.isEmpty() || game.platform == filters.platform) &&
                (filters.genre.isEmpty() || game.genre == filters.genre) &&
                (filters.tag.isEmpty() || filters.tag in game.tags) &&
                (filters.status.isEmpty() ||
                    game.statuses.any { it.key == filters.status }) &&
                (filters.recommend == 0 ||
                    (filters.recommend == 1 && game.recommend) ||
                    (filters.recommend == 2 && !game.recommend)) &&
                game.score >= filters.minScore
        }.let { filtered ->
            when (filters.sort) {
                SortOrder.RECENT -> filtered.sortedByDescending { it.createdAt }
                SortOrder.SCORE -> filtered.sortedByDescending { it.score }
                SortOrder.TITLE -> filtered.sortedBy { it.title.lowercase() }
            }
        }
    }

    val detailGame = detailId?.let { id -> games.firstOrNull { it.id == id } }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            showEditor -> EditorScreen(
                initial = editorGame,
                onCancel = { showEditor = false },
                onSave = { saved ->
                    val index = games.indexOfFirst { it.id == saved.id }
                    if (index >= 0) {
                        val old = games[index]
                        if (old.coverFile != null && old.coverFile != saved.coverFile) {
                            GameStore.deleteCover(context, old.coverFile)
                        }
                        games[index] = saved
                    } else {
                        games.add(saved)
                    }
                    persist()
                    showEditor = false
                    detailId = saved.id
                    toast("«${saved.title}» guardado.")
                },
            )

            detailGame != null -> DetailScreen(
                game = detailGame,
                onBack = { detailId = null },
                onEdit = {
                    editorGame = detailGame
                    showEditor = true
                },
                onDelete = {
                    GameStore.deleteCover(context, detailGame.coverFile)
                    games.removeAll { it.id == detailGame.id }
                    persist()
                    detailId = null
                    toast("«${detailGame.title}» borrado.")
                },
            )

            else -> HomeScreen(
                allGames = games.toList(),
                searchResults = visibleGames,
                averageScore = if (games.isEmpty()) null
                else games.map { it.score }.average(),
                loaded = loaded,
                tab = tab,
                onTabChange = { tab = it },
                query = query,
                onQueryChange = { query = it },
                filters = filters,
                onFiltersChange = { filters = it },
                onOpenFilters = { showFilters = true },
                onAdd = {
                    editorGame = null
                    showEditor = true
                },
                onOpenGame = { detailId = it.id },
                onCheckUpdate = { checkUpdateManually() },
                onExport = { exportLauncher.launch("registro-videojuegos-copia.json") },
                onImport = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            )
        }
    }

    if (showFilters) {
        FiltersSheet(
            filters = filters,
            availableTags = games.flatMap { it.tags }.distinct().sorted(),
            onChange = { filters = it },
            onDismiss = { showFilters = false },
        )
    }

    updateInfo?.let { info ->
        AlertDialog(
            onDismissRequest = { updateInfo = null },
            title = { Text("Actualización disponible") },
            text = {
                Column {
                    Text(
                        "Hay una versión nueva: ${info.version} " +
                            "(tienes la ${Updater.currentVersion}).",
                    )
                    if (info.notes.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            info.notes.take(500),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (!Updater.canInstall(context)) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Android pedirá permitir instalar desde esta app. " +
                                "Se abre el ajuste y luego vuelves aquí.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!Updater.canInstall(context)) {
                            Updater.openInstallSettings(context)
                            toast("Activa «Permitir desde esta fuente» y vuelve a la app.")
                        } else {
                            toast("Descargando la versión ${info.version}…")
                            Updater.downloadAndInstall(context, info) { error ->
                                toast(error)
                            }
                            updateInfo = null
                        }
                    },
                ) { Text("Actualizar") }
            },
            dismissButton = {
                TextButton(onClick = { updateInfo = null }) { Text("Ahora no") }
            },
        )
    }

    pendingImport?.let { imported ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Importar copia") },
            text = {
                Text(
                    "La copia trae ${imported.size} juegos y sustituirá a " +
                        "los ${games.size} que tienes ahora. ¿Seguro?",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val keptCovers = imported.mapNotNull { it.coverFile }.toSet()
                        games.forEach { old ->
                            if (old.coverFile != null && old.coverFile !in keptCovers) {
                                GameStore.deleteCover(context, old.coverFile)
                            }
                        }
                        games.clear()
                        games.addAll(imported)
                        persist()
                        pendingImport = null
                        detailId = null
                        toast("Copia importada: ${imported.size} juegos.")
                    },
                ) { Text("Sustituir") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) { Text("Cancelar") }
            },
        )
    }
}

/** Color de fondo y de texto de la etiqueta de cada estado. */
fun statusColors(status: GameStatus): Pair<Color, Color> = when (status) {
    GameStatus.LO_TENGO -> Color(0xFFFFD600) to Color.Black
    GameStatus.TERMINADO -> Color(0xFF2E7D32) to Color.White
    GameStatus.PLATINADO -> Color(0xFF1565C0) to Color.White
    GameStatus.SUSCRIPCION -> Color(0xFFFB8C00) to Color.Black
    GameStatus.SIN_EMPEZAR -> Color.White to Color.Black
    GameStatus.A_MEDIAS -> Color(0xFFC62828) to Color.White
}

/** Una etiqueta de color por estado; en suscripción suma el servicio. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusTags(game: Game, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        game.statuses.forEach { status ->
            val (background, foreground) = statusColors(status)
            val text = if (status == GameStatus.SUSCRIPCION &&
                game.service.isNotBlank()
            ) {
                "${status.label} · ${game.service}"
            } else {
                status.label
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = background,
                // Borde en el color del texto: la etiqueta se recorta
                // sobre cualquier fondo, también el blanco de «Sin
                // empezar» y el amarillo de «Lo tengo» sobre una
                // cabecera amarilla.
                border = BorderStroke(1.dp, foreground.copy(alpha = 0.65f)),
            ) {
                Text(
                    text,
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 3.dp,
                    ),
                    color = foreground,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    allGames: List<Game>,
    searchResults: List<Game>,
    averageScore: Double?,
    loaded: Boolean,
    tab: MainTab,
    onTabChange: (MainTab) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    filters: Filters,
    onFiltersChange: (Filters) -> Unit,
    onOpenFilters: () -> Unit,
    onAdd: () -> Unit,
    onOpenGame: (Game) -> Unit,
    onCheckUpdate: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val hapticTick = rememberHapticTick()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    hapticTick()
                    onAdd()
                },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = RoundedCornerShape(22.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Añadir", fontWeight = FontWeight.Bold) },
            )
        },
        bottomBar = {
            // Menú inferior flotante: píldora con márgenes, sombra y
            // color expresivo, respetando la barra de gestos.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(999.dp)),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FloatingNavItem(
                            selected = tab == MainTab.SEARCH,
                            icon = Icons.Filled.Search,
                            label = "Buscar",
                            modifier = Modifier.weight(1f),
                        ) {
                            if (tab != MainTab.SEARCH) hapticTick()
                            onTabChange(MainTab.SEARCH)
                        }
                        FloatingNavItem(
                            selected = tab == MainTab.LIST,
                            icon = Icons.AutoMirrored.Filled.List,
                            label = "Listado",
                            modifier = Modifier.weight(1f),
                        ) {
                            if (tab != MainTab.LIST) hapticTick()
                            onTabChange(MainTab.LIST)
                        }
                        FloatingNavItem(
                            selected = tab == MainTab.LABELS,
                            icon = Icons.Filled.Label,
                            label = "Etiquetas",
                            modifier = Modifier.weight(1f),
                        ) {
                            if (tab != MainTab.LABELS) hapticTick()
                            onTabChange(MainTab.LABELS)
                        }
                        FloatingNavItem(
                            selected = tab == MainTab.CALENDAR,
                            icon = Icons.Filled.CalendarMonth,
                            label = "Calendario",
                            modifier = Modifier.weight(1f),
                        ) {
                            if (tab != MainTab.CALENDAR) hapticTick()
                            onTabChange(MainTab.CALENDAR)
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Solo el hueco inferior de la barra de navegación: el
                // inset superior lo pone la cabecera con statusBarsPadding.
                // Aplicar innerPadding entero duplicaba el inset de la
                // barra de estado y dejaba un hueco grande sobre el título.
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            // Título grande pegado arriba: barra de estado + 8dp.
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Registro de videojuegos",
                        fontSize = 34.sp,
                        lineHeight = 37.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        when {
                            !loaded -> "Cargando…"
                            allGames.isEmpty() -> "Todavía no hay juegos."
                            averageScore != null ->
                                "${allGames.size} juegos · nota media " +
                                    formatScore(averageScore)
                            else -> "${allGames.size} juegos"
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Más opciones",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Buscar actualización") },
                            leadingIcon = {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onCheckUpdate()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Exportar copia de seguridad") },
                            leadingIcon = {
                                Icon(Icons.Filled.Upload, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onExport()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Importar copia de seguridad") },
                            leadingIcon = {
                                Icon(Icons.Filled.Download, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onImport()
                            },
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Versión ${Updater.currentVersion}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            },
                            onClick = { menuExpanded = false },
                        )
                    }
                }
            }

            when {
                !loaded -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }

                tab == MainTab.SEARCH -> SearchTab(
                    results = searchResults,
                    totalCount = allGames.size,
                    query = query,
                    onQueryChange = onQueryChange,
                    filters = filters,
                    onFiltersChange = onFiltersChange,
                    onOpenFilters = onOpenFilters,
                    onOpenGame = onOpenGame,
                )

                tab == MainTab.LIST -> if (allGames.isEmpty()) {
                    EmptyMessage("Pulsa el + para apuntar tu primer juego.")
                } else {
                    GamesGrid(
                        games = allGames.sortedByDescending { it.createdAt },
                        onOpenGame = onOpenGame,
                    )
                }

                tab == MainTab.LABELS -> LabelsTab(
                    games = allGames,
                    onOpenGame = onOpenGame,
                )

                else -> CalendarTab(
                    games = allGames,
                    onOpenGame = onOpenGame,
                )
            }
        }
    }
}

/** Una opción del menú inferior flotante: solo icono, sin texto. */
@Composable
fun FloatingNavItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // El icono elegido crece con un muelle suave y el indicador en
    // píldora aparece con transición de color.
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "navIconScale",
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        label = "navIndicator",
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            // onSurface pleno: el variante se lavaba sobre la píldora.
            MaterialTheme.colorScheme.onSurface
        },
        label = "navIconColor",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.Tab
            this.selected = selected
            stateDescription = if (selected) "Seleccionada" else "No seleccionada"
        },
        shape = RoundedCornerShape(999.dp),
        color = indicatorColor,
        contentColor = iconColor,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier
                    .size(29.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }
    }
}

@Composable
fun EmptyMessage(text: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Galería de miniaturas compartida por las tres pestañas. */
@Composable
fun GamesGrid(games: List<Game>, onOpenGame: (Game) -> Unit) {
    LazyVerticalGrid(
        // Dos columnas que llenan el ancho: tarjetas equilibradas en móvil.
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(games, key = { it.id }) { game ->
            GameCard(game = game, onClick = { onOpenGame(game) })
        }
    }
}

/** Pestaña Buscar: búsqueda completa, con o sin filtros. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchTab(
    results: List<Game>,
    totalCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    filters: Filters,
    onFiltersChange: (Filters) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenGame: (Game) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
        ) {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text("Buscar por título, plataforma, género, etiqueta, estado…")
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                shape = RoundedCornerShape(999.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    // Sin alpha: al mezclarlo con el fondo, el texto
                    // onSecondaryContainer perdía contraste.
                    unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    focusedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    focusedTrailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(
                    onClick = onOpenFilters,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                ) {
                    BadgedBox(
                        badge = {
                            if (filters.activeCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                ) {
                                    Text("${filters.activeCount}")
                                }
                            }
                        },
                    ) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Filtros")
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (results.size == totalCount) {
                        "Todos los juegos (${results.size})"
                    } else {
                        "${results.size} de $totalCount juegos"
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                )
            }

            // Chips de filtros activos, cada uno se quita tocando su ×.
            val activeChips = buildList {
                if (filters.platform.isNotEmpty()) {
                    add(filters.platform to { onFiltersChange(filters.copy(platform = "")) })
                }
                if (filters.genre.isNotEmpty()) {
                    add(filters.genre to { onFiltersChange(filters.copy(genre = "")) })
                }
                if (filters.tag.isNotEmpty()) {
                    add(filters.tag to { onFiltersChange(filters.copy(tag = "")) })
                }
                if (filters.status.isNotEmpty()) {
                    add(
                        GameStatus.fromKey(filters.status).label to
                            { onFiltersChange(filters.copy(status = "")) },
                    )
                }
                if (filters.recommend != 0) {
                    add(
                        (if (filters.recommend == 1) "Recomendados"
                        else "No recomendados") to
                            { onFiltersChange(filters.copy(recommend = 0)) },
                    )
                }
                if (filters.minScore > 0f) {
                    add(
                        "Nota ≥ ${formatScore(filters.minScore.toDouble())}" to
                            { onFiltersChange(filters.copy(minScore = 0f)) },
                    )
                }
            }
            if (activeChips.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    activeChips.forEachIndexed { chipIndex, (label, clear) ->
                        val chipAccent = accentColors(chipIndex)
                        FilterChip(
                            selected = true,
                            onClick = clear,
                            label = { Text(label) },
                            trailingIcon = {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Quitar filtro $label",
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipAccent.container,
                                selectedLabelColor = chipAccent.onContainer,
                                selectedTrailingIconColor = chipAccent.onContainer,
                            ),
                            shape = RoundedCornerShape(999.dp),
                        )
                    }
                    TextButton(
                        onClick = { onFiltersChange(Filters(sort = filters.sort)) },
                    ) { Text("Limpiar todo") }
                }
            }
        }

        if (results.isEmpty()) {
            EmptyMessage(
                if (totalCount == 0) {
                    "Todavía no hay juegos. Pulsa el + para apuntar el primero."
                } else {
                    "Ningún juego coincide con esa búsqueda. " +
                        "Prueba con otra palabra o quita algún filtro."
                },
            )
        } else {
            GamesGrid(games = results, onOpenGame = onOpenGame)
        }
    }
}

/** Pestaña Etiquetas: juegos agrupados por plataforma o por género. */
@Composable
fun LabelsTab(games: List<Game>, onOpenGame: (Game) -> Unit) {
    val context = LocalContext.current
    val hapticTick = rememberHapticTick()
    var byGenre by remember { mutableStateOf(false) }
    // La visualización elegida se recuerda entre aperturas.
    var view by remember {
        val prefs = context.getSharedPreferences("registro_prefs", android.content.Context.MODE_PRIVATE)
        mutableStateOf(
            LabelsView.entries.firstOrNull { it.name == prefs.getString("labels_view", null) }
                ?: LabelsView.GRANDE,
        )
    }
    fun chooseView(newView: LabelsView) {
        if (newView != view) hapticTick()
        view = newView
        context.getSharedPreferences("registro_prefs", android.content.Context.MODE_PRIVATE)
            .edit().putString("labels_view", newView.name).apply()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Plataforma/Género a la izquierda y, arriba a la derecha, la
        // píldora compacta de visualización: solo iconos, sin texto.
        // Si la pantalla es estrecha, la píldora baja a su propia fila
        // alineada a la derecha para no apretar los chips.
        val groupChips: @Composable () -> Unit = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !byGenre,
                    onClick = {
                        if (byGenre) hapticTick()
                        byGenre = false
                    },
                    label = { Text("Plataforma") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    shape = RoundedCornerShape(999.dp),
                )
                FilterChip(
                    selected = byGenre,
                    onClick = {
                        if (!byGenre) hapticTick()
                        byGenre = true
                    },
                    label = { Text("Género") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    shape = RoundedCornerShape(999.dp),
                )
            }
        }
        val viewPill: @Composable () -> Unit = {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    LabelsView.entries.forEach { option ->
                        val selected = view == option
                        val indicatorColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            label = "viewIndicator",
                        )
                        val iconColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                // onSurface pleno: el variante apenas se
                                // apreciaba sobre la píldora de vistas.
                                MaterialTheme.colorScheme.onSurface
                            },
                            label = "viewIconColor",
                        )
                        Surface(
                            onClick = { chooseView(option) },
                            modifier = Modifier
                                .size(36.dp)
                                .semantics {
                                    role = Role.RadioButton
                                    this.selected = selected
                                    stateDescription =
                                        if (selected) "Seleccionada" else "No seleccionada"
                                },
                            shape = CircleShape,
                            color = indicatorColor,
                            contentColor = iconColor,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    when (option) {
                                        LabelsView.GRANDE -> Icons.Filled.GridView
                                        LabelsView.PEQUENA -> Icons.Filled.Apps
                                        LabelsView.LISTA -> Icons.AutoMirrored.Filled.List
                                        LabelsView.COMPACTA -> Icons.Filled.ViewHeadline
                                    },
                                    contentDescription = "Vista ${option.label}",
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        BoxWithConstraints(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
        ) {
            if (maxWidth >= 400.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    groupChips()
                    Spacer(Modifier.weight(1f))
                    viewPill()
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    groupChips()
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        viewPill()
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (games.isEmpty()) {
            EmptyMessage("Todavía no hay juegos. Pulsa el + para apuntar el primero.")
            return@Column
        }

        val groups: List<Pair<String, List<Game>>> = if (byGenre) {
            games.groupBy { it.genre.ifEmpty { "Sin género" } }
                .entries
                .sortedWith(
                    compareBy(
                        { it.key == "Sin género" },
                        { it.key.lowercase() },
                    ),
                )
                .map { it.key to it.value.sortedBy { g -> g.title.lowercase() } }
        } else {
            games.groupBy { it.platform }
                .entries
                .sortedWith(
                    compareBy(
                        {
                            PLATFORMS.indexOf(it.key).let { index ->
                                if (index < 0) PLATFORMS.size else index
                            }
                        },
                        { it.key.lowercase() },
                    ),
                )
                .map { it.key to it.value.sortedBy { g -> g.title.lowercase() } }
        }

        // Los acentos se resuelven aquí: dentro de las listas perezosas no
        // se pueden invocar composables de tema con la misma comodidad.
        val groupAccents = groups.indices.map { accentColors(it) }

        when (view) {
            LabelsView.GRANDE, LabelsView.PEQUENA -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (view == LabelsView.GRANDE) 2 else 3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(
                    if (view == LabelsView.GRANDE) 12.dp else 8.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(
                    if (view == LabelsView.GRANDE) 14.dp else 10.dp,
                ),
            ) {
                groups.forEachIndexed { groupIndex, (name, groupGames) ->
                    item(
                        key = "cabecera-$name",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        GroupHeader(name, groupGames.size, groupAccents[groupIndex])
                    }
                    items(groupGames, key = { "${name}-${it.id}" }) { game ->
                        GameCard(
                            game = game,
                            compact = view == LabelsView.PEQUENA,
                            onClick = { onOpenGame(game) },
                        )
                    }
                }
            }

            LabelsView.LISTA, LabelsView.COMPACTA -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(
                    if (view == LabelsView.LISTA) 10.dp else 6.dp,
                ),
            ) {
                groups.forEachIndexed { groupIndex, (name, groupGames) ->
                    item(key = "cabecera-$name") {
                        GroupHeader(name, groupGames.size, groupAccents[groupIndex])
                    }
                    lazyItems(groupGames, key = { "${name}-${it.id}" }) { game ->
                        GameRow(
                            game = game,
                            dense = view == LabelsView.COMPACTA,
                            onClick = { onOpenGame(game) },
                        )
                    }
                }
            }
        }
    }
}

/** Cabecera de grupo en Etiquetas: nombre y número de juegos. */
/**
 * Cuarta sección: calendario mensual de juegos terminados.
 * Solo cuentan los juegos con fecha de finalización puesta, sea cual
 * sea su estado. Semana de lunes a domingo, hoy destacado, días con
 * juegos marcados con puntos del color de su estado y, debajo, los
 * juegos del día tocado. Al final, los terminados/platinados sin
 * fecha, para poder entrar y ponérsela.
 */
@Composable
fun CalendarTab(games: List<Game>, onOpenGame: (Game) -> Unit) {
    val hapticTick = rememberHapticTick()
    val today = remember { LocalDate.now() }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    val gamesByDate = remember(games) {
        games.mapNotNull { game ->
            parseFinishedDate(game.finishedDate)?.let { it to game }
        }.groupBy({ it.first }, { it.second })
            .mapValues { (_, dayGames) ->
                dayGames.sortedWith(
                    compareByDescending<Game> { it.score }
                        .thenBy { it.title.lowercase() },
                )
            }
    }
    val monthGames = gamesByDate.entries
        .filter { YearMonth.from(it.key) == visibleMonth }
        .sumOf { it.value.size }
    val withoutDate = remember(games) {
        games.filter {
            parseFinishedDate(it.finishedDate) == null &&
                (it.hasStatus(GameStatus.TERMINADO) ||
                    it.hasStatus(GameStatus.PLATINADO))
        }.sortedByDescending { it.createdAt }
    }

    fun changeMonth(newMonth: YearMonth) {
        if (newMonth == visibleMonth) return
        hapticTick()
        visibleMonth = newMonth
        selectedDate = when {
            newMonth == YearMonth.from(today) -> today
            else -> gamesByDate.keys
                .filter { YearMonth.from(it) == newMonth }
                .minOrNull() ?: newMonth.atDay(1)
        }
    }

    val monthTitle = visibleMonth.month
        .getDisplayName(TextStyle.FULL, Locale("es", "ES"))
        .replaceFirstChar { it.uppercase() } + " " + visibleMonth.year
    val firstDay = visibleMonth.atDay(1)
    // Semana empezando en lunes: huecos antes del día 1.
    val leadingBlanks = firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value
    val cells: List<LocalDate?> =
        List(leadingBlanks) { null } +
            (1..visibleMonth.lengthOfMonth()).map { visibleMonth.atDay(it) }
    val selectedGames = gamesByDate[selectedDate].orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "cabecera") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { changeMonth(visibleMonth.minusMonths(1)) }) {
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = "Mes anterior",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        monthTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        when (monthGames) {
                            0 -> "Ningún juego terminado este mes"
                            1 -> "1 juego terminado este mes"
                            else -> "$monthGames juegos terminados este mes"
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (visibleMonth != YearMonth.from(today)) {
                    FilledTonalButton(
                        onClick = { changeMonth(YearMonth.from(today)) },
                        shape = RoundedCornerShape(999.dp),
                    ) { Text("Hoy") }
                }
                IconButton(onClick = { changeMonth(visibleMonth.plusMonths(1)) }) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = "Mes siguiente",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        item(key = "calendario") {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row {
                        listOf("L", "M", "X", "J", "V", "S", "D").forEach { day ->
                            Text(
                                day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    cells.chunked(7).forEach { week ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(bottom = 4.dp),
                        ) {
                            week.forEach { date ->
                                if (date == null) {
                                    Spacer(Modifier.weight(1f))
                                } else {
                                    CalendarDayCell(
                                        date = date,
                                        dayGames = gamesByDate[date].orEmpty(),
                                        isToday = date == today,
                                        isSelected = date == selectedDate,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (date != selectedDate) hapticTick()
                                            selectedDate = date
                                        },
                                    )
                                }
                            }
                            // Última semana incompleta: huecos al final.
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        item(key = "dia-elegido") {
            Text(
                formatFinishedDateLong(selectedDate)
                    .replaceFirstChar { it.uppercase() },
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (selectedGames.isEmpty()) {
            item(key = "dia-vacio") {
                Text(
                    "Sin juegos terminados este día.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        } else {
            lazyItems(selectedGames, key = { "dia-${it.id}" }) { game ->
                GameRow(game = game, dense = false) { onOpenGame(game) }
            }
        }

        if (withoutDate.isNotEmpty()) {
            item(key = "sin-fecha-titulo") {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Text(
                        "Sin fecha",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "Terminados o platinados sin fecha puesta. " +
                            "Toca uno y edítalo para ponérsela.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            lazyItems(withoutDate, key = { "sin-fecha-${it.id}" }) { game ->
                GameRow(game = game, dense = false) { onOpenGame(game) }
            }
        }
    }
}

/** Una casilla del calendario: número, puntos de estado y hoy marcado. */
@Composable
fun CalendarDayCell(
    date: LocalDate,
    dayGames: List<Game>,
    isToday: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val container = when {
        isSelected -> scheme.primaryContainer
        dayGames.isNotEmpty() -> scheme.tertiaryContainer
        else -> scheme.surfaceContainerHighest
    }
    val onContainer = when {
        isSelected -> scheme.onPrimaryContainer
        dayGames.isNotEmpty() -> scheme.onTertiaryContainer
        else -> scheme.onSurface
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(0.82f)
            .semantics {
                role = Role.Button
                selected = isSelected
                stateDescription = when {
                    dayGames.isEmpty() -> "Sin juegos"
                    dayGames.size == 1 -> "1 juego terminado"
                    else -> "${dayGames.size} juegos terminados"
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = onContainer,
        border = when {
            isSelected -> BorderStroke(2.dp, scheme.primary)
            isToday -> BorderStroke(2.dp, scheme.secondary)
            else -> null
        },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                date.dayOfMonth.toString(),
                fontSize = 15.sp,
                fontWeight = if (isToday || isSelected) {
                    FontWeight.ExtraBold
                } else {
                    FontWeight.Medium
                },
                color = onContainer,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val dayStatuses = dayGames.flatMap { it.statuses }.distinct()
                dayStatuses.take(3).forEach { status ->
                    val (dotColor, _) = statusColors(status)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(
                                1.dp,
                                onContainer.copy(alpha = 0.65f),
                                CircleShape,
                            ),
                    )
                }
                if (dayStatuses.size > 3) {
                    Text(
                        "+${dayStatuses.size - 3}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = onContainer,
                    )
                }
            }
        }
    }
}

@Composable
fun GroupHeader(name: String, count: Int, accent: AccentColors) {
    Row(
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            name,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent.strong,
        )
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = accent.container,
            contentColor = accent.onContainer,
            border = BorderStroke(1.dp, accent.onContainer.copy(alpha = 0.55f)),
        ) {
            Text(
                if (count == 1) "1 juego" else "$count juegos",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Fila de juego para las vistas Lista y Compacta de Etiquetas. */
@Composable
fun GameRow(game: Game, dense: Boolean, onClick: () -> Unit) {
    val accent = gameAccent(game)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(if (dense) 16.dp else 22.dp),
        colors = CardDefaults.cardColors(
            containerColor = accent.container,
            contentColor = accent.onContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = if (dense) 6.dp else 10.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoverImage(
                game = game,
                modifier = Modifier
                    .width(if (dense) 30.dp else 52.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(if (dense) 7.dp else 12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    game.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (dense) 14.sp else 16.sp,
                    lineHeight = if (dense) 17.sp else 19.sp,
                    maxLines = if (dense) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!dense) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        listOf(game.platform, game.genre)
                            .filter { it.isNotEmpty() }
                            .joinToString(" · "),
                        color = accent.onContainer,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    StatusTags(game)
                } else {
                    Text(
                        game.platform,
                        color = accent.onContainer,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        // Color de texto del contenedor: el tono strong
                        // (claro en oscuro) se lavaba sobre la fila.
                        tint = accent.onContainer,
                        modifier = Modifier.size(if (dense) 14.dp else 16.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        formatScore(game.score),
                        fontWeight = FontWeight.Bold,
                        fontSize = if (dense) 13.sp else 15.sp,
                    )
                }
                if (dense) {
                    Spacer(Modifier.height(4.dp))
                    // Un punto con el color de cada estado y sus
                    // nombres en corto, unidos con «·».
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        game.statuses.forEach { status ->
                            val (dotColor, _) = statusColors(status)
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    // Borde para que el punto blanco o
                                    // amarillo se recorte sobre la fila.
                                    .border(
                                        1.dp,
                                        accent.onContainer.copy(alpha = 0.65f),
                                        CircleShape,
                                    ),
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Spacer(Modifier.width(2.dp))
                        Text(
                            game.statuses.joinToString(" · ") { it.label },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameCard(game: Game, compact: Boolean = false, onClick: () -> Unit) {
    val accent = gameAccent(game)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(if (compact) 20.dp else 28.dp),
        colors = CardDefaults.cardColors(
            containerColor = accent.container,
            contentColor = accent.onContainer,
        ),
    ) {
    Column(modifier = Modifier.padding(if (compact) 6.dp else 10.dp)) {
        Box {
            CoverImage(
                game = game,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(if (compact) 14.dp else 20.dp)),
            )
            // Nota sobre la carátula, en pastilla oscura.
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp),
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.85f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        formatScore(game.score),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (game.recommend) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = CircleShape,
                    color = accent.strong,
                ) {
                    Icon(
                        Icons.Filled.ThumbUp,
                        contentDescription = "Recomendado",
                        tint = accent.onStrong,
                        modifier = Modifier
                            .padding(5.dp)
                            .size(14.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            game.title,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) 12.sp else 14.sp,
            lineHeight = if (compact) 15.sp else 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!compact) {
            Text(
                game.platform,
                color = accent.onContainer,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(5.dp))
        StatusTags(game)
    }
    }
}

/** Carátula guardada, o placeholder de color con la inicial si no hay. */
@Composable
fun CoverImage(game: Game, modifier: Modifier = Modifier) {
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
        val accent = gameAccent(game)
        Box(
            modifier = modifier.background(accent.strong),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    game.title.trim().firstOrNull()?.uppercase() ?: "?",
                    color = accent.onStrong,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    game.title,
                    color = accent.onStrong,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    game: Game,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val accent = gameAccent(game)
    // La reseña va en el tono siguiente al de la ficha.
    val reviewAccent = accentColors(
        (game.id * 31 + game.title.hashCode()).toInt() + 1,
    )
    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = { confirmDelete = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            // Ficha compacta: carátula mediana a la izquierda y los datos
            // a su derecha, sin ocupar media pantalla.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = accent.container,
                contentColor = accent.onContainer,
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    CoverImage(
                        game = game,
                        modifier = Modifier
                            .width(132.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(20.dp)),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            game.title,
                            fontSize = 24.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(8.dp))
                        StatusTags(game)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            InfoChip(game.platform, accentIndex = 0)
                            if (game.genre.isNotEmpty()) {
                                InfoChip(game.genre, accentIndex = 1)
                            }
                            game.tags.forEachIndexed { tagIndex, tag ->
                                InfoChip(tag, accentIndex = tagIndex + 2)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                // Color de texto de la cabecera: el
                                // tertiary claro se perdía sobre el
                                // contenedor saturado.
                                tint = accent.onContainer,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                formatScore(game.score),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                " / 10",
                                color = accent.onContainer,
                                fontSize = 15.sp,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.ThumbUp,
                                contentDescription = null,
                                tint = if (game.recommend) {
                                    accent.onContainer
                                } else {
                                    accent.onContainer.copy(alpha = 0.65f)
                                },
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (game.recommend) {
                                    "Lo recomiendas"
                                } else {
                                    "No lo recomiendas"
                                },
                                fontSize = 14.sp,
                                color = accent.onContainer,
                            )
                        }
                        parseFinishedDate(game.finishedDate)?.let { finished ->
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = accent.onContainer,
                                    modifier = Modifier.size(17.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (game.hasStatus(GameStatus.TERMINADO) ||
                                        game.hasStatus(GameStatus.PLATINADO)
                                    ) {
                                        "Terminado el " +
                                            formatFinishedDateLong(finished)
                                    } else {
                                        "Fecha: " +
                                            formatFinishedDateLong(finished)
                                    },
                                    fontSize = 14.sp,
                                    color = accent.onContainer,
                                )
                            }
                        }
                    }
                }
            }

            if (game.review.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = reviewAccent.container,
                        contentColor = reviewAccent.onContainer,
                    ),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Reseña",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            // Color de texto de su tarjeta: el tono
                            // strong claro apenas se apreciaba.
                            color = reviewAccent.onContainer,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            game.review,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(999.dp),
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Editar juego", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Borrar juego") },
            text = { Text("¿Borrar «${game.title}» del registro? No se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
fun InfoChip(text: String, accentIndex: Int = 2) {
    val accent = accentColors(accentIndex)
    Surface(
        shape = RoundedCornerShape(999.dp),
        // Contenedor con su on-container (antes strong/onStrong, que
        // salía pálido sobre la cabecera) y borde en el color del
        // texto para recortar el chip sobre fondos del mismo tono.
        color = accent.container,
        contentColor = accent.onContainer,
        border = BorderStroke(1.dp, accent.onContainer.copy(alpha = 0.55f)),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** Selector de solo elección en pastillas: tocar y listo, sin desplegables. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoiceChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val hapticTick = rememberHapticTick()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { optionIndex, option ->
            val chipAccent = accentColors(optionIndex)
            FilterChip(
                selected = option == selected,
                onClick = {
                    if (option != selected) hapticTick()
                    onSelect(option)
                },
                label = { Text(option) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = chipAccent.container,
                    selectedLabelColor = chipAccent.onContainer,
                    selectedLeadingIconColor = chipAccent.onContainer,
                    selectedTrailingIconColor = chipAccent.onContainer,
                ),
                shape = RoundedCornerShape(999.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FiltersSheet(
    filters: Filters,
    availableTags: List<String>,
    onChange: (Filters) -> Unit,
    onDismiss: () -> Unit,
) {
    val hapticTick = rememberHapticTick()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Filtros",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onChange(Filters(sort = filters.sort)) }) {
                    Text("Limpiar")
                }
            }

            FilterSectionTitle("Plataforma")
            ChoiceChips(
                options = listOf("Todas") + PLATFORMS,
                selected = filters.platform.ifEmpty { "Todas" },
                onSelect = {
                    onChange(filters.copy(platform = if (it == "Todas") "" else it))
                },
            )

            FilterSectionTitle("Género")
            ChoiceChips(
                options = listOf("Todos") + GENRES,
                selected = filters.genre.ifEmpty { "Todos" },
                onSelect = {
                    onChange(filters.copy(genre = if (it == "Todos") "" else it))
                },
            )

            FilterSectionTitle("Estados (puedes poner varios)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filters.status.isEmpty(),
                    onClick = {
                        if (filters.status.isNotEmpty()) hapticTick()
                        onChange(filters.copy(status = ""))
                    },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    shape = RoundedCornerShape(999.dp),
                )
                GameStatus.entries.forEach { status ->
                    val (background, foreground) = statusColors(status)
                    FilterChip(
                        selected = filters.status == status.key,
                        onClick = {
                            if (filters.status != status.key) hapticTick()
                            onChange(filters.copy(status = status.key))
                        },
                        label = { Text(status.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = background,
                            labelColor = foreground,
                            selectedContainerColor = background,
                            selectedLabelColor = foreground,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filters.status == status.key,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.onSurface,
                            selectedBorderWidth = 2.dp,
                        ),
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }

            if (availableTags.isNotEmpty()) {
                FilterSectionTitle("Etiqueta")
                ChoiceChips(
                    options = listOf("Todas") + availableTags,
                    selected = filters.tag.ifEmpty { "Todas" },
                    onSelect = {
                        onChange(filters.copy(tag = if (it == "Todas") "" else it))
                    },
                )
            }

            FilterSectionTitle("Recomendación")
            ChoiceChips(
                options = listOf("Todos", "Recomendados", "No recomendados"),
                selected = when (filters.recommend) {
                    1 -> "Recomendados"
                    2 -> "No recomendados"
                    else -> "Todos"
                },
                onSelect = {
                    onChange(
                        filters.copy(
                            recommend = when (it) {
                                "Recomendados" -> 1
                                "No recomendados" -> 2
                                else -> 0
                            },
                        ),
                    )
                },
            )

            FilterSectionTitle(
                if (filters.minScore > 0f) {
                    "Nota mínima: ${formatScore(filters.minScore.toDouble())}"
                } else {
                    "Nota mínima: sin mínimo"
                },
            )
            Slider(
                value = filters.minScore,
                onValueChange = {
                    onChange(filters.copy(minScore = roundToTenth(it.toDouble()).toFloat()))
                },
                valueRange = 0f..10f,
                steps = 99,
            )

            FilterSectionTitle("Orden")
            ChoiceChips(
                options = SortOrder.entries.map { it.label },
                selected = filters.sort.label,
                onSelect = { label ->
                    onChange(
                        filters.copy(
                            sort = SortOrder.entries.first { it.label == label },
                        ),
                    )
                },
            )

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
            ) { Text("Ver resultados") }
        }
    }
}

@Composable
fun FilterSectionTitle(text: String) {
    Spacer(Modifier.height(20.dp))
    Text(
        text,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.primary,
    )
    Spacer(Modifier.height(10.dp))
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initial: Game?,
    onCancel: () -> Unit,
    onSave: (Game) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hapticTick = rememberHapticTick()

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var platform by remember { mutableStateOf(initial?.platform ?: "PS5") }
    var genre by remember { mutableStateOf(initial?.genre ?: "") }
    var tagsText by remember { mutableStateOf(initial?.tags?.joinToString(", ") ?: "") }
    var review by remember { mutableStateOf(initial?.review ?: "") }
    var score by remember { mutableStateOf(initial?.score ?: 8.0) }
    var recommend by remember { mutableStateOf(initial?.recommend ?: true) }
    // Varios estados a la vez; un juego nuevo empieza «Sin empezar» y
    // nunca se puede dejar sin ninguno.
    var statuses by remember {
        mutableStateOf(
            normalizeStatuses(
                initial?.statuses ?: listOf(GameStatus.SIN_EMPEZAR),
            ).toSet(),
        )
    }
    var service by remember { mutableStateOf(initial?.service ?: "") }
    // Fecha de finalización: la pone Sergio, nunca se rellena sola.
    var finishedDate by remember {
        mutableStateOf(parseFinishedDate(initial?.finishedDate))
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var coverFileName by remember { mutableStateOf(initial?.coverFile) }
    var titleError by remember { mutableStateOf(false) }

    var candidates by remember { mutableStateOf<List<CoverCandidate>?>(null) }
    var searchingCovers by remember { mutableStateOf(false) }
    var downloadingCover by remember { mutableStateOf(false) }

    fun toast(message: String) =
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()

    /** Borra una carátula temporal que no sea la original del juego. */
    fun discardPendingCover(fileName: String?) {
        if (fileName != null && fileName != initial?.coverFile) {
            GameStore.deleteCover(context, fileName)
        }
    }

    fun cancel() {
        discardPendingCover(coverFileName)
        onCancel()
    }
    BackHandler { cancel() }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val fileName = "caratula-${System.currentTimeMillis()}.jpg"
                val ok = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        File(GameStore.coversDir(context), fileName)
                            .outputStream().use { input.copyTo(it) }
                    } ?: throw IllegalStateException("Sin imagen")
                }.isSuccess
                withContext(Dispatchers.Main) {
                    if (ok) {
                        discardPendingCover(coverFileName)
                        coverFileName = fileName
                    } else {
                        toast("No se pudo cargar esa foto.")
                    }
                }
            }
        }
    }

    fun searchCovers() {
        if (title.isBlank()) {
            titleError = true
            toast("Escribe primero el título para buscar su carátula.")
            return
        }
        searchingCovers = true
        scope.launch(Dispatchers.IO) {
            val found = Covers.search(title)
            withContext(Dispatchers.Main) {
                searchingCovers = false
                if (found.isEmpty()) {
                    toast("No se encontraron carátulas. ¿Hay conexión a internet?")
                } else {
                    candidates = found
                }
            }
        }
    }

    fun pickCandidate(candidate: CoverCandidate) {
        downloadingCover = true
        scope.launch(Dispatchers.IO) {
            val fileName = "caratula-${System.currentTimeMillis()}.jpg"
            val dest = File(GameStore.coversDir(context), fileName)
            val ok = Covers.download(candidate, dest)
            withContext(Dispatchers.Main) {
                downloadingCover = false
                if (ok) {
                    discardPendingCover(coverFileName)
                    coverFileName = fileName
                    candidates = null
                } else {
                    toast("Esa carátula no se pudo descargar. Prueba otra.")
                }
            }
        }
    }

    val previewGame = Game(
        id = initial?.id ?: 0L,
        title = title.ifBlank { "Sin título" },
        platform = platform,
        coverFile = coverFileName,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { cancel() }) {
                Icon(Icons.Filled.Close, contentDescription = "Cancelar", tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                if (initial == null) "Añadir juego" else "Editar juego",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            // Carátula
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CoverImage(
                    game = previewGame,
                    modifier = Modifier
                        .width(150.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = { searchCovers() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    enabled = !searchingCovers,
                ) {
                    if (searchingCovers) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Buscar carátula")
                }
                FilledTonalButton(
                    onClick = { photoPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Subir foto")
                }
            }
            if (coverFileName != null) {
                TextButton(
                    onClick = {
                        discardPendingCover(coverFileName)
                        coverFileName = null
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text("Quitar carátula", color = MaterialTheme.colorScheme.onSurface) }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Título del juego") },
                singleLine = true,
                isError = titleError,
                supportingText = if (titleError) {
                    { Text("El título no puede estar vacío.") }
                } else null,
                shape = RoundedCornerShape(20.dp),
            )

            FilterSectionTitle("Plataforma")
            ChoiceChips(
                options = PLATFORMS,
                selected = platform,
                onSelect = { platform = it },
            )

            FilterSectionTitle("Estados (puedes poner varios)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GameStatus.entries.forEach { option ->
                    val (background, foreground) = statusColors(option)
                    FilterChip(
                        selected = option in statuses,
                        onClick = {
                            // Toque para poner/quitar, sin dejar el
                            // juego sin ningún estado.
                            if (option in statuses) {
                                if (statuses.size > 1) {
                                    hapticTick()
                                    statuses = statuses - option
                                }
                            } else {
                                hapticTick()
                                statuses = statuses + option
                            }
                        },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = background,
                            labelColor = foreground,
                            selectedContainerColor = background,
                            selectedLabelColor = foreground,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = option in statuses,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.onSurface,
                            selectedBorderWidth = 2.dp,
                        ),
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }
            if (GameStatus.SUSCRIPCION in statuses) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = service,
                    onValueChange = { service = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Servicio (PS Plus, Game Pass…)") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                )
            }

            FilterSectionTitle("Fecha en que lo terminé")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(
                        Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        finishedDate?.let { formatFinishedDateLong(it) }
                            ?: "Sin fecha",
                    )
                }
                if (finishedDate != null) {
                    TextButton(onClick = { finishedDate = null }) {
                        Text(
                            "Quitar fecha",
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            FilterSectionTitle("Género")
            ChoiceChips(
                options = listOf("Sin género") + GENRES,
                selected = genre.ifEmpty { "Sin género" },
                onSelect = { genre = if (it == "Sin género") "" else it },
            )

            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Etiquetas (separadas por comas)") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = review,
                onValueChange = { review = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                label = { Text("Reseña") },
                shape = RoundedCornerShape(20.dp),
            )

            FilterSectionTitle("Nota")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { score = roundToTenth(score - 0.1) },
                    enabled = score > 0.0,
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Bajar una décima", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    formatScore(score),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(76.dp),
                    textAlign = TextAlign.Center,
                )
                IconButton(
                    onClick = { score = roundToTenth(score + 0.1) },
                    enabled = score < 10.0,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Subir una décima", tint = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.width(4.dp))
                Slider(
                    value = score.toFloat(),
                    onValueChange = { score = roundToTenth(it.toDouble()) },
                    valueRange = 0f..10f,
                    steps = 99,
                    modifier = Modifier.weight(1f),
                )
            }

            FilterSectionTitle("¿Lo recomiendas?")
            ChoiceChips(
                options = listOf("Sí", "No"),
                selected = if (recommend) "Sí" else "No",
                onSelect = { recommend = it == "Sí" },
            )

            Spacer(Modifier.height(28.dp))
        }

        Button(
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                    toast("Escribe el título del juego.")
                } else {
                    hapticTick()
                    onSave(
                        Game(
                            id = initial?.id ?: System.currentTimeMillis(),
                            title = title.trim(),
                            platform = platform,
                            genre = genre,
                            tags = tagsText.split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .distinct(),
                            review = review.trim(),
                            score = roundToTenth(score),
                            recommend = recommend,
                            statuses = normalizeStatuses(statuses),
                            service = if (GameStatus.SUSCRIPCION in statuses) {
                                service.trim()
                            } else {
                                ""
                            },
                            finishedDate = finishedDate?.toString(),
                            coverFile = coverFileName,
                            createdAt = initial?.createdAt
                                ?: System.currentTimeMillis(),
                        ),
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(58.dp),
            shape = RoundedCornerShape(999.dp),
        ) {
            Text(
                if (initial == null) "Guardar juego" else "Guardar cambios",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    if (showDatePicker) {
        // Sin fecha previa parte de hoy; con fecha, de la que ya tiene.
        val initialMillis = (finishedDate ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            finishedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC).toLocalDate()
                            hapticTick()
                        }
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                ) { Text("Poner esta fecha") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            },
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }

    candidates?.let { list ->
        AlertDialog(
            onDismissRequest = { if (!downloadingCover) candidates = null },
            title = { Text("Elige carátula") },
            text = {
                Column {
                    if (downloadingCover) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Descargando carátula…")
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.heightIn(max = 460.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(list, key = { it.urls.first() }) { candidate ->
                            Column(
                                modifier = Modifier.clickable(
                                    enabled = !downloadingCover,
                                ) { pickCandidate(candidate) },
                            ) {
                                CandidateThumb(candidate)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    candidate.title,
                                    fontSize = 11.sp,
                                    lineHeight = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    candidate.source,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { candidates = null },
                    enabled = !downloadingCover,
                ) { Text("Cancelar") }
            },
        )
    }
}

@Composable
fun CandidateThumb(candidate: CoverCandidate) {
    val bitmap by produceState<Bitmap?>(initialValue = null, candidate.urls.first()) {
        value = withContext(Dispatchers.IO) { Covers.loadRemoteBitmap(candidate) }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Carátula de ${candidate.title} (${candidate.source})",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                // primary sobre surfaceContainerHighest: el negro
                // fijo no se veía en modo oscuro.
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp,
            )
        }
    }
}
