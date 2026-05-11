package audiobook.reader.pro.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import audiobook.reader.pro.ui.components.GlassCard
import audiobook.reader.pro.ui.components.GlassProgressBar
import audiobook.reader.pro.ui.icons.AbIcons
import audiobook.reader.pro.ui.theme.*
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    bookId: String,
    viewModel: PlayerViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.initTts(context)
        viewModel.initializeController(context)
        viewModel.loadBook(bookId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        when (val state = uiState) {
            is PlayerState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PrimaryPurple
                )
            }
            is PlayerState.Error -> {
                Text(
                    state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    textAlign = TextAlign.Center
                )
            }
            is PlayerState.Success -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 40% Superior - Portada con blur + Botón Ajustes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.4f)
                    ) {
                        // Fondo con blur
                        if (state.book.coverPath != null) {
                            AsyncImage(
                                model = state.book.coverPath,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(20.dp),
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Overlay gradiente
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            BackgroundBase
                                        )
                                    )
                                )
                        )

                        // Portada real
                        AsyncImage(
                            model = state.book.coverPath,
                            contentDescription = "Portada",
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .fillMaxHeight(0.7f)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )

                        // Botón Ajustes superior derecha
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .statusBarsPadding()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(50))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Ajustes de Voz",
                                tint = TextPrimary
                            )
                        }

                        // Botón Atrás superior izquierda
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .statusBarsPadding()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(50))
                        ) {
                            Icon(
                                imageVector = AbIcons.ArrowLeft,
                                contentDescription = "Atrás",
                                tint = TextPrimary
                            )
                        }
                    }

                    // 40% Medio - Texto con highlight
                    Column(
                        modifier = Modifier
                            .weight(0.4f)
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val annotatedText = buildAnnotatedString {
                            val text = state.textSnippet
                            append(text)
                        }

                        Text(
                            text = annotatedText,
                            color = TextSecondary,
                            fontSize = 20.sp,
                            lineHeight = 32.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 20% Inferior - Controles
                    Column(
                        modifier = Modifier
                            .weight(0.2f)
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        GlassProgressBar(
                            progress = state.progress,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(state.currentTimeFormatted, color = TextSecondary, fontSize = 12.sp)
                            Text(state.totalTimeFormatted, color = TextSecondary, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.seekRelative(-10) }) {
                                Icon(AbIcons.Rewind, contentDescription = "10s atrás", tint = TextPrimary, modifier = Modifier.size(32.dp))
                            }
                            
                            Spacer(modifier = Modifier.width(32.dp))

                            Surface(
                                onClick = { viewModel.togglePlayback() },
                                shape = RoundedCornerShape(50),
                                color = PrimaryPurple,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isPlaying) AbIcons.Pause else AbIcons.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(32.dp))

                            IconButton(onClick = { viewModel.seekRelative(10) }) {
                                Icon(AbIcons.FastForward, contentDescription = "10s adelante", tint = TextPrimary, modifier = Modifier.size(32.dp))
                            }
                        }
                        
                        if (state.sleepTimerMinutes > 0) {
                            Text(
                                text = "Apagado en: ${formatRemainingTime(state.sleepTimerRemainingSeconds)}",
                                color = PrimaryPurple,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Modal de Ajustes de Voz
                if (showSettings) {
                    VoiceSettingsDialog(
                        state = state,
                        onDismiss = { showSettings = false },
                        onVoiceSelected = { viewModel.setVoice(it) },
                        onSpeedChanged = { viewModel.setSpeed(it) },
                        onPitchChanged = { viewModel.setPitch(it) },
                        onSleepTimerSelected = { viewModel.setSleepTimer(it) }
                    )
                }
            }
        }
    }
}

private fun formatRemainingTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsDialog(
    state: PlayerState.Success,
    onDismiss: () -> Unit,
    onVoiceSelected: (android.speech.tts.Voice) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onPitchChanged: (Float) -> Unit,
    onSleepTimerSelected: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(0.85f),
        content = {
            // Fondo sólido oscuro para mejor legibilidad
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1A1C22), // Fondo sólido oscuro
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ajustes del Reproductor", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        item {
                            Text("Temporizador de Apagado", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0, 15, 30, 45, 60).forEach { mins ->
                                    val label = if (mins == 0) "Off" else "${mins}m"
                                    val isSelected = state.sleepTimerMinutes == mins
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) PrimaryPurple else Color.White.copy(alpha = 0.05f))
                                            .clickable { onSleepTimerSelected(mins) }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(label, color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(32.dp))
                        }

                        item {
                            Text("Velocidad: ${"%.1f".format(state.playbackSpeed)}x", color = Color.White.copy(alpha = 0.7f))
                            Slider(
                                value = state.playbackSpeed,
                                onValueChange = onSpeedChanged,
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple, inactiveTrackColor = Color.White.copy(alpha = 0.1f))
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        item {
                            Text("Tono: ${"%.1f".format(state.pitch)}", color = Color.White.copy(alpha = 0.7f))
                            Slider(
                                value = state.pitch,
                                onValueChange = onPitchChanged,
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = PrimaryPurple, activeTrackColor = PrimaryPurple, inactiveTrackColor = Color.White.copy(alpha = 0.1f))
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        item {
                            Text("Seleccionar Voz", color = Color.White.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        items(state.availableVoices) { voice ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onVoiceSelected(voice) }
                                    .padding(vertical = 8.dp)
                                    .background(
                                        if (voice == state.currentVoice) PrimaryPurple.copy(alpha = 0.15f)
                                        else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = voice == state.currentVoice,
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple, unselectedColor = Color.White.copy(alpha = 0.3f))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(voice.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    Text(voice.locale.displayName, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
