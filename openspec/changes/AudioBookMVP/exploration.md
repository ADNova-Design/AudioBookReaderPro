## Exploration: AudioBook Reader Pro MVP (Kotlin/Jetpack Compose)

### Current State
El proyecto cuenta con una especificación de diseño detallada (`AudioBookApp_Design.md`) y prototipos visuales en HTML/Tailwind CSS que implementan una estética Glassmorphism. No existe código nativo Android (Kotlin) hasta el momento.

### Affected Areas
- `app/src/main/java/` — Creación de la estructura MVVM y componentes UI.
- `app/build.gradle.kts` — Configuración de dependencias (Compose, Media3, Room, TTS).
- `app/src/main/res/` — Recursos visuales, iconos y temas base.

### Approaches
1. **Jetpack Compose + Material 3 Customization** — Implementar el Glassmorphism utilizando `Surface` con opacidad y `Modifier.blur()` (Android 12+) o librerías de compatibilidad como `Cloudy`.
   - Pros: Máxima fidelidad al diseño, animaciones fluidas, arquitectura moderna.
   - Cons: El efecto blur puede ser costoso en dispositivos antiguos (< Android 12).
   - Effort: Medium

2. **Media3 for Audio Playback** — Utilizar la librería oficial de Google para manejo de media, que integra sesión de media, notificaciones y reproducción en segundo plano de forma nativa.
   - Pros: Estándar de la industria, manejo automático de controles externos.
   - Cons: Configuración inicial ligeramente compleja (Service, Controller).
   - Effort: Medium

3. **Android TTS Integration** — Envolver el motor `TextToSpeech` nativo en un Service/Repository para ser consumido por el ViewModel.
   - Pros: Acceso a todas las voces del sistema sin costo.
   - Cons: La calidad de las voces depende de lo que el usuario tenga instalado.
   - Effort: Low

### Recommendation
Implementar la UI con **Jetpack Compose** enfocándose en la modularización de componentes Glassmorphic. Para el núcleo de audio, usar **Media3** integrado con un **Service** de larga duración que gestione tanto la reproducción como el **TTS**. Esta combinación asegura que la app sea "viva" y cumpla con los estándares de Android modernos.

### Risks
- **Rendimiento del Blur**: Los efectos de Glassmorphism intensos pueden afectar los FPS en dispositivos de gama baja. Se debe implementar un "fallback" sin blur para estos casos.
- **Gestión de Memoria con PDF/EPUB**: La extracción de texto de libros muy grandes debe hacerse de forma asíncrona y paginada para evitar `OutOfMemoryError`.

### Ready for Proposal
Yes — La arquitectura técnica está clara. El siguiente paso es crear la propuesta formal del cambio `AudioBookMVP`.
