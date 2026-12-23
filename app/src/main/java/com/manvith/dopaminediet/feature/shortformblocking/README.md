# Short-form Blocking

This feature package groups the two independent short-form blocking controls.

- `ReelsBlockingViewModel.kt` and `ReelsBlockingUiState.kt` own Instagram/Facebook Reels settings.
- `ShortsBlockingViewModel.kt` and `ShortsBlockingUiState.kt` own YouTube Shorts settings.

The two controls retain separate domain settings, repositories, and use cases. Android accessibility enforcement lives in the platform layer.
