# UI/UX Professional Guidelines

Este documento establece las reglas mandatorias para el diseño y la implementación de la interfaz de usuario en este proyecto. Todos los agentes y desarrolladores deben adherirse a estos principios para garantizar una estética de nivel profesional.

## 1. Dirección Estética (Anti "AI Slop")
*   **Tipografía con Carácter:** Prohibido usar fuentes genéricas como Arial, Roboto o Inter (a menos que se especifique lo contrario). Preferir:
    *   *Headlines:* Space Grotesk, Syne, o Montserrat (Bold).
    *   *Body:* Manrope, Plus Jakarta Sans, o Outfit.
*   **Paleta de Color (60-30-10):** 
    *   60% Color de fondo/neutral.
    *   30% Color secundario/superficies.
    *   10% Color de acento (para CTAs y estados críticos).
*   **Composición:** Evitar la simetría perfecta. Usar espacios negativos (white space) de forma agresiva para reducir la carga cognitiva.

## 2. Lenguaje Visual (Híbrido Material 3 / Fluent 2)
*   **Tonal Elevation:** No usar sombras (`box-shadow`) pesadas. Indicar profundidad mediante cambios sutiles en el tono del color de fondo de la superficie.
*   **Rounded Corners:** Radio estándar de `12px` para contenedores grandes y `8px` para botones/inputs.
*   **8pt Grid System:** Todos los márgenes, paddings y gaps deben ser múltiplos de 8 (8, 16, 24, 32...).

## 3. Experiencia de Usuario (UX) & Micro-interacciones
*   **Feedback Inmediato:** Todo elemento clicable debe tener estados `:hover`, `:active` y `:focus` visualmente distintos.
*   **Loading States:** Usar *Skeleton Screens* en lugar de spinners genéricos para cargas de contenido.
*   **Touch Targets:** Elementos interactivos deben tener un área mínima de `44x44px`.
*   **Error Prevention:** Validaciones en tiempo real (inline) antes de permitir el envío de formularios.

## 4. Accesibilidad (A11y)
*   **Contraste:** Mínimo 4.5:1 para texto normal (WCAG AA).
*   **Semántica:** Uso estricto de etiquetas HTML semánticas (`<main>`, `<nav>`, `<article>`, `<button>`).
*   **ARIA:** Atributos `aria-label` descriptivos en iconos y elementos sin texto.

## 5. Checklist de Verificación para Agentes
Antes de entregar cualquier componente, verifica:
- [ ] ¿El espaciado es múltiplo de 8?
- [ ] ¿Tiene estados hover/active?
- [ ] ¿Pasa el test de contraste?
- [ ] ¿Se adapta a pantallas móviles?
- [ ] ¿Usa las variables de la paleta definida?
