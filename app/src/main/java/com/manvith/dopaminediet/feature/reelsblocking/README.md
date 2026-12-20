# Reels Blocking

Owns the user-facing reels restriction feature.

Planned files:
- `ReelsBlockingScreen.kt` — Compose screen.
- `ReelsBlockingViewModel.kt` — screen state and settings actions.
- `ReelsBlockingUiState.kt` — immutable UI state.

Blocking settings and rules belong in the domain layer. Android accessibility enforcement belongs in the platform layer. Reels counting remains separate and must not be changed while implementing reels blocking.
