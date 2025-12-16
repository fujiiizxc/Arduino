package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data model for tracking events (geofence alerts, status changes, etc.)
 */
@Entity(tableName = "tracking_events")
data class TrackingEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: EventType,

    val message: String,

    val locationDataId: Long? = null, // Reference to location data if applicable

    val geofenceId: Long? = null, // Reference to geofence if applicable

    val latitude: Double? = null,

    val longitude: Double? = null,

    val timestamp: Long = System.currentTimeMillis(),

    val isRead: Boolean = false
) {
    enum class EventType {
        GEOFENCE_ENTER,
        GEOFENCE_EXIT,
        GPS_SIGNAL_LOST,
        GPS_SIGNAL_RESTORED,
        GSM_SIGNAL_WEAK,
        BATTERY_LOW,
        DEVICE_OFFLINE,
        DEVICE_ONLINE,
        LOCATION_UPDATE
    }

    val formattedTimestamp: String
        get() = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(timestamp))

    val isAlert: Boolean
        get() = type in listOf(
            EventType.GEOFENCE_ENTER,
            EventType.GEOFENCE_EXIT,
            EventType.GPS_SIGNAL_LOST,
            EventType.BATTERY_LOW,
            EventType.DEVICE_OFFLINE
        )
}
