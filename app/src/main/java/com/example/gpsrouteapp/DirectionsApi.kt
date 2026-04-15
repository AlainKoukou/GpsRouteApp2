package com.example.gpsrouteapp

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.GET


// 1. Create the request model
data class DirectionsRequest(
    val coordinates: List<List<Double>>
)

interface DirectionsApi {
    @Headers("User-Agent: GpsRouteApp-Android") // Add this line!
    @POST("v2/directions/driving-car")
    fun getDirections(
        @Query("api_key") apiKey: String,
        @Body body: DirectionsRequest
    ): Call<DirectionsResponse>
}