package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class GeodesicTest {
 @Test fun northTenMeters() {
  val p=Coordinates.move(0.0,0.0,0.0,10.0)
  assertEquals(Math.toDegrees(10.0/6371000.0),p.first,1e-10)
  assertEquals(0.0,p.second,1e-10)
 }
 @Test fun eastCrossesDateLine() {
  val p=Coordinates.move(0.0,179.99999,Math.PI/2,10.0)
  assertTrue(p.second < -179.0)
  assertTrue(Coordinates.valid(p.first,p.second))
 }
 @Test fun highLatitudeEast() {
  val p=Coordinates.move(60.0,0.0,Math.PI/2,10.0)
  assertEquals(2*Math.toDegrees(10.0/6371000.0),p.second,1e-8)
 }
 @Test fun zeroDistance() {
  val p=Coordinates.move(-6.0,106.0,0.0,0.0)
  assertEquals(-6.0,p.first,1e-10)
  assertEquals(106.0,p.second,1e-10)
 }
}
