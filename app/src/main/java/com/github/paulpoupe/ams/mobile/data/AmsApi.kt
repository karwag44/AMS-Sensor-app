package com.github.paulpoupe.ams.mobile.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AmsApi {

    @GET("health")
    suspend fun checkHealth(): HealthResponse


    @POST("devices/")
    suspend fun registerDevice(@Body request: DeviceRegistrationRequest): DeviceResponse


    @POST("devices/{device_id}/sound-events")
    suspend fun sendSoundEvent(
        @Path("device_id") deviceId: String,
        @Body request: SoundEventRequest
    ): SoundEventResponse
}