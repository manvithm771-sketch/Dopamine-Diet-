# Architecture

## Architectural style
Screen-Time uses a single Android application module with feature-oriented packages. The app is written in Kotlin and uses Jetpack Compose for native UI.

## Package boundaries
- **core** — app-wide navigation, design system, shared UI components, and common utilities.
- **feature** — onboarding, dashboard, screen time, app blocking, website blocking, redirector, focus, statistics, and settings.
- **domain** — platform-independent models and repository contracts.
- **data** — repository implementations and local persistence adapters.
- **platform** — Android-specific permission and system integration boundaries.
- **di** — Hilt dependency-injection configuration.

## Dependency direction
Presentation depends on domain contracts. Data implements domain repository interfaces. Platform-specific code stays behind narrow interfaces. Domain must not depend on Compose or Android framework classes.

## Feature growth pattern
As a feature grows, keep its implementation together:
```
feature/<feature>/
  presentation/
    <Feature>Screen.kt
    <Feature>ViewModel.kt
    <Feature>UiState.kt
    components/
  domain/model/
  domain/usecase/
  data/repository/
```
Do not add empty abstractions prematurely. Add ViewModels, use cases, DAOs, and services when real behavior is introduced.

## Android capability boundary
Usage access, app restriction, accessibility, VPN-based website filtering, and background execution are distinct Android capabilities. Each needs separate feasibility, permission, lifecycle, and policy review. A Compose screen alone cannot enforce them.
