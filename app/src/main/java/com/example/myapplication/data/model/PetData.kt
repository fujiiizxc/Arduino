package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data model for pet information
 */
@Entity(tableName = "pet_data")
data class PetData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val breed: String? = null,

    val photoUri: String? = null, // URI to pet photo

    val color: String? = null,

    val age: Int? = null, // in months

    val weight: Float? = null, // in kg

    val microchipId: String? = null,

    val notes: String? = null,

    val createdAt: Long = System.currentTimeMillis(),

    val updatedAt: Long = System.currentTimeMillis()
) {
    val ageInYears: Float?
        get() = age?.div(12f)

    val displayAge: String?
        get() = age?.let { months ->
            val years = months / 12
            val remainingMonths = months % 12
            when {
                years > 0 && remainingMonths > 0 -> "${years}y ${remainingMonths}m"
                years > 0 -> "${years}y"
                else -> "${months}m"
            }
        }
}
