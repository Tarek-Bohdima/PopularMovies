# Popular Movies

[![CI](https://github.com/Tarek-Bohdima/PopularMovies/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/Tarek-Bohdima/PopularMovies/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-34A853?logo=android&logoColor=white)
![targetSdk](https://img.shields.io/badge/targetSdk-36-34A853?logo=android&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.5-3DDC84?logo=gradle&logoColor=white)
![Coverage gate](https://img.shields.io/badge/coverage_gate-%E2%89%A560%25_(Kover)-blue)
![Code style](https://img.shields.io/badge/code_style-ktlint-FF4081)
![Static analysis](https://img.shields.io/badge/static_analysis-detekt-E00000)
![License](https://img.shields.io/badge/license-all_rights_reserved-lightgrey)

A small Android app that browses popular and top-rated movies from [The Movie DB][tmdb], lets you read reviews and play trailers on the detail screen, and bookmark favorites locally — viewable offline.

> _This product uses the TMDb API but is not endorsed or certified by TMDb._

<p>
  <img src="ScreenShots/01-popular-portrait.png" width="220" alt="Popular grid">
  <img src="ScreenShots/04-detail-portrait.png" width="220" alt="Detail screen">
  <img src="ScreenShots/03-favorites-portrait.png" width="220" alt="Favorites grid">
</p>

## What it does

- **Browse** popular and top-rated movie posters in a grid (2 columns portrait, 4 landscape).
- **Open a detail screen** showing title, release date, vote, overview, trailers, and reviews.
- **Favorite** a movie with the heart icon. Favorites persist locally in Room and stay accessible while offline.
- **Reacts to connectivity changes live** — losing signal mid-session swaps to the offline UI within seconds; regaining signal auto-reloads the grid.

## Tech stack

The app is split into layered Gradle modules. Every cross-layer dependency is a public interface whose implementation is `internal` to its module and bound by Hilt, so callers can't reach an implementation, and a CI check keeps module dependencies pointing down the layers, so cycles can't form. See [CLAUDE.md](./CLAUDE.md) for the full decision set and conventions (code-to-interface, SOLID, the design patterns in use, the Law-of-Demeter rule and the identity-vs-equality rule).

| Concern | Choice |
|---|---|
| Language / SDK | Kotlin 2.4 · `minSdk` 26 · `targetSdk` 36 · `compileSdk` 37.1 |
| Build | Gradle 9.9 (Kotlin DSL) · version catalog (`gradle/libs.versions.toml`) · **convention plugins** in `build-logic/` · type-safe project accessors · AGP 9.5 with built-in Kotlin · **KSP** for Hilt + Room (no kapt) |
| Modules | `:app` · `:feature:movies` · `:feature:detail` · `:core:data` · `:core:network` · `:core:database` · `:core:designsystem` · `:core:model` · `:core:testing` — acyclic, checked by `checkModuleGraph` |
| UI | **Jetpack Compose** (Material 3, Compose BOM) · single Activity · stateless screen composables with previews |
| Navigation | **Navigation 3** — `NavDisplay` over a saveable back stack; per-entry ViewModels; arguments via Hilt assisted injection |
| Architecture | MVVM + UDF — one immutable `UiState` `StateFlow` per ViewModel, collected with `collectAsStateWithLifecycle()`; repositories and data sources behind interfaces (SOLID) |
| DI | **Hilt** 2.61 |
| Async | **Coroutines + Flow / StateFlow** — no RxJava, no LiveData |
| Networking | Retrofit 3.0 `suspend` + OkHttp 5 (API key added by an interceptor) + `converter-kotlinx-serialization` |
| JSON | **kotlinx.serialization** 1.13 (compile-time, no reflection) |
| Local persistence | Room 3 (`androidx.room3`) with the framework `AndroidSQLiteDriver` — DAO reads return `Flow`, writes are `suspend`; schema exported to `core/database/schemas/` |
| Image loading | **Coil** 3.6 `AsyncImage`, wrapped in a single `MovieImage` composable |
| Connectivity | `NetworkMonitor` interface wrapping `ConnectivityManager.NetworkCallback` as `Flow<Boolean>` |
| Testing | JUnit 4 + mockito-kotlin + coroutines-test for ViewModels; Compose UI tests on **Robolectric** (JVM, in CI) |
| Coverage | **Kover** — merged across modules, ≥60% line gate (`koverVerifyAggregated`) enforced in CI |
| Code quality | **Spotless** + ktlint (`android_studio` style, Compose rules) · **Detekt** (empty baseline) |
| CI | GitHub Actions — format, module graph, Detekt, lint, unit tests, coverage gate, debug build on every PR and push to `master` |

## Architecture

```
:app                 MainActivity → PopularMoviesApp (Navigation 3 NavDisplay)
  │
  ├─► :feature:movies    MovieListRoute → MovieListScreen ← MovieListViewModel
  └─► :feature:detail    DetailRoute    → DetailScreen    ← DetailViewModel
          │
          ├─► :core:designsystem   theme · MovieImage (the only Coil call site)
          └─► :core:data           MovieRepository · FavoritesRepository · NetworkMonitor  (interfaces)
                  │ implementation detail, invisible to features
                  ├─► :core:network    MovieNetworkDataSource ← Retrofit + OkHttp → TMDb API
                  │                    (MovieDto → Movie at the edge)
                  └─► :core:database   FavoritesLocalDataSource ← Room 3 → favorite_movies.db
                                       (MovieEntity ↔ Movie at the edge)
                          all ──► :core:model   Movie · Review · Trailer · MovieCategory
```

Dependencies only point down: features never depend on each other (the app wires them with navigation callbacks), and core modules never depend on features. Implementations are `internal`; Hilt binds them to the public interfaces.

`Movie` is a `@Parcelize` domain type with no Room or kotlinx.serialization annotations on it; `MovieEntity` and `MovieDto` are `internal` to `:core:database` and `:core:network`, mapped at each module's edge. The repository public surface speaks domain types only.

## Build

You need a TMDb v3 API key. Sign up at [themoviedb.org][tmdb-signup] (free) and grab a v3 key from your account's "API" page.

The build reads the key from a Gradle property called `myTMDBApiKey` and emits it as `BuildConfig.TMDB_API_KEY`. Add it **once** to your **user-level** Gradle properties — never to the repo's `gradle.properties`:

| OS | File |
|---|---|
| macOS / Linux | `~/.gradle/gradle.properties` |
| Windows | `%USERPROFILE%\.gradle\gradle.properties` |

```properties
myTMDBApiKey="<your-v3-key-here>"
```

The surrounding double-quotes are required — the value is passed verbatim as a String `BuildConfigField`, whose value must include its own quotes.

Then:

```bash
./gradlew installDebug          # build + push to a connected device/emulator
./gradlew test                  # JVM unit tests
./gradlew koverHtmlReportAggregated  # merged coverage HTML at build/reports/kover/htmlAggregated/
./gradlew koverVerifyAggregated      # fail if merged line coverage < 60%
./gradlew checkModuleGraph           # fail on a same-layer or upward module dependency
./gradlew spotlessApply         # auto-format Kotlin + build scripts
./gradlew detekt                # static analysis
```

For the full list of supported tasks, see [CLAUDE.md §5](./CLAUDE.md#5-common-commands).

## Project history

The original 2020 codebase was a Udacity Android Developer Nanodegree _Stage 2: Trailers, Reviews, and Favorites_ submission. It was Java + Dagger 2 + RxJava 3 + LiveData + DataBinding + Glide + Gson on AGP 4.1. Since then the language (Kotlin), build (AGP 9 with built-in Kotlin + KSP), and the data, DI, JSON, persistence (Room 3), and imaging layers, and finally the UI (XML + DataBinding + two Activities → Jetpack Compose + Navigation 3 in a single Activity), have all been migrated to the Google-recommended target stack listed above.

Per Udacity Honor Code, the original submission files carry a header noting the code is reference-only. Preserve those headers when editing existing files. New files written during the modernization do not require it.

## Screenshots

### Portrait

| Popular | Top Rated | Favorites |
| --- | --- | --- |
| <img src="ScreenShots/01-popular-portrait.png" width="240"> | <img src="ScreenShots/02-top-rated-portrait.png" width="240"> | <img src="ScreenShots/03-favorites-portrait.png" width="240"> |

| Detail | Trailers |
| --- | --- |
| <img src="ScreenShots/04-detail-portrait.png" width="240"> | <img src="ScreenShots/05-trailers-portrait.png" width="240"> |

### Landscape

| Popular | Top Rated |
| --- | --- |
| <img src="ScreenShots/06-popular-landscape.png" width="480"> | <img src="ScreenShots/07-top-rated-landscape.png" width="480"> |

| Favorites | Detail |
| --- | --- |
| <img src="ScreenShots/08-favorites-landscape.png" width="480"> | <img src="ScreenShots/09-detail-landscape.png" width="480"> |

## Copyright

Copyright © 2020–2026 Tarek Bohdima. **All rights reserved.** The code is public for reference only. **No license is granted**: you may not use, copy, modify, run or redistribute any part of it without written permission. See [LICENSE](./LICENSE).

[tmdb]: https://www.themoviedb.org/
[tmdb-signup]: https://developers.themoviedb.org/3/getting-started/introduction
