package com.example.gpsrouteapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var resultText: TextView
    private lateinit var destinationInput: EditText

    private var currentLocation: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        resultText = findViewById(R.id.resultText)
        destinationInput = findViewById(R.id.destinationInput)
        val button = findViewById<Button>(R.id.getRouteBtn)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        getLocation()

        button.setOnClickListener {
            val destText = destinationInput.text.toString()

            if (destText.isBlank()){
                resultText.text = "Please enter coordinates"
                return@setOnClickListener
            }
            val parts = destText.split(",")

            if (parts.size != 2) {
                resultText.text = "Enter valid lat,lng"
                return@setOnClickListener
            }

            try {
                val destLat = parts[0].trim().toDouble()
                val destLng = parts[1].trim().toDouble()

                val loc = currentLocation
                if (loc != null) {
                    getRoute(loc.latitude, loc.longitude, destLat, destLng)
                } else {
                    resultText.text = "Current location not available. Searching..."
                    getLocation()
                }
            } catch (e: NumberFormatException) {
                resultText.text = "Invalid number format"
            }
        }
    }

    private fun getLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
            return
        }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location: Location? ->
            currentLocation = location
            if (location != null) {
                Toast.makeText(this, "GPS Fixed!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getRoute(startLat: Double, startLng: Double, endLat: Double, endLng: Double) {
        // 1. Define the body correctly
        val requestBody = DirectionsRequest(
            coordinates = listOf(
                listOf(startLng, startLat), // Longitude first for ORS
                listOf(endLng, endLat)
            )
        )

        // 2. Call the API using the POST structure
        // We pass the key as a Query and the coordinates as the Body
        val call = RetrofitClient.instance.getDirections(
            apiKey = "your_actual_key_here",
            body = requestBody
        )

        call.enqueue(object : Callback<DirectionsResponse> {
            override fun onResponse(call: Call<DirectionsResponse>, response: Response<DirectionsResponse>) {
                if (response.isSuccessful) {
                    val feature = response.body()?.features?.firstOrNull()
                    val summary = feature?.properties?.summary

                    if (summary != null) {
                        val distanceKm = summary.distance / 1000
                        resultText.text = "Distance: %.2f km".format(distanceKm)
                    } else {
                        resultText.text = "Route success, but summary missing."
                    }
                } else {
                    // If you get 403 here, it's a server-side permission issue
                    resultText.text = "API Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<DirectionsResponse>, t: Throwable) {
                resultText.text = "Network Error: ${t.message}"
            }
        })
    }// Fixed: added closing brace for getRoute

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocation()
        }
    }
}