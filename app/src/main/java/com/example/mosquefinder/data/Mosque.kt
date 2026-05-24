package com.example.mosquefinder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * School of thought / madhhab. Only Hanafi changes the Asr calculation
 * (it uses a shadow factor of 2 instead of 1); the rest are display-only.
 */
enum class SchoolOfThought(val label: String) {
    HANAFI("Hanafi"),
    SHAFII("Shafi'i"),
    MALIKI("Maliki"),
    HANBALI("Hanbali"),
    OTHER("Other / not specified")
}

/**
 * Prayer-time calculation method. Controls the Fajr and Isha twilight angles
 * (or, for Umm al-Qura, a fixed interval after Maghrib for Isha).
 */
enum class CalculationMethod(
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    /** If > 0, Isha is this many minutes after Maghrib instead of using an angle. */
    val ishaIntervalMinutes: Int = 0
) {
    MWL("Muslim World League", 18.0, 17.0),
    ISNA("Islamic Society of North America", 15.0, 15.0),
    EGYPT("Egyptian General Authority", 19.5, 17.5),
    MAKKAH("Umm al-Qura, Makkah", 18.5, 0.0, ishaIntervalMinutes = 90),
    KARACHI("University of Islamic Sciences, Karachi", 18.0, 18.0),
    TEHRAN("Institute of Geophysics, Tehran", 17.7, 14.0),
    JAFARI("Shia Ithna-Ashari, Ja'fari", 16.0, 14.0)
}

@Entity(tableName = "mosques")
data class Mosque(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val schoolOfThought: SchoolOfThought = SchoolOfThought.OTHER,
    val calculationMethod: CalculationMethod = CalculationMethod.MWL,
    val khutbahTime: String = "",
    val ladiesSection: Boolean = false,
    val madrassah: Boolean = false,
    val imamProfile: String = "",
    val parking: Boolean = false,
    val photoPath: String? = null,
    val youtube: String = "",
    val presidentPhone: String = ""
)
