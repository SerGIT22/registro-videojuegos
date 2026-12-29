package com.sergit22.registrovideojuegos

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Blanco y negro, sin color dinámico: es el diseño que afinó Sergio.
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color.Black,
                    onPrimary = Color.White,
                    background = Color.White,
                    onBackground = Color.Black,
                    surface = Color.White,
                    onSurface = Color.Black,
                    surfaceVariant = Color(0xFFF2F2F2),
                    onSurfaceVariant = Color(0xFF444444),
                    outline = Color(0xFFBBBBBB),
                ),
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RegistroApp()
                }
            }
        }
    }
}

enum class SortOrder(val label: String) {
    RECENT("Más recientes"),
    SCORE("Mejor nota"),
    TITLE("Título A-Z"),
}

data class Filters(
    val platform: String = "",
    val genre: String = "",
    val tag: String = "",
    /** 0 = todos, 1 = recomendados, 2 = no recomendados */
    val recommend: Int = 0,
    val minScore: Float = 0f,
    val sort: SortOrder = SortOrder.RECENT,
) {
    val activeCount: Int
        get() = listOf(
            platform.isNotEmpty(), genre.isNotEmpty(), tag.isNotEmpty(),
            recommend != 0, minScore > 0f,
        ).count { it }
}

@Composable
fun RegistroApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val games = remember { mutableStateListOf<Game>() }
    var loaded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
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
                game.review.lowercase().contains(q) ||
                game.tags.any { it.lowercase().contains(q) }) &&
                (filters.platform.isEmpty() || game.platform == filters.platform) &&
                (filters.genre.isEmpty() || game.genre == filters.genre) &&
                (filters.tag.isEmpty() || filters.tag in game.tags) &&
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

            else -> GalleryScreen(
                games = visibleGames,
                totalCount = games.size,
                averageScore = if (games.isEmpty()) null
                else games.map { it.score }.average(),
                loaded = loaded,
                query = query,
                onQueryChange = { query = it },
                showSearch = showSearch,
                onToggleSearch = {
                    showSearch = !showSearch
                    if (!showSearch) query = ""
                },
                activeFilters = filters.activeCount,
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
                ) { Text("Sustituir") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
fun GalleryScreen(
    games: List<Game>,
    totalCount: Int,
    averageScore: Double?,
    loaded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    showSearch: Boolean,
    onToggleSearch: () -> Unit,
    activeFilters: Int,
    onOpenFilters: () -> Unit,
    onAdd: () -> Unit,
    onOpenGame: (Game) -> Unit,
    onCheckUpdate: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Solo el título en grande arriba, como lo dejó Sergio.
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp),
            ) {
                Text(
                    "Registro de videojuegos",
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        !loaded -> "Cargando…"
                        totalCount == 0 -> "Todavía no hay juegos terminados."
                        averageScore != null ->
                            "$totalCount juegos terminados · nota media " +
                                formatScore(averageScore)
                        else -> "$totalCount juegos terminados"
                    },
                    color = Color(0xFF555555),
                    fontSize = 14.sp,
                )
                if (showSearch) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Buscar por título, etiqueta o reseña") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
            }

            when {
                !loaded -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = Color.Black) }

                games.isEmpty() -> Box(
                    Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (totalCount == 0) {
                            "Pulsa el + de abajo para apuntar tu primer juego terminado."
                        } else {
                            "Ningún juego pasa el filtro. Prueba a quitar alguno."
                        },
                        textAlign = TextAlign.Center,
                        color = Color(0xFF555555),
                    )
                }

                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(games, key = { it.id }) { game ->
                        GameCard(game = game, onClick = { onOpenGame(game) })
                    }
                }
            }
        }

        // Barra flotante inferior en píldora: buscar, filtros, añadir, menú.
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onToggleSearch) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "Buscar",
                        tint = if (showSearch) Color.Black else Color(0xFF555555),
                    )
                }
                IconButton(onClick = onOpenFilters) {
                    BadgedBox(
                        badge = {
                            if (activeFilters > 0) {
                                Badge(containerColor = Color.Black) {
                                    Text("$activeFilters", color = Color.White)
                                }
                            }
                        },
                    ) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = "Filtros",
                            tint = Color(0xFF555555),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onAdd() },
                    shape = CircleShape,
                    color = Color.Black,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Añadir juego",
                            tint = Color.White,
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Más opciones",
                            tint = Color(0xFF555555),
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
                                    color = Color(0xFF777777),
                                )
                            },
                            onClick = { menuExpanded = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameCard(game: Game, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable { onClick() }) {
        Box {
            CoverImage(
                game = game,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp)),
            )
            // Nota sobre la carátula, en pastilla negra.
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
                    color = Color.White.copy(alpha = 0.9f),
                ) {
                    Icon(
                        Icons.Filled.ThumbUp,
                        contentDescription = "Recomendado",
                        tint = Color.Black,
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
            fontSize = 14.sp,
            lineHeight = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            game.platform,
            color = Color(0xFF666666),
            fontSize = 12.sp,
        )
    }
}

/** Carátula guardada, o placeholder negro con la inicial si no hay. */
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
        Box(
            modifier = modifier.background(Color(0xFF111111)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    game.title.trim().firstOrNull()?.uppercase() ?: "?",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    game.title,
                    color = Color(0xFFBBBBBB),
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
    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = { confirmDelete = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CoverImage(
                game = game,
                modifier = Modifier
                    .width(220.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.height(20.dp))
            Text(
                game.title,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoChip(game.platform)
                if (game.genre.isNotEmpty()) InfoChip(game.genre)
                game.tags.forEach { InfoChip(it) }
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    formatScore(game.score),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(" / 10", color = Color(0xFF666666), fontSize = 18.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.ThumbUp,
                    contentDescription = null,
                    tint = if (game.recommend) Color.Black else Color(0xFFBBBBBB),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (game.recommend) "Lo recomiendas" else "No lo recomiendas",
                    color = if (game.recommend) Color.Black else Color(0xFF888888),
                )
            }
            if (game.review.isNotBlank()) {
                Spacer(Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        game.review,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(999.dp),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Editar juego")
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
                        containerColor = Color.Black,
                        contentColor = Color.White,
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
fun InfoChip(text: String) {
    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFF0F0F0)) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.Black,
                    selectedLabelColor = Color.White,
                ),
                shape = RoundedCornerShape(999.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSheet(
    filters: Filters,
    availableTags: List<String>,
    onChange: (Filters) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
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
                Text("Filtros", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onChange(Filters(sort = filters.sort)) }) {
                    Text("Limpiar", color = Color.Black)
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
                colors = SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = Color.Black,
                ),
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(999.dp),
            ) { Text("Ver resultados") }
        }
    }
}

@Composable
fun FilterSectionTitle(text: String) {
    Spacer(Modifier.height(20.dp))
    Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    Spacer(Modifier.height(10.dp))
}

@Composable
fun EditorScreen(
    initial: Game?,
    onCancel: () -> Unit,
    onSave: (Game) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var platform by remember { mutableStateOf(initial?.platform ?: "PS5") }
    var genre by remember { mutableStateOf(initial?.genre ?: "") }
    var tagsText by remember { mutableStateOf(initial?.tags?.joinToString(", ") ?: "") }
    var review by remember { mutableStateOf(initial?.review ?: "") }
    var score by remember { mutableStateOf(initial?.score ?: 8.0) }
    var recommend by remember { mutableStateOf(initial?.recommend ?: true) }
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
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { cancel() }) {
                Icon(Icons.Filled.Close, contentDescription = "Cancelar")
            }
            Text(
                if (initial == null) "Añadir juego" else "Editar juego",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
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
                        .clip(RoundedCornerShape(14.dp)),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { searchCovers() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    enabled = !searchingCovers,
                ) {
                    if (searchingCovers) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Buscar carátula", color = Color.Black)
                }
                OutlinedButton(
                    onClick = { photoPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Subir foto", color = Color.Black)
                }
            }
            if (coverFileName != null) {
                TextButton(
                    onClick = {
                        discardPendingCover(coverFileName)
                        coverFileName = null
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text("Quitar carátula", color = Color(0xFF666666)) }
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
                shape = RoundedCornerShape(14.dp),
            )

            FilterSectionTitle("Plataforma")
            ChoiceChips(
                options = PLATFORMS,
                selected = platform,
                onSelect = { platform = it },
            )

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
                shape = RoundedCornerShape(14.dp),
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = review,
                onValueChange = { review = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                label = { Text("Reseña") },
                shape = RoundedCornerShape(14.dp),
            )

            FilterSectionTitle("Nota")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { score = roundToTenth(score - 0.1) },
                    enabled = score > 0.0,
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Bajar una décima")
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
                    Icon(Icons.Filled.Add, contentDescription = "Subir una décima")
                }
                Spacer(Modifier.width(4.dp))
                Slider(
                    value = score.toFloat(),
                    onValueChange = { score = roundToTenth(it.toDouble()) },
                    valueRange = 0f..10f,
                    steps = 99,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Black,
                        activeTrackColor = Color.Black,
                    ),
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
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White,
            ),
            shape = RoundedCornerShape(999.dp),
        ) {
            Text(
                if (initial == null) "Guardar juego" else "Guardar cambios",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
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
                                color = Color.Black,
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
                                    color = Color(0xFF777777),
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
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFEEEEEE)),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.Black,
                strokeWidth = 2.dp,
            )
        }
    }
}
