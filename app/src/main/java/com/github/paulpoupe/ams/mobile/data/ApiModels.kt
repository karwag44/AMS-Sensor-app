
package com.github.paulpoupe.ams.mobile.data

import kotlinx.serialization.Serializable

// To jest model odpowiedzi z /api/health
@Serializable
data class HealthResponse(
    val status: String
)

// To są dane które wyślemy przy rejestracji czujnika
@Serializable
data class DeviceRegistrationRequest(
    val name: String,
    val tag: String,
    val lat: Double? = null,
    val lon: Double? = null
)

// To jest odpowiedź serwera po udanej rejestracji
@Serializable
data class DeviceResponse(
    val id: String,
    val name: String
)
// Dane wysyłane przy wykryciu dźwięku
@Serializable
data class SoundEventRequest(
    val event_time_ns: Long,
    val peak_level: Float,
    val rms_level: Float,
    val noise_floor: Float,
    val classification: String
)

// Odpowiedź serwera po przyjęciu zgłoszenia
@Serializable
data class SoundEventResponse(
    val id: Int,
    val event_time_ns: Long
)

