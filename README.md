# Dopamine Diet

A fully native Android digital-wellbeing and screen-time management application built with Kotlin and Jetpack Compose.

## Technology constraints
- Kotlin for all application and build logic.
- Jetpack Compose and Material 3 for native UI.
- Android SDK APIs for platform capabilities.
- No Flutter, React Native, WebView, HTML, CSS, or JavaScript.

## Application identity
- Display name: Dopamine Diet
- Android namespace: `com.manvith.dopaminediet`
- Application ID: `com.manvith.dopaminediet`

## Architecture
The project uses a single Android application module with feature-oriented packages and clear boundaries between presentation, domain, data, and platform integrations. See [ARCHITECTURE.md](ARCHITECTURE.md) and [DEVELOPMENT_GUIDELINES.md](DEVELOPMENT_GUIDELINES.md).

## Project status
The foundation includes native Compose navigation, feature screens, Hilt dependency injection, and the first Usage Access integration for today's app usage. The user must grant Usage Access in Android Settings. App blocking, website filtering, redirect behavior, focus sessions, and persistent goals are not yet implemented.

## Build
Open the project in a current stable Android Studio release and sync Gradle. Build and device verification must be recorded only after the corresponding Gradle and runtime checks have actually completed.
