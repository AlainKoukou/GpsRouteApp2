package com.example.gpsrouteapp

import com.google.gson.annotations.SerializedName

data class DirectionsResponse(
    @SerializedName("features") val features: List<Feature> = emptyList()
)

data class Feature(
    @SerializedName("properties") val properties: Properties? = null
)

data class Properties(
    @SerializedName("segments") val segments: List<Segment>? = null,
    @SerializedName("summary") val summary: Summary? = null
)

data class Summary(
    @SerializedName("distance") val distance: Double = 0.0,
    @SerializedName("duration") val duration: Double = 0.0
)

data class Segment(
    @SerializedName("distance") val distance: Double = 0.0,
    @SerializedName("duration") val duration: Double = 0.0
)