package io.github.tarekbohdima.cinescope.feature.detail

import org.junit.Assert.assertEquals
import org.junit.Test

class DetailFormatTest {
    @Test
    fun formatUsd_shortensMillionsAndBillions() {
        assertEquals("$160M", formatUsd(160_000_000))
        assertEquals("$839M", formatUsd(839_030_630))
        assertEquals("$2.5M", formatUsd(2_500_000))
        assertEquals("$1B", formatUsd(1_000_000_000))
        assertEquals("$2.8B", formatUsd(2_799_439_100))
    }

    @Test
    fun formatUsd_writesSmallAmountsInFull() {
        assertEquals("$950,000", formatUsd(950_000))
        assertEquals("$12", formatUsd(12))
    }

    @Test
    fun runtimeOf_splitsHoursAndMinutes() {
        assertEquals(Runtime(2, 28), runtimeOf(148))
        assertEquals(Runtime(0, 45), runtimeOf(45))
        assertEquals(Runtime(2, 0), runtimeOf(120))
    }
}
