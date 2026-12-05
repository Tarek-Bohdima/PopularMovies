# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

> **Documentation continuity rule.** This file is the cross-account anchor. Every working preference, decision, or convention agreed in conversation MUST land here so a cold session in any Claude Code account can pick up where the previous one left off. When the user states a new rule, update this file in the same turn — do not rely on per-account memory alone.

---

## 1. Project context

**CineScope** (#57) — an Android app to discover movies (TMDb lists, search), compare ratings from several sources, watch trailers in-app, and keep favorites and a watchlist. applicationId and root package: **`io.github.tarekbohdima.cinescope`**; convention plugin ids `cinescope.*`; root project `CineScope`. **No Udacity / Nanodegree / honor-code / tutorial / scholarship mentions anywhere** (standing user rule, #57) — the project is its own product. Source files carry no per-file header.

**Roadmap** (plan approved 2026-12-05, one issue + PR each, merged only when the user says so): #57 rebrand → #58 multi-source ratings (OMDb: IMDb, Rotten Tomatoes, Metacritic) → #59 M3 Expressive + adaptive redesign (NavigationSuiteScaffold, Nav 3 list-detail scenes) → #60 search, more lists, genre filter (Paging 3; tabs Home · Search · Library, Settings arrives with #64) → #61 richer detail (single `append_to_response` call: cast, providers, similar) → #62 in-app trailer player (android-youtube-player IFrame; external launcher only as fallback) → #63 watchlist + share → #64 settings (DataStore). The repo stays public for free CI minutes; the user will make it private later.

**Copyright: all rights reserved (#49).** The root `LICENSE` grants **no** license: nobody may use, copy, modify, run or redistribute the code without the author's written permission. Never add an open-source license file, SPDX identifier or permissive header, and never describe the project as open source. New files need no per-file header; `LICENSE` covers the whole repo.

**Stack state.** Every layer is on the §2 target stack: Jetpack Compose + Navigation 3 UI (#46), Kotlin + Coroutines/Flow + Hilt + Room 3 + Coil + kotlinx.serialization, on AGP 9 with built-in Kotlin + KSP and a Gradle Kotlin DSL version catalog, split into layered Gradle modules wired by `build-logic/` convention plugins (#51). Remaining work is tooling and polish (see §7 "Still to do").

---

## 2. Target stack (Google-recommended, agreed conventions)

| Concern | Target | Status |
|---|---|---|
| Language | **Kotlin (idiomatic)** | Done — pre-modernization (Java already converted). |
| UI | **Jetpack Compose** (Material 3) | Done — #46. Single `ComponentActivity`; no layouts, DataBinding or ViewBinding. |
| Architecture | **MVVM + UDF** (immutable `UiState` data class, `StateFlow` from `ViewModel`, state hoisted into Composables) | Done — #46, #59: `HomeUiState` / `MovieGridUiState` / `DetailUiState`, one `uiState: StateFlow` per ViewModel, stateless screen composables. |
| Async | **Coroutines + Flow / StateFlow** — no `Single`/`Observable`, no `LiveData` | Done — #20. |
| DI | **Hilt** | Done — #21. |
| Annotation processing | **KSP** | Done — #35 (Hilt + Room on KSP); #46 removed DataBinding and with it the last kapt (`legacy-kapt`). No kapt anywhere. |
| Build | **Gradle Kotlin DSL** + **`gradle/libs.versions.toml`** version catalog + convention plugins in `build-logic/` | Done — #51. `build-logic/convention` (included build): `cinescope.android.application` / `.library` / `.compose` / `.feature` / `.room`, `cinescope.hilt`, `cinescope.module.graph`. Modules use type-safe project accessors (`projects.core.data`). |
| Modularization | Layered modules, implementations `internal` behind public interfaces, acyclic graph enforced in CI | Done — #51. See §2 "Architecture rules" and §7. |
| Coverage | **Kover** | Done — ≥60% line gate, enforced in CI since #44; merged across all modules since #51 (`koverVerifyAggregated`). |
| Format | **Spotless** (with ktlint) | Done — #44. ktlint 1.8 `android_studio` style + Compose ktlint rules, configured in the root `build.gradle.kts` (Spotless doesn't read `.editorconfig` for ktlint, so the settings are passed via `editorConfigOverride` and mirrored in `.editorconfig` for the IDE). Trailing commas are kept. Run `spotlessApply` before committing. |
| Static analysis | **Detekt** | Done — #44. Detekt 1.23.8 on top of the default config + `config/detekt/detekt.yml` (Compose-aware: `@Composable` naming, parameter counts, per-file function counts; `@Preview` sample data exempt from MagicNumber). `config/detekt/baseline.xml` is **empty** since #46 deleted the XML-era UI classes — keep it that way: fix the finding or justify a `@Suppress`, never re-baseline. |
| Image loading | **Coil** 3 `AsyncImage`, behind one `MovieImage` composable in `:core:designsystem` | Done — #23, #46, #51. |
| Navigation | **Navigation 3** (stable 1.2; android/skills `navigation-3`) | Done — #46, #59. `NavDisplay` + saveable per-tab back stacks of `Parcelable` route keys; per-entry ViewModels; `ListDetailSceneStrategy` (material3-adaptive-navigation3) inside a `NavigationSuiteScaffold`. |
| Local persistence (structured) | **Room 3** (`androidx.room3`) — exposes Flows, not LiveData | Done — #20 (Flow), #39 (Room 3). |
| Local persistence (key/value) | **DataStore** (Preferences DataStore for simple key/value, Proto DataStore for typed). **Forbidden: `SharedPreferences`, `PreferenceManager`, `getDefaultSharedPreferences`, anything in `androidx.preference:*`.** | N/A — no key/value usage in the app yet. Rule stays in force for any future settings screen. |
| Networking | Retrofit + OkHttp + **kotlinx.serialization** + coroutine `suspend` functions | Done — #20 (`suspend`) + #24 (kotlinx). |
| JSON | **kotlinx.serialization** (compile-time, no reflection). If Moshi is unavoidable in some module, use **Moshi codegen** (`com.squareup.moshi:moshi-kotlin-codegen` via KSP) — never the reflective `KotlinJsonAdapterFactory`. | Done — #24. |
| Connectivity | `NetworkMonitor` interface backed by `ConnectivityManager.NetworkCallback` (`Flow<Boolean>`); collected in VMs via `stateIn`; no synchronous `isNetworkConnected(context)` polling. | Done — #18. |
| Release optimization | **R8** via the AGP 9.3+ `optimization { enable = true }` DSL + a **baseline profile** (`androidx.baselineprofile`, `profileinstaller`) | Done — #52. See §6 "Release build". |
| Launcher SDK floor | `minSdk = 26` (adaptive-icon-only delivery; no `mipmap-*dpi/` PNGs). | Done — #17. |

**Why MVVM+UDF over full MVI:** Compose's recomposition model already enforces unidirectional flow when state is a single immutable `UiState` exposed via `StateFlow`. This is the *Now in Android* official sample pattern. Full reducer/intent-class MVI is heavier and unnecessary at this app's scale; we can evolve to it if state grows complex enough to warrant it.

### XML policy

**Refrain from XML unless necessary.** Required XML survivors: `AndroidManifest.xml`, resource files Android can't read otherwise (`mipmap-*`, `drawable/*` vectors/PNGs, `xml/backup_descriptor`, `values/strings.xml` for translations, `values/font_certs.xml` for the downloadable-font provider). UI is Compose; theming is `:core:designsystem` `theme/` (`Theme.kt`, `Color.kt`, `Type.kt`) and shared components are in its `component/` (`Components.kt`, `MovieImage.kt`). Each module owns its strings and drawables (`<module>/src/main/res`). The only theme XML is `:app`'s `values/themes.xml` → `Theme.CineScope` (platform `Theme.Material.NoActionBar` + a dark `windowBackground`), which the window needs before Compose draws — don't add UI styling to it.

### Architecture rules (standing user instructions, #51)

1. **Code to the interface, never the implementation.** Every cross-layer collaborator is a public `interface`; its implementation is **`internal`** to its module and bound with Hilt `@Binds` in an `internal` module. Callers *can't* reference an implementation: the compiler stops them. Current pairs: `MovieNetworkDataSource` ← `RetrofitMovieNetworkDataSource`, `RatingsNetworkDataSource` ← `OmdbRatingsNetworkDataSource` (`:core:network`), `FavoritesLocalDataSource` ← `RoomFavoritesLocalDataSource`, `RatingsLocalDataSource` ← `RoomRatingsLocalDataSource` (`:core:database`), `MovieRepository` ← `DefaultMovieRepository`, `FavoritesRepository` ← `DefaultFavoritesRepository`, `RatingsRepository` ← `DefaultRatingsRepository`, `NetworkMonitor` ← `ConnectivityManagerNetworkMonitor`, `WatchRegion` ← `LocaleWatchRegion` (internal, #61) (`:core:data`), `TrailerLauncher` ← `IntentTrailerLauncher` (`:feature:detail`). New collaborators follow the same shape.
2. **No circular dependencies — dependencies point down the layers only:** `:app` → `:feature:*` (`home`, `detail`, `search`) → `:core:ui` / `:core:data` → `:core:network` / `:core:database` / `:core:designsystem` → `:core:model` (`:core:testing` is test-only; `:core:ui` uses only the design system and Paging). Features never depend on other features (the app wires them with navigation callbacks), and `:core:*` never depends on a feature or the app. Gradle rejects project cycles, and **`./gradlew checkModuleGraph`** (CI) fails on any same-layer or upward edge. A new module must be added to `CheckModuleGraphTask.Layer`.
3. **SOLID where it pays:** single responsibility (catalog vs favorites repositories; API key in `ApiKeyInterceptor`, not on every call; DTO/entity/domain types separate), open/closed (`MovieCategory` + `SortOrder.category`: a new TMDb list is new enum entries, no new branches), Liskov (fakes/mocks substitute any interface), interface segregation (ViewModels get exactly the repository they need), dependency inversion (features see only `:core:data` interfaces; `:core:network`/`:core:database` are `implementation` details of `:core:data`).
4. **Design patterns, named in KDoc where used:** Repository + Facade (`Default*Repository`), Adapter (`ConnectivityManagerNetworkMonitor`: callbacks → `Flow`), Mapper (`MovieMappers.kt`, `MovieEntityMappers.kt`), Decorator/Chain of Responsibility (`ApiKeyInterceptor` in OkHttp's chain; `IntentTrailerLauncher` tries app → browser), Factory (Hilt `@AssistedFactory` for `DetailViewModel`), Observer (`Flow`/`StateFlow`), Strategy (`TrailerLauncher` swapped in tests/previews). Don't add a pattern where a plain function does the job.
5. **Law of Demeter:** no `a.b.c()` chains through objects a unit doesn't own; inject what it needs directly (e.g. `MovieApi` is provided by Hilt, not built from `Retrofit` inside the data source).

Test doubles replace implementations through the interfaces (mockito-kotlin mocks of the interfaces in JVM tests; no Hilt test components).

---

## 3. Required setup: TMDb and OMDb API keys

The build pulls `myTMDBApiKey` and `myOmdbApiKey` (#58) from Gradle properties and emits them as `BuildConfig.TMDB_API_KEY` / `BuildConfig.OMDB_API_KEY` of `:core:network` (`core/network/build.gradle.kts`, AGP variant API: `androidComponents.onVariants { variant.buildConfigFields?.put(...) }`). Without either, Gradle throws `InvalidUserDataException` at configuration time. `ApiKeyInterceptor(parameterName, key)` adds the key to every request: `api_key` for TMDb, `apikey` for OMDb, each on its own OkHttp client built inside its API's `@Provides` (never injectable, so a key can't leak to another host). Set both once in `~/.gradle/gradle.properties` (NOT the repo's `gradle.properties`):

```
myTMDBApiKey="<YOUR_TMDB_V3_KEY>"
myOmdbApiKey="<YOUR_OMDB_KEY>"
```

The quotes are required — a `String` `BuildConfigField`'s value must carry its own quotation marks (android/skills `agp-9-upgrade` BuildConfig rule), and the property value is passed through verbatim.

### Secrets policy (strict)

- **No secrets in the repo. Ever.** Not in `gradle.properties`, not in `local.properties` (it's gitignored but treat it as a tripwire), not in source.
- When a build, CI, or runtime path needs a credential, the assistant **must prompt the user** to add it to GitHub Secrets (or local-only Gradle properties) before wiring the workflow — never commit a placeholder that looks like a real value.
- Required GitHub Secrets today: **`TMDB_API_KEY`** (raw v3 key, no quotes) and **`OMDB_API_KEY`** (raw key, no quotes). The CI workflow wraps each in quotes when exporting `ORG_GRADLE_PROJECT_myTMDBApiKey` / `ORG_GRADLE_PROJECT_myOmdbApiKey` so the `BuildConfigField` values carry their required quotes.
- **OMDb terms:** the free key allows 1,000 requests a day, and OMDb's data is CC BY-NC 4.0 (non-commercial) — a paid or ad-supported Play release needs another ratings source or an OMDb licence. Keep the "External ratings from OMDb" attribution on screen.

---

## 4. Workflow rules

### Tracking issues

**No PR without a tracking issue.** Every PR's description references its issue (`Closes #N` / `Fixes #N`). If an issue doesn't exist for the work, open one first or ask the user.

### Docs after every unit of work

When an issue's work is done, **before opening the PR**, re-read `CLAUDE.md` and `README.md` and update every statement the change made stale (versions, file paths, "pending/done" status, follow-up issue numbers). Docs changes ride in the same PR as the code — not a separate docs PR.

### Branching & commits

- **GitHub Flow.** Short-lived branch off `master` per issue, named `<type>/<issue-number>-<slug>` (e.g. `feat/42-compose-detail-screen`). Squash-merge on green CI.
- **Stacked PRs:** before merging the base PR, retarget the stacked PR to `master` (`gh pr edit N --base master`), *then* merge the base with `--delete-branch`. Deleting a base branch first makes GitHub auto-close the PR on top, and it can't be reopened once its branch is rebased and force-pushed (this happened with #47, replaced by #48).
- **Conventional Commits** for commit *and* squash-merge titles: `feat:`, `fix:`, `refactor:`, `chore:`, `docs:`, `test:`, `build:`, `ci:`, `perf:`. Body wraps at 72; references the issue.

### Tagging & releases

- Tags are **semver `vMAJOR.MINOR.PATCH`** matching the Android `versionName`. Bump `versionCode` monotonically.
- Tag on `master` after the release commit; create a GitHub Release with auto-generated notes. CI's release job (when added) builds a signed AAB on tag push.

---

## 5. Common commands

```bash
./gradlew assembleDebug                # build debug APK
./gradlew :app:assembleRelease         # R8-optimized release APK (debug-signed, see §6)
./gradlew :app:generateReleaseBaselineProfile   # regenerate the baseline profile (emulator/device API 33+, online); commit the result
./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest   # cold-start benchmark: no compilation vs baseline profile
./gradlew :app:checkBaselineProfile     # fail if the committed profile names obfuscated classes
./gradlew installDebug                 # build + install on connected device/emulator
./gradlew testDebugUnitTest            # JVM unit tests, every module
./gradlew :core:data:testDebugUnitTest --tests "io.github.tarekbohdima.cinescope.core.data.DefaultMovieRepositoryTest.reviews_delegatesToNetwork"   # single test
./gradlew connectedAndroidTest         # instrumented tests (needs device/emulator)
./gradlew lint                         # Android Lint
./gradlew checkModuleGraph             # fail on a same-layer / upward module dependency
./gradlew koverHtmlReportAggregated    # merged coverage HTML at build/reports/kover/htmlAggregated/
./gradlew koverVerifyAggregated        # fail build if merged line coverage < 60%
./gradlew clean
./gradlew detekt                       # static analysis, all modules + build-logic (baseline: empty)
./gradlew spotlessCheck                # format check
./gradlew spotlessApply                # auto-fix formatting
```

### Coverage rules

- Every module applies Kover through the convention plugins, with an `aggregated` variant (debug unit tests only). The root `build.gradle.kts` merges them and holds the exclusions and the **60%** line rule: `koverVerifyAggregated` / `koverHtmlReportAggregated`. (Plain `koverVerify` would also run release unit tests; don't use it.)
- Excluded from coverage (root `build.gradle.kts`): generated code (Hilt incl. assisted-injection `*_Factory_Impl`, Room `*_Impl`, R, BuildConfig), `@Preview` functions (`annotatedBy`), `CineScopeApplication`, `MainActivity`, `ui.CineScopeAppKt` (NavDisplay host), `IntentTrailerLauncher` (Intent launch), the `ui.navigation`, `core.*.di`, `core.model` and `core.testing` packages, the wire DTOs (`core.network.model.*Dto` / `*List`; the mappers stay measured), `MovieApi`, `OmdbApi`, `MovieDao`, `RatingsDao`, `MovieEntity`, `RatingsLookupEntity`, `RatingEntity` and `AppDatabase`.
- ViewModels take interfaces through the constructor, so they're JVM-unit-testable with mockito-kotlin mocks — no Hilt test components: `HomeViewModel(movieRepository, networkMonitor)`, `MovieGridViewModel(source, movieRepository, favoritesRepository, networkMonitor)`, `SearchViewModel(SavedStateHandle(map), movieRepository, networkMonitor)`, `DetailViewModel(movie, movieRepository, favoritesRepository, ratingsRepository)`. **Paged flows** are tested with `androidx.paging.testing` (`asSnapshot`, `TestPager` for `MoviePagingSource`; features get `paging-testing` from the feature convention plugin). Fakes return `completePagingData(list)` — a bare `PagingData.from(list)` carries no load states, so `asSnapshot` waits forever and the UI would spin. To make a suspend mock fail and later succeed, flip a flag inside one `doSuspendableAnswer` — re-stubbing with `whenever(mock.movies(…))` calls the throwing answer. `uiState` is `WhileSubscribed`, so tests keep a collector in `backgroundScope`.
- **Screens are tested through their stateless composables** (`HomeScreen`, `MovieGridScreen`, `SearchScreen`, `DetailScreen`) with `createComposeRule()` on **Robolectric** in each feature's `src/test` (JVM, runs in CI, counts toward Kover); paged screens take `flowOf(pagingData).collectAsLazyPagingItems()`. Use `@Config(application = Application::class)` to skip Hilt's app class. Off-screen `LazyColumn` items aren't composed — `performScrollToNode(...)` before asserting; Robolectric's default window is small (one 140 dp grid column, so one card fills it), so give tests that need a later grid item `@Config(qualifiers = "w900dp-h1200dp")`. **`AppScaffoldTest`** (`:app`) runs the real shell and list-detail strategy with text stand-ins for the screens (`AppScaffold(navigation) { route, twoPane -> … }`) at tablet and phone sizes: keep it in step with any change to pane metadata or tab stacks.
- Shared test code lives in **`:core:testing`** (`MainDispatcherRule`, `sampleMovie(id)`), added with `testImplementation(projects.core.testing)` (features get it from the feature convention plugin).

---

## 6. Current SDK / toolchain

- `compileSdk` **37.1** (`compileSdk { version = release(37) { minorApiLevel = 1 } }`), `targetSdk` **36**, `minSdk` 26 — set once for every module in `build-logic/convention/.../AndroidCommon.kt` (`TARGET_SDK`, `MIN_SDK`); modules don't repeat them. 37 was required by core 1.19 / Coil 3.6 / OkHttp 5.5 AAR metadata (#34); Compose 1.13 requires the 37.1 minor SDK (#46). It only widens the compile-time API surface. `targetSdk` (runtime behavior, verified for edge-to-edge in #33) stays 36 until we test 37 behavior changes.
- **Java 17** source/target set **only** by `compileOptions` (in `AndroidCommon.kt`) (`sourceCompatibility`/`targetCompatibility` = 17). Under built-in Kotlin (#35), `jvmTarget` derives from `targetCompatibility` — **don't add** a `kotlin { compilerOptions { jvmTarget } }` block or the old `android { kotlinOptions { } }` block. Matches Now in Android. D8 desugars to DEX for `minSdk 26` regardless, so this costs nothing at runtime; it prevents "cannot inline bytecode built with JVM target 17" errors from newer libraries. Don't go above 17 — no benefit on Android, and Java library APIs beyond the device's API level aren't available anyway.
- AGP 9.5.3, Gradle 9.9.3, Kotlin 2.4.21 (#34). **Built-in Kotlin** (#35): no `org.jetbrains.kotlin.android` plugin; AGP aligns KGP to the Kotlin version of the `parcelize`/`serialization` plugins declared in the root build. `jvmTarget` is not set — built-in Kotlin derives it from `compileOptions.targetCompatibility` (17).
- **Kotlin 2.5 is blocked by Hilt**: `hiltJavaCompile` bundles `kotlin-metadata-jvm` ≤ 2.4 ("Provided Metadata instance has version 2.5.0, while maximum supported version is 2.4.0"), and Hilt 2.61 is the latest. Retry on the next Hilt release. (Room was the first blocker under kapt; KSP removed that.)
- **KSP** 2.3.15 for Hilt + Room (`ksp(...)`). There is **no kapt** of any kind since #46 (the lint↔kapt-stub ordering workaround went with it). Never re-add `org.jetbrains.kotlin.kapt` / `com.android.legacy-kapt`.
- **Compose compiler**: `org.jetbrains.kotlin.plugin.compose` (version = Kotlin), `buildFeatures.compose = true`. Compose libraries come from the **Compose BOM** (`androidx-compose-bom`); declare Compose artifacts without versions.
- Repos: `google()` + `mavenCentral()` (jcenter removed)
- Daemon JVM pinned to **JDK 21** (Amazon Corretto, generated by `./gradlew updateDaemonJvm --jvm-version=21`) via `gradle/gradle-daemon-jvm.properties`; CI's `setup-java` also uses 21. The daemon JDK is independent of the bytecode target (Java 17 above). AGP 9 requires ≥ 17; `org.gradle.toolchains.foojay-resolver-convention` 0.10.0 enabled in `settings.gradle.kts`
- `buildFeatures`: `compose` via `cinescope.android.compose`; `buildConfig` only in `:app` and `:core:network` (DataBinding/ViewBinding removed in #46)
- Multidex dropped — `minSdk = 26` makes the 64K dex limit a non-issue
- **Release build (#52, `r8-analyzer` skill):** `optimization { enable = true }` turns on R8 code shrinking/optimization/obfuscation, resource shrinking and the default Android keep rules in one setting — don't switch back to `isMinifyEnabled`/`isShrinkResources`/`proguardFiles`. There are **no app keep rules**: every library ships consumer rules (kotlinx.serialization, Retrofit, OkHttp, Room 3, Hilt, Compose, Coil). If one is ever needed, put it in `app/src/main/keepRules/<name>.keep` with a comment saying which class and why, and run `:app:analyzeReleaseR8Config` (skill Path A) to check it isn't broad. R8 full mode is the default — never add `android.enableR8.fullMode=false`. Release APK ≈ 2.2 MB (debug ≈ 16 MB).
- **Release signing:** no keystore is in the repo (secrets policy). `release` is signed with the **debug** key so local release/benchmark builds install; a Play build must override `signingConfig` from CI secrets — **ask the user** before wiring one.
- **Baseline profile (#52):** `:baselineprofile` (`com.android.test`, `cinescope.android.test` convention) holds `BaselineProfileGenerator` and `StartupBenchmark`. The generator has two collections (#55): `startup` (cold start until the home feed shows) is the only one with `includeInStartupProfile = true`, so `startup-prof.txt`, which R8 uses to lay out the primary dex, holds start-up code only; `criticalUserJourney` (feed scroll → open a movie → back → "See all" grid → movie → back, #59) goes into `baseline-prof.txt` only. Keep new journeys out of the startup collection. The generated profile lives in `app/src/release/generated/baselineProfiles/` (`baseline-prof.txt` + `startup-prof.txt`) and **is committed**; regenerate it after UI changes to the start-up path. `profileinstaller` installs it on sideloaded/non-Play installs. UiAutomator finds composables by test tag because `CineScopeApp` sets `testTagsAsResourceId = true`; keep the `home_feed` / `movie_card` / `movie_grid` / `detail_list` tags stable. Generation needs network (the feed comes from TMDb). **Gotcha:** the plugin records on `nonMinifiedRelease`, which it copies from `release` and un-minifies only via the legacy `isMinifyEnabled` — `app/build.gradle.kts` turns `optimization` off for it in `androidComponents.finalizeDsl`, and fails the build (`checkNotNull`) if the build type doesn't exist yet there rather than silently skipping (#55). Without that, the profile names obfuscated classes (`La00;`) that change every build. `:app:checkBaselineProfile` fails on any obfuscated class name in the committed profiles; it runs after `generateReleaseBaselineProfile`, under `check`, and in CI.
- `gradle.properties` holds **no AGP compatibility flags** (#35 removed `builtInKotlin`, `newDsl`, `uniquePackageNames`, `enableAppCompileTimeRClass`, `nonTransitiveRClass`, `nonFinalResIds`, `defaults.buildfeatures.resvalues`, `sdk.defaultTargetSdkToCompileSdkIfUnset`, `usesSdkInManifest.disallowed`, `dependency.useConstraints`, `r8.strictFullModeForKeepRules`, `r8.optimizedResourceShrinking`). Don't re-add them; fix the code instead.
- **Jetifier is off**, and since #46 deleted `expandableTextView` no dependency needs it.
- **Convention plugins** (`build-logic/convention`, an included build in `settings.gradle.kts` `pluginManagement`) hold all shared module configuration; a module's build file declares only its namespace, its own plugins (`parcelize`, `serialization`) and its dependencies. The convention code compiles against AGP and Kover types (`compileOnly`); the plugins themselves come from the root `build.gradle.kts`, which declares **every** catalog plugin `apply false` and applies Kover, Spotless, Detekt and `cinescope.module.graph`. Root project name is `CineScope` (type-safe project accessors reject spaces). No custom `clean` task — Gradle's built-in one is used.
- **No `.java` sources remain** (the last one, `ExampleInstrumentedTest`, was converted in #32). New code is Kotlin only.

Current direct deps (canonical versions live in `gradle/libs.versions.toml`):

- **Hilt** 2.61 (DI; `@HiltAndroidApp`, `@HiltViewModel`, `@AndroidEntryPoint`, `@Binds`/`@Provides`/`@InstallIn(SingletonComponent::class)`)
- **Coroutines** `kotlinx-coroutines-android` 1.11.0 + `-test`
- **Compose BOM** 2026.12.00 (ui, material3, ui-tooling(-preview), `ui-text-google-fonts`; tests: `ui-test-junit4` + `ui-test-manifest`), **Activity Compose** 1.13.0
- **Navigation 3** 1.2.2 (`navigation3-runtime`/`-ui`) + `lifecycle-viewmodel-navigation3` 2.11.1 (per-entry ViewModel stores) + **`androidx.hilt:hilt-lifecycle-viewmodel-compose`** 1.4.0 (`hiltViewModel()`, incl. assisted-injection `creationCallback`)
- **Material 3 adaptive** 1.3.0 (`adaptive`, `adaptive-layout`, `adaptive-navigation3` for `ListDetailSceneStrategy`) + `material3-adaptive-navigation-suite` (BOM) for `NavigationSuiteScaffold` — `:app` only (#59)
- **Paging 3** 3.5.3 (#60): `paging-common` (`api` of `:core:data`), `paging-compose` (`api` of `:core:ui`), `paging-testing` (tests).
- **Lifecycle** 2.11.1 (`runtime-ktx`, `viewmodel-ktx`, `runtime-compose` for `collectAsStateWithLifecycle`; no LiveData artifact — never use one that arrives transitively)
- **Retrofit** 3.0.0 + `converter-kotlinx-serialization`; **OkHttp** 5.5.1 pinned via `platform(okhttp-bom)` (Retrofit 3 is built against 4.12; 5.x is the resolved runtime). `okhttp-logging-interceptor` was removed in #34 — nothing used it.
- **kotlinx.serialization** 1.13.0 (the only JSON library; no Moshi/Gson) (`Json { ignoreUnknownKeys = true; explicitNulls = false }`)
- **Room 3** 3.0.3 (`androidx.room3.*` imports, KSP-only, #39; DAO returns `Flow<…>`; writes are `suspend`) + **`androidx.sqlite:sqlite-framework`** 2.7.1 for `AndroidSQLiteDriver` (Room 3 requires a `SQLiteDriver`; the framework driver uses the OS SQLite and ships no native `.so`). The `androidx.room3` Gradle plugin exports the schema to `core/database/schemas/` (`room3 { schemaDirectory(...) }`) — **commit every schema JSON** (the folder is named after `AppDatabase`'s fully qualified class name, so moving the package moves the folder: delete the old one); a schema change must bump `version` and come with a reviewed schema diff. The Room 3 schema's identity hash equals the one Room 2.8 wrote, so existing installs upgrade without `fallbackToDestructiveMigration` wiping favorites (verified on device). **Version 3 (#58)** adds the ratings cache through `AutoMigration(from = 2, to = 3)` (new tables only); the 2 → 3 upgrade kept favorites on device. Add further additive changes as auto-migrations too; anything Room can't infer needs an `AutoMigrationSpec` or a manual `Migration`.
- **Coil** 3.6.3 (`coil-compose` + `coil-network-okhttp`, because Coil 3 ships no network fetcher; only `:core:designsystem`'s `MovieImage.kt` imports it)
- **Core** 1.19.1. No AppCompat, Material Components, RecyclerView, CardView, ConstraintLayout, SwipeRefreshLayout or expandableTextView since #46 — don't re-add View-system UI libraries.
- **Test:** JUnit 4, mockito-kotlin, coroutines-test, **Robolectric** 4.18.1 (Compose UI tests on the JVM)
- **Timber** 5.0.1 (#34; the old `disable += "LintError"` workaround for Timber 4's lint detector is gone)

Target-stack libraries were bumped to latest stable in #34. **Do not re-add** dependencies removed as unused in #32: `org.jetbrains:annotations`, `lifecycle-common-java8` (deprecated), `coordinatorlayout`, `arch-core:core-testing` (LiveData-only). Add a dependency only when code references it.

---

## 7. Current architecture

MVVM + UDF, layered Gradle modules, DI via **Hilt**, UI in **Compose** with **Navigation 3**.

```
:app            MainActivity → CineScopeApp (NavDisplay; owns the Route keys)
  │               NavigationSuiteScaffold (bar / rail) + NavDisplay with ListDetailSceneStrategy
  │               ├─ HomeRoute          ─► :feature:home    HomeScreen      ← HomeViewModel
  │               ├─ CategoryRoute,     ─► :feature:home    MovieGridScreen ← MovieGridViewModel  (list pane)
  │               │  LibraryRoute
  │               ├─ SearchRoute        ─► :feature:search  SearchScreen    ← SearchViewModel     (list pane)
  │               └─ MovieDetailRoute   ─► :feature:detail  DetailScreen    ← DetailViewModel     (detail pane)
  ▼
:feature:*  ──►  :core:data       MovieRepository (incl. Paging 3 flows), FavoritesRepository, NetworkMonitor
            ──►  :core:ui         PagedMovieGrid, offline / error messages ──► :core:designsystem
            ──►  :core:designsystem  theme, MovieImage, TmdbImages
                    │ (implementation)
                    ├─► :core:network   MovieNetworkDataSource (interface) ← Retrofit impl, MovieApi, DTOs
                    └─► :core:database  FavoritesLocalDataSource (interface) ← Room impl, DAO, entity
                                 all ──►  :core:model   Movie, MovieDetails, Genre, Review, Trailer, MovieCategory
```

- **Module responsibilities.** `:core:model` — domain types only (no Room/serialization annotations). `:core:network` — TMDb and OMDb (Retrofit + OkHttp + kotlinx.serialization); public surface is `MovieNetworkDataSource` and `RatingsNetworkDataSource` only. `:core:database` — Room 3 favorites and the ratings cache; public surface is `FavoritesLocalDataSource`, `RatingsLocalDataSource` and its `CachedRatings` value only. `:core:data` — repositories + `NetworkMonitor`; depends on network/database with `implementation`, so features can't see them. `:core:designsystem` — theme (palette, Outfit type scale, shapes, `ScoreColors`), shared components (`MovieCard`, `RatingBadge`, `HeroCarousel`, `SectionHeader`, `MessageState`, `NavigateUpButton`) and `MovieImage`; it `api`-exposes `:core:model` because components take `Movie`. `:core:ui` (#60) — feature UI that knows the data's shape: `PagedMovieGrid` (paged adaptive grid with first-load progress, offline/error messages, an append footer with retry, and a retry when the connection returns) and `OfflineMessage` / `LoadErrorMessage` / `ScrollableMessage`; it depends on `:core:designsystem` and `paging-compose`, never on `:core:data`. `:core:testing` — shared test utilities. `:feature:home` — the home feed and the movie grid (a "See all" category or the favorites); `:feature:search` — the Search tab; `:feature:detail` — one movie. Each screen is Route + stateless Screen + ViewModel + UiState, with the module's strings/drawables. `:app` — `CineScopeApplication`, `MainActivity`, `CineScopeApp`, route keys and `AppNavigationState`, nav icons, launcher icons, window theme, the committed baseline profile. `:baselineprofile` — instrumentation only (profile generator + startup benchmark); it sits above `:app` in `checkModuleGraph`, and `:app`'s `baselineProfile(...)` edge to it is profile data, not code.
- `CineScopeApplication` is `@HiltAndroidApp`. Each module installs its own `internal` Hilt modules (`NetworkModule`, `DatabaseModule`, `DataModule`, `NetworkMonitorModule`) into `SingletonComponent`; Hilt's aggregating task collects them from the transitive classpath, so `:app` needs no dependency on `:core:*` implementation modules.
- **Single Activity.** `MainActivity` (root package) calls `enableEdgeToEdge(...)` then `setContent { CineScopeTheme { CineScopeApp() } }`. `ui/CineScopeApp.kt` is the shell (#59, android/skills `adaptive`): a `NavigationSuiteScaffold` (bottom bar on phones, rail on wider windows; tabs from `TopLevelDestination`: Home, Search, Library) around `NavDisplay`. `ui/navigation/AppNavigationState.kt` keeps **one back stack per tab** (Nav3 "multiple back stacks" recipe): NavDisplay shows Home's stack with the current tab's on top (`visibleTabs`), so back from another tab's root returns to Home and reselecting a tab pops it to its root; saved with `rememberSaveable(listSaver)`, so it survives rotation and process death (verified on device). Route keys (`ui/navigation/Routes.kt`) are **`Parcelable`** (`HomeRoute`, `SearchRoute`, `LibraryRoute`, `CategoryRoute(category)`, `MovieDetailRoute(movie, listTab)`) rather than `@Serializable NavKey`s, so the domain `Movie` stays annotation-free.
- **Adaptive list-detail (#59):** `rememberListDetailSceneStrategy` (material3-adaptive-navigation3, directive from `currentWindowAdaptiveInfoV2()` with `horizontalPartitionSpacerSize = 0.dp`) — never `ListDetailPaneScaffold`. `CategoryRoute`, `SearchRoute` and `LibraryRoute` are `listPane(sceneKey = <their tab>, detailPlaceholder = …)`; `MovieDetailRoute` carries `listTab` (the tab whose grid opened it, `null` from the home feed) and is a `detailPane(sceneKey = listTab)` only when it has one (`paneMetadata(route)` in `CineScopeApp.kt`), so a movie opened from the home feed is a full screen. **Panes are keyed by tab** because NavDisplay always shows Home's stack under the current tab's: without the key the strategy paired Library's grid with a movie still open on Home. Don't fix that by leaving Home's entries out of the back stack — that would clear their ViewModelStores and saved state on every tab switch. `AppNavigationState.openMovieFromList` stamps the tab and replaces the movies already open beside the grid (the trail of related movies too); `openRelatedMovie` (the detail screen's "More like this" / "Similar" rows, #61) stacks the next movie with the open one's `listTab`, so it takes the same pane and back returns to the movie before it; `AppNavigationStateTest` (`:app` JVM test) covers stacks, stamping, back, reselect and save/restore; `AppScaffoldTest` covers which panes share the window. In two-pane layouts the detail has no up arrow (`showNavigateUp = false`), and on phones the navigation bar hides while a movie is open (`NavigationSuiteScaffoldState.hide()`). **Use `backNavigationBehavior = BackNavigationBehavior.PopLatest`**: NavDisplay calls `onBack` once per entry above the scene's `previousEntries`, and the default (pop until the pane layout changes) popped the grid too when a placeholder kept both panes expanded. **Each tab's stack is decorated on its own** (`rememberDecoratedNavEntries(navigation.stack(tab), listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()), entryProvider)` per tab, then `NavDisplay(entries = visibleTabs.flatMap { … })`, #60): **every entry gets its own ViewModelStore and saved state, kept while its tab is hidden and cleared only when it is popped from its tab.** Passing NavDisplay just the visible back stack cleared a hidden tab's entries — switching Search → Home → Search lost the query, results and open movie.
- **Route / Screen split.** Each destination has a stateful `XxxRoute` (gets the VM via `hiltViewModel`, `collectAsStateWithLifecycle()`, maps events to VM calls) and a stateless `XxxScreen(uiState, callbacks…)` that previews and tests use. Put new UI in the stateless half. Features take navigation as callbacks (`onMovieClick`, `onNavigateUp`); only `:app` knows the routes.
- ViewModels are `@HiltViewModel`. `HomeViewModel @Inject constructor(movieRepository, networkMonitor)` keeps one `MutableStateFlow` per `MovieCategory`, loads every category when online, and shows the feed (carousel = first 10 trending, one row per list: Trending this week, Now playing, Popular, Top rated, Coming soon) only once every list has settled — rows arriving one by one shifted the feed, and the lazy list kept its scroll anchor on the first row to arrive, leaving the carousel scrolled off the top. A list that fails is left out; if all fail, `showLoadError` offers "Try again". `MovieGridViewModel` (assisted `MovieGridSource`: `Category(category)` or `Favorites`) backs "See all" and the Library tab: `movies: Flow<PagingData<Movie>>` (`cachedIn(viewModelScope)`) — a category pages through TMDb, the favorites are each Room emission as `completePagingData(list)` — plus a `uiState` holding only the source and `isOnline`; load, error and empty states come from the `LazyPagingItems`. **`SearchViewModel`** (#60) keeps the query and genre in `SavedStateHandle` (they survive process death, verified on device); `criteria` = query `debounce`d 300 ms (0 ms when cleared) + genre, `distinctUntilChanged`, and `results` = `flatMapLatest` → `search(query, genreId)`, `moviesInGenre(genreId)` or an empty complete page; genres load once online and again after a failure. **Navigation arguments reach a ViewModel through Hilt assisted injection**: `DetailViewModel @AssistedInject constructor(@Assisted movie: Movie, movieRepository, favoritesRepository)` + `@AssistedFactory`, created with `hiltViewModel<DetailViewModel, DetailViewModel.Factory>(creationCallback = { it.create(key.movie) })` (Nav3 `passingarguments` recipe). Never read navigation state or Intents inside a ViewModel. No `*ViewModelFactory` classes or Demeter chains (#21).
- **Repositories.** `MovieRepository` (remote catalog): `suspend movies(category)` (the first page: home rows), **Paging 3** `pagedMovies(category)`, `search(query, genreId?)`, `moviesInGenre(genreId)` (`Flow<PagingData<Movie>>`, #60), `suspend genres()` (cached in memory), `suspend details(movieId): MovieDetails` (#61). **`details` is one TMDb request** — `movie/{id}?append_to_response=credits,videos,reviews,recommendations,similar,watch/providers` (`DETAILS_APPENDS` in `MovieApi.kt`; `imdb_id` is a top-level field, so no `external_ids`): tagline, runtime, genres, budget/revenue (TMDb's 0 = unknown → null), cast (≤ 20), key crew (directors, then ≤ 3 writers, each person once per role), trailers, reviews, recommendations and similar (repeats and the movie itself dropped), and where to watch in one region. Don't add separate reviews/videos/credits endpoints back. The region comes from the internal `WatchRegion` (`LocaleWatchRegion`: the device locale's country, `US` when it names none; #64 replaces it with a setting); watch providers are JustWatch data, so the screen must keep the "Streaming data from JustWatch" credit next to them. Paging lives in `:core:data`: `MoviePagingSource` wraps one `suspend (page) -> MoviePage` fetch (`MoviePage` is `:core:network`'s page value), stops at the last page or TMDb's 500-page cap, and turns any non-cancellation exception into `LoadResult.Error`; each paged flow drops ids already seen in that `PagingData` generation (`distinctMovies()`, TMDb's pages shift while you scroll). TMDb's search can't filter by genre, so `search(query, genreId)` goes through `GenreFilteredSearch`: it filters each page, skips pages without a match, and **scans at most 10 TMDb pages per query + genre** (a new budget on each refresh), then ends the list. Paging keeps appending until it has `prefetchDistance` items past the end without any scrolling, so without a total bound a common word plus a rare genre fetched up to 500 pages in one burst (PR #68 review). Its source refreshes from page 1 (`MoviePagingSource(refreshFromStart = true)`), because a page that skipped ahead isn't keyed by the TMDb page it holds. Any paged source whose pages can come back empty needs such a bound; tests count `network` calls with `asSnapshot { appendScrollWhile { true } }`. `MovieCategory` is TRENDING (`trending/movie/week`), NOW_PLAYING, POPULAR, TOP_RATED, UPCOMING; the TMDb base URL is `https://api.themoviedb.org/3/` and each category's path lives in `:core:network` (`MovieCategory.path`). `FavoritesRepository` (local): `favorites(): Flow<List<Movie>>`, `isFavorite(movieId): Flow<Boolean>`, `suspend add/remove/clear`. `RatingsRepository` (#58): `suspend ratings(movie, imdbId: String? = null): MovieRatings` — cache-aside over Room with a 7-day TTL (OMDb's free quota is 1,000 requests/day): the IMDb id is the one passed in (`DetailViewModel` loads the details first and passes theirs), else the cached one, else TMDb `external_ids` (cached with the result), then OMDb; TMDb's own `voteAverage` is appended as a `RatingSource.TMDB` rating. It never throws for network/HTTP/parse errors — it falls back to stale cache, then to TMDb-only — and only OMDb's unambiguous "Movie not found!" / "Incorrect IMDb ID." are cached as empty — quota, key and the ambiguous "Error getting data." errors throw and are retried next time. Time comes from an injected `java.time.Clock` (`Clock.fixed` in tests); a cache entry dated in the future (device clock corrected backwards) counts as stale. TMDb's score is a pure mapping in `:core:model` (`Movie.tmdbRating()`, `MovieRatings.withTmdbRating(movie)`): `DetailViewModel` seeds its state with it, so the TMDb card shows at once instead of waiting for the OMDb lookup. **OMDb no longer returns Rotten Tomatoes scores** (checked 2026-12: every film gives IMDb + Metacritic only, all `tomato*` fields `N/A`), but it still gives the page URL, so the detail screen shows a "See on Rotten Tomatoes" chip; the parser still maps an RT score if OMDb restores it, and the chip then gives way to the score card. Data sources map at their edge (`MovieDto/MovieDetailsDto/… → domain` in `:core:network`, `MovieMappers.kt` + `MovieDetailsMappers.kt`, `MovieEntity ↔ Movie` in `:core:database`); **domain code never sees DTOs or entities**. `RetrofitMovieNetworkDataSource` de-duplicates movie ids within a page (TMDb can repeat entries; the grids key by id); repeats across pages are dropped in `:core:data`. **No `LiveData`, no `CompositeDisposable`** — cancellation rides `viewModelScope`.
- **One `uiState: StateFlow<XxxUiState>` per ViewModel** (immutable data class), built with `combine(...)` over private `MutableStateFlow`s (one-shot network results, updated via `runCatching { … }.onSuccess/.onFailure { Timber.w(…) }`) and repository Flows, then `stateIn(viewModelScope, WhileSubscribed(5_000), initial)`. **Never re-introduce `LiveData`**; composables collect with `collectAsStateWithLifecycle()`.
- `Movie` is the **domain type** only — a `@Parcelize data class` in `:core:model`. Room uses `MovieEntity` (`@Entity(tableName = "favorite_movies")` with an auto-generated PK + unique `tmdb_id` column). Network uses `MovieDto` (`@Serializable`). Both are `internal`.
- **Comparing `Movie` instances: use `movieId` only, not `==`.** The same logical TMDb movie has `isFavorite = false` when it came from the network mapper and `isFavorite = true` when it came from the Room mapper, so data-class equality returns false for genuinely-equal entities. `FavoritesRepository.isFavorite(movieId)` (a `SELECT EXISTS … WHERE tmdb_id = :tmdbId` query) is how the detail screen asks.
- Image loading: `:core:designsystem` `component/MovieImage.kt` — `MovieImage(url, contentDescription, …)` wraps `coil3.compose.AsyncImage` (film-poster placeholder by default), and `TmdbImages` (`posterUrl`/`cardPosterUrl` w342/`backdropUrl`/`heroBackdropUrl` w780) and `YouTubeImages.thumbnailUrl` build CDN URLs. **Only `MovieImage.kt` imports `coil3.*`**. Screens read colors from `MaterialTheme.colorScheme` — the raw palette in `Color.kt` is `internal`; the only public colors are `ScoreColors` (green ≥ 70, amber ≥ 50, red below) for rating values. `CineScopeTheme(darkTheme = true, dynamicColor = false)`: a dark cinema palette (background `#0F0C1C`, primary gold `#FFB300`), Outfit (downloadable Google Font) for display/headline/title text, rounder shapes. The light scheme and dynamic color exist for the settings screen (#64).
- **Detail screen (#59):** a parallax backdrop hero (offset read in `graphicsLayer`, so scrolling doesn't recompose) under a transparent top bar that fills in with the title once the hero scrolls away; then play-trailer + favorite actions, ratings, the overview (tagline, genres, "Directed by" / "Written by", budget and box office), where to watch (stream / free / rent / buy logos, "All options on TMDb", the JustWatch credit), cast, trailer thumbnails, reviews, "More like this" and "Similar movies" rows (#61). The release date and runtime sit under the title. Sections from the details call (`DetailSections.kt`) appear when it answers, each only when it has data; `DetailUiState(movie, details: MovieDetails?, ratings, isFavorite)`, with `trailers`/`reviews` read from `details`. If the details call fails the screen keeps the movie's own fields and the ratings.
- **Trailers:** `DetailRoute` plays a trailer through `TrailerLauncher` (`rememberTrailerLauncher()` → `IntentTrailerLauncher`: YouTube app, then browser, else log — never crash).
- **Edge-to-edge (targetSdk ≥ 35 enforces it)**, per the `edge-to-edge` skill: `MainActivity` calls `enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(TRANSPARENT))` **before** `super.onCreate()` (the app is always dark → light status-bar icons). Each screen is a `Scaffold`: the `TopAppBar` takes the status-bar inset, the content applies `innerPadding.calculateTopPadding()` as padding and passes start/end/bottom as the lazy list's `contentPadding` so content scrolls under the navigation bar but its last item clears it. The window theme's dark `windowBackground` fills cutouts and the launch frame.
- **Back navigation:** `NavDisplay(onBack = navigation::back)` handles system/predictive back (on by default at targetSdk 36); the top-bar up arrow calls the same `back()`. Never call the deprecated `onBackPressed()`.
- Logging: Timber (`DebugTree`, planted only in debug; tags are the calling class).
- Connectivity: `NetworkMonitor` (`:core:data`) exposes `Flow<Boolean>` via `callbackFlow` + `ConnectivityManager.NetworkCallback`. `HomeViewModel`, `MovieGridViewModel` and `SearchViewModel` hold it as a `StateFlow<Boolean?>` (`null` = not yet known, so the offline message doesn't flash at startup). Home folds it into `showOfflineError`; paged screens pass it to `PagedMovieGrid`, which shows the offline message for a failed load while offline and retries failed loads when the connection returns (favorites are local and work offline). `ConnectivityManagerNetworkMonitor` takes `ConnectivityManager?` + `NetworkRequest` (Hilt-provided via `NetworkMonitorModule`; tests pass mocks). **Never re-introduce synchronous `isNetworkConnected(context)` polling** — observe the flow.
- **Permissions are declared by the module that needs them** (`INTERNET` in `:core:network`, `ACCESS_NETWORK_STATE` in `:core:data`) and merged into the app manifest.

### Still to do

- **Release signing + Play upload** (AAB, signing config from CI secrets — prompt the user for the keystore secrets first).
- **Detekt 2.0** once stable: 1.23.8 runs fine without type resolution but uses Gradle APIs deprecated for removal in Gradle 10 (`ReportingExtension.file`, `Configuration.setVisible`); move to `dev.detekt` 2.x before upgrading to Gradle 10.
- **Kotlin 2.5** once Hilt ships a `kotlin-metadata-jvm` that reads 2.5 metadata.

---

## 8. CI

GitHub Actions at `.github/workflows/ci.yml` (added as part of the modernization). Runs on push to `master` and on every PR. Pipeline:

1. JDK 21 (Amazon Corretto) — must match the vendor + version in `gradle/gradle-daemon-jvm.properties`, otherwise Gradle auto-provisions a second JDK on every run
2. `gradle/actions/setup-gradle` (cache) + Gradle wrapper validation
3. Fail fast if the `TMDB_API_KEY` or `OMDB_API_KEY` secret is missing, then export each as a Gradle property
4. Separate steps, in order: `spotlessCheck`, `checkModuleGraph`, `:app:checkBaselineProfile`, `detekt`, `lint`, `testDebugUnitTest`, `koverVerifyAggregated`, `assembleDebug`, `:app:assembleRelease` (R8 must succeed)
5. Uploads every module's `build/reports/` + lint HTML as artifacts on failure

Run the same tasks locally before pushing: `./gradlew spotlessCheck checkModuleGraph :app:checkBaselineProfile detekt lint testDebugUnitTest koverVerifyAggregated assembleDebug :app:assembleRelease`.

**README badges** are static shields.io badges for versions (Kotlin, min/target SDK, AGP) plus the live CI badge. When a version they show changes, update the badge in the same PR (part of the "docs after every unit of work" rule).

The TMDb and OMDb keys are injected as the `TMDB_API_KEY` / `OMDB_API_KEY` GitHub secrets and re-exported as `ORG_GRADLE_PROJECT_myTMDBApiKey` / `ORG_GRADLE_PROJECT_myOmdbApiKey` (with the surrounding quotes a String `BuildConfigField` requires) in the workflow `env`. Do not log either key. Do not echo `gradle.properties` in CI logs.

---

## 9. Skills & external references the assistant should consult

- **`github.com/android/skills`** — Android-team skill packs. **Use them proactively whenever a task matches** (standing user instruction): read the skill's `SKILL.md` *before* editing and follow its steps/verification. A subset is installed locally under `~/.claude/skills/` (e.g. `edge-to-edge`, `navigation-3`, `testing-setup`, `android-cli`); anything else, fetch read-only from upstream, e.g. `gh api repos/android/skills/contents/build-system/agp/agp-9-upgrade/SKILL.md --jq .content | base64 -d` (list all with `gh api 'repos/android/skills/git/trees/main?recursive=1' --jq '.tree[].path' | grep SKILL.md`). Mention in the PR body which skill guided the change.
  - `migrate-xml-views-to-jetpack-compose` — applied in #46 (baseline screenshots → Compose → previews → Compose UI tests → XML removal).
  - `agp-9-upgrade` — AGP 9 follow-through (Hilt ≥ 2.59.2, KSP ≥ 2.3.6, built-in Kotlin, new DSL, kapt → KSP, compat-flag removal). Applied in #35 (built-in Kotlin, new DSL, KSP + legacy-kapt for DataBinding, variant-API BuildConfig, flag removal).
  - `testing-setup` — when adding instrumented/UI/screenshot test infrastructure.
  - `r8-analyzer` — applied in #52 (`optimization {}` DSL, no app keep rules); rerun it whenever a keep rule is added.
  - `edge-to-edge` — #33 applied it to the XML screens; #46 re-applied it in Compose (Scaffold insets, see §7); #59 draws the detail hero behind the status bar.
  - `navigation-3` — applied in #46 (`passingarguments` Hilt recipe, entry decorators) and #59 (material list-detail recipe, multiple back stacks).
  - `adaptive` — applied in #59 (`NavigationSuiteScaffold` + show/hide state, Nav3 `ListDetailSceneStrategy`, no up arrow beside the list, `GridCells.Adaptive`).
  - `jetpack-compose-performance` — #59: lazy keys/content types, scroll-driven parallax read in `graphicsLayer`, `derivedStateOf` for the top-bar state.
  - `camera1-to-camerax`, `play-billing-library-version-upgrade` — situational.
- **"7 Gradle Kotlin DSL tricks for human-friendly builds"** (Modexa, Medium) — guiding patterns for the Gradle migration:
  1. Version catalog (`gradle/libs.versions.toml`) — references like `libs.androidx.compose.ui` not strings.
  2. Convention plugins in `build-logic/` — applied in #51 (class-based plugins, `cinescope.android.*`).
  3. Type-safe project accessors (`projects.feature.detail`) — applied in #51.
  4. Configuration avoidance (`tasks.register` not `tasks.create`, lazy `Provider<T>`).
  5. Typed Gradle extensions over `extra`.
  6. Platform/BOM + bundles for coherent transitive versions.
  7. Small English-reading helpers (e.g. `Project.env(name)`).
- **Now in Android** sample (`github.com/android/nowinandroid`) — canonical reference for the target architecture (Hilt + Compose + Coroutines + Room/DataStore + multi-module + version catalog + convention plugins). When in doubt, mirror its conventions.
