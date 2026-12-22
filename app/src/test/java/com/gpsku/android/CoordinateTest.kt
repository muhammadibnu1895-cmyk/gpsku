package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class CoordinateTest {
 @Test fun longitudeWrap() { assertEquals(-179.0, Coordinates.wrap(181.0), 0.00001) }
 @Test fun latitudeClamp() { assertEquals(90.0, Coordinates.clamp(91.0), 0.00001) }
 @Test fun invalidCoordinates() { assertFalse(Coordinates.valid(Double.NaN, 0.0)); assertFalse(Coordinates.valid(0.0, 181.0)) }
 @Test fun validCoordinates() { assertTrue(Coordinates.valid(-6.2,106.8)) }
 @Test fun rejectsNonFiniteCoordinates() {
  for (v in listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
   assertFalse(Coordinates.valid(v, 0.0))
   assertFalse(Coordinates.valid(0.0, v))
  }
 }
 @Test fun acceptsGeographicBoundaries() {
  assertTrue(Coordinates.valid(-90.0, -180.0))
  assertTrue(Coordinates.valid(90.0, 180.0))
 }
 @Test fun wrapsMultipleRevolutions() {
  assertEquals(-179.0, Coordinates.wrap(901.0), 0.00001)
  assertEquals(179.0, Coordinates.wrap(-901.0), 0.00001)
 }
}
