package com.pratik.learning.familyTree.utils
import java.time.LocalDate
import java.time.MonthDay
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun getRelativeDayLabelHindi(dateString: String?): String {
        if (dateString.isNullOrBlank()) return ""

        return try {
            val parsedDate = LocalDate.parse(dateString, formatter)
            val today = LocalDate.now()

            val monthDay = MonthDay.from(parsedDate)
            var eventDate = monthDay.atYear(today.year)

            // If already passed this year → move to next year
            if (eventDate.isBefore(today)) {
                eventDate = monthDay.atYear(today.year + 1)
            }

            val daysDiff = ChronoUnit.DAYS.between(today, eventDate)

            when (daysDiff) {
                0L -> "आज"
                1L -> "कल"
                2L -> "परसो"
                in 3..7 -> "$daysDiff दिन बाद"
                else -> formatDateHindi(eventDate)
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun isToday(dateString: String?): Boolean {
        if (dateString.isNullOrBlank()) return false

        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val givenDate = LocalDate.parse(dateString, formatter)
            givenDate == LocalDate.now()
        } catch (e: Exception) {
            false
        }
    }

    fun formatDateHindi(eventDate: LocalDate): String {
        val hindiLocale = Locale("hi", "IN")

        val day = eventDate.dayOfMonth
        val monthName = eventDate.month.getDisplayName(
            TextStyle.FULL,
            hindiLocale
        )

        return "$day $monthName"
    }

    fun getNextOccurrence(dateString: String?): LocalDate? {
        if (dateString.isNullOrBlank()) return null

        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val parsedDate = LocalDate.parse(dateString, formatter)
            val today = LocalDate.now()

            val monthDay = MonthDay.from(parsedDate)
            var eventDate = monthDay.atYear(today.year)

            if (eventDate.isBefore(today)) {
                eventDate = monthDay.atYear(today.year + 1)
            }

            eventDate
        } catch (e: Exception) {
            null
        }
    }


    fun formatIsoDate(dateString: String): String {
        logger("Utils", "formatIsoDate for date: $dateString")
        return try {
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
            val outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH)
            val date = LocalDate.parse(dateString, inputFormatter)
            date.format(outputFormatter)
        } catch (e: Exception) {
            dateString // return original if parsing fails
        }
    }

    fun calculateAgeFromDob(dobString: String): Int {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
            val dob = LocalDate.parse(dobString, formatter)
            val today = LocalDate.now()
            val years = Period.between(dob, today).years
            logger("Utils", "calculateAgeFromDob for dob: $dobString is years: $years")
            years
        } catch (e: Exception) {
            0 // Return 0 if parsing fails
        }
    }

    fun calculateAgeFromDobToMonths(dobString: String): String {
        return try {

            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
            val dob = LocalDate.parse(dobString, formatter)
            val today = LocalDate.now()

            val period = Period.between(dob, today)

            val years = period.years
            val months = period.months

            when {
                years > 0 -> "$years ${"years".inHindi()}"
                months > 0 -> "$months ${"months".inHindi()}"
                else -> "Less than 1 month"
            }

        } catch (e: Exception) {
            "Unknown"
        }
    }

    fun String.toHindiReadableDate(): String {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val outputFormatter = DateTimeFormatter.ofPattern(
            "d MMMM yyyy",
            Locale("hi", "IN")
        )

        val date = LocalDate.parse(this, inputFormatter)
        return date.format(outputFormatter)
    }

}