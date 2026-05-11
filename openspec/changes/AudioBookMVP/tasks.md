# 📋 TAREAS DE IMPLEMENTACIÓN - AudioBook Reader Pro MVP

## FASE 1: INFRAESTRUCTURA Y CORRECCIONES CRÍTICAS (Prioridad 🔴)

### Tarea 1.1: Implementación de Phosphor Icons (Real) [x]
- **Archivo a modificar:** `app/build.gradle.kts`
    - Agregar: `implementation("com.github.Phosphor-icons:phosphor-icons-compose:2.1.0")`
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/icons/Icons.kt`
    - Reemplazar `androidx.compose.material.icons.Icons` por `io.github.phosphoricons.compose.PhosphorIcons`.
    - Mapear `AbIcons` y `AbIconData` a estilos `Bold` de Phosphor (ej: `PhosphorIcons.Bold.House`, `PhosphorIcons.Bold.BookOpen`).
- **Archivo a modificar:** `HomeScreen.kt`, `ReaderScreen.kt`, `PlayerScreen.kt`
    - Asegurar que todos los `Icon()` usen los nuevos vectores definidos en `AbIcons`.

### Tarea 1.2: Activación del Motor de Audio (TTS) [x]
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/player/PlayerViewModel.kt`
    - Inyectar `TtsPlayer` en el constructor.
    - Implementar lógica en `togglePlayback()`:
        - Si el estado es `Playing`, llamar a `ttsPlayer.speak(currentContent)`.
        - Si el estado es `Paused`, llamar a `ttsPlayer.stop()`.
    - Suscribirse a los callbacks de `TtsPlayer` para actualizar el progreso en el `uiState`.
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/service/audio/TtsPlayer.kt`
    - Verificar que los listeners de `UtteranceProgressListener` estén actualizando correctamente el progreso de palabra.

### Tarea 1.3: Navegación Global con Bottom Bar [x]
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/MainActivity.kt`
    - Crear un `Scaffold` que contenga una `BottomNavigationBar` personalizada (Glassmorphism).
    - Definir 4 items: Home, Biblioteca, Reproductor, Ajustes.
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/navigation/NavGraph.kt`
    - Configurar el `NavHost` para que el `BottomBar` controle el cambio de pantallas principales.
    - Mantener el estado de las pantallas (usar `saveState = true` y `restoreState = true`).

---

## FASE 2: REDISEÑO Y EXPERIENCIA INMERSIVA (Prioridad 🟡)

### Tarea 2.1: Reforma Inmersiva del Reproductor (40/40/20) [x]
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/player/PlayerScreen.kt`
    - **Sección Superior (40%)**: Implementar `AsyncImage` para la portada con un `Modifier.blur(20.dp)` de fondo y un overlay de gradiente oscuro. [x]
    - **Botón de Ajustes**: Agregar botón de ajustes (Icono Gear) en la esquina superior derecha.
    - **Sección Media (40%)**: Crear un contenedor de texto que muestre 4 líneas de lectura. Implementar el resaltado de la palabra actual usando `AnnotatedString` con un color de acento (`PrimaryPurple`). [x]
    - **Sección Inferior (20%)**: Re-estilizar controles de transporte (Rewind, Play/Pause, FastForward) usando `GlassCard` and iconos grandes. [x]

### Tarea 2.2: Panel de Configuración de Voz [x]
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/player/PlayerScreen.kt` (o nueva pantalla)
    - Implementar UI para selección de Voz, Idioma, Velocidad y Tono.
    - Conectar con `PlayerViewModel` y `TtsPlayer`.

### Tarea 2.3: Refactor del Lector (Reader) [x]
- **Archivo a modificar:** `app/src/main/java/audiobook/reader/pro/ui/reader/ReaderScreen.kt`
    - Implementar funcionalidad real en los botones del Header:
        - **Eye Care**: Cambiar el tema local de la pantalla a Sepia o Contraste. [x]
        - **Concentración**: Ocultar el Header y el BottomBar mediante un estado booleano. [x]
        - **Ajustes**: Abrir un modal de configuración rápida de fuente. [x]

---

## FASE 3: NUEVAS FUNCIONALIDADES (Prioridad 🟢) [x]

### Tarea 3.1: Pantalla de Biblioteca (Library) [x]
- **Crear:** `audiobook.reader.pro.ui.library.LibraryScreen.kt` [x]
    - Barra de búsqueda con estilo Glass. [x]
    - Listas categorizadas por estado del libro (usar `LazyColumn` con encabezados pegajosos). [x]
    - Integrar búsqueda por título y autor en el repositorio. [x]

### Tarea 3.2: Detalles del Libro (Book Details) [x]
- **Crear:** `audiobook.reader.pro.ui.bookdetails.BookDetailsScreen.kt` [x]
    - Mostrar metadatos completos extraídos del PDF. [x]
    - Botón "Continuar" que navegue al punto exacto de lectura. [x]
    - Opción de eliminar con confirmación. [x]

---

## FASE 4: REFINAMIENTO PREMIUM Y UX (Prioridad 🔵) [x]

### Tarea 4.1: Estilo Visual Glassmorphism Avanzado [x]
- **Componentes:** `GlassCard.kt` mejorado con bordes degradados y mayor transparencia. [x]
- **Tipografía:** Integración de Google Fonts (Inter y Space Grotesk) en `Type.kt`. [x]
- **Colores:** Paleta de colores M3 expandida en `Color.kt` para coincidir con el diseño. [x]

### Tarea 4.2: Pulido de Pantallas [x]
- **HomeScreen:** Header de perfil, tarjeta de continuar horizontal y widgets de logros. [x]
- **PlayerScreen:** Fondo blur inmersivo, highlight de línea activa y controles premium. [x]
- **ReaderScreen:** Cuadrícula de modos Eye Care y panel de opciones de lectura. [x]
- **LibraryScreen:** Organización por categorías (Leyendo ahora, Completados, Por Leer). [x]

---

## ✅ CRITERIOS DE VERIFICACIÓN
1. El audio se escucha y se detiene correctamente. [x]
2. La palabra que se está leyendo se resalta en el reproductor. [x]
3. Se puede navegar entre todas las pantallas principales sin perder el estado. [x]
4. Todos los iconos tienen el estilo Phosphor Bold uniforme. [x]
5. La tipografía y colores coinciden fielmente con los diseños de referencia. [x]
6. El efecto Glassmorphism es consistente en toda la aplicación. [x]
