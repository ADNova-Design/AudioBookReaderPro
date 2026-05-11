package audiobook.reader.pro.ui.bookdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audiobook.reader.pro.ui.components.GlassCard
import audiobook.reader.pro.ui.components.AppButton
import audiobook.reader.pro.ui.components.GlassProgressBar
import audiobook.reader.pro.ui.icons.AbIcons
import audiobook.reader.pro.ui.theme.*
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    bookId: String,
    viewModel: BookDetailsViewModel,
    onBack: () -> Unit,
    onContinueReading: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        viewModel.loadBookDetails(bookId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        when (val state = uiState) {
            is BookDetailsState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryPurple)
            }
            is BookDetailsState.Success -> {
                val book = state.bookWithProgress.book
                val progress = state.bookWithProgress.progress

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header con Portada Expandida
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                    ) {
                        if (book.coverPath != null) {
                            AsyncImage(
                                model = book.coverPath,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(40.dp),
                                contentScale = ContentScale.Crop,
                                alpha = 0.5f
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, BackgroundBase)))
                        )

                        // Botones de Navegación
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f))
                            ) {
                                Icon(AbIcons.ArrowLeft, contentDescription = "Atrás", tint = Color.White)
                            }
                            IconButton(
                                onClick = { /* Favorite */ },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f))
                            ) {
                                Icon(AbIcons.Favorite, contentDescription = "Favorito", tint = Color.White)
                            }
                        }

                        // Portada Central
                        Box(
                            modifier = Modifier
                                .width(200.dp)
                                .height(280.dp)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        ) {
                            if (book.coverPath != null) {
                                AsyncImage(
                                    model = book.coverPath,
                                    contentDescription = book.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(SurfaceContainerLow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(AbIcons.Book, contentDescription = null, modifier = Modifier.size(64.dp), tint = TextSecondary.copy(alpha = 0.2f))
                                }
                            }
                        }
                    }

                    // Información del Libro
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = book.author,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PrimaryPurple,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Stats dinámicas
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            DetailStat(
                                label = "Formato",
                                value = book.format,
                                icon = AbIcons.BookOpen
                            )
                            DetailStat(
                                label = "Agregado",
                                value = formatDate(book.addedTimestamp),
                                icon = AbIcons.Calendar
                            )
                            DetailStat(
                                label = "Tamaño",
                                value = "${(book.totalPages)} pág", // Simplificación
                                icon = AbIcons.List
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Progreso
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Tu Progreso", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    Text("${(progress?.completionPercentage?.times(100) ?: 0f).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TertiaryGreen)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                GlassProgressBar(progress = progress?.completionPercentage ?: 0f)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Botones Principales
                        AppButton(
                            text = if (progress == null) "EMPEZAR LECTURA" else "CONTINUAR LEYENDO",
                            onClick = { onContinueReading(book.id) },
                            icon = AbIcons.PlayArrow,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f))
                            ) {
                                Icon(AbIcons.Close, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ELIMINAR")
                            }

                            OutlinedButton(
                                onClick = { /* Share */ },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Icon(AbIcons.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("COMPARTIR")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
            }
            is BookDetailsState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> { /* Otros estados como Deleted */ }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar libro?") },
            text = { Text("Esta acción quitará el libro de tu biblioteca. No se borrará el archivo original.") },
            confirmButton = {
                TextButton(onClick = { 
                    viewModel.deleteBook(bookId)
                    showDeleteDialog = false
                    onBack()
                }) {
                    Text("ELIMINAR", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

@Composable
fun DetailStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = TertiaryGreen, modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
