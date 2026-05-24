package com.example.mosquefinder.prayer

import com.example.mosquefinder.data.CalculationMethod
import com.example.mosquefinder.data.SchoolOfThought
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Five daily prayer times plus sunrise, as "HH:mm" strings (24-hour).
 * A value may be "--:--" at extreme latitudes where the sun does not reach
 * the required angle on a given day.
 */
data class DailyPrayerTimes(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)

/**
 * Pure-Kotlin prayer time calculation based on the standard PrayTimes
 * algorithm (https://praytimes.org). No network and no external library.
 *
 * All trigonometry helpers work in degrees to match the reference formulas.
 */
object PrayerCalculator {

    // ---- degree-based trig helpers ----
    private fun dtr(d: Double) = d * Math.PI / 180.0
    private fun rtd(r: Double) = r * 180.0 / Math.PI
    private fun dsin(d: Double) = sin(dtr(d))
    private fun dcos(d: Double) = cos(dtr(d))
    private fun dtan(d: Double) = tan(dtr(d))
    private fun darcsin(x: Double) = rtd(asin(x))
    private fun darccos(x: Double) = rtd(acos(x))
    private fun darctan2(y: Double, x: Double) = rtd(atan2(y, x))
    private fun darccot(x: Double) = rtd(atan2(1.0, x))

    private fun fixAngle(a: Double): Double {
        var v = a % 360.0
        if (v < 0) v += 360.0
        return v
    }

    private fun fixHour(h: Double): Double {
        var v = h % 24.0
        if (v < 0) v += 24.0
        return v
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** Returns (declination, equationOfTime) for the given Julian day. */
    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val declination = darcsin(dsin(e) * dsin(l))
        val equationOfTime = q / 15.0 - fixHour(ra)
        return declination to equationOfTime
    }

    /**
     * @param tzOffsetHours offset from UTC in hours for the given date (DST included).
     */
    fun compute(
        latitude: Double,
        longitude: Double,
        year: Int,
        month: Int,
        day: Int,
        tzOffsetHours: Double,
        method: CalculationMethod,
        school: SchoolOfThought
    ): DailyPrayerTimes {

        val jDate = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        fun midDay(fraction: Double): Double {
            val eqt = sunPosition(jDate + fraction).second
            return fixHour(12.0 - eqt)
        }

        // Time when the sun reaches a given altitude angle, relative to noon.
        // ccw = true for morning times (Fajr, sunrise), false for afternoon/evening.
        fun sunAngleTime(angle: Double, fraction: Double, ccw: Boolean): Double? {
            val decl = sunPosition(jDate + fraction).first
            val noon = midDay(fraction)
            val numerator = -dsin(angle) - dsin(decl) * dsin(latitude)
            val denominator = dcos(decl) * dcos(latitude)
            val ratio = numerator / denominator
            if (ratio < -1.0 || ratio > 1.0) return null // sun never reaches this angle
            val t = (1.0 / 15.0) * darccos(ratio)
            return if (ccw) noon - t else noon + t
        }

        fun asrTime(shadowFactor: Double, fraction: Double): Double? {
            val decl = sunPosition(jDate + fraction).first
            val angle = -darccot(shadowFactor + dtan(abs(latitude - decl)))
            return sunAngleTime(angle, fraction, ccw = false)
        }

        // Approximate day fractions used as starting points (good to the minute).
        val riseSetAngle = 0.833 // accounts for atmospheric refraction + sun radius
        val shadowFactor = if (school == SchoolOfThought.HANAFI) 2.0 else 1.0

        val fajr = sunAngleTime(method.fajrAngle, 5.0 / 24.0, ccw = true)
        val sunrise = sunAngleTime(riseSetAngle, 6.0 / 24.0, ccw = true)
        val dhuhr = midDay(12.0 / 24.0)
        val asr = asrTime(shadowFactor, 13.0 / 24.0)
        val sunset = sunAngleTime(riseSetAngle, 18.0 / 24.0, ccw = false)
        val maghrib = sunset // Maghrib begins at sunset
        val isha = if (method.ishaIntervalMinutes > 0) {
            maghrib?.plus(method.ishaIntervalMinutes / 60.0)
        } else {
            sunAngleTime(method.ishaAngle, 18.0 / 24.0, ccw = false)
        }

        val adjust = tzOffsetHours - longitude / 15.0

        fun format(time: Double?): String {
            if (time == null || time.isNaN()) return "--:--"
            // round to nearest minute, then wrap into 0..24
            val hours = fixHour(time + adjust + 0.5 / 60.0)
            val h = floor(hours).toInt()
            val m = floor((hours - h) * 60.0).toInt()
            return "%02d:%02d".format(h, m)
        }

        return DailyPrayerTimes(
            fajr = format(fajr),
            sunrise = format(sunrise),
            dhuhr = format(dhuhr),
            asr = format(asr),
            maghrib = format(maghrib),
            isha = format(isha)
        )
    }

    /** Convenience overload that uses today's date and the device time zone. */
    fun computeToday(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        school: SchoolOfThought
    ): DailyPrayerTimes {
        val now = Calendar.getInstance()
        val tz = TimeZone.getDefault()
        val offset = tz.getOffset(now.timeInMillis) / 3_600_000.0
        return compute(
            latitude = latitude,
            longitude = longitude,
            year = now.get(Calendar.YEAR),
            month = now.get(Calendar.MONTH) + 1,
            day = now.get(Calendar.DAY_OF_MONTH),
            tzOffsetHours = offset,
            method = method,
            school = school
        )
    }
}
