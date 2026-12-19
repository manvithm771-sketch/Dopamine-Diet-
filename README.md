# Screen-Time

A fully native Android screen-time management application built with Kotlin and Jetpack Compose.

## Technology constraints

- Kotlin for all application and build logic.
- Jetpack Compose and Material 3 for native UI.
- Android SDK APIs for platform capabilities.
- No Flutter, React Native, WebView, HTML, CSS, or JavaScript.

## Architecture

The project uses a single Android application module with feature-oriented packages and clear boundaries between presentation, domain, data, and platform integrations. See [ARCHITECTURE.md](ARCHITECTURE.md) and [DEVELOPMENT_GUIDELINES.md](DEVELOPMENT_GUIDELINES.md).

## Project status

Phase 1 establishes the project structure, build configuration, app entry point, navigation shell, design system, and feature placeholders. Screen-time monitoring, app restrictions, website filtering, and redirect behavior are intentionally not implemented in this foundation phase.

## Build

Open the project in a current stable Android Studio release and sync Gradle. The Android Gradle wrapper scripts and wrapper JAR should be generated/verified with the installed Gradle distribution if they are not present in this repository yet.
