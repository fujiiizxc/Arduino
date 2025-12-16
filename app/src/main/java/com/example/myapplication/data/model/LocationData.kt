package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * Data model for GPS location data received from Arduino device
 */
@Entity(tableName = "location_data")
data class LocationData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("lat")
    val latitude: Double,

    @SerializedName("lng")
    val longitude: Double,

    @SerializedName("speed")
    val speed: Float? = null,

    @SerializedName("alt")
    val altitude: Double? = null,

    @SerializedName("battery")
    val batteryLevel: Int? = null,

    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    // GSM signal strength (0-31, 99 = unknown)
    val gsmSignalStrength: Int? = null,

    // GPS satellite count
    val satelliteCount: Int? = null
) {
    // Computed properties
    val isValidLocation: Boolean
        get() = latitude in -90.0..90.0 && longitude in -180.0..180.0

    val formattedTimestamp: String
        get() = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(timestamp))
}
