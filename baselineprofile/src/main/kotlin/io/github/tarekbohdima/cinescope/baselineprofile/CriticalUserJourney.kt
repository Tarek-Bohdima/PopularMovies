package io.github.tarekbohdima.cinescope.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

internal const val PACKAGE_NAME = "io.github.tarekbohdima.cinescope"

private const val TIMEOUT_MS = 15_000L

// Compose test tags, exposed as resource ids by CineScopeApp (testTagsAsResourceId).
private const val HOME_FEED = "home_feed"
private const val MOVIE_CARD = "movie_card"
private const val GRID = "movie_grid"
private const val DETAIL_LIST = "detail_list"
private const val SEE_ALL = "See all"

/** Waits for the home feed to show movie cards (the lists come from TMDb, so needs network). */
internal fun MacrobenchmarkScope.waitForHomeFeed() {
    check(
        device.wait(
            Until.hasObject(By.res(HOME_FEED).hasDescendant(By.res(MOVIE_CARD))),
            TIMEOUT_MS,
        ),
    ) {
        "Home feed did not load (is the device online?)"
    }
}

/** Scrolls the feed down and back up: exercises the carousel, rows and image loading. */
internal fun MacrobenchmarkScope.scrollHomeFeed() = flingDownAndUp(HOME_FEED)

/** Opens the first movie card on screen, scrolls its detail screen, and goes back. */
internal fun MacrobenchmarkScope.openMovieDetailAndReturn(returnTo: String = HOME_FEED) {
    device.findObject(By.res(MOVIE_CARD)).findObject(By.clickable(true)).click()
    check(device.wait(Until.hasObject(By.res(DETAIL_LIST)), TIMEOUT_MS)) { "Detail did not open" }
    val detail = device.findObject(By.res(DETAIL_LIST))
    detail.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    detail.fling(Direction.DOWN)
    device.waitForIdle()
    device.pressBack()
    check(device.wait(Until.hasObject(By.res(returnTo)), TIMEOUT_MS)) {
        "Did not return to $returnTo"
    }
}

/** "See all" on the first row: opens and scrolls a category grid, then goes back to the feed. */
internal fun MacrobenchmarkScope.browseCategoryGridAndReturn() {
    device.findObject(By.text(SEE_ALL)).click()
    check(
        device.wait(Until.hasObject(By.res(GRID).hasDescendant(By.res(MOVIE_CARD))), TIMEOUT_MS),
    ) {
        "Category grid did not load"
    }
    flingDownAndUp(GRID)
    openMovieDetailAndReturn(returnTo = GRID)
    device.pressBack()
    check(device.wait(Until.hasObject(By.res(HOME_FEED)), TIMEOUT_MS)) { "Did not return to home" }
}

private fun MacrobenchmarkScope.flingDownAndUp(tag: String) {
    val list = device.findObject(By.res(tag))
    list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
    list.fling(Direction.DOWN)
    device.waitForIdle()
    list.fling(Direction.UP)
    device.waitForIdle()
}

private const val GESTURE_MARGIN_DIVISOR = 5
