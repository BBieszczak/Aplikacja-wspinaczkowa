package pl.ur.wspinaczka.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class RouteDateFilter {
    ALL,
    LAST_7_DAYS,
    LAST_30_DAYS,
    LAST_YEAR;

    fun label(isEn: Boolean): String = when (this) {
        ALL -> if (isEn) "All time" else "Wszystko"
        LAST_7_DAYS -> if (isEn) "7 days" else "7 dni"
        LAST_30_DAYS -> if (isEn) "30 days" else "30 dni"
        LAST_YEAR -> if (isEn) "1 year" else "Rok"
    }

    fun matches(recordedAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (this == ALL) return true
        // Stare wpisy przykładowe bez timestampu pozostawiamy widoczne dla "Rok" i "30 dni" tylko gdy faktycznie mają datę
        if (recordedAtMillis <= 0L) return false
        val dayMs = 86_400_000L
        val diff = (nowMillis - recordedAtMillis).coerceAtLeast(0L)
        return when (this) {
            ALL -> true
            LAST_7_DAYS -> diff <= 7L * dayMs
            LAST_30_DAYS -> diff <= 30L * dayMs
            LAST_YEAR -> diff <= 365L * dayMs
        }
    }
}

object DateFormatter {
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun formatRelativeDate(
        recordedAtMillis: Long,
        fallbackLabel: String,
        isEn: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        if (recordedAtMillis <= 0L) {
            return if (isEn) {
                fallbackLabel
                    .replace("Dzisiaj", "Today")
                    .replace("Wczoraj", "Yesterday")
                    .replace("Tydzień temu", "1 week ago")
                    .replace("tygodnie temu", "weeks ago")
                    .replace("tygodni temu", "weeks ago")
                    .replace("dni temu", "days ago")
                    .replace("dzień temu", "day ago")
            } else {
                fallbackLabel
            }
        }

        val entryDate = Instant.ofEpochMilli(recordedAtMillis).atZone(zoneId).toLocalDate()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val days = ChronoUnit.DAYS.between(entryDate, today)

        return when {
            days <= 0L -> if (isEn) "Today" else "Dzisiaj"
            days == 1L -> if (isEn) "Yesterday" else "Wczoraj"
            days in 2L..6L -> if (isEn) "$days days ago" else "$days dni temu"
            days in 7L..13L -> if (isEn) "1 week ago" else "Tydzień temu"
            days in 14L..27L -> {
                val weeks = days / 7L
                if (isEn) "$weeks weeks ago" else "$weeks ${if (weeks in 2L..4L) "tygodnie" else "tygodni"} temu"
            }
            else -> entryDate.format(shortDateFormatter)
        }
    }

    fun formatIsoDate(recordedAtMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (recordedAtMillis <= 0L) return ""
        return Instant.ofEpochMilli(recordedAtMillis).atZone(zoneId).toLocalDate().toString()
    }
}
