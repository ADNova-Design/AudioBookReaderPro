# Design: AudioBook Reader Pro MVP (Android Nativo)

## Technical Approach
Utilizaremos una arquitectura **MVVM (Model-View-ViewModel)** limpia. **Jetpack Compose** manejará la UI con un enfoque en componentes atómicos. El núcleo de audio se implementará como un **MediaSessionService** de **Media3** que encapsula el motor de **TTS**. **Room** será la fuente de verdad para los datos locales.

## Architecture Decisions

### Decision: Media3 MediaSessionService
**Choice**: Usar Media3 para gestionar tanto el estado de reproducción como la sesión de media.
**Rationale**: Facilita la integración con los controles del sistema (pantalla de bloqueo, Android Auto) y asegura que el servicio no sea destruido por el sistema mientras suena.

### Decision: Jetpack Compose for Glassmorphism
**Choice**: Implementar efectos de Glassmorphism mediante `Box` con `Modifier.blur()` y `graphicsLayer`.
**Rationale**: Permite una declaración fluida de la UI y un control preciso sobre las capas de diseño frosted glass.

## File Changes

| File | Action | Description |
|------|--------|-------------|
| `com.audiobook.ui.theme.*` | Create | Definición de colores, tipografía y formas Glassmorphic. |
| `com.audiobook.ui.components.*` | Create | Componentes reutilizables: GlassCard, AppButton, ProgressBar. |
| `com.audiobook.service.PlaybackService` | Create | Servicio Media3 para TTS. |
| `com.audiobook.data.db.*` | Create | Entidades Room, DAOs y Database. |
| `com.audiobook.ui.home.*` | Create | Screen, ViewModel y State para Home. |
| `com.audiobook.ui.player.*` | Create | Screen, ViewModel y State para Reproductor. |

## Testing Strategy
- **Unit**: Pruebas de los ViewModels y DAOs de Room.
- **UI**: Pruebas de integración de componentes Compose para asegurar que el estado se refleja correctamente.
- **Integration**: Verificación del ciclo de vida del PlaybackService.
