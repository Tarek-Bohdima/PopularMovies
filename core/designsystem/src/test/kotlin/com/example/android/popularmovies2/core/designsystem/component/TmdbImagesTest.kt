package com.example.android.popularmovies2.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TmdbImagesTest {
    @Test
    fun posterUrl_usesW185AndStripsLeadingSlash() {
        assertEquals("https://image.tmdb.org/t/p/w185/abc.jpg", TmdbImages.posterUrl("/abc.jpg"))
    }

    @Test
    fun backdropUrl_usesW500() {
        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", TmdbImages.backdropUrl("abc.jpg"))
    }

    @Test
    fun blankPath_meansNoImage() {
        assertNull(TmdbImages.posterUrl(""))
        assertNull(TmdbImages.backdropUrl(" "))
    }
}
