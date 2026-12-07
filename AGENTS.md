# EchoFlow — Agent Guidelines

## Project Overview
EchoFlow is a Kotlin Multiplatform (KMP) and Compose Multiplatform music streaming application (SoundCloud client with LRCLIB lyrics support) targeting **Android** (`minSdk = 28`, `compileSdk = 37`, `applicationId = "com.brbx.echoflow"`) and **Desktop (JVM)** (JDK 21 / `JvmTarget.JVM_21`).

- **Package root**: `com.brbx.*`
- **Build system**: Gradle Kotlin DSL with Version Catalog (`gradle/libs.versions.toml`), `TYPESAFE_PROJECT_ACCESSORS` (`projects.*`), and custom convention plugins in `build-logic/`.
- **Gradle properties**: `kotlin.code.style=official`, configuration cache and build cache enabled.

## Build & Run Commands
> Note: `README.md` contains leftover KMP template module names (`:shared`, `:androidApp`, `:desktopApp`). Use the actual Gradle module paths below:

- **Android Debug APK**: `./gradlew :android-app:assembleDebug`
- **Desktop (JVM) Run**: `./gradlew :jvm-app:run`
- **Unit Tests (JVM / Common)**: `./gradlew jvmTest` (or per-module, e.g. `./gradlew :core:domain:impl:jvmTest`)
- **Android Unit Tests**: `./gradlew testDebugUnitTest`

## Module Architecture & Dependency Rules
The project enforces a strict **`api` / `impl` separation**:

- **Core modules** (`core/common`, `core/data`, `core/debug`, `core/domain`, `core/local-server`, `core/network`, `core/preferences`):
  - `api`: interfaces, domain models, use-case contracts, qualifiers.
  - `impl`: concrete implementations, platform-specific bindings (`androidMain`/`jvmMain`), Koin DI modules.
- **Feature modules** (`feature/home`, `feature/navigation`, `feature/onboarding`, `feature/playlist`, `feature/search`):
  - `api`: `@Serializable` navigation routes (`*Route`), public navigation/feature models, string resources if needed by callers.
  - `impl`: `ViewModel`s, MVI delegates, Composables, Koin feature & navigation registration modules.
- **Shared / non-split modules**:
  - `core:design-system:theme`, `core:design-system:components`: shared Compose theme tokens and reusable UI components.
  - `feature:common`: base MVI/ViewModel classes, pagination/UI models, common effect handlers.
  - `feature:player`: player overlay, playback controls, lyrics/comments delegates.
- **App / Composition Root**:
  - `common-app`: depends on all `impl` modules, wires Koin in `setupKoin.kt`, and hosts `EchoFlowApp`.
  - `android-app`, `jvm-app`: thin platform entry points.
  - `echoflow-deeplink`: Firebase Hosting static site for OAuth/deep-link redirects.

### Dependency Rules
1. `impl` modules **must only** depend on `api` modules of other features/cores (never on another module's `impl`).
2. `api` modules should stay lightweight and avoid heavy implementation dependencies.
3. Always use type-safe project accessors (`implementation(projects.core.domain.api)`) and version catalog aliases (`libs.*`).
4. Apply the project convention plugins (`echoflow.kmp.library`, `echoflow.compose.multiplatform`, etc.) instead of duplicating Android/KMP/toolchain configuration. Note that `echoflow.kmp.library` automatically sets the Android `namespace` from the module path (`com.brbx.<path_with_underscores>`).

## Architecture & Coding Conventions

### MVI & ViewModels (`brbx-mvi`)
- Extend `EchoFlowViewModel<State, Intent, ScreenEffect>` or `ScopedEchoFlowViewModel<State, Intent, ScreenEffect>` from `feature:common`.
- Common app-wide effects (`EchoFlowEffect`) are handled via `HandleEchoFlowEffects`.
- Decompose complex ViewModel logic into `EchoFlowIntentDelegate` / `EchoFlowMviDelegate` classes, injected via `by injectDelegate<...>()` and bound inside a Koin `scope<MyViewModel>` using `scopedMviDelegateOf(::MyDelegateImpl) bind MyDelegate::class`.
- Mark UI state classes `@Immutable` / `@Stable` where appropriate and prefer `kotlinx.collections.immutable` collections in state models.

### Dependency Injection (Koin + Koin Compiler Plugin)
- Each `impl` module exposes a single public root module (e.g. `val playlistModule = module { includes(...) }`) and keeps internal sub-modules (`viewModelModule`, `playlistFeatureModule`) `internal`.
- Register ViewModels using `org.koin.plugin.module.dsl.viewModel<MyViewModel>()`.
- Register any new root module in `common-app/src/commonMain/kotlin/com/brbx/common_app/setupKoin.kt`.

### Navigation (`androidx.navigation3` + `koin-compose-navigation3`)
- Define `@Serializable` route keys in `feature:<name>:api`.
- In `feature:<name>:impl`, register the polymorphic serializer via `singleSerializer<Route> { subclass(...) }` and the screen via `navigation<Route>(...) { ... }`.
- `EchoFlowNavGraph` renders screens via `NavDisplay` with `koinEntryProvider()` and `ListDetailSceneStrategy`.

### UI & Design System
- Always use `EchoFlowTheme` tokens from `core:design-system:theme` (`mColors`, `mTypography`, `mShapes`, `mDimens`, `mMotion`) rather than hardcoded colors, spacing, typography, or animation specs.
- Use `solar` (`dev.chiksmedina.solar:solar`) for icons, `coil3` for image loading, and Compose Multiplatform resources (`compose.resources`) for strings (`values/strings.xml`, `values-ru/strings.xml`).

### Concurrency, Networking & Platform Code
- Inject coroutine dispatchers via `DispatcherQualifier` (`core:common:api`) instead of hardcoding `Dispatchers.IO` or `Dispatchers.Default`.
- Use Ktor Client (`core:network`) for HTTP, `androidx.datastore` (`core:preferences`) for persistence, and `androidMain` / `jvmMain` (`*.android.kt`, `*.jvm.kt`) for platform-specific code (e.g. Media3 on Android, VLCJ/JavaFX & Ktor CIO local auth server on JVM).
- Keep `impl` classes, delegates, ViewModels, and internal helpers `internal`.
- Write multiplatform unit tests in `commonTest` using `kotlin.test` and `kotlinx.coroutines.test`.
