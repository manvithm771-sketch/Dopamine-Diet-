# Dopamine Diet Architecture

## Architecture decision
Use feature-first Clean Architecture with Kotlin and Jetpack Compose. The current Gradle topology remains one `:app` module, while package boundaries are kept modularization-ready. This is deliberate: extracting every package into a Gradle module before feature APIs stabilize adds build complexity without meaningful benefit. Extract modules later when ownership, API boundaries, or build/test isolation justify it.

## Source layout
```text
com.manvith.dopaminediet/
  MainActivity.kt
  DopamineDietApplication.kt
  core/
    common/                 # Dispatchers, clocks, result primitives
    designsystem/
      theme/                # Color, typography, shapes, app theme
      components/           # Shared reusable Compose components
    navigation/             # Route definitions and NavHost
  feature/
    onboarding/
      presentation/
    dashboard/
      presentation/
    scroll/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    screentime/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    appblocking/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    websiteblocking/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    redirector/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    focus/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    statistics/
      presentation/
      domain/model/
      domain/usecase/
      data/repository/
    settings/
      presentation/
  domain/
    model/                  # Shared business models only
    repository/             # Shared repository contracts only
  data/
    local/                  # Room and DataStore adapters
    repository/             # Implementations of shared contracts
    mapper/
  platform/
    usage/                  # UsageStatsManager integration
    permissions/            # Permission status and settings intents
    background/             # WorkManager / service adapters
    accessibility/          # Only if justified and policy-compliant
    vpn/                    # Website filtering integration, if implemented
  di/                       # Hilt modules and bindings
```

Feature-specific domain/data packages are created only when a feature has actual business rules or persistence. Shared packages are reserved for concepts used across multiple features.

## Dependency direction
- Presentation depends on domain contracts and use cases.
- Domain contains pure Kotlin business models, rules, and repository interfaces.
- Data implements domain repository interfaces.
- Platform adapters encapsulate Android framework APIs.
- DI connects interfaces to implementations.
- Navigation registers destinations; it contains no business logic.

Forbidden dependencies:
- Domain must not import Android, Compose, Room, DataStore, or WorkManager.
- Composables must not directly query system services or databases.
- Features must not reach into another feature's private implementation.
- UI must not call repository implementations directly.

## Presentation convention
A stateful feature may contain:
- `<Feature>Screen.kt`: render state and forward events.
- `<Feature>ViewModel.kt`: coordinate use cases and expose StateFlow.
- `<Feature>UiState.kt`: immutable loading, content, empty, and error state.
- `components/`: feature-private composables.

Do not add empty ViewModels or use cases to static screens. Introduce them when real state or business behavior exists. Collect StateFlow lifecycle-aware in Compose.

## Persistence and background work
- Room: structured records such as focus sessions and blocking schedules.
- DataStore: small preferences and settings.
- Repository contracts belong in domain; implementations belong in data.
- WorkManager is for deferrable background work, not real-time enforcement.

## Android capability boundaries
Usage reporting, app restrictions, website filtering, and redirecting are separate platform capabilities. A Compose screen alone cannot enforce them.
- Usage reporting requires user-granted Usage Access and Android usage APIs.
- App restriction needs a feasible, policy-compliant enforcement mechanism and explicit platform review.
- Website filtering needs a defined network boundary, VPN lifecycle handling, and user consent.
- Background work must comply with Android execution limits.
- Permission denied and revoked states must be handled explicitly.

Do not label a capability as functional until its platform integration is implemented and tested on supported Android versions.

## Testing
- Unit tests: domain rules, use cases, and ViewModels.
- Data tests: Room, DataStore, and mappers.
- Compose UI tests: rendering and interaction.
- Instrumentation tests: permission and Android platform flows.
- Build reports must reflect actual Gradle/device test results.

## Delivery sequence
1. Establish package boundaries, navigation ownership, and DI conventions.
2. Define usage domain models and repository contracts.
3. Implement Usage Access education and permission status.
4. Implement usage data source and Screen Time state.
5. Evaluate app and website enforcement feasibility before implementation.
6. Add focus, scrolling goals, persistence, statistics, and tests incrementally.
