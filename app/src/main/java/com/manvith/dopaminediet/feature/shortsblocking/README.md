# Shorts Blocking

Owns the YouTube Shorts restriction feature.

Planned files:
- `ShortsBlockingScreen.kt` — Compose screen.
- `ShortsBlockingViewModel.kt` — screen state and settings actions.
- `ShortsBlockingUiState.kt` — immutable UI state.

Shorts Blocking has its own domain settings, repository, use cases, and Android enforcement. It is independent of Reels Blocking and Reels Counting.
