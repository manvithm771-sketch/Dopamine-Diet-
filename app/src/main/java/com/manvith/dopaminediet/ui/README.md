# Shared UI

This package contains reusable UI infrastructure shared by multiple features.

## Structure

- `components/`: Reusable Compose components such as buttons, cards, dialogs, fields, and app bars.
- `layout/`: Shared page layouts, scaffolds, spacing conventions, and responsive content containers.

## Architecture rules

- Keep feature-specific screens and their private composables in `feature/<feature>/presentation/`.
- Move a composable here only when it is genuinely reusable across features.
- Keep navigation destinations and NavHost definitions in `core/navigation/`; do not duplicate navigation here.
- Keep app-wide colors, typography, shapes, and Material theme definitions in `core/designsystem/theme/`.
- Keep these packages presentation-only. Do not put repositories, business logic, platform services, or persistence here.
- Prefer stateless composables with explicit parameters and callbacks. Hoist state to the owning screen or ViewModel when appropriate.
- Use Jetpack Compose and Kotlin only.
