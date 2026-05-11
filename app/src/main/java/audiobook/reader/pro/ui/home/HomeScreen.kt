package audiobook.reader.pro.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.ui.components.AppButton
import audiobook.reader.pro.ui.components.GlassCard
import audiobook.reader.pro.ui.components.GlassProgressBar
import audiobook.reader.pro.ui.icons.AbIcons
import audiobook.reader.pro.ui.theme.*
import coil.compose.AsyncImage

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onBookClick: (String) -> Unit,
    onAddBookClick: () -> Unit,
    onScanFolderClick: () -> Unit
) {
    val allBooks by viewModel.allBooks.collectAsState()
    val recentlyReadBooks by viewModel.recentlyReadBooks.collectAsState()
    val mostRecentBookWithProgress by viewModel.mostRecentBookWithProgress.collectAsState()
    val greeting by viewModel.greeting.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(top = 64.dp, bottom = 100.dp)
        ) {
            // Header: Saludo dinámico y Avatar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "¿Qué vamos a escuchar hoy?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHighest)
                    ) {
                        Icon(
                            imageVector = AbIcons.Person,
                            contentDescription = null,
                            modifier = Modifier.align(Alignment.Center),
                            tint = TextSecondary
                        )
                    }
                }
            }

            // Stats Rápidas dinámicas
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Libros",
                        value = allBooks.size.toString(),
                        icon = AbIcons.Books
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Leídos",
                        value = recentlyReadBooks.size.toString(),
                        icon = AbIcons.CheckCircle
                    )
                }
            }

            // Continuar leyendo (Most Recent)
            mostRecentBookWithProgress?.let { bookWithProgress ->
                item {
                    SectionHeader(title = "CONTINUAR LEYENDO")
                    ContinueReadingCard(
                        bookWithProgress = bookWithProgress,
                        onClick = { onBookClick(bookWithProgress.book.id) }
                    )
                }
            }

            // Mis Libros (Horizontal)
            if (allBooks.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(title = "MIS LIBROS")
                        Text(
                            text = "Ver todos",
                            color = PrimaryPurple,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { /* Navigate to library */ }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allBooks) { book ->
                            BookCoverItem(
                                book = book,
                                onClick = { onBookClick(book.id) }
                            )
                        }
                    }
                }
            }

            // Botones de Acción
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppButton(
                        text = if (isScanning) "Escaneando..." else "Sincronizar",
                        onClick = onScanFolderClick,
                        icon = AbIcons.Refresh,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        text = "Añadir",
                        onClick = onAddBookClick,
                        icon = AbIcons.Add,
                        modifier = Modifier.weight(1f),
                        gradient = Brush.linearGradient(listOf(SecondaryCyan, TertiaryGreen))
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        letterSpacing = 1.5.sp
    )
}

@Composable
fun StatCard(modifier: Modifier, label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GlassCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryPurple.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun BookCoverItem(book: Book, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.7f)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceContainerLow)
        ) {
            if (book.coverPath != null) {
                AsyncImage(
                    model = book.coverPath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = AbIcons.Book,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.Center).size(32.dp),
                    tint = TextSecondary.copy(alpha = 0.3f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            maxLines = 1,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = book.author,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun ContinueReadingCard(bookWithProgress: BookWithProgress, onClick: () -> Unit) {
    val book = bookWithProgress.book
    val progress = bookWithProgress.progress

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp, 80.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                if (book.coverPath != null) {
                    AsyncImage(
                        model = book.coverPath,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(book.author, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                GlassProgressBar(progress = progress?.completionPercentage ?: 0f)
            }
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = PrimaryPurple
            ) {
                Icon(
                    imageVector = AbIcons.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
