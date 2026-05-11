# 📚 AUDIOBOOK READER PRO - Especificación Completa de Diseño y Funcionalidades

## 📋 Índice
1. [Visión General](#visión-general)
2. [Arquitectura de Navegación](#arquitectura-de-navegación)
3. [Sistema de Diseño](#sistema-de-diseño)
4. [Especificación de Pantallas](#especificación-de-pantallas)
5. [Funcionalidades Detalladas](#funcionalidades-detalladas)
6. [Flujos de Usuario](#flujos-de-usuario)
7. [Prompt para Stitch AI](#prompt-para-stitch-ai)

---

## 🎯 Visión General

### Propósito
AudioBook Reader Pro es una aplicación que transforma la lectura de libros digitales en una experiencia inmersiva, motivadora y accesible. No es solo un lector en voz alta, es un compañero de lectura que entiende tus hábitos, te motiva a continuar y crea un ambiente propicio para la concentración.

### Diferenciadores Principales
- **Interfaz Glassmorphism**: Diseño moderno, minimalista y relajante
- **Sistema de motivación**: Recordatorios inteligentes, estadísticas, logros
- **Control total de experiencia**: Múltiples voces, idiomas, velocidad, tono
- **Protección visual**: Modo nocturno avanzado, protección ocular
- **Integración multimedia**: YouTube integrado para música ambiental
- **Sincronización perfecta**: Recuerda exactamente dónde dejaste cada libro

### Target
Lectores digitales que:
- Tienen poco tiempo pero quieren aprender
- Prefieren escuchar mientras viajan/trabajan
- Necesitan motivación para mantener hábitos de lectura
- Valoran la privacidad y control de datos

---

## 🗺️ Arquitectura de Navegación

```
├── 🏠 HOME (Tab 1)
│   ├── Continuar leyendo
│   ├── Últimos libros
│   └── Mis logros/Estadísticas rápidas
│
├── 📚 BIBLIOTECA (Tab 2)
│   ├── Todos los libros
│   ├── Búsqueda y filtros
│   └── Carpetas personalizadas
│
├── 🎧 REPRODUCTOR (Tab 3) [Full Screen]
│   ├── Pantalla de lectura
│   ├── Controles de reproducción
│   └── Opciones avanzadas
│
├── ⚙️ CONFIGURACIÓN (Tab 4)
│   ├── Preferencias de voz
│   ├── Notificaciones
│   ├── Privacidad
│   └── Sobre la app
│
└── 📊 ESTADÍSTICAS (Acceso desde Home)
    ├── Tiempo de lectura
    ├── Libros completados
    └── Logros desbloqueados
```

---

## 🎨 Sistema de Diseño

### Paleta de Colores (Glassmorphism + Dark Mode)

```
PRIMARIOS:
- Fondo base: #0F1117 (Almost Black)
- Glassmorphism bg: rgba(255, 255, 255, 0.10)
- Glassmorphism border: rgba(255, 255, 255, 0.20)

ACENTOS:
- Primary: #7C3AED (Purple - Lectura/Concentración)
- Secondary: #06B6D4 (Cyan - Interacción)
- Success: #10B981 (Emerald - Logros)
- Warning: #F59E0B (Amber - Recordatorios)
- Danger: #EF4444 (Red - Acciones destructivas)

NEUTRALES:
- Texto primario: #F8FAFC (Almost White)
- Texto secundario: #CBD5E1 (Light Gray)
- Texto terciario: #94A3B8 (Medium Gray)
- Separador: rgba(255, 255, 255, 0.08)

ESPECIALES:
- Overlay oscuro: rgba(0, 0, 0, 0.4)
- Gradiente lectura: Linear #7C3AED → #06B6D4
```

### Tipografía

```
FUENTES:
- Display/Títulos: Inter Bold (32px - 40px)
- Headings: Inter SemiBold (20px - 28px)
- Body: Inter Regular (14px - 16px)
- Caption: Inter Medium (12px)
- Mono: JetBrains Mono (14px) - Para estadísticas

ESPESOR VARIABLES:
- Bold: 700
- SemiBold: 600
- Medium: 500
- Regular: 400
- Light: 300
```

### Espaciado (Grid de 4px)

```
xs: 4px
sm: 8px
md: 12px
lg: 16px
xl: 24px
2xl: 32px
3xl: 48px
```

### Componentes Visuales

**Glassmorphic Cards:**
```
Background: rgba(255, 255, 255, 0.10)
Backdrop filter: blur(10px)
Border: 1px solid rgba(255, 255, 255, 0.20)
Border radius: 16px
Padding: 16px
Box shadow: 0 8px 32px rgba(0, 0, 0, 0.1)
```

**Botones:**
- Primary: Gradient #7C3AED → #06B6D4
- Secondary: Glassmorphic con borde
- Ghost: Solo ícono/texto
- Loading: Spinner animado

**Iconografía:** Phosphor Icons (Bold style, 24px)

---

## 🖼️ Especificación de Pantallas

### 1️⃣ PANTALLA HOME - "Continuar Leyendo"

**Layout:**
- Status bar translucente (15px top safe area)
- Header con greeting dinámico + avatar
- Tarjeta "Continuar leyendo" destacada (Glassmorphic)
- Sección "Últimos libros" con scroll horizontal
- Widget "Logros del mes" resumen
- FAB para añadir libro

**Componentes:**

```
┌─────────────────────────────────┐
│ 🌅 Buenos días, [Nombre]    👤  │ (12px padding)
├─────────────────────────────────┤
│ 📖 Continuar leyendo              │ (Glassmorphic)
│                                   │
│ [Portada] "El Quijote"           │
│ Cap. 5 | 45% completado          │
│ "Retomar lectura" btn (Gradient) │
├─────────────────────────────────┤
│ 📚 Últimos libros                 │
│ [Port1] [Port2] [Port3] [Port4]  │ (Horizontal scroll)
├─────────────────────────────────┤
│ 🏆 Logros del mes                │
│ ✓ 5 sesiones | ⏱️ 8.5h | 2 libros│
│                                   │
│ "Ver estadísticas completas" →   │
├─────────────────────────────────┤
│          [ + Añadir libro ]       │ (FAB con Gradient)
└─────────────────────────────────┘
```

**Funciones:**
- Greeting dinámico (Mañana/Tarde/Noche)
- Tap en "Continuar leyendo" → Ir a reproductor
- Swipe horizontal en últimos libros
- Click en estadísticas → Ir a pantalla completa
- Notificación flotante si hay recordatorio pendiente

---

### 2️⃣ PANTALLA BIBLIOTECA - "Todos mis libros"

**Layout:**
- Barra de búsqueda con filtros
- Dos vistas: Grid (default) y Lista
- Categorización: "Leyendo ahora", "Completados", "Por leer"
- Opciones de ordenamiento

**Componentes:**

```
┌─────────────────────────────────┐
│ 🔍 Buscar en biblioteca         │ (Glassmorphic input)
│ 📊 [ Filters ] [ View: Grid/List]│
├─────────────────────────────────┤
│ 📖 LEYENDO AHORA (3)            │
│ ┌──────────┐ ┌──────────┐       │
│ │[Port] 45%│ │[Port] 28%│       │
│ │Quijote   │ │1984      │       │
│ └──────────┘ └──────────┘       │
├─────────────────────────────────┤
│ ✅ COMPLETADOS (8)              │
│ [Item list con checkmark]       │
├─────────────────────────────────┤
│ 📋 POR LEER (12)                │
│ [Item list]                     │
└─────────────────────────────────┘
```

**Funcionalidades:**
- Búsqueda en tiempo real (por título, autor)
- Filtros: Idioma, Estado, Autor, Duración estimada
- Ordenamiento: Reciente, A-Z, Por progreso, Por duración
- Crear carpetas personalizadas (e.g., "Negocios", "Ficción")
- Arrastrar/soltar para organizar
- Opciones contextuales: Ver detalles, Mover carpeta, Eliminar

---

### 3️⃣ PANTALLA REPRODUCTOR - "Lectura inmersiva"

**Estado: REPOSO (Antes de reproducir)**

```
┌─────────────────────────────────┐
│ ← [Inicio]       [⋯ Más opciones]│
├─────────────────────────────────┤
│                                   │
│           [Portada ampliada]      │
│           (400x300px)             │
│                                   │
├─────────────────────────────────┤
│ "El Quijote"                     │
│ Miguel de Cervantes              │
│ Cap. 5 | 45% completado         │
│ 45/100 páginas | ~6h 30m restante│
├─────────────────────────────────┤
│ ┌─ Progreso ──────────────────┐  │
│ │████████░░░░░░░░░░░ 45%     │  │
│ └─────────────────────────────┘  │
│ 45 min para siguiente hito        │
├─────────────────────────────────┤
│  [⏮] [▶] [⏭]                     │
│ Reproducir                       │
├─────────────────────────────────┤
│ 🎵 Música ambiental              │
│ [Sugerencia de playlist YT]      │
└─────────────────────────────────┘
```

**Estado: REPRODUCIENDO (Inmersivo)**

```
┌─────────────────────────────────┐ ← Full screen
│ [⌂ Inicio]              [☀️ ☿️ ⊙]  │ (Minimal top bar)
├─────────────────────────────────┤
│                                   │
│           [Portada pequena]       │
│                                   │
│   📄 "Capítulo 5: La venta..."    │
│   Voz: María (Español) | 1.25x    │
│                                   │
│ ┌───────────────────────────────┐ │
│ │ El caballero de la Trista...  │ │
│ │ continuó su jornada sin que    │ │
│ │ nada digno de contarse ocurra, │ │ (Texto scrollable)
│ │ excepto un encuentro con unos  │ │
│ │ mercaderes que viajaban...     │ │
│ └───────────────────────────────┘ │
│                                   │
│ ⏸ [Pausa]                         │
│ 12:45 / 45:30                    │
│ [ ═══════════════ ]              │ (Scrubbar)
├─────────────────────────────────┤
│ 🎵 "Clair de Lune" - Debussy     │
└─────────────────────────────────┘
```

**Estado: PAUSA + Opciones**

```
Menú deslizable desde derecha:
┌──────────────────┐
│ ⚙️ Opciones      │
├──────────────────┤
│ 🔊 Voz & Idioma  │ → Submenu
│ ⚡ Velocidad     │ → 0.5x - 2.0x
│ 🎨 Tema visual   │ → Night/Eye care
│ 💤 Sleep timer   │ → 5-60 min
│ 🔎 Buscar texto  │ → Input search
│ 📍 Ir a página   │ → Saltar capítulo
│ 🔕 Notificaciones│ → On/Off + settings
│ ℹ️ Info del libro │ → Detalles
└──────────────────┘
```

**Funcionalidades en reproducción:**

1. **Protección Ocular (Eye Care Mode)**
   - Reduce brillo automáticamente
   - Aumenta contraste
   - Fuente más legible
   - Filtro azul reducido
   - Botón toggle rápido en top bar

2. **Pantalla Completa**
   - Oculta todo excepto texto
   - Gestos: Tap arriba=reproducir, Tap abajo=pausar
   - Deslizar izq/der = página anterior/siguiente
   - Deslizar arriba/abajo = cambiar brillo

3. **Modo Concentración**
   - Oculta notificaciones
   - Desactiva vibración
   - Desactiva algunos gestos
   - Timer visual de tiempo de lectura

4. **Búsqueda en libro**
   - Input con autocompletado
   - Destaca resultados
   - Navega entre coincidencias
   - Salta a sección encontrada

5. **Control de voz**
   - Selector visual de voces (con preview)
   - Ajuste de velocidad (0.5x - 2.0x) con slider
   - Control de tono (0.5 - 2.0)
   - Pitch (frecuencia de voz)
   - Pausa entre párrafos (0-2000ms)

6. **Integración YouTube**
   - Abre iframe con buscador
   - Busca automático: "[Nombre libro] reading music"
   - Reproductor YouTube embebido
   - Control simultáneo: Libro + Música
   - Guarda playlist favorita por libro

7. **Sleep Timer**
   - 5, 10, 15, 30, 45, 60 minutos
   - Opción "al final del capítulo"
   - Fade out de audio progresivo
   - Notificación 1 min antes

8. **Sincronización de página**
   - Destaca palabra actual en tiempo real
   - Muestra línea actual con color
   - Scroll automático de texto
   - Opción: Manual scroll

---

### 4️⃣ PANTALLA CONFIGURACIÓN - "Personalización"

**Secciones:**

```
┌─────────────────────────────────┐
│ ⚙️ Configuración                │
├─────────────────────────────────┤
│ 🎙️ VOZ & LECTURA                │
│  ├─ Voces disponibles           │
│  ├─ Idioma de lectura           │
│  ├─ Velocidad predeterminada    │
│  └─ Preferencias de párrafo     │
├─────────────────────────────────┤
│ 🎨 VISUALIZACIÓN                │
│  ├─ Tema: Oscuro/Claro         │
│  ├─ Eye care mode predeterminado│
│  ├─ Tamaño de fuente            │
│  └─ Tipo de fuente              │
├─────────────────────────────────┤
│ 🔔 NOTIFICACIONES               │
│  ├─ Recordatorio diario         │
│  ├─ Hora de recordatorio        │
│  └─ Frecuencia                  │
├─────────────────────────────────┤
│ 📊 DATOS & PRIVACIDAD           │
│  ├─ Sincronizar en cloud        │
│  ├─ Backup automático           │
│  └─ Exportar datos              │
├─────────────────────────────────┤
│ ℹ️ SOBRE LA APP                 │
│  ├─ Versión                     │
│  ├─ Historial de cambios        │
│  └─ Contacto/Soporte            │
└─────────────────────────────────┘
```

**Funcionalidades:**

1. **Voces**
   - Google Play Services TTS (Múltiples idiomas)
   - Preview de cada voz (5-10 segundos)
   - Marcar favoritas
   - Por defecto por idioma

2. **Temas visuales**
   - Light, Dark, Sepia (para comodidad)
   - Personalización de colores
   - Guardar presets personalizados

3. **Notificaciones inteligentes**
   - Recordatorio diario a hora fija
   - "No molestar" horarios
   - Notificación de logro desbloqueado
   - Sugerencia de continuar después de pausa

---

### 5️⃣ PANTALLA ESTADÍSTICAS - "Tu actividad"

**Secciones:**

```
┌─────────────────────────────────┐
│ 📊 Mis Estadísticas             │
├─────────────────────────────────┤
│ [Período: Esta semana / Mes / Año]
├─────────────────────────────────┤
│ ⏱️ TIEMPO DE LECTURA             │
│ 12 horas 30 minutos esta semana │
│ Promedio: 1h 47min/día          │
│ [Gráfico: Barra por día]        │
├─────────────────────────────────┤
│ 📚 LIBROS                       │
│ Completados: 8                  │
│ En progreso: 3                  │
│ Por leer: 12                    │
│ [Gráfico: Donut chart]          │
├─────────────────────────────────┤
│ 🏆 LOGROS DESBLOQUEADOS         │
│ ✓ Primer capítulo              │
│ ✓ 5 horas de lectura           │
│ ✓ Libro completado             │
│ ✓ Racha de 7 días              │
│ ⚬ 50 horas (En progreso: 38h)  │
├─────────────────────────────────┤
│ 🔥 RACHA ACTUAL                 │
│ 12 días consecutivos            │
│ 📍 Próximo hito: 30 días       │
└─────────────────────────────────┘
```

**Gráficos:**
- Timeline: Minutos por día (últimas 2 semanas)
- Donut: Distribución libros (Completados/En progreso/Por leer)
- Progress bar: Racha actual vs objetivo

---

### 6️⃣ PANTALLA DETALLES DEL LIBRO - "Info completa"

**Campos:**

```
┌─────────────────────────────────┐
│ ← [Atrás]         [⋯ Opciones] │
├─────────────────────────────────┤
│        [Portada ampliada]        │
│        (Full width, 300px height)│
├─────────────────────────────────┤
│ "El Quijote"                    │
│ Miguel de Cervantes             │
│ 📅 1605 | 📄 1072 pág | 📖 24 cap│
│ ⭐ 4.8/5 (1.2K reviews)         │
│                                   │
│ PROGRESO                         │
│ 45% completado                  │
│ Última lectura: Hace 2 horas    │
│ Estimado completar: 12 hrs      │
│                                   │
│ RESUMEN                         │
│ En un pueblo de La Mancha, Don  │
│ Quijote de la Mancha, un        │
│ hidalgo de unos 50 años de edad...│
│                                   │
│ OPCIONES                         │
│ [Continuar lectura]              │
│ [Agregar a carpeta]              │
│ [Marcar como completado]         │
│ [Eliminar]                       │
│ [Compartir]                      │
│                                   │
│ RECOMENDACIONES SIMILARES       │
│ [Portada] [Portada] [Portada]   │
└─────────────────────────────────┘
```

---

### 7️⃣ PANTALLA AGREGAR LIBRO - "Importar PDF/EPUB"

**Flujo:**

```
1. SELECCIONAR ARCHIVO
   ┌─────────────────────────────┐
   │ 📂 Seleccionar archivo      │
   │ • Desde galería             │
   │ • Desde almacenamiento      │
   │ • Desde URL                 │
   └─────────────────────────────┘

2. PROCESANDO
   ┌─────────────────────────────┐
   │ ⏳ Procesando PDF...        │
   │ [████░░░░░░░░░░] 45%        │
   │ Extrayendo texto...         │
   └─────────────────────────────┘

3. VISTA PREVIA & EDICIÓN
   ┌─────────────────────────────┐
   │ 📖 Portada (Auto-detectada) │
   │ [Imagen preview]            │
   │                             │
   │ Título: El Quijote          │
   │ Autor: Miguel de Cervantes  │
   │ Idioma: Español (Auto)      │
   │ Páginas: 1072               │
   │                             │
   │ [Cambiar portada]           │
   │ [Editar detalles]           │
   │                             │
   │ [ Importar ] [ Cancelar ]   │
   └─────────────────────────────┘
```

---

## 🎬 Funcionalidades Detalladas

### Funcionalidad 1: Sistema de Recordatorios Inteligentes

**Características:**
- Recordatorio diario a hora configurable
- "Te hemos echado de menos, abre tu último libro"
- No molestar: Horarios definidos
- Recordatorio post-pausa: "¿Quieres continuar en El Quijote?"
- Gamificación: "Solo 15 min para completar tu racha"
- Notificaciones push con preview del libro

**Lógica:**
```
Si usuario no abre app en 24h:
  - Notificación 1: Amigable (7 AM)
  - Notificación 2: Más directa (12 PM)
  - Notificación 3: Con incentivo (7 PM)

Si usuario pausa libro:
  - Si pausa > 10 min: Sugerir continuar
  - Si pausa > 1h: Notificación con resumen último capítulo

Si usuario completa un libro:
  - Felicitar
  - Sugerir siguiente libro
```

---

### Funcionalidad 2: Sistema de Logros y Gamificación

**Logros desbloqueables:**

1. **Principiante**
   - 🎯 Primer Capítulo: Leer primer capítulo
   - 📖 Primer Libro: Completar primer libro
   - ⏱️ Primeras Horas: 5 horas de lectura total

2. **Intermedio**
   - 🔥 Racha de 7 Días: Leer 7 días consecutivos
   - 📚 Lector Dedicado: 20 horas de lectura
   - 🎯 Coleccionista: 5 libros importados

3. **Avanzado**
   - 🏆 Maratón: 50 horas de lectura
   - 📖 Bibliógrafo: 10 libros completados
   - 🔥 Racha de 30 Días: 30 días consecutivos
   - 🌍 Poliglota: Leer en 3 idiomas diferentes

4. **Secretos**
   - 🌙 Lector Nocturno: Leer después de las 22:00 (10 sesiones)
   - ⚡ Speedreader: Escuchar a 1.75x o más (5 sesiones)
   - 🎵 Amante de la música: Usar YouTube music en 10 sesiones

**Badges visuales:**
- Mostradas en perfil (si existe)
- Animación al desbloquear
- Share button: "Desbloqueé [Badge] en AudioBook Reader Pro"

---

### Funcionalidad 3: Búsqueda Inteligente dentro de libros

**Features:**
- Búsqueda por palabra clave
- Destaca todas las coincidencias
- Navega entre resultados (Anterior/Siguiente)
- Muestra contexto (línea antes y después)
- Historial de búsquedas
- Búsqueda por capitulo/sección

**Interfaz:**
```
[🔍 Buscar en "El Quijote"]
Escribir: "molino"
Resultados: 23 coincidencias

[1/23] Línea 456
"...divisó unos gigantes, que aunque
al acercarse vió que eran molinos
de viento, pero no..." 

[◀ Anterior] [Siguiente ▶]
```

---

### Funcionalidad 4: Protección Ocular Avanzada

**Modos disponibles:**

1. **Night Mode**
   - Fondo oscuro absoluto (#0F1117)
   - Texto blanco con bajo brillo
   - Reduce emit de azul 30%
   - Ajustable: 0-100%

2. **Sepia Mode**
   - Fondo calidez vintage
   - Simula papel antiguo
   - Reduce fatiga ocular máxima
   - Temperatura: 2700K-3500K

3. **High Contrast Mode**
   - Para baja visión
   - Borde blanco alrededor del texto
   - Espaciado aumentado
   - Fuente sans-serif aumentada

4. **Custom Mode**
   - Define tu propio color de fondo
   - Color de texto
   - Opacidad filtro azul
   - Brillo específico

**Activación:**
- Manual desde opciones
- Automática por hora (atardecer a salida sol)
- Por geolocalización
- Integración con night shift del sistema

---

### Funcionalidad 5: Integración YouTube para Música Ambiental

**Flujo:**

1. **Búsqueda automática**
   - Abre iframe YouTube embebido
   - Busca: "[Título Libro] reading music"
   - Sugiere: "Classical music for reading", "Piano instrumentals"

2. **Reproductor dual**
   ```
   Top: Aplicación AudioBook
   Bottom (50% pantalla): YouTube player
   
   Control:
   - Libro: Play/Pause independiente
   - Música: Play/Pause/Volumen independientes
   ```

3. **Gestión de playlists**
   - Guardar playlist como favorita
   - Asignar a libro específico (se carga automáticamente)
   - Historial de playlists usadas
   - Recomendaciones por género

4. **Controles**
   - Volumen música vs lectura (mixer)
   - Fade: Música se reduce cuando empieza lectura
   - Loop playlist automático
   - Cambiar calidad de streaming

---

### Funcionalidad 6: Sincronización y Backup

**Cloud Sync:**
- Sincroniza progreso en tiempo real
- Sincroniza entre dispositivos
- Encryption end-to-end (opcional)
- Backup automático diario

**Datos sincronizados:**
- Posición en cada libro
- Voces y configuración personal
- Logros desbloqueados
- Carpetas y organizaciones
- Historial de lectura

**Opciones privacidad:**
- Opción de desactivar sync
- Borrado de datos bajo demanda
- No compartir datos con terceros
- GDPR compliant

---

### Funcionalidad 7: Estadísticas Detalladas

**Métricas:**

1. **Tiempo**
   - Total acumulado
   - Por período (día/semana/mes/año)
   - Promedio diario
   - Libro más leído

2. **Lectura**
   - Libros completados
   - Libros en progreso
   - Páginas promedio/sesión
   - Estimación de tiempo restante por libro

3. **Racha**
   - Días consecutivos
   - Mejor racha histórica
   - Sesiones este mes
   - Próximo hito

4. **Preferencias**
   - Voces más usadas
   - Idiomas más leídos
   - Velocidad promedio
   - Hora del día más activa

**Exportación:**
- CSV con datos históricos
- Gráfico bonito para compartir
- PDF con resumen mensual

---

### Funcionalidad 8: Gestos y Atajos

**Pantalla de reproducción (Full screen):**

| Gesto | Acción |
|-------|--------|
| Tap central | Play/Pause |
| Tap superior | Abrir opciones |
| Tap inferior | Cerrar opciones |
| Deslizar izq/der | Capítulo anterior/siguiente |
| Deslizar arriba | Aumentar brillo |
| Deslizar abajo | Disminuir brillo |
| Dos taps | Pantalla completa |
| Hold 2s | Mostrar menú contextual |
| Shake | Aleatorio capítulo |

**Atajos globales:**
- Presionar volumen + durante lectura = Siguiente capítulo
- Presionar volumen - durante lectura = Capítulo anterior
- Acceso rápido a voice assistant: "Reproducir [Nombre libro]"

---

### Funcionalidad 9: Exportación y Compartir

**Qué se puede compartir:**
- Link del libro (si existe en línea)
- Screenshot de progreso
- Logro desbloqueado
- Estadísticas del mes
- Recomendación personalizada

**Formatos:**
- Imagen estilo "Achievement" para redes
- Link con referral (bonus si amigo se descarga)
- PDF con resumen del libro
- Nota de texto de favoritos

---

### Funcionalidad 10: Modos Especiales

**1. Modo Concentración**
- Desactiva notificaciones
- Desactiva vibraciones
- Oculta hora (solo progreso visible)
- Cierra acceso a otras apps
- Widget minimalista

**2. Modo Académico**
- Resaltador de texto
- Notas marginales
- Organizador de conceptos
- Diccionario integrado
- Exporta notas a PDF

**3. Modo Viaje**
- Descargar libro para lectura offline
- Optimización de batería
- Desconecta internet
- Sincronización al llegar

**4. Modo Accesibilidad**
- TalkBack support
- Voice control completo
- Contraste mejorado
- Fuentes grandes
- Espaciado aumentado

---

## 👥 Flujos de Usuario

### Flujo 1: Nuevo Usuario

```
1. Descarga app
2. Onboarding (3 pantallas):
   - "Lee mientras trabajas"
   - "Mantén la concentración"
   - "Logra tus objetivos"
3. Permiso de almacenamiento
4. Permiso de notificaciones
5. Seleccionar idioma de lectura
6. Seleccionar voz (con preview)
7. Home pantalla
8. Importar primer libro
9. Seleccionar voz para libro específico
10. Pantalla de lectura lista
```

### Flujo 2: Importar Libro

```
1. Tap + en Home o "Agregar" en biblioteca
2. Seleccionar archivo (PDF/EPUB)
3. Extrae metadatos automáticamente
4. Usuario confirma/edita título, autor
5. Selecciona idioma
6. Selecciona voz (o usa predeterminada)
7. Importa y va a vista de detalles
8. Opción: Comenzar ahora
```

### Flujo 3: Sesión de Lectura

```
1. Home → Continuar leyendo
2. Abre pantalla reproductor
3. Usuario ajusta voces, velocidad, etc.
4. Presiona play
5. Entra en modo inmersivo full screen
6. Usuario puede:
   - Cambiar velocidad
   - Pausar/Reanudar
   - Buscar en texto
   - Abrir música YouTube
7. Pausa (cambio manual o sleep timer)
8. Progreso se guarda automáticamente
9. Notificación: "¿Quieres continuar?"
10. Usuario sale
```

### Flujo 4: Desbloquear Logro

```
1. Usuario completa sesión de 5 horas
2. Sistema detecta logro
3. Notificación emergente con animación
4. "¡Desbloqueaste: Primeras Horas! 🎉"
5. Opción para compartir
6. Aparece en sección de logros
```

---

## 📱 Prompt para Stitch AI

Copia y pega este prompt en Stitch AI para generar las pantallas:

```
## AUDIOBOOK READER PRO - Especificación Completa para Stitch AI

### Contexto General
Estoy creando una aplicación de lectura de libros digitales en voz alta llamada **AudioBook Reader Pro**. 
Necesito un diseño visual completo y profesional de todas las pantallas utilizando:

**Estilo de Diseño:** Glassmorphism minimalista con dark mode
**Paleta de colores:**
- Fondo base: #0F1117 (Almost Black)
- Glassmorphic: rgba(255, 255, 255, 0.10) con blur 10px y border rgba(255, 255, 255, 0.20)
- Primary accent: #7C3AED (Purple)
- Secondary accent: #06B6D4 (Cyan)
- Success: #10B981
- Text primary: #F8FAFC
- Text secondary: #CBD5E1
- Border radius: 16px

**Tipografía:** Inter para todo, JetBrains Mono para datos
**Iconografía:** Phosphor Icons Bold (24px)
**Espaciado:** Sistema de 4px grid

### Pantallas a Diseñar

#### 1. HOME - Continuar Leyendo
- Status bar translucente
- Greeting dinámico (Buenos días/tardes/noches, [Nombre])
- Tarjeta prominente "Continuar leyendo" con glassmorphism
  - Portada libro actual
  - Capítulo y % completado
  - Botón gradient "Retomar lectura"
- Sección "Últimos libros" con scroll horizontal
  - Cards de libros con portada y barra de progreso
- Widget "Logros del mes"
  - Sessions counter
  - Horas totales
  - Libros en progreso
  - Link "Ver estadísticas completas"
- FAB con gradient para "Agregar libro"
- Notificación flotante si hay recordatorio pendiente

Estado activo: Mostrar usuario está en pantalla reproductor con indicador visual subtle

#### 2. BIBLIOTECA - Todos mis Libros
- Barra de búsqueda glassmorphic con placeholder "Buscar en biblioteca"
- Botones filtro y toggle vista Grid/List
- Tres secciones colapsables:
  - "LEYENDO AHORA" (Cards grid 2 columnas)
    - Portada
    - Título y autor
    - Barra de progreso con %
    - Última lectura (hace X tiempo)
  - "COMPLETADOS" (Vista lista)
    - Checkmark icon
    - Fecha de completado
  - "POR LEER"
- Opciones contextuales al hold: Detalles, Mover a carpeta, Eliminar
- Opción crear carpetas personalizadas

#### 3. REPRODUCTOR - Pantalla Reposo (Antes de reproducir)
- Header: Botón atrás + menú opciones (⋯)
- Portada ampliada y centered (400x300px)
- Información del libro:
  - Título grande (32px semibold)
  - Autor (16px regular)
  - "Cap. X | XX% completado"
  - "XX/XXX páginas | ~6h 30m restante" (monospace)
- Barra de progreso con color gradient
- Texto "45 min para siguiente hito"
- Controles de reproducción:
  - [⏮] [▶ Play] [⏭] (Buttons 48px)
  - Texto debajo: "Reproducir"
- Sugerencia música ambiental:
  - 🎵 "Música ambiental"
  - Card con sugerencia playlist
  - Botón abrir YouTube

#### 4. REPRODUCTOR - Pantalla Reproduciendo (Full Screen Inmersivo)
- Minimal top bar (apenas visible):
  - Botón home (izq)
  - Controles visuales rápidos (derecha): ☀️ (Brillo) ☿️ (Eye Care) ⊙ (Tema)
- Contenido central:
  - Portada pequeña (arriba)
  - Texto "📄 Capítulo X: [Título]"
  - Nombre de voz actual: "María (Español) | 1.25x"
  - Gran área de texto scrollable
    - Texto seleccionable pero no copiable
    - Línea actual con highlight subtle
    - Párrafos con espaciado generoso
    - Fuente legible (Interóptima 18-20px)
- Controles inferiores:
  - Play/Pause button (64px)
  - Timeline con timestamps
  - Music player embebido: "🎵 Clair de Lune - Debussy"

#### 5. REPRODUCTOR - Menú de Opciones (Overlay lateral)
Menú deslizable desde derecha cuando en pausa:
- 🔊 Voz & Idioma (con submenu de voces)
- ⚡ Velocidad (Slider 0.5x - 2.0x)
- 🎨 Tema Visual (Night / Sepia / High Contrast / Custom)
- 💤 Sleep Timer (5-60 min + "al final del capítulo")
- 🔎 Buscar en Texto (Input con resultados)
- 📍 Ir a Página (Input número)
- 🔕 Notificaciones (Toggle + submenu)
- ℹ️ Detalles del Libro (Link a pantalla info)

#### 6. REPRODUCTOR - Modo Eye Care
Mostrar diferentes variantes:
- Night Mode: Fondo oscuro, texto blanco, sin azul
- Sepia Mode: Fondo calidez, texto marrón
- High Contrast: Bordes blancos alrededor texto, espaciado máximo
- Custom: Ejemplo con fondo personalizado

#### 7. CONFIGURACIÓN
Pantalla settings con secciones:
- 🎙️ VOZ & LECTURA
  - Dropdown voces disponibles (con preview button)
  - Dropdown idioma
  - Slider velocidad predeterminada
  - Toggle "Pausa entre párrafos"
- 🎨 VISUALIZACIÓN
  - Toggle tema claro/oscuro/sepia
  - Toggle eye care predeterminado
  - Slider tamaño fuente
  - Dropdown tipo fuente
- 🔔 NOTIFICACIONES
  - Toggle recordatorio diario
  - Time picker hora recordatorio
  - Dropdown frecuencia
- 📊 DATOS
  - Toggle cloud sync
  - Último sync: timestamp
  - Button backup manual
- ℹ️ SOBRE
  - Versión app
  - Copyright
  - Links: Contacto, Privacy, Términos

#### 8. ESTADÍSTICAS
Pantalla con:
- Tabs: Semana / Mes / Año
- Card "TIEMPO DE LECTURA"
  - Número grande (horas)
  - Texto "Promedio: Xh XXmin/día"
  - Gráfico barras (7 días o 30 días)
- Card "LIBROS"
  - 3 números grandes: Completados / En progreso / Por leer
  - Donut chart mostrando distribución
- Card "LOGROS DESBLOQUEADOS"
  - Grid de badges (4 columnas)
  - Mostrar 4-5 logros actuales, resto oculto
  - Scroll para ver más
  - Logros NO desbloqueados en gris
- Card "RACHA ACTUAL"
  - Número grande (días)
  - Texto "Próximo hito: 30 días"
  - Progress bar animado

#### 9. DETALLES DEL LIBRO
- Header: Atrás + Opciones
- Portada ampliada (full width, 300px height)
- Información:
  - Título (grande)
  - Autor
  - "📅 Año | 📄 Páginas | 📖 Capítulos"
  - Rating stars (si existe)
- Barra progreso: "45% completado"
- "Última lectura: Hace 2 horas"
- "Estimado completar: 12 hrs"
- Resumen texto (primeros párrafos)
- Botones:
  - Primary: "Continuar lectura"
  - Secondary: "Agregar a carpeta"
  - Ghost: "Marcar como completado", "Eliminar", "Compartir"
- Sección baja: "RECOMENDACIONES SIMILARES"
  - 3 portadas libros recomendados

#### 10. AGREGAR LIBRO
3 estados:
A) Selección archivo:
  - Botones grandes:
    - 📂 Desde galería
    - 📁 Desde almacenamiento
    - 🔗 Desde URL
B) Procesando:
  - Spinner animado
  - Progress bar
  - Texto "Extrayendo texto..."
C) Vista previa:
  - Preview portada (auto-detectada)
  - Input editable: Título
  - Input editable: Autor
  - Dropdown: Idioma (auto-detectado)
  - Display: Páginas
  - Button: "Cambiar portada"
  - Buttons: "Importar" (gradient) | "Cancelar" (ghost)

#### 11. ONBOARDING (3 Pantallas)
Pantalla 1:
- Grande illustration (estilo minimalista)
- Título: "Lee mientras trabajas"
- Descripción: "Convierte tus PDFs y libros en audiolibros profesionales"

Pantalla 2:
- Illustration
- Título: "Mantén la concentración"
- Descripción: "Controles intuitivos y protección visual para lecturas prolongadas"

Pantalla 3:
- Illustration
- Título: "Logra tus objetivos"
- Descripción: "Gamificación y estadísticas que te mantienen motivado"
- Button grande: "Comenzar" (gradient)

### Instrucciones de Diseño

1. **Estética Glassmorphism:**
   - Todos los cards deben tener backdrop blur
   - Bordes sutiles con opacity
   - Sombras suaves (0 8px 32px rgba(0,0,0,0.1))
   - Nunca borde sólido fuerte, siempre frosted glass

2. **Animaciones:**
   - Transiciones smooth entre pantallas (300ms)
   - Progress bars animadas
   - Botones con hover effect (20% opacity change)
   - Play/Pause button con pulse animation

3. **Contraste y Legibilidad:**
   - Texto siempre con suficiente contraste
   - Shadow bajo el texto si está sobre imágenes
   - Iconos siempre 24px
   - Espaciado coherente (4px grid)

4. **Responsive:**
   - Optimizado para móvil 360-480px ancho
   - No hacer diseño "desktop", mobile-first
   - Buttons mínimo 44px para tocar
   - Safe area respetados (notch, bottom bar)

5. **Cada pantalla:**
   - Mostrar estado actual (ej: "Reproduciendo" si está en reproductor)
   - Mostrar variantes si aplica (ej: diferentes Eye Care modes)
   - Incluir ejemplo de contenido real

### Entregables

Por favor genera:

1. **Wireframe** de estructura general (navegación tab bar)
2. **11 pantallas principales** (como se describe arriba)
3. **Componentes reutilizables:**
   - Book card (grid view)
   - Book card (list view)
   - Glass card
   - Button (primary, secondary, ghost)
   - Slider
   - Progress bar (con gradient)
   - Achievement badge
4. **Design system document** con:
   - Paleta de colores con códigos
   - Tipografía y estilos
   - Spacing guidelines
   - Component states (hover, active, disabled)

### Tone & Feel
- Moderno pero accesible
- Minimalista pero completo
- Motivador pero no invasivo
- Professional pero amigable
- Oscuro pero claro

¡Gracias! Envía me una interfaz que inspire a la gente a leer más.
```

---

## 🏗️ Arquitectura Técnica (Flutter)

### Estructura de carpetas recomendada:

```
audiobook_reader/
├── lib/
│   ├── main.dart
│   ├── screens/
│   │   ├── home_screen.dart
│   │   ├── library_screen.dart
│   │   ├── player_screen.dart
│   │   ├── settings_screen.dart
│   │   ├── statistics_screen.dart
│   │   └── book_details_screen.dart
│   ├── widgets/
│   │   ├── glass_card.dart
│   │   ├── book_card.dart
│   │   ├── custom_button.dart
│   │   ├── progress_bar.dart
│   │   └── achievement_badge.dart
│   ├── services/
│   │   ├── tts_service.dart
│   │   ├── file_picker_service.dart
│   │   ├── pdf_service.dart
│   │   ├── epub_service.dart
│   │   ├── notification_service.dart
│   │   └── sync_service.dart
│   ├── models/
│   │   ├── book.dart
│   │   ├── audio_settings.dart
│   │   ├── achievement.dart
│   │   └── statistics.dart
│   ├── providers/
│   │   ├── book_provider.dart
│   │   ├── player_provider.dart
│   │   ├── settings_provider.dart
│   │   └── statistics_provider.dart
│   ├── theme/
│   │   ├── colors.dart
│   │   ├── typography.dart
│   │   └── theme.dart
│   └── utils/
│       ├── constants.dart
│       └── extensions.dart
└── pubspec.yaml
```

### Dependencias clave:

```yaml
dependencies:
  flutter_tts: ^0.14.0
  file_picker: ^5.3.0
  pdf: ^3.8.0
  epub: ^5.0.0
  workmanager: ^0.4.1
  shared_preferences: ^2.1.0
  permission_handler: ^11.4.2
  provider: ^6.0.0
  http: ^1.1.0
  youtube_player_flutter: ^8.1.0
  fl_chart: ^0.63.0
  uuid: ^4.0.0
  connectivity_plus: ^5.0.0
  local_auth: ^2.1.0
```

---

## 📊 Plan de Desarrollo por Fases

### Fase 1: MVP (Semanas 1-2)
- ✅ Home screen básica
- ✅ Importar PDF
- ✅ Reproductor funcional
- ✅ TTS básico
- ✅ Almacenamiento local

### Fase 2: Características Core (Semanas 3-4)
- ✅ Biblioteca completa
- ✅ Configuración de voces
- ✅ Progreso persistente
- ✅ Recordatorios
- ✅ Eye care modes

### Fase 3: Gamificación y Social (Semanas 5-6)
- ✅ Sistema de logros
- ✅ Estadísticas
- ✅ Cloud sync
- ✅ Compartir logros

### Fase 4: Integración Multimedia (Semana 7)
- ✅ YouTube embebido
- ✅ Playlist management
- ✅ Mixer de volumen

### Fase 5: Pulido y Lanzamiento (Semana 8)
- ✅ Testing completo
- ✅ Optimización performance
- ✅ Publicación Play Store

---

## 🔒 Consideraciones de Privacidad y GDPR

- Lectura sin cuenta obligatoria (datos locales)
- Opción de sincronización encriptada
- Borrado de datos bajo demanda
- Sin tracking de usuario sin consentimiento
- Política de privacidad clara
- Cumplimiento GDPR art. 7, 17, 20

---

## 📈 Estrategia de Monetización

**Freemium model:**
- Versión gratuita: 3 libros, 5 voces básicas
- Premium: Ilimitado, todas voces, cloud sync
- In-app purchase: Voice packs adicionales ($0.99 c/u)
- Subscripción Premium: $4.99/mes

---

## ✅ Checklist de Validación

- [ ] Todas las pantallas diseñadas en Stitch AI
- [ ] Componentes reutilizables definidos
- [ ] Design system documentado
- [ ] Flujos de usuario validados
- [ ] Copy escrito y localizado
- [ ] Transiciones y animaciones especificadas
- [ ] Estados de error/loading definidos
- [ ] Accessibility checklist completado

---

## 📞 Contacto y Soporte

Para preguntas sobre esta especificación:
- Email: support@audiobookreader.app
- Roadmap: [Roadmap público]
- Beta testing: [Link de participación]

---

**Versión:** 1.0
**Última actualización:** Mayo 2026
**Estado:** Listo para diseño en Stitch AI
