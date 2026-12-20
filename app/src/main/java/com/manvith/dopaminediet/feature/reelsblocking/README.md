# Reels Blocking

Owns the user-facing Instagram/Facebook Reels restriction feature.

Planned files:
- `ReelsBlockingScreen.kt` — Compose screen.
- `ReelsBlockingViewModel.kt` — screen state and settings actions.
- `ReelsBlockingUiState.kt` — immutable UI state.

Blocking settings and rules belong in the domain layer. Android accessibility enforcement belongs in the platform layer. Reels Counting and YouTube Shorts Blocking are separate features and must not be changed or coupled while implementing Reels Blocking.
