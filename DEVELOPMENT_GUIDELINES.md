# Development Guidelines

1. Kotlin is the only application language; use Jetpack Compose for native UI.
2. Do not introduce Flutter, React Native, WebView, HTML, CSS, or JavaScript.
3. Keep feature UI under `feature/<name>/presentation/`.
4. Add ViewModels and immutable UiState only when a feature owns meaningful state or asynchronous work.
5. Put business rules in domain use cases, never in composables or Activities.
6. Declare repository interfaces in domain and implement them in data.
7. Keep Android framework APIs behind platform/data adapters.
8. Use StateFlow and lifecycle-aware collection for observable screen state.
9. Use coroutines and injected dispatchers; never block the main thread.
10. Use Room for structured records and DataStore for lightweight preferences.
11. Use Hilt constructor injection and explicit interface bindings.
12. Keep navigation limited to route registration and navigation events.
13. Handle permission rationale, grant, denial, and revocation states.
14. Add unit, data, Compose UI, and instrumentation tests for critical behavior.
15. Never claim a build or platform capability works unless it was actually tested.
16. Extract Gradle modules only when API boundaries and independent build/test value are clear.
