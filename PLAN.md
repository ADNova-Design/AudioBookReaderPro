# 🗺️ MAPA DEL PROYECTO - AudioBook Reader Pro

```text
D:\PROYECTOS\AudioBookReaderPro\
├── app/src/main/java/audiobook/reader/pro/
│   ├── data/
│   │   ├── db/                 # Room: AppDatabase.kt, BookDao.kt
│   │   ├── model/              # Entities: Book.kt, ReadingProgress.kt
│   │   ├── repository/         # Repository: BookRepository.kt
│   │   └── service/            # Services: PdfService.kt (extracción texto/portada)
│   ├── service/audio/
│   │   ├── PlaybackService.kt  # Media3: Gestión de sesión de audio
│   │   └── TtsPlayer.kt        # TTS: Motor de Texto a Voz
│   └── ui/
│       ├── components/         # UI: GlassCard.kt, GlassProgressBar.kt
│       ├── home/               # UI: HomeScreen.kt, HomeViewModel.kt
│       ├── icons/              # UI: Icons.kt (Definición de iconos)
│       ├── navigation/         # UI: NavGraph.kt, Screen.kt
│       ├── player/             # UI: PlayerScreen.kt, PlayerViewModel.kt
│       ├── reader/             # UI: ReaderScreen.kt, ReaderViewModel.kt
│       └── theme/              # UI: Theme.kt (Glassmorphism, Dark Mode)
├── screens/                    # Diseños de referencia (HTML/PNG)
├── openspec/                   # Documentación SDD
└── AudioBookApp_Design.md      # Especificación maestra
```

# 🎯 ESTADO ACTUAL DEL PROYECTO

- **Infraestructura**: Room y Repository operativos. Extracción de PDF y portadas funcional.
- **UI**: Home, Reader y Player básicos implementados.
- **Problemas Críticos**:
    1. **Iconos**: `Icons.kt` usa iconos por defecto de Material, no los Phosphor Icons requeridos.
    2. **TTS**: El motor de voz no está conectado al Reproductor.
    3. **Navegación**: Falta el Bottom Navigation Bar para moverte entre secciones.
    4. **Diseño**: El Reproductor no sigue el esquema 40/40/20 definido.

---

# 🚀 PLAN DE ACCIÓN (ORQUESTACIÓN)

Este plan debe ser seguido por el agente implementador.

## FASE 1: Correcciones Críticas y Base (Prioridad 🔴)

### TAREA #1: Integración Real de Phosphor Icons
- **Objetivo**: Reemplazar todos los iconos actuales por Phosphor Icons (Bold).
- **Acción**: 
    - Agregar `implementation("com.github.Phosphor-icons:phosphor-icons-compose:2.1.0")` en `app/build.gradle.kts`.
    - Actualizar `app/src/main/java/audiobook/reader/pro/ui/icons/Icons.kt` mapeando las constantes a `PhosphorIcons`.
- **Referencia**: Task #1 en el plan original (marcada como completada pero pendiente).

### TAREA #2: Conexión del Motor TTS (Text-to-Speech)
- **Objetivo**: Que al dar Play en el reproductor se escuche el libro.
- **Acción**:
    - Inyectar o inicializar `TtsPlayer` en `PlayerViewModel`.
    - En `togglePlayback()`, llamar a `tts.speak(texto)` si se inicia la reproducción.
    - Sincronizar el progreso del TTS con la UI.

### TAREA #3: Navegación Global (Bottom Bar)
- **Objetivo**: Permitir navegar entre Home, Biblioteca, Reproductor y Ajustes.
- **Acción**:
    - Implementar `BottomNavigationBar` en `MainActivity.kt`.
    - Actualizar `NavGraph.kt` para soportar las nuevas rutas (Library, Settings, Stats).

---

## FASE 2: Reforma de Interfaces (Prioridad 🟡)

### TAREA #4: Rediseño del Reproductor (40/40/20)
- **Objetivo**: Aplicar el diseño inmersivo y configuraciones.
- **Acción**:
    - **Superior (40%)**: Portada con gradiente/blur. **Botón de Ajustes (Icono Gear/Settings) en la esquina superior derecha.**
    - **Medio (40%)**: Texto del libro (4 líneas) con highlight en la palabra actual.
    - **Inferior (20%)**: Controles de transporte y timeline.
- **Referencia**: `AudioBookApp_Design.md` Sección "PANTALLA REPRODUCTOR".

### TAREA #5: Pantalla de Ajustes de Voz (Sub-sección Reproductor)
- **Objetivo**: Configurar la experiencia auditiva desde el reproductor.
- **Acción**:
    - Al tocar el botón de ajustes en el reproductor, mostrar un panel/pantalla con:
        - Selector de Voces disponibles (Google TTS).
        - Selector de Idioma.
        - Control de Velocidad (0.5x - 2.0x).
        - Control de Tono (Pitch).

### TAREA #6: Pulido del Lector (Reader)
- **Objetivo**: Implementar el Header funcional y Modo Concentración.
- **Acción**:
    - Conectar los botones del Header (Eye Care, Concentración).
    - Asegurar que el modo concentración oculte el sistema de navegación.

---

## FASE 3: Nuevas Pantallas (Prioridad 🟢)

### TAREA #6: Pantalla de Biblioteca
- **Implementar**: `LibraryScreen.kt` con búsqueda glassmorphic y secciones (Leyendo/Completados/Por leer).

### TAREA #7: Detalles del Libro y Añadir Libro
- **Implementar**: Flujo completo de importación con vista previa y edición de metadatos.

### TAREA #8: Ajustes y Estadísticas
- **Implementar**: Paneles de configuración y gráficos de actividad con `fl_chart`.

---

# ✅ CRITERIOS DE ÉXITO PARA EL IMPLEMENTADOR

1. El TTS habla cuando se presiona Play en cualquier libro.
2. Todos los iconos son Phosphor Icons (estilo Bold).
3. Se puede navegar entre las 4 secciones principales mediante la barra inferior.
4. El reproductor muestra la portada difuminada y el texto con resaltado.

---

# 📋 REGISTRO DE CORRECCIONES

## 2024-05-03 - Correcciones de Build

### CORRECCIÓN #1: PlayerViewModel constructor mismatch
- **Problema**: MainActivity pasaba 3 parámetros a PlayerViewModel pero solo acepta 2
- **Archivo**: `MainActivity.kt` línea 54
- **Fix**: Cambiar `PlayerViewModel(repository, pdfService, this)` → `PlayerViewModel(repository, pdfService)`
- **Estado**: ✅ Aplicado

### Hallazgos:
- TTS YA ESTÁ CONECTADO: `PlayerScreen.kt` línea 50 llama `viewModel.initTts(context)`
- Bottom Navigation YA ESTÁ IMPLEMENTADO: `MainActivity.kt` líneas 83-143
- PlayerViewModel tiene toda la lógica TTS integrada

### Problema de Build Activo:
- **ERROR**: kotlin-stdlib 2.3.0 en cache vs 2.0.21 esperado
- **Causa**: Cache de Gradle corrupta o contaminada por otro proyecto
- **Solución**: ELIMINAR `C:\Users\Arquimedes Glez\.gradle\caches` manualmente y reconstruir
- NOTA: Mi fix de force resolution corrompió la cache. Necesitas limpiar a mano el directorio .gradle/caches
