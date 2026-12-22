package com.gpsku.android
object Coordinates {
 fun wrap(lon: Double) = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
 fun clamp(lat: Double) = lat.coerceIn(-90.0,90.0)
 fun valid(lat: Double, lon: Double) = lat in -90.0..90.0 && lon in -180.0..180.0
 fun move(lat: Double, lon: Double, bearing: Double, meters: Double): Pair<Double, Double> {
  require(valid(lat, lon) && bearing.isFinite() && meters.isFinite() && meters >= 0)
  val angular = meters / 6371000.0
  val phi = Math.toRadians(lat)
  val lambda = Math.toRadians(lon)
  val nextPhi = Math.asin((Math.sin(phi)*Math.cos(angular)+Math.cos(phi)*Math.sin(angular)*Math.cos(bearing)).coerceIn(-1.0,1.0))
  val nextLambda = lambda + Math.atan2(Math.sin(bearing)*Math.sin(angular)*Math.cos(phi), Math.cos(angular)-Math.sin(phi)*Math.sin(nextPhi))
  return Math.toDegrees(nextPhi) to wrap(Math.toDegrees(nextLambda))
 }
}
