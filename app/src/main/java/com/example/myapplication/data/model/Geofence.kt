package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.android.gms.maps.model.LatLng

/**
 * Data model for geofence zones
 */
@Entity(tableName = "geofences")
data class Geofence(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val type: GeofenceType,

    // For circular geofences
    val centerLatitude: Double? = null,
    val centerLongitude: Double? = null,
    val radiusMeters: Float? = null,

    // For polygon geofences (stored as JSON string)
    val polygonPoints: String? = null, // JSON array of [lat,lng] pairs

    val isEnabled: Boolean = true,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
) {
    enum class GeofenceType {
        CIRCULAR,
        POLYGON
    }

    // Helper function to get center point
    val centerPoint: LatLng?
        get() = if (centerLatitude != null && centerLongitude != null) {
            LatLng(centerLatitude, centerLongitude)
        } else null

    // Helper function to get polygon points as list
    val polygonLatLngList: List<LatLng>?
        get() = polygonPoints?.let { json ->
            try {
                // Simple JSON parsing - in real app use Gson
                val points = mutableListOf<LatLng>()
                val coords = json.trim('[', ']').split("],[")
                for (coord in coords) {
                    val latLng = coord.trim('[', ']').split(",")
                    if (latLng.size == 2) {
                        val lat = latLng[0].toDoubleOrNull()
                        val lng = latLng[1].toDoubleOrNull()
                        if (lat != null && lng != null) {
                            points.add(LatLng(lat, lng))
                        }
                    }
                }
                points
            } catch (e: Exception) {
                null
            }
        }
}
