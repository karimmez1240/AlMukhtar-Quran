package com.nedaluof.data.util

import com.nedaluof.data.model.CalculationMethod
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class DailyPrayerTimes(
  val fajr: String,
  val sunrise: String,
  val dhuhr: String,
  val asr: String,
  val maghrib: String,
  val isha: String,
  val nextPrayerName: String,
  val nextPrayerTime: String
)

object PrayerTimesCalculator {

  fun calculateToday(
    latitude: Double,
    longitude: Double,
    method: CalculationMethod,
    calendar: Calendar = Calendar.getInstance()
  ): DailyPrayerTimes {
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val tzOffsetHours = TimeZone.getDefault().getOffset(calendar.timeInMillis) / 3600000.0

    val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
    val (decl, eqTime) = sunPosition(jd + 0.5)

    val dhuhrTime = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)
    val sunriseTime = dhuhrTime - sunAngleTime(0.833, latitude, decl)
    val maghribTime = dhuhrTime + sunAngleTime(0.833, latitude, decl)
    val fajrTime = dhuhrTime - sunAngleTime(method.fajrAngle, latitude, decl)
    val asrTime = dhuhrTime + asrAngleTime(1.0, latitude, decl)
    val ishaTime = if (method.ishaMinutesAfterMaghrib != null) {
      maghribTime + method.ishaMinutesAfterMaghrib / 60.0
    } else {
      dhuhrTime + sunAngleTime(method.ishaAngle, latitude, decl)
    }

    val nowHours = calendar.get(Calendar.HOUR_OF_DAY) + calendar.get(Calendar.MINUTE) / 60.0
    val list = listOf(
      "الفجر" to fajrTime,
      "الشروق" to sunriseTime,
      "الظهر" to dhuhrTime,
      "العصر" to asrTime,
      "المغرب" to maghribTime,
      "العشاء" to ishaTime
    )
    val next = list.firstOrNull { it.second > nowHours } ?: ("الفجر" to fajrTime)

    return DailyPrayerTimes(
      fajr = formatHour(fajrTime),
      sunrise = formatHour(sunriseTime),
      dhuhr = formatHour(dhuhrTime),
      asr = formatHour(asrTime),
      maghrib = formatHour(maghribTime),
      isha = formatHour(ishaTime),
      nextPrayerName = next.first,
      nextPrayerTime = formatHour(next.second)
    )
  }

  fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val latRad = Math.toRadians(latitude)
    val dLon = kaabaLon - Math.toRadians(longitude)
    val y = sin(dLon)
    val x = cos(latRad) * tan(kaabaLat) - sin(latRad) * cos(dLon)
    val bearing = Math.toDegrees(atan2(y, x))
    return (bearing + 360.0) % 360.0
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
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

  private fun sunPosition(jd: Double): Pair<Double, Double> {
    val d = jd - 2451545.0
    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
    val e = 23.439 - 0.00000036 * d
    val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
    val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
    val eqTime = q / 15.0 - fixHour(ra)
    return decl to eqTime
  }

  private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
    val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
    val denominator = cosDeg(lat) * cosDeg(decl)
    val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
    return Math.toDegrees(acos(ratio)) / 15.0
  }

  private fun asrAngleTime(factor: Double, lat: Double, decl: Double): Double {
    val angle = -Math.toDegrees(atan2(1.0, factor + tan(Math.toRadians(kotlin.math.abs(lat - decl)))))
    return sunAngleTime(angle, lat, decl)
  }

  private fun sinDeg(d: Double) = sin(Math.toRadians(d))
  private fun cosDeg(d: Double) = cos(Math.toRadians(d))
  private fun fixAngle(a: Double) = ((a % 360.0) + 360.0) % 360.0
  private fun fixHour(h: Double) = ((h % 24.0) + 24.0) % 24.0

  private fun formatHour(time: Double): String {
    val t = fixHour(time + 0.5 / 60.0)
    val hours = floor(t).toInt()
    val minutes = floor((t - hours) * 60.0).toInt()
    return String.format(java.util.Locale.US, "%02d:%02d", hours, minutes)
  }
}
