# Reels Counter

The Reels Counter feature provides a local, per-platform estimate of short-form-feed scroll interactions for Instagram, YouTube and Facebook.

## Architecture

- `ui/reelscounter/`: Compose screen and user interactions.
- `feature/reelscounter/`: ViewModel and immutable UI state.
- `domain/reelscounter/`: platform model, count summary, repository contract and use cases.
- `data/reelscounter/`: Preferences DataStore implementation for daily counts.
- `platform/reelscounter/`: Android AccessibilityService event integration.

The platform service only handles `TYPE_VIEW_SCROLLED` events from the three allowlisted package names. A dedicated, unit-tested throttler applies independent per-platform throttling and duplicate-event suppression before recording an interaction asynchronously. Counts are written to Preferences DataStore and exposed as live today and rolling seven-day summaries. It does not request access to the accessibility node tree or read/store visible text, labels, or video content.

## Accuracy boundary

An Android scroll event cannot establish that a Reel or Short was actually displayed or watched. The same event may come from a normal feed, comments, search results, or another scrollable surface inside the supported app. Therefore the displayed value is an **estimated feed-interaction count**, not a verified video-view count.

A genuinely accurate video counter requires app-specific, version-tested signals that reliably distinguish the short-video player from other screens. Those signals are not yet implemented or validated. Do not present the current estimate as an exact Reel/Short count.

## Automated coverage\n\n`ScrollEventThrottlerTest` covers first events, independent platform throttling, duplicate callbacks, minimum interval handling, and reset behaviour. The Android CI workflow runs unit tests before building the debug APK.\n\n## Validation required

Before claiming production readiness, test on physical devices and supported app versions:

1. Confirm permission enable/disable and service restart behavior.
2. Compare counts against manually observed feed navigation in each supported app.
3. Verify normal feed, comments, search, profile and other scrollable screens to quantify false positives.
4. Verify fast swipes, slow swipes, app switching, backgrounding and process recreation.
5. Check daily rollover, reset behavior, persistence and battery impact.

The current implementation is a privacy-minimal baseline and is not yet validated as a production-grade Reel/Short detector.
