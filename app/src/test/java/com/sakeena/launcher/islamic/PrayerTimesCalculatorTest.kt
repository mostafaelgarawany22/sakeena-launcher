package com.sakeena.launcher.islamic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class PrayerTimesCalculatorTest {

    @Test
    fun cairoWinterPrayerTimesAreAstronomicallyValid() {
        val cairo = PrayerTimesCalculator.cityById("cairo")
        val schedule = PrayerTimesCalculator.calculate(cairo, LocalDate.of(2026, 12, 27))
        val byId = schedule.entries.associateBy { it.id }

        val fajr = byId.getValue("fajr").time
        val sunrise = byId.getValue("sunrise").time
        val dhuhr = byId.getValue("dhuhr").time
        val asr = byId.getValue("asr").time
        val maghrib = byId.getValue("maghrib").time
        val isha = byId.getValue("isha").time

        assertTrue("Fajr < Sunrise", fajr.isBefore(sunrise))
        assertTrue("Sunrise < Dhuhr", sunrise.isBefore(dhuhr))
        assertTrue("Dhuhr < Asr", dhuhr.isBefore(asr))
        assertTrue("Asr < Maghrib", asr.isBefore(maghrib))
        assertTrue("Maghrib < Isha", maghrib.isBefore(isha))

        // Cairo Dec 27 (UTC+2): Fajr ~05:17, Dhuhr ~11:57, Maghrib ~17:04
        assertTrue("Fajr in expected Cairo winter window: $fajr", fajr.hour == 5 && fajr.minute in 5..35)
        assertTrue("Dhuhr in expected Cairo winter window: $dhuhr", (dhuhr.hour == 11 && dhuhr.minute >= 45) || (dhuhr.hour == 12 && dhuhr.minute <= 15))
        assertTrue("Maghrib in expected Cairo winter window: $maghrib", maghrib.hour == 17 && maghrib.minute in 0..20)
    }

    @Test
    fun nextPrayerWrapsAroundMidnightToFajr() {
        val cairo = PrayerTimesCalculator.cityById("cairo")
        val schedule = PrayerTimesCalculator.calculate(cairo, LocalDate.of(2026, 12, 27))
        val (next, remaining) = schedule.nextPrayer(LocalTime.of(23, 30))

        assertEquals("fajr", next.id)
        assertTrue("Remaining duration positive", remaining.toMinutes() in 240..420)
    }

    @Test
    fun hijriDateFormatsInArabicAndEnglish() {
        val ar = PrayerTimesCalculator.formatHijriDate(LocalDate.of(2026, 12, 27), arabic = true)
        val en = PrayerTimesCalculator.formatHijriDate(LocalDate.of(2026, 12, 27), arabic = false)
        assertTrue("Arabic Hijri date contains هـ: $ar", ar.contains("هـ"))
        assertTrue("English Hijri date contains AH: $en", en.contains("AH"))
    }
}
