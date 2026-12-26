package com.gpsku.android

/**
 * Shared validation for values that will be sent to Android's mock GPS provider.
 * Keep the accepted accuracy range aligned with the UI and service boundary.
 */
object MockConfiguration {
    const val MIN_ACCURACY_METERS = 1f
    const val MAX_ACCURACY_METERS = 1000f

    fun valid(latitude: Double, longitude: Double, accuracyMeters: Float): Boolean =
        Coordinates.valid(latitude, longitude) &&
            accuracyMeters.isFinite() &&
            accuracyMeters in MIN_ACCURACY_METERS..MAX_ACCURACY_METERS
}
