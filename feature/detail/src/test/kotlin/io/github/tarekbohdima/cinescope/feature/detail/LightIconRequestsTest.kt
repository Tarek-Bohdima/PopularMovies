package io.github.tarekbohdima.cinescope.feature.detail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LightIconRequestsTest {
    private val requests = LightIconRequests()

    @Test
    fun lightTheme_darkIconsUntilAScreenAsks() {
        assertTrue(darkStatusBarIcons(lightTheme = true, requests))
        requests.add()
        assertFalse(darkStatusBarIcons(lightTheme = true, requests))
    }

    @Test
    fun darkTheme_alwaysLightIcons() {
        assertFalse(darkStatusBarIcons(lightTheme = false, requests))
    }

    @Test
    fun aLeavingMovie_doesNotUndoTheArrivingOne() {
        requests.add() // movie A
        requests.add() // movie B arrives during the transition
        requests.remove() // A leaves
        assertFalse(darkStatusBarIcons(lightTheme = true, requests))
        requests.remove() // B closes
        assertTrue(darkStatusBarIcons(lightTheme = true, requests))
    }

    @Test
    fun anExtraRemove_neverGoesBelowZero() {
        requests.remove()
        requests.add()
        assertTrue(requests.any)
    }
}
