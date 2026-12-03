# ShareKind

ShareKind is a small OLIO-inspired community sharing app for Android, built with Kotlin and Jetpack Compose Material 3. It supports SDG 12 (Responsible Consumption and Production) and SDG 2 (Zero Hunger) by helping neighbours share food and useful household items.

## What works

- Browse seeded local listings, search them, and filter by category.
- Claim an available item. The listing updates immediately and the session impact summary counts claimed items, estimated meal portions, and estimated waste prevented.
- Create a listing with a title, description, category, pickup/storage note, and neighbourhood.
- Generate a listing draft from rough text notes, or request practical recipe/reuse ideas from an item detail page.
- Run all listing and AI-helper features without an account, database, or API key. The mock AI assistant is used by default.

All data is in memory. Listings and impact totals reset when the app process ends; this project intentionally has no Room, Firestore, or other persistence layer.

## Open in Android Studio

1. Install Android Studio with Android SDK Platform 35 and a JDK 17 runtime.
2. Open this project folder in Android Studio and allow Gradle sync to finish.
3. Run the `app` configuration on an emulator or Android device running Android 8.0 (API 26) or newer.

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and Compose Material 3. An Android SDK or Gradle installation is not needed to browse the source, but is needed to build and run the app.

### Optional Gemini assistant

Without configuration, the app uses `MockAiAssistRepository` and the AI actions work locally with deterministic examples.

To opt into the Gemini service for local development:

1. Create a `local.properties` file in the project root (it is git-ignored).
2. Add `GEMINI_API_KEY=your-key` to that file.
3. Sync Gradle and run the app.

Gradle exposes that value through `BuildConfig.GEMINI_API_KEY`; `AppContainer` selects the Gemini-backed repository only when the key is non-empty. Do not commit `local.properties`. Because a key embedded in a client app can be extracted from its APK, this option is suitable only for local prototyping; use a trusted backend to protect credentials in a production app.

## Architecture

```text
app/src/main/java/org/communityshare/
├── data/       In-memory listings implementation and mock/Gemini AI adapters
├── di/         Manual AppContainer dependency wiring
├── domain/     ShareItem, category/status/impact models, repository contract
├── ui/         Compose screens, reusable components, and Material 3 theme
└── viewmodel/  StateFlow UI state and user actions
```

The UI observes immutable `UiState` values from ViewModels and reports user actions back to them. `InMemoryListingsRepository` owns the listing `StateFlow`; its add and claim operations update the same list observed by the feed and item detail. The impact summary is derived from claimed items in that live list, so no separate database or counter can drift out of sync.

AI behavior is behind `AiAssistRepository`. The local mock is the default, while `GeminiAiAssistRepository` delegates text generation to `GeminiService`. Both satisfy the same draft and idea-generation contract.

## Replacing in-memory storage later

Implement `ListingsRepository` with a Room DAO or a Firestore data source, then bind that implementation in `AppContainer`. Keep the existing ViewModels and Compose screens consuming the repository contract; replace `StateFlow` sources with flows from the chosen persistence layer and map persisted records to the domain models. For multi-device claims, make the claim operation atomic in the backing store and handle conflicts in the UI. The current impact summary is derived from claims; persisted history can be added behind a separate repository if historical reporting is needed.
# PROJECT-OLIO
# PROJECT-OLIO
