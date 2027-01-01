package pl.ur.wspinaczka.data

data class ConversionBand(
    val french: String,
    val kurtykaRange: String,
    val fontRange: String,
    val vScaleRange: String,
    val difficultyNote: String,
)

data class ConversionResult(
    val sourceScale: GradeScale,
    val selectedGrade: String,
    val rangesByScale: Map<GradeScale, String>,
    val note: String,
)

/**
 * Konwerter zwracający przedziały wycen dla wszystkich 4 skal (Kurtyki, Francuska, Font, V-Scale).
 * Skale wspinaczkowe nie przeliczają się 1:1 — np. francuskie 7a obejmuje przedział VI.2+ – VI.3.
 */
object ScaleConverter {

    private data class GradeBand(
        val id: Int,
        val kurtyka: List<String>,
        val french: List<String>,
        val font: List<String>,
        val vScale: List<String>,
        val note: String,
    )

    private val bands: List<GradeBand> = listOf(
        GradeBand(
            id = 0,
            kurtyka = listOf("IV", "IV+"),
            french = listOf("4a", "4b"),
            font = listOf("4-", "4"),
            vScale = listOf("VB"),
            note = "Poziom podstawowy: praca nóg i płynny transfer ciężaru.",
        ),
        GradeBand(
            id = 1,
            kurtyka = listOf("V-", "V"),
            french = listOf("4c", "5a"),
            font = listOf("4+"),
            vScale = listOf("V0"),
            note = "Utrzymanie stabilnej pozycji na większych chwytach i stopniach.",
        ),
        GradeBand(
            id = 2,
            kurtyka = listOf("V+"),
            french = listOf("5b", "5c"),
            font = listOf("5-", "5"),
            vScale = listOf("V1"),
            note = "Wstęp do skrętów bioder i czytania sekwencji.",
        ),
        GradeBand(
            id = 3,
            kurtyka = listOf("VI-", "VI"),
            french = listOf("6a"),
            font = listOf("5+", "6A"),
            vScale = listOf("V2"),
            note = "Pierwsze ciągowe trudności w pionie i lekkim przewieszeniu.",
        ),
        GradeBand(
            id = 4,
            kurtyka = listOf("VI+"),
            french = listOf("6a+"),
            font = listOf("6A", "6A+"),
            vScale = listOf("V3"),
            note = "Wzrost wymagań precyzji pracy stóp i oddechu na reście.",
        ),
        GradeBand(
            id = 5,
            kurtyka = listOf("VI.1"),
            french = listOf("6b"),
            font = listOf("6A+", "6B"),
            vScale = listOf("V3", "V4"),
            note = "Środek ciężkości i ekonomia ruchu stają się kluczowe.",
        ),
        GradeBand(
            id = 6,
            kurtyka = listOf("VI.1+"),
            french = listOf("6b+"),
            font = listOf("6B"),
            vScale = listOf("V4"),
            note = "Technika skrętna drop-knee oraz pewne trzymanie małych stopni.",
        ),
        GradeBand(
            id = 7,
            kurtyka = listOf("VI.2"),
            french = listOf("6c"),
            font = listOf("6B", "6B+"),
            vScale = listOf("V4", "V5"),
            note = "Pierwsze bardziej atletyczne przewieszenia i dynamiczne przejścia.",
        ),
        GradeBand(
            id = 8,
            kurtyka = listOf("VI.2+"),
            french = listOf("6c+"),
            font = listOf("6B+", "6C"),
            vScale = listOf("V5"),
            note = "Na styku przedziału: 6c+ potrafi pokrywać się z miękkim VI.3.",
        ),
        GradeBand(
            id = 9,
            kurtyka = listOf("VI.2+", "VI.3"),
            french = listOf("7a"),
            font = listOf("6B", "6B+"),
            vScale = listOf("V4"),
            note = "Klasyczny przykład braku przeliczenia 1:1: 7a w Polsce to zwykle VI.2+ – VI.3.",
        ),
        GradeBand(
            id = 10,
            kurtyka = listOf("VI.3", "VI.3+"),
            french = listOf("7a+"),
            font = listOf("6C", "6C+"),
            vScale = listOf("V5", "V6"),
            note = "Haczenie pięty/palców i skuteczny rest w przewieszeniu.",
        ),
        GradeBand(
            id = 11,
            kurtyka = listOf("VI.3+", "VI.4"),
            french = listOf("7b"),
            font = listOf("6C+", "7A"),
            vScale = listOf("V6"),
            note = "Dobra stabilizacja łopatkowa i konsekwentne prowadzenie bioder.",
        ),
        GradeBand(
            id = 12,
            kurtyka = listOf("VI.4", "VI.4+"),
            french = listOf("7b+"),
            font = listOf("7A", "7A+"),
            vScale = listOf("V7"),
            note = "Wysoka wytrzymałość siłowa oraz pewne strząsanie na małych chwytach.",
        ),
        GradeBand(
            id = 13,
            kurtyka = listOf("VI.4+", "VI.5"),
            french = listOf("7c"),
            font = listOf("7A+", "7B"),
            vScale = listOf("V8"),
            note = "Precyzyjne zarządzanie tempem i sekwencje z minimalną liczbą błędów.",
        ),
        GradeBand(
            id = 14,
            kurtyka = listOf("VI.5", "VI.5+"),
            french = listOf("7c+"),
            font = listOf("7B", "7B+"),
            vScale = listOf("V8", "V9"),
            note = "Poziom zaawansowany: duża siła palców i taktyka patentowania.",
        ),
        GradeBand(
            id = 15,
            kurtyka = listOf("VI.5+", "VI.6"),
            french = listOf("8a"),
            font = listOf("7B+", "7C"),
            vScale = listOf("V9", "V10"),
            note = "Mocny próg sportowy — styl i charakter skały mocno wpływają na wycenę.",
        ),
        GradeBand(
            id = 16,
            kurtyka = listOf("VI.6+", "VI.7"),
            french = listOf("8a+", "8b"),
            font = listOf("7C+", "8A"),
            vScale = listOf("V10", "V11"),
            note = "Wspinaczka wyczynowa z wysoką specjalizacją formacji skalnej.",
        ),
    )

    fun gradesFor(scale: GradeScale): List<String> = when (scale) {
        GradeScale.KURTYKA -> listOf(
            "IV", "V-", "V", "V+", "VI-", "VI", "VI+",
            "VI.1", "VI.1+", "VI.2", "VI.2+", "VI.3", "VI.3+",
            "VI.4", "VI.4+", "VI.5", "VI.5+", "VI.6", "VI.6+", "VI.7",
        )
        GradeScale.FRENCH -> listOf(
            "4a", "4b", "4c", "5a", "5b", "5c",
            "6a", "6a+", "6b", "6b+", "6c", "6c+",
            "7a", "7a+", "7b", "7b+", "7c", "7c+",
            "8a", "8a+", "8b",
        )
        GradeScale.FONT -> listOf(
            "4-", "4", "4+", "5-", "5", "5+",
            "6A", "6A+", "6B", "6B+", "6C", "6C+",
            "7A", "7A+", "7B", "7B+", "7C", "7C+", "8A",
        )
        GradeScale.V_SCALE -> listOf(
            "VB", "V0", "V1", "V2", "V3", "V4", "V5",
            "V6", "V7", "V8", "V9", "V10", "V11",
        )
    }

    fun defaultGradeFor(scale: GradeScale): String = when (scale) {
        GradeScale.FRENCH -> "7a"
        GradeScale.KURTYKA -> "VI.3"
        GradeScale.FONT -> "6B+"
        GradeScale.V_SCALE -> "V4"
    }

    fun convert(sourceScale: GradeScale, selectedGrade: String): ConversionResult {
        val matchingBands = bands.filter { band ->
            bandValues(band, sourceScale).contains(selectedGrade)
        }
        val effectiveBands = matchingBands.ifEmpty {
            listOf(bands[9]) // fallback 7a / VI.2+ – VI.3
        }

        val ranges = GradeScale.entries.associateWith { targetScale ->
            if (targetScale == sourceScale) {
                selectedGrade
            } else {
                val orderedUnique = mutableListOf<String>()
                val fullOrder = gradesFor(targetScale)
                for (band in effectiveBands) {
                    for (g in bandValues(band, targetScale)) {
                        if (g !in orderedUnique) orderedUnique.add(g)
                    }
                }
                orderedUnique.sortBy { fullOrder.indexOf(it).takeIf { idx -> idx >= 0 } ?: Int.MAX_VALUE }
                formatRange(orderedUnique)
            }
        }

        val note = effectiveBands.last().note
        return ConversionResult(
            sourceScale = sourceScale,
            selectedGrade = selectedGrade,
            rangesByScale = ranges,
            note = note,
        )
    }

    private fun bandValues(band: GradeBand, scale: GradeScale): List<String> = when (scale) {
        GradeScale.KURTYKA -> band.kurtyka
        GradeScale.FRENCH -> band.french
        GradeScale.FONT -> band.font
        GradeScale.V_SCALE -> band.vScale
    }

    private fun formatRange(values: List<String>): String = when {
        values.isEmpty() -> "—"
        values.size == 1 -> values.first()
        else -> "${values.first()} – ${values.last()}"
    }
}
