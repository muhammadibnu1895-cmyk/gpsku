package com.gpsku.android

import org.junit.Assert.*
import org.junit.Test

class CoordinatesTest {
    @Test fun longitudeWrapsAcrossDateLine() {
        assertEquals(-179.0, Coordinates.wrap(181.0), 1e-10)
        assertEquals(179.0, Coordinates.wrap(-181.0), 1e-10)
        assertTrue(Coordinates.wrap(1081.0) in -180.0..180.0)
    }

    @Test fun latitudeClampStaysWithinEarthBounds() {
        assertEquals(90.0, Coordinates.clamp(100.0), 0.0)
        assertEquals(-90.0, Coordinates.clamp(-100.0), 0.0)
        assertEquals(12.5, Coordinates.clamp(12.5), 0.0)
    }

    @Test fun validatesCoordinatePairs() {
        assertTrue(Coordinates.valid(-6.2, 106.8))
        assertTrue(Coordinates.valid(90.0, 180.0))
        assertFalse(Coordinates.valid(90.01, 0.0))
        assertFalse(Coordinates.valid(0.0, -180.01))
        assertFalse(Coordinates.valid(Double.NaN, 0.0))
    }

    @Test fun movementTravelsNorthAndEast() {
        val north = Coordinates.move(0.0, 0.0, 0.0, 100.0)
        assertTrue(north.first > 0.0)
        assertEquals(0.0, north.second, 1e-8)

        val east = Coordinates.move(0.0, 0.0, Math.PI / 2.0, 100.0)
        assertEquals(0.0, east.first, 1e-8)
        assertTrue(east.second > 0.0)
    }

    @Test fun movementWrapsLongitudeAtDateLine() {
        val point = Coordinates.move(0.0, 179.999, Math.PI / 2.0, 500.0)
        assertTrue(Coordinates.valid(point.first, point.second))
        assertTrue(point.second < -179.0)
    }

    @Test fun rejectsInvalidMovementInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            Coordinates.move(91.0, 0.0, 0.0, 1.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Coordinates.move(0.0, 0.0, Double.NaN, 1.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Coordinates.move(0.0, 0.0, 0.0, -1.0)
        }
    }

    @Test fun rejectsInfiniteCoordinates() {
        assertFalse(Coordinates.valid(Double.POSITIVE_INFINITY, 0.0))
        assertFalse(Coordinates.valid(0.0, Double.NEGATIVE_INFINITY))
    }

    @Test fun zeroDistanceKeepsOrdinaryCoordinate() {
        val point = Coordinates.move(-6.2, 106.8, Math.PI / 3.0, 0.0)
        assertEquals(-6.2, point.first, 1e-10)
        assertEquals(106.8, point.second, 1e-10)
    }

    @Test fun movementRemainsValidNearNorthPole() {
        val point = Coordinates.move(89.999, 45.0, 0.0, 500.0)
        assertTrue(Coordinates.valid(point.first, point.second))
        assertTrue(point.first <= 90.0)
    }

}
