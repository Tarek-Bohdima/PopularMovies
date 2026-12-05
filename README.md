# CineScope

[![CI](https://github.com/Tarek-Bohdima/CineScope/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/Tarek-Bohdima/CineScope/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-34A853?logo=android&logoColor=white)
![targetSdk](https://img.shields.io/badge/targetSdk-36-34A853?logo=android&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.5-3DDC84?logo=gradle&logoColor=white)
![Coverage gate](https://img.shields.io/badge/coverage_gate-%E2%89%A560%25_(Kover)-blue)
![Code style](https://img.shields.io/badge/code_style-ktlint-FF4081)
![Static analysis](https://img.shields.io/badge/static_analysis-detekt-E00000)
![License](https://img.shields.io/badge/license-all_rights_reserved-lightgrey)

CineScope is an Android app for discovering movies from [The Movie DB][tmdb]: browse trending, now-playing, popular, top-rated and upcoming lists, search by title and genre, compare ratings, see the cast and where to stream, rent or buy a movie, read reviews, watch trailers right in the app, keep favorites and a watchlist, and share a movie — all viewable offline. It adapts to phones, foldables and tablets. Settings pick the theme, grid size, where-to-watch region and more.

> _This product uses the TMDb API but is not endorsed or certified by TMDb. External ratings are provided by [OMDb][omdb] (CC BY-NC 4.0). Where-to-watch data is provided by [JustWatch][justwatch]._

<p>
  <img src="ScreenShots/01-home-phone.png" width="220" alt="Home feed">
  <img src="ScreenShots/02-detail-phone.png" width="220" alt="Movie detail">
  <img src="ScreenShots/03-grid-phone.png" width="220" alt="See all grid">
</p>

## What it does

- **Browse** a home feed: a carousel of this week's trending movies and a row per list (trending, now playing, popular, top rated, coming soon), with "See all" opening an adaptive grid that keeps loading as you scroll.
- **Search** by title, by genre, or both, in the Search tab. Results follow the text as you type, page in as you scroll, and survive switching tabs or the app being closed in the background.
- **Open a movie** for a backdrop hero, runtime, tagline and genres, who directed and wrote it, its budget and box office, the cast, trailers, reviews, and rows of similar movies to jump to — all from a single TMDb request.
- **Watch the trailer** without leaving the app: it plays in YouTube's own player under the backdrop, full screen in landscape with one tap, and carries on where it was through a rotation. A video its owner won't let other apps embed opens in the YouTube app instead, as does "Open in YouTube".
- **See where to watch it**: the streaming services, stores and free options in your country, with a link to every option on TMDb. Streaming data from [JustWatch][justwatch].
- **Adapts to the window**: a bottom bar on phones and a navigation rail on wider screens, where a grid and the movie you pick sit side by side.
- **Compare ratings** from IMDb, Metacritic and TMDb side by side, with a link to the movie's Rotten Tomatoes page. External ratings come from [OMDb][omdb] and are cached for a week.
- **Keep a library**: the heart adds a movie to your favorites, and the bookmark puts it on your watchlist as *Want to watch* or *Watched*. The Library tab shows each shelf, sorted by when you added the movies, by title or by rating. Everything is stored on the device and works offline.
- **Share** a movie through the system share sheet, as a link to its TMDb page.
- **Make it yours** in the Settings tab: a dark, light or system theme, Material You colors on Android 12+, comfortable or compact grids, the country whose streaming offers you see, and whether search includes adult titles. You can also clear the cached ratings, and About credits every data source. Settings are kept on the device with DataStore.
- **Reacts to connectivity changes live** — losing signal mid-session swaps to the offline UI within seconds; regaining signal auto-reloads the lists.

## Tech stack

The app is split into layered Gradle modules. Every cross-layer dependency is a public interface whose implementation is `internal` to its module and bound by Hilt, so callers can't reach an implementation, and a CI check keeps module dependencies pointing down the layers, so cycles can't form. See [CLAUDE.md](./CLAUDE.md) for the full decision set and conventions (code-to-interface, SOLID, the design patterns in use, the Law-of-Demeter rule and the identity-vs-equality rule).

| Concern | Choice |
|---|---|
| Language / SDK | Kotlin 2.4 · `minSdk` 26 · `targetSdk` 36 · `compileSdk` 37.1 |
| Build | Gradle 9.9 (Kotlin DSL) · version catalog (`gradle/libs.versions.toml`) · **convention plugins** in `build-logic/` · type-safe project accessors · AGP 9.5 with built-in Kotlin · **KSP** for Hilt + Room (no kapt) |
| Modules | `:app` · `:feature:home` · `:feature:search` · `:feature:library` · `:feature:settings` · `:feature:detail` · `:core:ui` · `:core:data` · `:core:network` · `:core:database` · `:core:datastore` · `:core:designsystem` · `:core:model` · `:core:testing` · `:baselineprofile` (instrumentation only) — acyclic, checked by `checkModuleGraph` |
| UI | **Jetpack Compose** (Material 3, Compose BOM) · single Activity · stateless screen composables with previews · design system in `:core:designsystem` (cinema palette, Outfit type, shared components) |
| Navigation | **Navigation 3** — `NavDisplay` over saveable per-tab back stacks; per-entry ViewModels; arguments via Hilt assisted injection · **Material 3 adaptive**: `NavigationSuiteScaffold` (bar / rail) and a list-detail scene strategy |
| Architecture | MVVM + UDF — one immutable `UiState` `StateFlow` per ViewModel, collected with `collectAsStateWithLifecycle()`; repositories and data sources behind interfaces (SOLID) |
| DI | **Hilt** 2.61 |
| Async | **Coroutines + Flow / StateFlow** — no RxJava, no LiveData · **Paging 3** for "See all" and search |
| Networking | Retrofit 3.0 `suspend` + OkHttp 5 (API keys added by an interceptor, one client per API) + `converter-kotlinx-serialization` — TMDb for the catalog, OMDb for IMDb and Metacritic ratings |
| JSON | **kotlinx.serialization** 1.13 (compile-time, no reflection) |
| Local persistence | Room 3 (`androidx.room3`) with the framework `AndroidSQLiteDriver` — favorites, the watchlist and a 7-day ratings cache; DAO reads return `Flow`, writes are `suspend`; schemas exported to `core/database/schemas/`, upgrades via auto-migrations · **Preferences DataStore** 1.3 for settings |
| Image loading | **Coil** 3.6 `AsyncImage`, wrapped in a single `MovieImage` composable |
| Connectivity | `NetworkMonitor` interface wrapping `ConnectivityManager.NetworkCallback` as `Flow<Boolean>` |
| Release | **R8** (AGP 9.3+ `optimization {}` DSL, no custom keep rules) + **baseline profile** for cold start, generated by a `:baselineprofile` module with a startup macrobenchmark |
| Testing | JUnit 4 + mockito-kotlin + coroutines-test for ViewModels; Compose UI tests on **Robolectric** (JVM, in CI) |
| Coverage | **Kover** — merged across modules, ≥60% line gate (`koverVerifyAggregated`) enforced in CI |
| Code quality | **Spotless** + ktlint (`android_studio` style, Compose rules) · **Detekt** (empty baseline) |
| CI | GitHub Actions — format, module graph, Detekt, lint, unit tests, coverage gate, debug build and R8 release build on every PR and push to `master` |

## Architecture

```
:app                 MainActivity (theme from settings) → CineScopeApp (NavigationSuiteScaffold + Navigation 3
  │                    NavDisplay with a Material list-detail scene strategy)
  ├─► :feature:home      HomeRoute      → HomeScreen      ← HomeViewModel
  │                      MovieGridRoute → MovieGridScreen ← MovieGridViewModel  ("See all")
  ├─► :feature:search    SearchRoute    → SearchScreen    ← SearchViewModel
  ├─► :feature:library   LibraryRoute   → LibraryScreen   ← LibraryViewModel
  ├─► :feature:settings  SettingsRoute  → SettingsScreen  ← SettingsViewModel
  └─► :feature:detail    DetailRoute    → DetailScreen    ← DetailViewModel
          │
          ├─► :core:ui             PagedMovieGrid · offline / error messages  ─► :core:designsystem
          ├─► :core:designsystem   theme · MovieCard · HeroCarousel · RatingBadge · MovieImage (the only Coil call site)
          └─► :core:data           MovieRepository (Paging 3) · FavoritesRepository · WatchlistRepository · RatingsRepository · UserPreferencesRepository · NetworkMonitor  (interfaces)
                  │ implementation detail, invisible to features
                  ├─► :core:network    MovieNetworkDataSource ← Retrofit + OkHttp → TMDb API
                  │                    (MovieDto → Movie at the edge)
                  ├─► :core:datastore  UserPreferencesDataSource ← Preferences DataStore → user_preferences
                  └─► :core:database   FavoritesLocalDataSource · WatchlistLocalDataSource ← Room 3 → favorite_movies.db
                                       (MovieEntity ↔ Movie at the edge)
                          all ──► :core:model   Movie · MovieDetails · Genre · Review · Trailer · MovieCategory · WatchStatus · UserPreferences
```

Dependencies only point down: features never depend on each other (the app wires them with navigation callbacks), and core modules never depend on features. Implementations are `internal`; Hilt binds them to the public interfaces.

`Movie` is a `@Parcelize` domain type with no Room or kotlinx.serialization annotations on it; `MovieEntity` and `MovieDto` are `internal` to `:core:database` and `:core:network`, mapped at each module's edge. The repository public surface speaks domain types only.

## Build

You need two free API keys: a TMDb v3 key (sign up at [themoviedb.org][tmdb-signup] and grab a v3 key from your account's "API" page) and an [OMDb key][omdb-key].

The build reads them from the Gradle properties `myTMDBApiKey` and `myOmdbApiKey` and emits them as `BuildConfig` fields. Add them **once** to your **user-level** Gradle properties — never to the repo's `gradle.properties`:

| OS | File |
|---|---|
| macOS / Linux | `~/.gradle/gradle.properties` |
| Windows | `%USERPROFILE%\.gradle\gradle.properties` |

```properties
myTMDBApiKey="<your-v3-key-here>"
myOmdbApiKey="<your-omdb-key-here>"
```

The surrounding double-quotes are required — each value is passed verbatim as a String `BuildConfigField`, whose value must include its own quotes.

Then:

```bash
./gradlew installDebug          # build + push to a connected device/emulator
./gradlew :app:assembleRelease  # R8-optimized release APK
./gradlew :app:bundleRelease    # App Bundle for Play (signed with the upload key when it's configured)
./gradlew test                  # JVM unit tests
./gradlew koverHtmlReportAggregated  # merged coverage HTML at build/reports/kover/htmlAggregated/
./gradlew koverVerifyAggregated      # fail if merged line coverage < 60%
./gradlew checkModuleGraph           # fail on a same-layer or upward module dependency
./gradlew spotlessApply         # auto-format Kotlin + build scripts
./gradlew detekt                # static analysis
```

For the full list of supported tasks, see [CLAUDE.md §5](./CLAUDE.md#5-common-commands).

Releases ship to Google Play's internal testing track: tagging `v<versionName>` builds the signed bundle in CI (see [CLAUDE.md §4](./CLAUDE.md#4-workflow-rules)).

## Project history

CineScope started in 2020 as a small Java app and has since been rebuilt on the Google-recommended stack listed above: Kotlin, Jetpack Compose with Navigation 3, Hilt, Coroutines/Flow, Room 3 and kotlinx.serialization, in layered Gradle modules on AGP 9.

## Screenshots

### Phone

| Home | Movie | Where to watch | Cast and trailers | See all | Search |
| --- | --- | --- | --- | --- | --- |
| <img src="ScreenShots/01-home-phone.png" width="160"> | <img src="ScreenShots/02-detail-phone.png" width="160"> | <img src="ScreenShots/08-detail-watch-phone.png" width="160"> | <img src="ScreenShots/09-detail-cast-phone.png" width="160"> | <img src="ScreenShots/03-grid-phone.png" width="160"> | <img src="ScreenShots/06-search-phone.png" width="160"> |

### Tablet

| Home | "See all" with a movie beside it |
| --- | --- |
| <img src="ScreenShots/04-home-tablet.png" width="480"> | <img src="ScreenShots/05-list-detail-tablet.png" width="480"> |

| Search with a movie beside it |
| --- |
| <img src="ScreenShots/07-search-tablet.png" width="480"> |

## Copyright

Copyright © 2020–2026 Tarek Bohdima. **All rights reserved.** The code is public for reference only. **No license is granted**: you may not use, copy, modify, run or redistribute any part of it without written permission. See [LICENSE](./LICENSE).

[tmdb]: https://www.themoviedb.org/
[tmdb-signup]: https://developers.themoviedb.org/3/getting-started/introduction
[omdb]: https://www.omdbapi.com/
[omdb-key]: https://www.omdbapi.com/apikey.aspx
[justwatch]: https://www.justwatch.com/
