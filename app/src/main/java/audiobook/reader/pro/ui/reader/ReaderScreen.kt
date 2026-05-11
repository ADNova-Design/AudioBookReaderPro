package audiobook.reader.pro.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import audiobook.reader.pro.ui.components.GlassCard
import audiobook.reader.pro.ui.icons.AbIcons
import audiobook.reader.pro.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    bookId: String,
    viewModel: ReaderViewModel,
    onBack: () -> Unit,
    onPlayClick: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
    }

    LaunchedEffect(state.bookContent) {
        if (state.bookContent.isNotEmpty() && state.lastCharIndex > 0) {
            val ratio = state.lastCharIndex.toFloat() / state.bookContent.length
            scrollState.scrollTo((scrollState.maxValue * ratio).toInt())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.toggleConcentratedMode(false)
            if (state.bookContent.isNotEmpty()) {
                val ratio = if (scrollState.maxValue > 0) scrollState.value.toFloat() / scrollState.maxValue else 0f
                val currentIndex = (state.bookContent.length * ratio).toInt()
                viewModel.saveProgress(bookId, currentIndex)
            }
        }
    }

    // Colores según el tema
    val backgroundColor = when (state.theme) {
        ReaderTheme.LIGHT -> Color(0xFFFFFFFF)
        ReaderTheme.SEPIA -> Color(0xFFF4ECD8)
        ReaderTheme.DARK -> Color(0xFF121212)
    }
    val textColor = when (state.theme) {
        ReaderTheme.LIGHT -> Color(0xFF121212)
        ReaderTheme.SEPIA -> Color(0xFF5B4636)
        ReaderTheme.DARK -> Color(0xFFE0E0E0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryPurple)
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                if (!state.isConcentratedMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(AbIcons.ArrowLeft, contentDescription = "Atrás", tint = textColor)
                        }
                        Text(
                            text = state.bookTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = textColor,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        
                        Box {
                            IconButton(onClick = {
                                val ratio = if (scrollState.maxValue > 0) scrollState.value.toFloat() / scrollState.maxValue else 0f
                                val currentIndex = (state.bookContent.length * ratio).toInt()
                                viewModel.addBookmark(bookId, currentIndex)
                            }) {
                                Icon(Icons.Default.BookmarkBorder, contentDescription = "Añadir Marcador", tint = textColor)
                            }
                            if (state.bookmarks.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 4.dp, end = 4.dp)
                                        .size(16.dp)
                                        .background(PrimaryPurple, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = state.bookmarks.size.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { viewModel.toggleConcentratedMode(true) }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Modo Concentración", tint = textColor)
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Opciones de Lectura", tint = textColor)
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 24.dp)
                            .padding(top = if (state.isConcentratedMode) 48.dp else 16.dp)
                    ) {
                        Text(
                            text = state.bookContent,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = state.fontSize.sp,
                                lineHeight = (state.fontSize * 1.5).sp
                            ),
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(120.dp))
                    }
                    
                    if (state.isConcentratedMode) {
                        IconButton(
                            onClick = { viewModel.toggleConcentratedMode(false) },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .statusBarsPadding()
                                .padding(8.dp)
                                .background(textColor.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar Modo Concentración", tint = textColor)
                        }
                    }

                    if (!state.isConcentratedMode) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(24.dp)
                                .size(64.dp)
                                .clip(CircleShape)
                                .clickable { onPlayClick(bookId) },
                            color = PrimaryPurple,
                            tonalElevation = 8.dp,
                            shadowElevation = 8.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(AbIcons.PlayArrow, contentDescription = "Reproducir", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }
        }

        if (showSettings) {
            ReadingSettingsDialog(
                state = state,
                onDismiss = { showSettings = false },
                onFontSizeChange = { viewModel.setFontSize(it) },
                onThemeChange = { viewModel.setTheme(it) },
                onBookmarkClick = { charIndex ->
                    scope.launch {
                        val ratio = charIndex.toFloat() / state.bookContent.length
                        scrollState.animateScrollTo((scrollState.maxValue * ratio).toInt())
                        showSettings = false
                    }
                },
                onDeleteBookmark = { viewModel.deleteBookmark(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingSettingsDialog(
    state: ReaderUiState,
    onDismiss: () -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onThemeChange: (ReaderTheme) -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(0.85f),
        content = {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1A1C22),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Opciones de Lectura", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item {
                            Text("Tamaño de letra", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(Icons.Default.FormatSize, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Slider(
                                    value = state.fontSize.toFloat(),
                                    onValueChange = { onFontSizeChange(it.toInt()) },
                                    valueRange = 12f..32f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple)
                                )
                                Icon(Icons.Default.FormatSize, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        item {
                            Text("Tema visual", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeOption(
                                    label = "Claro",
                                    bgColor = Color.White,
                                    isSelected = state.theme == ReaderTheme.LIGHT,
                                    onClick = { onThemeChange(ReaderTheme.LIGHT) }
                                )
                                ThemeOption(
                                    label = "Sepia",
                                    bgColor = Color(0xFFF4ECD8),
                                    isSelected = state.theme == ReaderTheme.SEPIA,
                                    onClick = { onThemeChange(ReaderTheme.SEPIA) }
                                )
                                ThemeOption(
                                    label = "Oscuro",
                                    bgColor = Color(0xFF212121),
                                    isSelected = state.theme == ReaderTheme.DARK,
                                    onClick = { onThemeChange(ReaderTheme.DARK) }
                                )
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                        }

                        item {
                            Text("Marcadores", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (state.bookmarks.isEmpty()) {
                            item {
                                Text("No hay marcadores", color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp, modifier = Modifier.padding(vertical = 16.dp))
                            }
                        }

                        items(state.bookmarks) { bookmark ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onBookmarkClick(bookmark.charIndex) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bookmark.snippet ?: "Sin vista previa",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val percent = (bookmark.charIndex.toFloat() / state.bookContent.length * 100).toInt()
                                    Text("Avance: $percent% • ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(bookmark.timestamp))}", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                                }
                                IconButton(onClick = { onDeleteBookmark(bookmark.id) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Borrar", tint = DangerRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun ThemeOption(label: String, bgColor: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) PrimaryPurple else Color.White.copy(alpha = 0.1f),
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = if (isSelected) PrimaryPurple else Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}
