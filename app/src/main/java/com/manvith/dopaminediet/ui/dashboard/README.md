# Dashboard UI

This directory contains the shared UI specifications and Compose presentation code for the Dashboard feature.

## Responsibility

- Define how the Dashboard screen is presented to users.
- Document screen structure, content hierarchy, visual states, and interactions.
- Keep reusable, dashboard-specific presentation elements close to the Dashboard feature.
- Use shared components from the app-level UI component library when appropriate.

## Scope

The Dashboard UI describes what users see and how they interact with the Dashboard. Feature behaviour and business rules belong in the corresponding feature/domain documentation and implementation.

## Implementation

Dashboard-specific Jetpack Compose screens, UI state, and presentation components should be organised under the Dashboard feature's presentation package. This folder is reserved for Dashboard UI documentation and supporting UI organisation; it does not replace the feature package.
