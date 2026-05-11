package audiobook.reader.pro.ui.addbook

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import audiobook.reader.pro.ui.components.AppButton
import audiobook.reader.pro.ui.components.GlassCard
import audiobook.reader.pro.ui.components.GlassProgressBar
import audiobook.reader.pro.ui.icons.AbIcons
import audiobook.reader.pro.ui.theme.BackgroundBase
import audiobook.reader.pro.ui.theme.PrimaryPurple
import audiobook.reader.pro.ui.theme.TextPrimary
import audiobook.reader.pro.ui.theme.TextSecondary
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    uriString: String,
    viewModel: AddBookViewModel,
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val uri = remember { Uri.parse(uriString) }

    LaunchedEffect(uri) {
        viewModel.preparePreview(context, uri)
    }

    if (uiState is AddBookState.Success) {
        LaunchedEffect(Unit) { onSuccess() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        when (val state = uiState) {
            is AddBookState.Idle, is AddBookState.Processing -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = PrimaryPurple)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (state is AddBookState.Processing) "Procesando PDF..." else "Iniciando...",
                        color = TextPrimary
                    )
                    if (state is AddBookState.Processing) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassProgressBar(progress = state.progress, modifier = Modifier.width(200.dp))
                    }
                }
            }
            is AddBookState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(AbIcons.Close, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(state.message, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(24.dp))
                    AppButton(text = "Regresar", onClick = onCancel)
                }
            }
            is AddBookState.Preview -> {
                var title by remember { mutableStateOf(state.title) }
                var author by remember { mutableStateOf(state.author) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Vista Previa e Importación",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.coverPath != null) {
                                AsyncImage(
                                    model = state.coverPath,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(100.dp, 150.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(100.dp, 150.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(AbIcons.Book, contentDescription = null, tint = TextSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Páginas: ${state.pageCount}", color = TextSecondary, fontSize = 14.sp)
                                Text("Formato: PDF", color = TextSecondary, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = { /* Change cover logic */ }) {
                                    Text("Cambiar portada", color = PrimaryPurple)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Título del Libro", color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.05f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Autor", color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = author,
                        onValueChange = { author = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.05f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AppButton(
                            text = "Cancelar",
                            onClick = onCancel,
                            modifier = Modifier.weight(1f)
                        )
                        AppButton(
                            text = "Importar",
                            onClick = { viewModel.importBook(context, state, title, author) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            else -> {}
        }
    }
}
