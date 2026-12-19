# Development Guidelines

1. Kotlin is the only application language. Use Jetpack Compose for native UI.
2. Do not introduce Flutter, React Native, WebView, HTML, CSS, or JavaScript.
3. Keep composables focused on rendering and UI events. Move state and business rules into ViewModels/use cases.
4. Represent screen state with immutable UI-state models and expose observable state with StateFlow.
5. Use coroutines for asynchronous work; never block the main thread.
6. Keep Android framework dependencies out of domain models and repository contracts.
7. Use Hilt for dependency injection; avoid service locators and global mutable state.
8. Use Room for structured records and DataStore for lightweight preferences when required.
9. Explain sensitive Android permissions in context and provide graceful denied-permission states.
10. Add unit tests for domain logic and ViewModels, and instrumentation tests for critical journeys.
11. Never claim a build or runtime test passed unless it was actually executed on an Android toolchain/device.
12. Keep each feature's screen, state, ViewModel, and reusable components in its own feature package.
