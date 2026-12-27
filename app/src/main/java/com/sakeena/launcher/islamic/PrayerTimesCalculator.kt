package com.sakeena.launcher.islamic

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class CalculationMethod(val fajrAngle: Double, val ishaAngle: Double?, val ishaMinutesAfterMaghrib: Int?) {
    EGYPTIAN(19.5, 17.5, null),
    UMM_AL_QURA(18.5, null, 90),
    MWL(18.0, 17.0, null),
    DUBAI(18.2, 18.2, null)
}

data class CityPreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String,
    val method: CalculationMethod = CalculationMethod.EGYPTIAN
)

data class PrayerEntry(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val time: LocalTime,
    val isMandatoryPrayer: Boolean = true
)

data class DailyPrayerSchedule(
    val city: CityPreset,
    val date: LocalDate,
    val entries: List<PrayerEntry>
) {
    fun nextPrayer(now: LocalTime): Pair<PrayerEntry, Duration> {
        val mandatory = entries.filter { it.isMandatoryPrayer }
        val upcoming = mandatory.firstOrNull { it.time.isAfter(now) }
        return if (upcoming != null) {
            upcoming to Duration.between(now, upcoming.time)
        } else {
            // Next day's Fajr
            val fajr = mandatory.first()
            val untilMidnight = Duration.between(now, LocalTime.MAX).plusNanos(1)
            val afterMidnight = Duration.between(LocalTime.MIN, fajr.time)
            fajr to untilMidnight.plus(afterMidnight)
        }
    }
}

object PrayerTimesCalculator {

    val cities: List<CityPreset> = listOf(
        CityPreset("cairo", "القاهرة", "Cairo", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("giza", "الجيزة", "Giza", 30.0131, 31.2089, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("alexandria", "الإسكندرية", "Alexandria", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("mansoura", "المنصورة", "Mansoura", 31.0409, 31.3785, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("tanta", "طنطا", "Tanta", 30.7865, 31.0004, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("zagazig", "الزقازيق", "Zagazig", 30.5877, 31.5020, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("asyut", "أسيوط", "Asyut", 27.1809, 31.1837, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("aswan", "أسوان", "Aswan", 24.0889, 32.8998, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("suez", "السويس", "Suez", 29.9668, 32.5498, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("portsaid", "بورسعيد", "Port Said", 31.2653, 32.3019, "Africa/Cairo", CalculationMethod.EGYPTIAN),
        CityPreset("makkah", "مكة المكرمة", "Makkah", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("madinah", "المدينة المنورة", "Madinah", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("riyadh", "الرياض", "Riyadh", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("dubai", "دبي", "Dubai", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.DUBAI),
        CityPreset("amman", "عمّان", "Amman", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL)
    )

    fun cityById(id: String): CityPreset = cities.firstOrNull { it.id == id } ?: cities.first()

    /**
     * Offline astronomical prayer times calculator using standard NOAA / Meeus equations
     * and the Egyptian General Authority of Survey (19.5° Fajr, 17.5° Isha, Shafi'i Asr).
     */
    fun calculate(city: CityPreset, date: LocalDate = LocalDate.now()): DailyPrayerSchedule {
        val zone = runCatching { ZoneId.of(city.zoneId) }.getOrDefault(ZoneId.systemDefault())
        val zoned = ZonedDateTime.of(date, LocalTime.NOON, zone)
        val tzOffsetHours = zoned.offset.totalSeconds / 3600.0

        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - city.longitude / (15.0 * 24.0)

        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 15.0 / 24.0
        var maghrib = 18.0 / 24.0
        var isha = 19.5 / 24.0

        // Two refinement iterations converge to sub-second accuracy
        repeat(2) {
            val midDayFajr = computeMidDay(jd + fajr)
            val fajrOffset = sunAngleTime(city.method.fajrAngle, jd + fajr, city.latitude)
            fajr = (midDayFajr - fajrOffset) / 24.0

            val midDaySun = computeMidDay(jd + sunrise)
            val sunOffset = sunAngleTime(0.833, jd + sunrise, city.latitude)
            sunrise = (midDaySun - sunOffset) / 24.0

            dhuhr = computeMidDay(jd + dhuhr) / 24.0

            val asrTime = computeAsr(1.0, jd + asr, city.latitude)
            asr = asrTime / 24.0

            val midDayMag = computeMidDay(jd + maghrib)
            val magOffset = sunAngleTime(0.833, jd + maghrib, city.latitude)
            maghrib = (midDayMag + magOffset) / 24.0

            isha = if (city.method.ishaAngle != null) {
                val midDayIsha = computeMidDay(jd + isha)
                val ishaOffset = sunAngleTime(city.method.ishaAngle, jd + isha, city.latitude)
                (midDayIsha + ishaOffset) / 24.0
            } else {
                val mins = city.method.ishaMinutesAfterMaghrib ?: 90
                maghrib + (mins / 60.0) / 24.0
            }
        }

        val shift = tzOffsetHours - city.longitude / 15.0
        val fajrH = fixHour(fajr * 24.0 + shift)
        val sunriseH = fixHour(sunrise * 24.0 + shift)
        val dhuhrH = fixHour(dhuhr * 24.0 + shift + 1.0 / 60.0) // +1 min safety precaution
        val asrH = fixHour(asr * 24.0 + shift)
        val maghribH = fixHour(maghrib * 24.0 + shift + 1.0 / 60.0)
        val ishaH = fixHour(isha * 24.0 + shift)

        val entries = listOf(
            PrayerEntry("fajr", "الفجر", "Fajr", hoursToLocalTime(fajrH), true),
            PrayerEntry("sunrise", "الشروق", "Sunrise", hoursToLocalTime(sunriseH), false),
            PrayerEntry("dhuhr", "الظهر", "Dhuhr", hoursToLocalTime(dhuhrH), true),
            PrayerEntry("asr", "العصر", "Asr", hoursToLocalTime(asrH), true),
            PrayerEntry("maghrib", "المغرب", "Maghrib", hoursToLocalTime(maghribH), true),
            PrayerEntry("isha", "العشاء", "Isha", hoursToLocalTime(ishaH), true)
        )
        return DailyPrayerSchedule(city, date, entries)
    }

    fun formatHijriDate(date: LocalDate = LocalDate.now(), arabic: Boolean = true): String {
        return runCatching {
            val hijri = HijrahDate.from(date)
            val day = hijri.get(ChronoField.DAY_OF_MONTH)
            val month = hijri.get(ChronoField.MONTH_OF_YEAR)
            val year = hijri.get(ChronoField.YEAR)
            val monthNamesAr = arrayOf(
                "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
                "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
                "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
            )
            val monthNamesEn = arrayOf(
                "Muharram", "Safar", "Rabi' I", "Rabi' II",
                "Jumada I", "Jumada II", "Rajab", "Sha'ban",
                "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
            )
            if (arabic) {
                "$day ${monthNamesAr[(month - 1).coerceIn(0, 11)]} $year هـ"
            } else {
                "$day ${monthNamesEn[(month - 1).coerceIn(0, 11)]} $year AH"
            }
        }.getOrDefault("")
    }

    fun formatDuration(duration: Duration, arabic: Boolean): String {
        val totalMinutes = duration.toMinutes().coerceAtLeast(0)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (arabic) {
            when {
                hours > 0 && mins > 0 -> "${hours} س ${mins} د"
                hours > 0 -> "${hours} ساعة"
                else -> "${mins} دقيقة"
            }
        } else {
            when {
                hours > 0 -> "${hours}h ${mins}m"
                else -> "${mins}m"
            }
        }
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
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqt
    }

    private fun computeMidDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(angle: Double, jd: Double, lat: Double): Double {
        val (decl, _) = sunPosition(jd)
        val numerator = -sinDeg(angle) - sinDeg(decl) * sinDeg(lat)
        val denominator = cosDeg(decl) * cosDeg(lat)
        val cosVal = (numerator / denominator).coerceIn(-1.0, 1.0)
        return acosDeg(cosVal) / 15.0
    }

    private fun computeAsr(shadowFactor: Double, jd: Double, lat: Double): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -acotDeg(shadowFactor + tanDeg(abs(lat - decl)))
        return computeMidDay(jd) + sunAngleTime(angle, jd, lat)
    }

    private fun hoursToLocalTime(hours: Double): LocalTime {
        val totalMinutes = ((fixHour(hours) * 60.0) + 0.5).toInt() % (24 * 60)
        return LocalTime.of(totalMinutes / 60, totalMinutes % 60)
    }

    private fun fixAngle(a: Double): Double {
        var v = a - 360.0 * floor(a / 360.0)
        if (v < 0) v += 360.0
        return v
    }

    private fun fixHour(h: Double): Double {
        var v = h - 24.0 * floor(h / 24.0)
        if (v < 0) v += 24.0
        return v
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double) = Math.toDegrees(atan(1.0 / x))
}
