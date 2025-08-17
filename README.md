# BiteMap

BiteMap is a simple Android app that shows list restaurants with the ability to mark them as
favorites.

### Architecture & Design Patterns

- Based on these recommendations for Android
  architecture: https://developer.android.com/topic/architecture/recommendations
- MVVM (Model-View-ViewModel):
  - `ViewModel` manages UI state and business logic.
  - `UI Screens` observes state and renders accordingly.
  - Data layer contains `Repositories` that abstracts data sources (local/remote).
- Repository Pattern:
  - Provides a clean API for fetching and caching restaurants results and its favorite
    state, abstracting data source details.
- Dependency Injection:
  - Hilt modules provide dependencies, making the codebase modular and testable.
- Unidirectional Data Flow:
  - UI observes immutable state from the ViewModel, ensuring predictable rendering.

### Tech stack

- Kotlin: Main programming language for modern, concise, and safe Android development.
- Android Jetpack Compose: For building declarative, reactive UIs.
- Hilt: Dependency injection for modular and testable code.
- Retrofit: For network abstraction (even though the API is simulated/mocked).
- Coil: For efficient image loading in Compose.
- Gson: For JSON parsing.
- Gradle: Build system.

### Decisions and Assumptions

- One objective is to always show restaurants to the user and as fast as possible.
- Another important objective is to make the app reactive, so the UI is updated as soon as
  the data is available.
- Assumed that API response objects and its params are not nullable.

## Improvements & Next Steps

- Modularize the app into separate modules per feature with some common modules.
- Add UI tests.
