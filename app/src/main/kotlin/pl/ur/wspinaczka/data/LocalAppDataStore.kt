package pl.ur.wspinaczka.data

import android.content.Context
import java.io.File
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
 * Dynamicznie wylicza statystyki, piramidę trudności i % OS/Flash bezpośrednio z faktycznych wpisów.
 * Dla małej liczby wpisów zachowuje łagodną krzywą trendu z baseline, a wszystkie liczniki i piramida
 * reagują od razu na dodawanie/usuwanie dróg i boulderów.
 */
object AnalyticsCalculator {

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

        // Merge baseline pyramid with newly added grades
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
