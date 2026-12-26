package com.gpsku.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockConfigurationTest {
    @Test fun acceptsValidCoordinatesAndAccuracyBounds() {
        assertTrue(MockConfiguration.valid(-6.2, 106.8, 1f))
        assertTrue(MockConfiguration.valid(90.0, 180.0, 1000f))
    }

    @Test fun rejectsOutOfRangeCoordinates() {
        assertFalse(MockConfiguration.valid(90.01, 0.0, 5f))
        assertFalse(MockConfiguration.valid(0.0, -180.01, 5f))
    }

    @Test fun rejectsNonFiniteCoordinates() {
        assertFalse(MockConfiguration.valid(Double.NaN, 0.0, 5f))
        assertFalse(MockConfiguration.valid(0.0, Double.NaN, 5f))
        assertFalse(MockConfiguration.valid(Double.POSITIVE_INFINITY, 0.0, 5f))
        assertFalse(MockConfiguration.valid(0.0, Double.NEGATIVE_INFINITY, 5f))
    }

    @Test fun rejectsNonFiniteAccuracy() {
        assertFalse(MockConfiguration.valid(0.0, 0.0, Float.NaN))
        assertFalse(MockConfiguration.valid(0.0, 0.0, Float.POSITIVE_INFINITY))
        assertFalse(MockConfiguration.valid(0.0, 0.0, Float.NEGATIVE_INFINITY))
    }

    @Test fun rejectsAccuracyOutsideSupportedRange() {
        assertFalse(MockConfiguration.valid(0.0, 0.0, 0.99f))
        assertFalse(MockConfiguration.valid(0.0, 0.0, 1000.01f))
        assertFalse(MockConfiguration.valid(0.0, 0.0, 0f))
    }
}
