# Proposal: AudioBook Reader Pro MVP (Kotlin Nativo)

## Intent
El objetivo es transformar los prototipos HTML/Tailwind en una aplicación Android nativa funcional utilizando **Kotlin** y **Jetpack Compose**. La aplicación debe ofrecer una experiencia inmersiva de lectura mediante Text-to-Speech (TTS), con un diseño Glassmorphism moderno y capacidad de reproducción en segundo plano.

## Scope

### In Scope
- **Arquitectura Base**: Configuración de un proyecto Android con soporte para Jetpack Compose y arquitectura MVVM.
- **UI Glassmorphism**: Implementación de componentes reutilizables (GlassCard, CustomButtons) que reflejen la estética del diseño.
- **Pantalla Home**: Lista de libros recientes, widget de estadísticas y botón para agregar libros.
- **Pantalla Reproductor**: Interfaz de lectura inmersiva con controles de reproducción (Play/Pause, Progreso).
- **Servicio de Audio (Media3)**: Motor de reproducción que gestione el TTS y permita control desde la pantalla de bloqueo/notificaciones.
- **Persistencia Local (Room)**: Guardado de la lista de libros y el progreso de lectura (capítulo/página).

### Out of Scope
- **Integración con YouTube**: Se delega a una fase posterior para simplificar el MVP inicial.
- **Cloud Sync**: Sincronización en la nube (se mantendrá local por ahora).
- **Onboarding Completo**: Se implementará solo una pantalla de bienvenida simplificada.

## Approach
Se utilizará **Jetpack Compose** para la interfaz de usuario, aprovechando `Modifier.blur()` para el efecto Glassmorphism. El núcleo de la aplicación será un **MediaSessionService** basado en **Media3**, que actuará como puente entre el motor de TTS de Android y la interfaz de usuario. La gestión de datos se realizará mediante un repositorio que sincronice **Room** (base de datos) con los **ViewModels**.

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `app/` | New | Directorio raíz del módulo Android. |
| `app/src/main/java/` | New | Implementación de la lógica MVVM, UI y Servicios. |
| `app/build.gradle.kts` | Modified | Inclusión de dependencias: Media3, Room, Compose. |
| `app/src/main/res/` | New | Definición de temas, colores y drawables Glassmorphic. |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Rendimiento del Blur | Med | Implementar una versión simplificada (opacidad sin blur) para dispositivos con API < 31. |
| Compatibilidad de Voces TTS | Low | Usar el motor predeterminado del sistema y permitir selección de voces instaladas. |
| Pérdida de Progreso | Low | Auto-guardado en Room cada vez que cambia la posición de lectura. |

## Rollback Plan
Al ser un proyecto nuevo, el rollback consiste en revertir los commits realizados en la rama de desarrollo. No hay sistemas heredados afectados.

## Dependencies
- **Android SDK**: API 24+ (mínimo), API 31+ para blur nativo óptimo.
- **Jetpack Compose**: Versión 1.5+.
- **Media3**: Para el manejo de sesiones de audio.

## Success Criteria
- [ ] La aplicación se inicia y muestra la pantalla Home con el diseño Glassmorphism.
- [ ] Se puede importar un libro y visualizarlo en la biblioteca local.
- [ ] El reproductor lee el texto del libro usando TTS en segundo plano.
- [ ] El progreso de lectura se guarda y recupera correctamente al cerrar y abrir la app.
