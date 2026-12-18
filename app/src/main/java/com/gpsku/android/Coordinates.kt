package com.gpsku.android
object Coordinates {
 fun wrap(lon: Double) = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
 fun clamp(lat: Double) = lat.coerceIn(-90.0,90.0)
 fun valid(lat: Double, lon: Double) = lat in -90.0..90.0 && lon in -180.0..180.0
}