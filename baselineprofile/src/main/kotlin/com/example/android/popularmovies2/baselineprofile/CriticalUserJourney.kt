package com.example.android.popularmovies2.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

internal const val PACKAGE_NAME = "com.example.android.popularmovies2"

private const val TIMEOUT_MS = 15_000L
private const val GRID = "movie_grid"
private const val DETAIL_LIST = "detail_list"

/** Waits for the movie grid to show posters (the list is loaded from TMDb, so needs network). */
internal fun MacrobenchmarkScope.waitForMovieGrid() {
    check(device.wait(Until.hasObject(By.res(GRID).hasChild(By.clickable(true))), TIMEOUT_MS)) {
        "Movie grid did not load posters (is the device online?)"
    }
}

/** Scrolls the grid down and back up: exercises LazyVerticalGrid and image loading. */
internal fun MacrobenchmarkScope.scrollMovieGrid() {
    val grid = device.findObject(By.res(GRID))
    grid.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    grid.fling(Direction.DOWN)
    device.waitForIdle()
    grid.fling(Direction.UP)
    device.waitForIdle()
}

/** Opens the first movie, scrolls its detail screen, and returns to the grid. */
internal fun MacrobenchmarkScope.openMovieDetailAndReturn() {
    device.findObject(By.res(GRID)).children.first { it.isClickable }.click()
    check(device.wait(Until.hasObject(By.res(DETAIL_LIST)), TIMEOUT_MS)) { "Detail did not open" }
    val detail = device.findObject(By.res(DETAIL_LIST))
    detail.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    detail.fling(Direction.DOWN)
    device.waitForIdle()
    device.pressBack()
    check(device.wait(Until.hasObject(By.res(GRID)), TIMEOUT_MS)) { "Did not return to grid" }
}

private const val GESTURE_MARGIN_DIVISOR = 5
