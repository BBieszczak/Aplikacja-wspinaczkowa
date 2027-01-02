package pl.ur.wspinaczka.data

import android.content.Context
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/**
 * Automatyczny, lokalny zapis wszystkich danych użytkownika w pamięci wewnętrznej aplikacji
 * (filesDir/wspinaczka_data.json) z użyciem istniejącego AppBackupCodec.
 */
object LocalAppDataStore {
    private const val FILE_NAME = "wspinaczka_data.json"

    fun load(context: Context): AppBackupPayload? = runCatching {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return null
        val text = file.readText(Charsets.UTF_8)
        AppBackupCodec.decodeFromJson(text).getOrNull()
    }.getOrNull()

    fun save(context: Context, payload: AppBackupPayload) {
        runCatching {
            val file = File(context.filesDir, FILE_NAME)
            val tmp = File(context.filesDir, "$FILE_NAME.tmp")
            tmp.writeText(AppBackupCodec.encodeToJson(payload), Charsets.UTF_8)
            if (file.exists()) file.delete()
            tmp.renameTo(file)
        }
    }
}

/**
 * Dynamicznie wylicza statystyki, piramidę trudności, % OS/Flash oraz wykres trendu
 * bezpośrednio z rzeczywistych wpisów użytkownika (bez fikcyjnych liczników na starcie).
 */
object AnalyticsCalculator {

    private val shortDayFormatter = DateTimeFormatter.ofPattern("dd.MM")

    fun computeFromEntries(
        category: ClimbingCategory,
        entries: List<ClimbEntry>,
        isEn: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
    ): CategoryAnalytics {
        val catEntries = entries.filter { it.category == category }
        if (catEntries.isEmpty()) {
            return CategoryAnalytics(
                category = category,
                currentLevel = "—",
                predictedLevel = "—",
                predictedWindow = if (isEn) "Log more climbs" else "Dodaj więcej wpisów",
                totalAscents = 0,
                osFlashRatePercent = 0,
                sessionsPerWeek = "0",
                avgAttemptsToSend = "—",
                summaryNote = if (isEn) {
                    "No logged climbs yet. Add your first sends to unlock real trend analysis and your grade pyramid."
                } else {
                    "Brak zapisanych przejść. Dodaj pierwsze wpisy, aby odblokować wykres trendu i piramidę trudności."
                },
                trendPoints = emptyList(),
                pyramid = emptyList(),
            )
        }

        val osFlashCount = catEntries.count { it.style == AscentStyle.OS || it.style == AscentStyle.FL }
        val osFlashRate = ((osFlashCount.toFloat() / catEntries.size) * 100f).roundToInt().coerceIn(0, 100)
        val avgAttempts = catEntries.map { it.attempts.coerceAtLeast(1) }.average()
        val avgAttemptsLabel = if (isEn) {
            "${"%.1f".format(avgAttempts)} tries"
        } else {
            "${"%.1f".format(avgAttempts).replace('.', ',')} próby"
        }

        // Real sessions/week based on distinct days with recorded climbs
        val datedEntries = catEntries.filter { it.recordedAtMillis > 0L }
        val sessionsPerWeek = if (datedEntries.isNotEmpty()) {
            val zone = ZoneId.systemDefault()
            val distinctDays = datedEntries.map {
                Instant.ofEpochMilli(it.recordedAtMillis).atZone(zone).toLocalDate()
            }.distinct().sorted()
            val spanDays = (ChronoUnit.DAYS.between(distinctDays.first(), distinctDays.last()) + 1L).coerceAtLeast(7L)
            val rate = distinctDays.size.toDouble() / (spanDays.toDouble() / 7.0)
            "%.1f".format(rate).let { if (isEn) it else it.replace('.', ',') }
        } else {
            "1,0".let { if (isEn) "1.0" else it }
        }

        // Real grade pyramid sorted hardest-first
        val pyramid = catEntries
            .groupingBy { it.gradeDisplay }
            .eachCount()
            .entries
            .map { GradePyramidBar(it.key, it.value) }
            .sortedByDescending { gradeSortValue(it.grade) }
            .take(6)

        val currentLevel = pyramid.firstOrNull()?.grade ?: "—"

        // Real chronological trend points (only climbs with real timestamps, fallback to list order)
        val orderedForTrend = if (datedEntries.size >= 2) {
            datedEntries.sortedBy { it.recordedAtMillis }
        } else {
            catEntries.reversed()
        }

        val actualPoints = orderedForTrend.takeLast(8).mapIndexed { idx, entry ->
            val label = when {
                idx == orderedForTrend.takeLast(8).lastIndex -> if (isEn) "Now" else "Teraz"
                entry.recordedAtMillis > 0L -> Instant.ofEpochMilli(entry.recordedAtMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(shortDayFormatter)
                else -> "#${idx + 1}"
            }
            TrendPoint(
                label = label,
                gradeLabel = entry.gradeDisplay,
                value = gradeSortValue(entry.gradeDisplay) * 10f,
                isPrediction = false,
            )
        }

        val predictedNextGrade = nextGradeFor(currentLevel, category)
        val allTrendPoints = if (actualPoints.size >= 2) {
            val lastVal = actualPoints.last().value
            val delta = ((actualPoints.last().value - actualPoints.first().value) / actualPoints.size).coerceIn(0.15f, 0.55f)
            val pred1 = TrendPoint(
                label = if (isEn) "+4w" else "+4t",
                gradeLabel = predictedNextGrade,
                value = lastVal + delta * 0.6f,
                isPrediction = true,
                lowerBound = lastVal + delta * 0.2f,
                upperBound = lastVal + delta * 1.1f,
            )
            val pred2 = TrendPoint(
                label = if (isEn) "+8w" else "+8t",
                gradeLabel = predictedNextGrade,
                value = lastVal + delta * 1.1f,
                isPrediction = true,
                lowerBound = lastVal + delta * 0.4f,
                upperBound = lastVal + delta * 1.9f,
            )
            actualPoints + pred1 + pred2
        } else {
            actualPoints
        }

        val summaryNote = if (actualPoints.size < 2) {
            if (isEn) {
                "Log at least 2 climbs in this category to draw your real progression trend."
            } else {
                "Dodaj co najmniej 2 przejścia w tej kategorii, aby narysować realny wykres postępu."
            }
        } else {
            if (isEn) {
                "Calculated live from ${catEntries.size} logged climbs. Keep logging to refine your forecast."
            } else {
                "Wyliczone na żywo z ${catEntries.size} zapisanych przejść. Kolejne wpisy zawężą prognozę."
            }
        }

        return CategoryAnalytics(
            category = category,
            currentLevel = currentLevel,
            predictedLevel = predictedNextGrade,
            predictedWindow = if (actualPoints.size >= 2) {
                if (isEn) "6–8 weeks" else "6–8 tygodni"
            } else {
                if (isEn) "Need 2+ sends" else "Potrzeba 2+ wpisów"
            },
            totalAscents = catEntries.size,
            osFlashRatePercent = osFlashRate,
            sessionsPerWeek = if (isEn) "$sessionsPerWeek / wk" else "$sessionsPerWeek / tydz.",
            avgAttemptsToSend = avgAttemptsLabel,
            summaryNote = summaryNote,
            trendPoints = allTrendPoints,
            pyramid = pyramid,
        )
    }

    /** Zachowuje kompatybilność dla testów i podglądów z baseline'em SampleData. */
    fun compute(
        category: ClimbingCategory,
        entries: List<ClimbEntry>,
        baseline: CategoryAnalytics,
    ): CategoryAnalytics {
        val catEntries = entries.filter { it.category == category }
        if (catEntries.isEmpty()) return baseline

        val baseIds = SampleData.initialEntries.mapTo(mutableSetOf()) { it.id }
        val newEntries = catEntries.filterNot { it.id in baseIds }
        val totalAscents = baseline.totalAscents + newEntries.size

        val osFlashCount = catEntries.count { it.style == AscentStyle.OS || it.style == AscentStyle.FL }
        val osFlashRate = ((osFlashCount.toFloat() / catEntries.size) * 100f).roundToInt().coerceIn(0, 100)

        val avgAttempts = catEntries.map { it.attempts.coerceAtLeast(1) }.average()
        val avgAttemptsLabel = "${"%.1f".format(avgAttempts).replace('.', ',')} próby"

        val pyramidMap = linkedMapOf<String, Int>()
        baseline.pyramid.forEach { bar -> pyramidMap[bar.grade] = bar.count }
        newEntries.forEach { entry ->
            val key = entry.gradeDisplay
            pyramidMap[key] = (pyramidMap[key] ?: 0) + 1
        }
        val mergedPyramid = pyramidMap.entries
            .map { GradePyramidBar(it.key, it.value) }
            .sortedByDescending { gradeSortValue(it.grade) }
            .take(6)

        val updatedCurrentLevel = mergedPyramid.firstOrNull()?.grade ?: baseline.currentLevel

        return baseline.copy(
            currentLevel = updatedCurrentLevel,
            totalAscents = totalAscents,
            osFlashRatePercent = osFlashRate,
            avgAttemptsToSend = avgAttemptsLabel,
            pyramid = mergedPyramid,
        )
    }

    private fun nextGradeFor(grade: String, category: ClimbingCategory): String {
        val scales = if (category == ClimbingCategory.BOULDER) {
            listOf(GradeScale.FONT, GradeScale.V_SCALE)
        } else {
            listOf(GradeScale.KURTYKA, GradeScale.FRENCH)
        }
        scales.forEach { scale ->
            val list = ScaleConverter.gradesFor(scale)
            val idx = list.indexOf(grade)
            if (idx >= 0) {
                return list.getOrElse(idx + 1) { list.last() }
            }
        }
        return grade
    }

    private fun gradeSortValue(grade: String): Float {
        val scales = listOf(GradeScale.KURTYKA, GradeScale.FRENCH, GradeScale.FONT, GradeScale.V_SCALE)
        scales.forEach { scale ->
            val list = ScaleConverter.gradesFor(scale)
            val idx = list.indexOf(grade)
            if (idx >= 0) {
                return idx.toFloat() / list.size.coerceAtLeast(1)
            }
        }
        return 0f
    }
}
