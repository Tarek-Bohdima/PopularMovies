# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

> **Documentation continuity rule.** This file is the cross-account anchor. Every working preference, decision, or convention agreed in conversation MUST land here so a cold session in any Claude Code account can pick up where the previous one left off. When the user states a new rule, update this file in the same turn — do not rely on per-account memory alone.

---

## 1. Project context

Android app — Udacity Android Developer Nanodegree "Popular Movies" Stage 2 submission. Browses popular/top-rated movies from TMDb, plus a local "favorites" collection with trailers and reviews on the detail screen. Every legacy source file carries an Udacity-honor-code header stating the code is reference-only; preserve that header on edits to existing files. New files may use a simpler license header or none.

**Stack state.** The data, DI, imaging, and JSON layers have all been migrated to the §2 target stack (Kotlin + Coroutines/Flow + Hilt + Room 3 + Coil + kotlinx.serialization on AGP 9 with built-in Kotlin + KSP / Gradle Kotlin DSL with a version catalog). What's still legacy is **the UI layer**: XML layouts, DataBinding/ViewBinding, two Activities. The Compose + Navigation-Compose migration is the last big lane. Until that lands, keep writing new UI in a Compose-friendly shape (`StateFlow<UiState>`, hoisted state) so the eventual swap is mechanical.

---

## 2. Target stack (Google-recommended, agreed conventions)

| Concern | Target | Status |
|---|---|---|
| Language | **Kotlin (idiomatic)** | Done — pre-modernization (Java already converted). |
| UI | **Jetpack Compose** | **Pending** — still XML + DataBinding/ViewBinding. |
| Architecture | **MVVM + UDF** (immutable `UiState` data class, `StateFlow` from `ViewModel`, state hoisted into Composables) | Partial — VMs expose `StateFlow<T>`; the single immutable-`UiState` consolidation per screen is still pending. |
| Async | **Coroutines + Flow / StateFlow** — no `Single`/`Observable`, no `LiveData` | Done — #20. |
| DI | **Hilt** | Done — #21. |
| Annotation processing | **KSP** | Done — #35 (Hilt + Room on KSP). DataBinding's processor has no KSP version, so it runs on AGP's `com.android.legacy-kapt` until Compose deletes DataBinding. |
| Build | **Gradle Kotlin DSL** + **`gradle/libs.versions.toml`** version catalog + convention plugins in `build-logic/` | Partial — Gradle Kotlin DSL ✓, version catalog ✓; convention plugins / `build-logic/` still pending. |
| Coverage | **Kover** | Done — ≥60% line gate (`koverVerify`), enforced in CI since #44. |
| Format | **Spotless** (with ktlint) | Done — #44. ktlint 1.8 `android_studio` style + Compose ktlint rules, configured in the root `build.gradle.kts` (Spotless doesn't read `.editorconfig` for ktlint, so the settings are passed via `editorConfigOverride` and mirrored in `.editorconfig` for the IDE). Trailing commas are kept. Run `spotlessApply` before committing. |
| Static analysis | **Detekt** | Done — #44. Detekt 1.23.8 on top of the default config + `config/detekt/detekt.yml`; pre-existing findings (all in the XML-era UI classes) live in `config/detekt/baseline.xml`. **Never add new code to the baseline** — fix the finding or justify a `@Suppress`. Regenerate the baseline (`./gradlew detektBaseline`) only when the Compose migration deletes those classes, so it shrinks. |
| Image loading | **Coil** (Compose-native, behind `ImageLoader` interface) | Done — #23. |
| Navigation | **Navigation-Compose** (or Navigation 3 when stable — see android/skills `navigation-3`) | Pending — comes with the Compose migration. |
| Local persistence (structured) | **Room 3** (`androidx.room3`) — exposes Flows, not LiveData | Done — #20 (Flow), #39 (Room 3). |
| Local persistence (key/value) | **DataStore** (Preferences DataStore for simple key/value, Proto DataStore for typed). **Forbidden: `SharedPreferences`, `PreferenceManager`, `getDefaultSharedPreferences`, anything in `androidx.preference:*`.** | N/A — no key/value usage in the app yet. Rule stays in force for any future settings screen. |
| Networking | Retrofit + OkHttp + **kotlinx.serialization** + coroutine `suspend` functions | Done — #20 (`suspend`) + #24 (kotlinx). |
| JSON | **kotlinx.serialization** (compile-time, no reflection). If Moshi is unavoidable in some module, use **Moshi codegen** (`com.squareup.moshi:moshi-kotlin-codegen` via KSP) — never the reflective `KotlinJsonAdapterFactory`. | Done — #24. |
| Connectivity | `NetworkMonitor` interface backed by `ConnectivityManager.NetworkCallback` (`Flow<Boolean>`); collected in VMs via `stateIn`; no synchronous `isNetworkConnected(context)` polling. | Done — #18. |
| Launcher SDK floor | `minSdk = 26` (adaptive-icon-only delivery; no `mipmap-*dpi/` PNGs). | Done — #17. |

**Why MVVM+UDF over full MVI:** Compose's recomposition model already enforces unidirectional flow when state is a single immutable `UiState` exposed via `StateFlow`. This is the *Now in Android* official sample pattern. Full reducer/intent-class MVI is heavier and unnecessary at this app's scale; we can evolve to it if state grows complex enough to warrant it.

### XML policy

**Refrain from XML unless necessary.** Required XML survivors: `AndroidManifest.xml`, resource files Android can't read otherwise (`mipmap-*`, `xml/backup_descriptor`, `values/strings.xml` for translations). UI is Compose. Themes are `Theme.kt` Compose theming, not `themes.xml`. Adapters (`@BindingAdapter`) are deleted with DataBinding.

### Code-to-abstraction principle

Every cross-layer dependency is an **interface**, with the concrete implementation injected via Hilt. ViewModels depend on `MovieRepository` (interface), not `MovieRepositoryImpl`. Repositories depend on `RemoteDataSource` / `LocalDataSource` interfaces. Test doubles replace implementations without mocking frameworks where possible.

---

## 3. Required setup: TMDb API key

The build pulls `myTMDBApiKey` from Gradle properties and emits it as `BuildConfig.TMDB_API_KEY` (`app/build.gradle.kts`, AGP variant API: `androidComponents.onVariants { variant.buildConfigFields?.put(...) }`). Without it, Gradle throws `InvalidUserDataException` at configuration time. Set it once in `~/.gradle/gradle.properties` (NOT the repo's `gradle.properties`):

```
myTMDBApiKey="<YOUR_TMDB_V3_KEY>"
```

The quotes are required — a `String` `BuildConfigField`'s value must carry its own quotation marks (android/skills `agp-9-upgrade` BuildConfig rule), and the property value is passed through verbatim.

### Secrets policy (strict)

- **No secrets in the repo. Ever.** Not in `gradle.properties`, not in `local.properties` (it's gitignored but treat it as a tripwire), not in source.
- When a build, CI, or runtime path needs a credential, the assistant **must prompt the user** to add it to GitHub Secrets (or local-only Gradle properties) before wiring the workflow — never commit a placeholder that looks like a real value.
- Required GitHub Secret today: **`TMDB_API_KEY`** (raw v3 key, no quotes). The CI workflow wraps it in quotes when exporting `ORG_GRADLE_PROJECT_myTMDBApiKey` so the `BuildConfigField` value carries its required quotes.

---

## 4. Workflow rules

### Tracking issues

**No PR without a tracking issue.** Every PR's description references its issue (`Closes #N` / `Fixes #N`). If an issue doesn't exist for the work, open one first or ask the user.

### Docs after every unit of work

When an issue's work is done, **before opening the PR**, re-read `CLAUDE.md` and `README.md` and update every statement the change made stale (versions, file paths, "pending/done" status, follow-up issue numbers). Docs changes ride in the same PR as the code — not a separate docs PR.

### Branching & commits

- **GitHub Flow.** Short-lived branch off `master` per issue, named `<type>/<issue-number>-<slug>` (e.g. `feat/42-compose-detail-screen`). Squash-merge on green CI.
- **Conventional Commits** for commit *and* squash-merge titles: `feat:`, `fix:`, `refactor:`, `chore:`, `docs:`, `test:`, `build:`, `ci:`, `perf:`. Body wraps at 72; references the issue.

### Tagging & releases

- Tags are **semver `vMAJOR.MINOR.PATCH`** matching the Android `versionName`. Bump `versionCode` monotonically.
- Tag on `master` after the release commit; create a GitHub Release with auto-generated notes. CI's release job (when added) builds a signed AAB on tag push.

---

## 5. Common commands

```bash
./gradlew assembleDebug                # build debug APK
./gradlew installDebug                 # build + install on connected device/emulator
./gradlew test                         # JVM unit tests (app/src/test)
./gradlew :app:testDebugUnitTest --tests "com.example.android.popularmovies2.data.MovieRepositoryImplTest.fetchPopularMovies_delegatesToNetwork"   # single test
./gradlew connectedAndroidTest         # instrumented tests (needs device/emulator)
./gradlew lint                         # Android Lint
./gradlew koverHtmlReport              # coverage HTML at app/build/reports/kover/html/
./gradlew koverVerify                  # fail build if coverage < threshold (60% line)
./gradlew clean
./gradlew detekt                       # static analysis (baseline: config/detekt/baseline.xml)
./gradlew spotlessCheck                # format check
./gradlew spotlessApply                # auto-fix formatting
```

### Coverage rules

- Kover plugin is applied in `app/build.gradle.kts` with a `koverVerify` rule pinning min line coverage to **60%**.
- Excluded from coverage: Hilt code-gen (`Hilt_*`, `*HiltModules*`, `*HiltComponents*`, `*_GeneratedInjector`, `dagger.hilt.internal.*`, `hilt_aggregated_deps`), Room/DataBinding/R/BuildConfig generated code, Activities, RecyclerView adapters, BindingAdapters, `ui.EdgeToEdgeKt` (window-insets glue), the `di.module` package, DTOs/entities in `data.model.*`, and the `ui.image` package (Coil delegate + interface).
- ViewModels take their dependencies via constructor injection (`MovieRepository`, `NetworkMonitor` — both interfaces) so they're JVM-unit-testable with simple mockito-kotlin `mock<MovieRepository>()` — no Robolectric, no Hilt test components.
- `DetailViewModel` uses `SavedStateHandle` for its `movieId` argument; tests construct `SavedStateHandle(mapOf(MainActivity.MOVIE_OBJECT to sampleMovie()))` directly.

---

## 6. Current SDK / toolchain

- `compileSdk` **37**, `targetSdk` **36**, `minSdk` 26. compileSdk 37 is required by core 1.19 / Coil 3.6 / OkHttp 5.5 AAR metadata (#34); it only widens the compile-time API surface. `targetSdk` (runtime behavior, verified for edge-to-edge in #33) stays 36 until we test 37 behavior changes.
- **Java 17** source/target set **only** by `compileOptions` (`sourceCompatibility`/`targetCompatibility` = 17). Under built-in Kotlin (#35), `jvmTarget` derives from `targetCompatibility` — **don't add** a `kotlin { compilerOptions { jvmTarget } }` block or the old `android { kotlinOptions { } }` block. Matches Now in Android. D8 desugars to DEX for `minSdk 26` regardless, so this costs nothing at runtime; it prevents "cannot inline bytecode built with JVM target 17" errors from newer libraries. Don't go above 17 — no benefit on Android, and Java library APIs beyond the device's API level aren't available anyway.
- AGP 9.5.3, Gradle 9.9.3, Kotlin 2.4.21 (#34). **Built-in Kotlin** (#35): no `org.jetbrains.kotlin.android` plugin; AGP aligns KGP to the Kotlin version of the `parcelize`/`serialization` plugins declared in the root build. `jvmTarget` is not set — built-in Kotlin derives it from `compileOptions.targetCompatibility` (17).
- **Kotlin 2.5 is blocked by Hilt**: `hiltJavaCompile` bundles `kotlin-metadata-jvm` ≤ 2.4 ("Provided Metadata instance has version 2.5.0, while maximum supported version is 2.4.0"), and Hilt 2.61 is the latest. Retry on the next Hilt release. (Room was the first blocker under kapt; KSP removed that.)
- **KSP** 2.3.15 for Hilt + Room (`ksp(...)`); **legacy-kapt** (`com.android.legacy-kapt`, same version as AGP) only for DataBinding. Never re-add `org.jetbrains.kotlin.kapt` — it is incompatible with built-in Kotlin.
- **kapt ↔ lint race:** lint's test-source analysis reads kapt stubs (`build/tmp/kapt3/stubs/*`) without a task dependency, so one invocation running both could crash lint intermittently (`Error while resolving FirRegularClassImpl`). `app/build.gradle.kts` orders `lintAnalyze*` after `kapt*` tasks (lazy `tasks.named { }`). legacy-kapt still runs for DataBinding, so keep it until DataBinding is gone.
- Repos: `google()` + `mavenCentral()` (jcenter removed)
- Daemon JVM pinned to **JDK 21** (Amazon Corretto, generated by `./gradlew updateDaemonJvm --jvm-version=21`) via `gradle/gradle-daemon-jvm.properties`; CI's `setup-java` also uses 21. The daemon JDK is independent of the bytecode target (Java 17 above). AGP 9 requires ≥ 17; `org.gradle.toolchains.foojay-resolver-convention` 0.10.0 enabled in `settings.gradle.kts`
- DataBinding *and* ViewBinding both enabled (`android.buildFeatures` in `app/build.gradle.kts`) — both slated for removal in the Compose migration
- Multidex dropped — `minSdk = 26` makes the 64K dex limit a non-issue
- ProGuard/R8 disabled in release (`isMinifyEnabled = false`)
- `gradle.properties` holds **no AGP compatibility flags** (#35 removed `builtInKotlin`, `newDsl`, `uniquePackageNames`, `enableAppCompileTimeRClass`, `nonTransitiveRClass`, `nonFinalResIds`, `defaults.buildfeatures.resvalues`, `sdk.defaultTargetSdkToCompileSdkIfUnset`, `usesSdkInManifest.disallowed`, `dependency.useConstraints`, `r8.strictFullModeForKeepRules`, `r8.optimizedResourceShrinking`). Don't re-add them; fix the code instead.
- **Jetifier is off.** `./gradlew :app:checkJetifier` lists only `expandableTextView` → `support-annotations` (annotations only, not needed at runtime; verified on device). The Compose migration deletes that library.
- Root `build.gradle.kts` declares **every** plugin from the catalog `apply false`; modules apply them by alias. No custom `clean` task — Gradle's built-in one is used.
- **No `.java` sources remain** (the last one, `ExampleInstrumentedTest`, was converted in #32). New code is Kotlin only.

Current direct deps (canonical versions live in `gradle/libs.versions.toml`):

- **Hilt** 2.61 (DI; `@HiltAndroidApp`, `@HiltViewModel`, `@AndroidEntryPoint`, `@Binds`/`@Provides`/`@InstallIn(SingletonComponent::class)`)
- **Coroutines** `kotlinx-coroutines-android` 1.11.0 + `-test`
- **Lifecycle** 2.11.1 (`runtime-ktx` + `viewmodel-ktx`; no LiveData artifact is declared — `lifecycle-livedata-core` only arrives transitively via AppCompat/Fragment and must not be used)
- **Retrofit** 3.0.0 + `converter-kotlinx-serialization`; **OkHttp** 5.5.1 pinned via `platform(okhttp-bom)` (Retrofit 3 is built against 4.12; 5.x is the resolved runtime). `okhttp-logging-interceptor` was removed in #34 — nothing used it.
- **kotlinx.serialization** 1.13.0 (the only JSON library; no Moshi/Gson) (`Json { ignoreUnknownKeys = true; explicitNulls = false }`)
- **Room 3** 3.0.3 (`androidx.room3.*` imports, KSP-only, #39; DAO returns `Flow<…>`; writes are `suspend`) + **`androidx.sqlite:sqlite-framework`** 2.7.1 for `AndroidSQLiteDriver` (Room 3 requires a `SQLiteDriver`; the framework driver uses the OS SQLite and ships no native `.so`). The `androidx.room3` Gradle plugin exports the schema to `app/schemas/` (`room3 { schemaDirectory(...) }`) — **commit every schema JSON**; a schema change must bump `version` and come with a reviewed schema diff. The Room 3 schema's identity hash equals the one Room 2.8 wrote, so existing installs upgrade without `fallbackToDestructiveMigration` wiping favorites (verified on device).
- **Coil** 3.6.3 (`io.coil-kt.coil3`, + `coil-network-okhttp` because Coil 3 ships no network fetcher; hidden behind `ui.image.ImageLoader`)
- **Activity** 1.13.0 (for `by viewModels()` reaching Hilt's factory); **Core** 1.19.1; **AppCompat 1.7.1** — pinned explicitly because the edge-to-edge `offsetContentBelowActionBar()` depends on 1.7's content layout (1.2.0 was declared before, and 1.7.1 only arrived transitively via Coil's `appcompat-resources`). Don't let it float.
- **Timber** 5.0.1 (#34; the old `disable += "LintError"` workaround for Timber 4's lint detector is gone)

Target-stack libraries were bumped to latest stable in #34. **Do not re-add** dependencies removed as unused in #32: `org.jetbrains:annotations`, `lifecycle-common-java8` (deprecated), `coordinatorlayout`, `arch-core:core-testing` (LiveData-only). Add a dependency only when code references it.

---

## 7. Current architecture

MVVM + single-Repository, DI via **Hilt**. The data, DI, imaging, and JSON layers all sit on the target stack; only the UI layer (XML + Activities) is still legacy — see "Still to migrate" at the end of this section.

```
@AndroidEntryPoint Activity → @HiltViewModel ViewModel → MovieRepository (interface)
                                                          └─► MovieRepositoryImpl
                                                              ├─► NetworkDataSource (Retrofit suspend → TMDb)
                                                              └─► LocalDataSource (Room: favorite_movies.db, Flow + suspend)
```

- `MoviesApp` is `@HiltAndroidApp`. There is no manual `Component` build any more — Hilt manages `SingletonComponent` automatically. The legacy `di/component/`, `di/scopes/`, `di/qualifier/` packages and `ContextModule` are all deleted.
- Modules live in `di/module/` and use `@Module @InstallIn(SingletonComponent::class)`:
  - `NetworkModule` (Retrofit + `kotlinx.serialization.Json` + `converter-kotlinx-serialization`, `@Singleton`).
  - `OkHttpClientModule` (`@Singleton`).
  - `FavoriteDatabaseModule` (Room 3 `AppDatabase` built with `Room.databaseBuilder<AppDatabase>(context, name).setDriver(AndroidSQLiteDriver())` + `MovieDao`, via `@ApplicationContext Context`).
  - `RepositoryModule` (`@Binds @Singleton bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository`) — the headline abstraction-principle binding.
  - `NetworkMonitorModule` (`@Provides @Singleton networkMonitor(@ApplicationContext)` — builds the `ConnectivityManager` + `NetworkRequest` and returns `ConnectivityManagerNetworkMonitor`).
- ViewModels are constructor-injected (`@HiltViewModel class FooViewModel @Inject constructor(repository: MovieRepository, ...)`). Activities use `by viewModels<FooViewModel>()`. **No more `*ViewModelFactory` classes**, and no more `(application as MoviesApp).movieComponent.getAppRepository()` Demeter chains — both gone with #21.
- Per-screen runtime arguments (e.g. `DetailViewModel.movieId`) ride `SavedStateHandle`. `ComponentActivity.defaultViewModelCreationExtras` promotes Intent extras to the SavedStateHandle, so `DetailActivity` putting a `Movie` Parcelable under `MainActivity.MOVIE_OBJECT` is all the wiring needed — the VM reads it via `savedStateHandle.get<Movie>(MOVIE_OBJECT)`. **Never read `Intent` extras from inside a ViewModel directly** — go through `SavedStateHandle`.
- `MovieRepositoryImpl`: network reads are `suspend fun` returning `List<T>` (the unwrap-then-map from `MoviesList`/`ReviewsList`/`TrailerList` happens inside `NetworkDataSource`, which then maps `MovieDto → Movie` via `data/Mappers.kt`). Room reads are `Flow<List<Movie>>` / `Flow<Movie?>` (`LocalDataSource` maps `MovieEntity → Movie`). Writes are `suspend fun`. **No `LiveData`, no `CompositeDisposable`, no `clearDisposables`** — cancellation rides `viewModelScope`.
- ViewModels expose **`StateFlow<T>` only**. One-shot network results use `MutableStateFlow<T>` updated from `viewModelScope.launch { runCatching { … }.onSuccess { _state.value = it }.onFailure { Timber.w(…) } }`; reactive Room reads use `repository.flow.stateIn(viewModelScope, WhileSubscribed(5_000), initialValue)`. **Never re-introduce `LiveData` exposure.**
- Activities collect VM `StateFlow`s with `lifecycleScope.launch { repeatOnLifecycle(STARTED) { vm.flow.collect { … } } }`. **No `.observe(this)` callsites.** When a single drawer-style screen flips between multiple flow sources (see `MainActivity.bindMovies`), keep a `currentJob: Job?` field and cancel/replace it on path change.
- `Movie` is the **domain type** only — a `@Parcelize data class` in `data.model`. Room uses `MovieEntity` (`data.local`, `@Entity(tableName = "favorite_movies")` with an auto-generated PK + unique `tmdb_id` column). Network uses `MovieDto` (`data.model`, `@Serializable`). Mappers (`data/Mappers.kt`) translate at the data-source edge; **domain code never sees `MovieDto` or `MovieEntity`**. The favorite-by-id lookup queries `WHERE tmdb_id = :tmdbId`.
- **Comparing `Movie` instances: use `movieId` only, not `==`.** The same logical TMDb movie has `isFavorite = false` when it came from the network DTO mapper and `isFavorite = true` when it came from the Room entity mapper, so full data-class equality returns false for genuinely-equal entities. The fix in `DetailActivity` (post-#27) is the canonical example.
- Image loading: `ui.image.ImageLoader` interface + `CoilImageLoader` impl; `MoviesApp` implements `ImageLoaderHost` so the two `@BindingAdapter`s (`posterUrl`, `backDropUrl`) reach the loader via `(context.applicationContext as ImageLoaderHost).imageLoader.load(...)`. **Only `CoilImageLoader.kt` imports `coil3.*`** — never reference Coil directly from UI / VM / adapter callsites. Compose migration swaps the impl for a Composable wrapper around `coil3.compose.AsyncImage`.
- **Edge-to-edge (targetSdk ≥ 35 enforces it).** Every Activity calls `enableEdgeToEdgeWithDarkStatusBar()` (in `ui/EdgeToEdge.kt`) **before** `super.onCreate()`; it forces light status-bar icons. After `setContentView()` it calls `offsetContentBelowActionBar()`: AppCompat ≥ 1.7 lays `android.R.id.content` out full-window under the action bar and passes status-bar + action-bar height as the top inset, so the content frame pads itself by it (AppCompat 1.6 did this implicitly — #34 regression fix). `AppTheme`'s `android:windowBackground = @color/colorPrimaryDark` fills the transparent status bar, display cutouts, and nav-bar padding — don't set it back to a light color. The **scrolling container** takes the remaining insets: call `view.applySystemBarInsetsAsPadding()` (left/right/bottom) and set `android:clipToPadding="false"` on it in XML. Don't add `android:fitsSystemWindows` to layouts. In Compose this becomes Scaffold `innerPadding` → `contentPadding`, per the `edge-to-edge` skill.
- **Back navigation:** never call the deprecated `onBackPressed()`; use `onBackPressedDispatcher.onBackPressed()` (predictive back is on by default at targetSdk 36). Intent extras: `IntentCompat.getParcelableExtra(intent, key, T::class.java)`, not the deprecated `getParcelableExtra<T>()`.
- Logging: Timber, planted only in debug, with tag `Constants.TAG = "MyApp"`.
- Connectivity: `NetworkMonitor` (`data/network/NetworkMonitor.kt`) exposes `Flow<Boolean>` via `callbackFlow` + `ConnectivityManager.NetworkCallback`. Used by `MainViewModel.isOnline: StateFlow<Boolean>` (collected by `MainActivity` with `repeatOnLifecycle(STARTED)`). Primary constructor takes injected `ConnectivityManager?` + `NetworkRequest` (Hilt-provided in production via `NetworkMonitorModule`; tests pass mocks directly). **Never re-introduce synchronous `isNetworkConnected(context)` polling** — observe the flow.

### Still to migrate

- **UI → Compose + Navigation-Compose.** Two Activities (`MainActivity` RecyclerView grid + `DetailActivity`), `R.layout.*` XML, DataBinding `@BindingAdapter`s, ViewBinding flag. Sort mode (`"Popular"`/`"Top Rated"`/`"Favorites"`) is a `String` saved via `onSaveInstanceState` — that becomes `SavedStateHandle` / nav arg in the Compose VM. Both activities collapse into one `ComponentActivity` hosting a `NavHost`. Drop DataBinding + ViewBinding from `buildFeatures`. Use `coil3.compose.AsyncImage` to retire the `@BindingAdapter` indirection.
- **UiState consolidation** per screen — fold the per-collection `StateFlow<List<Movie>>`s in `MainViewModel` and the `reviews` / `trailers` / `favoriteMovie` triple in `DetailViewModel` into a single immutable `UiState` data class per screen.
- **Detekt 2.0** once stable: 1.23.8 runs fine without type resolution but uses Gradle APIs deprecated for removal in Gradle 10 (`ReportingExtension.file`, `Configuration.setVisible`); move to `dev.detekt` 2.x before upgrading to Gradle 10.
- **`build-logic/` convention plugins** to retire the repeated config across modules (currently a single-module app, but laying the foundation now keeps the eventual multi-module split mechanical).
- **Kotlin 2.5** once Hilt ships a `kotlin-metadata-jvm` that reads 2.5 metadata.

---

## 8. CI

GitHub Actions at `.github/workflows/ci.yml` (added as part of the modernization). Runs on push to `master` and on every PR. Pipeline:

1. JDK 21 (Amazon Corretto) — must match the vendor + version in `gradle/gradle-daemon-jvm.properties`, otherwise Gradle auto-provisions a second JDK on every run
2. `gradle/actions/setup-gradle` (cache) + Gradle wrapper validation
3. Fail fast if the `TMDB_API_KEY` secret is missing, then export it as a Gradle property
4. Separate steps, in order: `spotlessCheck`, `detekt`, `lint`, `testDebugUnitTest`, `koverVerify`, `assembleDebug`
5. Uploads `app/build/reports/`, `build/reports/detekt/` + lint HTML as artifacts on failure

Run the same tasks locally before pushing: `./gradlew spotlessCheck detekt lint testDebugUnitTest koverVerify assembleDebug`.

**README badges** are static shields.io badges for versions (Kotlin, min/target SDK, AGP) plus the live CI badge. When a version they show changes, update the badge in the same PR (part of the "docs after every unit of work" rule).

The TMDb key is injected as the `TMDB_API_KEY` GitHub secret and re-exported as `ORG_GRADLE_PROJECT_myTMDBApiKey` (with the surrounding quotes a String `BuildConfigField` requires) in the workflow `env`. Do not log the key. Do not echo `gradle.properties` in CI logs.

---

## 9. Skills & external references the assistant should consult

- **`github.com/android/skills`** — Android-team skill packs. **Use them proactively whenever a task matches** (standing user instruction): read the skill's `SKILL.md` *before* editing and follow its steps/verification. A subset is installed locally under `~/.claude/skills/` (e.g. `edge-to-edge`, `navigation-3`, `testing-setup`, `android-cli`); anything else, fetch read-only from upstream, e.g. `gh api repos/android/skills/contents/build-system/agp/agp-9-upgrade/SKILL.md --jq .content | base64 -d` (list all with `gh api 'repos/android/skills/git/trees/main?recursive=1' --jq '.tree[].path' | grep SKILL.md`). Mention in the PR body which skill guided the change.
  - `migrate-xml-views-to-jetpack-compose` — for any XML layout → Compose migration (this repo has many).
  - `agp-9-upgrade` — AGP 9 follow-through (Hilt ≥ 2.59.2, KSP ≥ 2.3.6, built-in Kotlin, new DSL, kapt → KSP, compat-flag removal). Applied in #35 (built-in Kotlin, new DSL, KSP + legacy-kapt for DataBinding, variant-API BuildConfig, flag removal).
  - `testing-setup` — when adding instrumented/UI/screenshot test infrastructure.
  - `r8-analyzer` — when enabling R8 in release.
  - `edge-to-edge` — Compose-only skill; #33 applied its rules to the legacy XML screens with View equivalents (see §7 Edge-to-edge). Re-run it during the Compose migration.
  - `camera1-to-camerax`, `play-billing-library-version-upgrade`, `navigation-3` — situational.
- **"7 Gradle Kotlin DSL tricks for human-friendly builds"** (Modexa, Medium) — guiding patterns for the Gradle migration:
  1. Version catalog (`gradle/libs.versions.toml`) — references like `libs.androidx.compose.ui` not strings.
  2. Convention plugins in `build-logic/` (e.g. `popularmovies.android.application.gradle.kts`).
  3. Type-safe project accessors (`projects.feature.detail`).
  4. Configuration avoidance (`tasks.register` not `tasks.create`, lazy `Provider<T>`).
  5. Typed Gradle extensions over `extra`.
  6. Platform/BOM + bundles for coherent transitive versions.
  7. Small English-reading helpers (e.g. `Project.env(name)`).
- **Now in Android** sample (`github.com/android/nowinandroid`) — canonical reference for the target architecture (Hilt + Compose + Coroutines + Room/DataStore + multi-module + version catalog + convention plugins). When in doubt, mirror its conventions.
