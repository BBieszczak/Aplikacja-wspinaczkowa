package pl.ur.wspinaczka.data

data class ConversionResult(
    val sourceScale: GradeScale,
    val selectedGrade: String,
    val rangesByScale: Map<GradeScale, String>,
    val note: String,
)

/**
 * Pełny konwerter przedziałowy dla wszystkich 4 skal (Kurtyki, Francuska, Font, V-Scale),
 * obejmujący pełne spektrum trudności od najłatwiejszych dróg (I / 1 / 3 / VB)
 * aż do najtrudniejszych dróg świata i projektów granicznych (VI.9+ / 9c – 10a / 9A+ / V18).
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
            kurtyka = listOf("I", "II"),
            french = listOf("1", "2"),
            font = listOf("3"),
            vScale = listOf("VB"),
            note = "Łatwy teren tatrzański i kursowy: nauka poruszania się w skale i równowagi trójunktowej.",
        ),
        GradeBand(
            id = 1,
            kurtyka = listOf("III"),
            french = listOf("3"),
            font = listOf("3", "4-"),
            vScale = listOf("VB"),
            note = "Drogi podstawowe w górach i skałach: duże chwyty, wyraźne stopnie i łatwe miejsca odpoczynku.",
        ),
        GradeBand(
            id = 2,
            kurtyka = listOf("IV", "IV+"),
            french = listOf("4a", "4b"),
            font = listOf("4-", "4"),
            vScale = listOf("VB", "V0-"),
            note = "Poziom podstawowy: świadoma praca stóp i płynne przenoszenie ciężaru nad nogę wykroczną.",
        ),
        GradeBand(
            id = 3,
            kurtyka = listOf("V-", "V"),
            french = listOf("4c", "5a", "5a+"),
            font = listOf("4+"),
            vScale = listOf("V0-", "V0"),
            note = "Utrzymanie stabilnej pozycji w pionie, pierwsze mniejsze stopnie i nauka poprawnego wpinania.",
        ),
        GradeBand(
            id = 4,
            kurtyka = listOf("V+"),
            french = listOf("5b", "5b+", "5c", "5c+"),
            font = listOf("5-", "5"),
            vScale = listOf("V0+", "V1"),
            note = "Wstęp do skrętów bioder, flagowania i czytania wieloruchowych sekwencji z ziemi.",
        ),
        GradeBand(
            id = 5,
            kurtyka = listOf("VI-", "VI"),
            french = listOf("6a"),
            font = listOf("5+", "6A"),
            vScale = listOf("V2"),
            note = "Próg szóstkowy w skali Kurtyki: ciągowe trudności w pionie oraz pierwsze lekkie przewieszenia.",
        ),
        GradeBand(
            id = 6,
            kurtyka = listOf("VI+"),
            french = listOf("6a+"),
            font = listOf("6A", "6A+"),
            vScale = listOf("V3"),
            note = "Rosnące znaczenie precyzji stawiania czubka buta, tarcia i kontroli oddechu na reście.",
        ),
        GradeBand(
            id = 7,
            kurtyka = listOf("VI.1"),
            french = listOf("6b"),
            font = listOf("6A+", "6B"),
            vScale = listOf("V3", "V4"),
            note = "Ekonomia ruchu i prowadzenie bioder blisko ściany decydują o zapasie sił na końcówkę drogi.",
        ),
        GradeBand(
            id = 8,
            kurtyka = listOf("VI.1+"),
            french = listOf("6b+"),
            font = listOf("6B"),
            vScale = listOf("V4"),
            note = "Wymagana technika skrętna (drop-knee), aktywne flagowanie oraz zaufanie do małych stopni.",
        ),
        GradeBand(
            id = 9,
            kurtyka = listOf("VI.2"),
            french = listOf("6c"),
            font = listOf("6B", "6B+"),
            vScale = listOf("V4", "V5"),
            note = "Wyraźny cruks techniczny lub siłowy — konieczne zaplanowanie sekwencji przed wejściem w trudności.",
        ),
        GradeBand(
            id = 10,
            kurtyka = listOf("VI.2+"),
            french = listOf("6c+"),
            font = listOf("6B+", "6C"),
            vScale = listOf("V5"),
            note = "Strefa przejściowa: mocne 6c+ na Jurze często zazębia się z dolnym zakresem VI.3.",
        ),
        GradeBand(
            id = 11,
            kurtyka = listOf("VI.2+", "VI.3"),
            french = listOf("7a"),
            font = listOf("6B+", "6C"),
            vScale = listOf("V4", "V5"),
            note = "Klasyczny brak przeliczenia 1:1 — francuskie 7a odpowiada w Polsce przedziałowi VI.2+ – VI.3.",
        ),
        GradeBand(
            id = 12,
            kurtyka = listOf("VI.3", "VI.3+"),
            french = listOf("7a+"),
            font = listOf("6C", "6C+"),
            vScale = listOf("V5", "V6"),
            note = "Haczenie pięty i palców, utrzymanie napięcia korpusu (core) oraz efektywne strząsanie w przewieszeniu.",
        ),
        GradeBand(
            id = 13,
            kurtyka = listOf("VI.3+", "VI.4"),
            french = listOf("7b"),
            font = listOf("6C+", "7A"),
            vScale = listOf("V6"),
            note = "Wysokie wymagania stabilizacji łopatkowej i płynnego przechodzenia przez trudne wpinki.",
        ),
        GradeBand(
            id = 14,
            kurtyka = listOf("VI.4", "VI.4+"),
            french = listOf("7b+"),
            font = listOf("7A", "7A+"),
            vScale = listOf("V7"),
            note = "Połączenie wytrzymałości siłowej z pojedynczymi ruchami boulderowymi o wysokiej intensywności.",
        ),
        GradeBand(
            id = 15,
            kurtyka = listOf("VI.4+", "VI.5"),
            french = listOf("7c"),
            font = listOf("7A+", "7B"),
            vScale = listOf("V8"),
            note = "Mały margines błędu w ustawieniu stóp i tempie przejścia przez kluczową sekwencję.",
        ),
        GradeBand(
            id = 16,
            kurtyka = listOf("VI.5", "VI.5+"),
            french = listOf("7c+"),
            font = listOf("7B", "7B+"),
            vScale = listOf("V8", "V9"),
            note = "Duża siła kontaktowa palców na małych krawądkach i dziurkach oraz dopracowana taktyka RP.",
        ),
        GradeBand(
            id = 17,
            kurtyka = listOf("VI.5+", "VI.6"),
            french = listOf("8a"),
            font = listOf("7B+", "7C"),
            vScale = listOf("V9", "V10"),
            note = "Międzynarodowy próg zaawansowanego wspinania sportowego (8a / VI.5+–VI.6).",
        ),
        GradeBand(
            id = 18,
            kurtyka = listOf("VI.6", "VI.6+"),
            french = listOf("8a+"),
            font = listOf("7C", "7C+"),
            vScale = listOf("V10"),
            note = "Długie ciągi wytrzymałościowo-siłowe z krótkimi, niewygodnymi miejscami odpoczynkowymi.",
        ),
        GradeBand(
            id = 19,
            kurtyka = listOf("VI.6+", "VI.7"),
            french = listOf("8b"),
            font = listOf("7C+", "8A"),
            vScale = listOf("V11"),
            note = "Poziom mistrzowski: wymaga wielotygodniowego patentowania mikro-ruchów i warunków tarcia.",
        ),
        GradeBand(
            id = 20,
            kurtyka = listOf("VI.7"),
            french = listOf("8b+"),
            font = listOf("8A", "8A+"),
            vScale = listOf("V11", "V12"),
            note = "Trudności rzędu 8b+ / VI.7 — sekwencje boulderowe ok. 7C+/8A wplecione w ciąg z liną.",
        ),
        GradeBand(
            id = 21,
            kurtyka = listOf("VI.7+", "VI.8"),
            french = listOf("8c"),
            font = listOf("8A+", "8B"),
            vScale = listOf("V12", "V13"),
            note = "Czołówka polskich dróg skałkowych (VI.7+/VI.8) — ekstremalna siła palców i wytrzymałość specjalna.",
        ),
        GradeBand(
            id = 22,
            kurtyka = listOf("VI.8"),
            french = listOf("8c+"),
            font = listOf("8B"),
            vScale = listOf("V13"),
            note = "Granica światowej elity lat 80./90. i najtrudniejszych klasyków jurajskich.",
        ),
        GradeBand(
            id = 23,
            kurtyka = listOf("VI.8"),
            french = listOf("9a"),
            font = listOf("8B", "8B+"),
            vScale = listOf("V13", "V14"),
            note = "Historyczny kamień milowy (np. Action Directe 9a / VI.8). Porównanie z boulderingiem określa przybliżoną trudność głównego cruksa.",
        ),
        GradeBand(
            id = 24,
            kurtyka = listOf("VI.8+"),
            french = listOf("9a+"),
            font = listOf("8B+", "8C"),
            vScale = listOf("V14", "V15"),
            note = "Poziom światowy (np. Biographie 9a+) — ekstremalne ciągi bez realnego odpoczynku.",
        ),
        GradeBand(
            id = 25,
            kurtyka = listOf("VI.8+", "VI.9"),
            french = listOf("9b"),
            font = listOf("8C"),
            vScale = listOf("V15"),
            note = "Ekstremalna elita światowa (9b) — połączenie kilku problemów klasy 8B/8B+ pod rząd.",
        ),
        GradeBand(
            id = 26,
            kurtyka = listOf("VI.9"),
            french = listOf("9b+"),
            font = listOf("8C", "8C+"),
            vScale = listOf("V15", "V16"),
            note = "Ścisły szczyt wspinania sportowego (np. Change, La Dura Dura, Bibliographie 9b+).",
        ),
        GradeBand(
            id = 27,
            kurtyka = listOf("VI.9", "VI.9+"),
            french = listOf("9c"),
            font = listOf("8C+", "9A"),
            vScale = listOf("V16", "V17"),
            note = "Najtrudniejsze potwierdzone drogi z liną na świecie (Silence, DNA, B.I.G. — 9c; w boulderingu Burden of Dreams 9A / V17).",
        ),
        GradeBand(
            id = 28,
            kurtyka = listOf("VI.9+"),
            french = listOf("9c+", "10a"),
            font = listOf("9A", "9A+"),
            vScale = listOf("V17", "V18"),
            note = "Strefa hipotetyczna / otwarte mega-projekty przyszłości (9c+ / 10a oraz 9A+ / V18) — orientacyjne zestawienie maksymalnego progu ludzkich możliwości.",
        ),
    )

    fun gradesFor(scale: GradeScale): List<String> = when (scale) {
        GradeScale.KURTYKA -> listOf(
            "I", "II", "III", "IV", "IV+", "V-", "V", "V+",
            "VI-", "VI", "VI+",
            "VI.1", "VI.1+", "VI.2", "VI.2+", "VI.3", "VI.3+",
            "VI.4", "VI.4+", "VI.5", "VI.5+", "VI.6", "VI.6+",
            "VI.7", "VI.7+", "VI.8", "VI.8+", "VI.9", "VI.9+",
        )
        GradeScale.FRENCH -> listOf(
            "1", "2", "3",
            "4a", "4b", "4c",
            "5a", "5a+", "5b", "5b+", "5c", "5c+",
            "6a", "6a+", "6b", "6b+", "6c", "6c+",
            "7a", "7a+", "7b", "7b+", "7c", "7c+",
            "8a", "8a+", "8b", "8b+", "8c", "8c+",
            "9a", "9a+", "9b", "9b+", "9c", "9c+", "10a",
        )
        GradeScale.FONT -> listOf(
            "3", "4-", "4", "4+", "5-", "5", "5+",
            "6A", "6A+", "6B", "6B+", "6C", "6C+",
            "7A", "7A+", "7B", "7B+", "7C", "7C+",
            "8A", "8A+", "8B", "8B+", "8C", "8C+",
            "9A", "9A+",
        )
        GradeScale.V_SCALE -> listOf(
            "VB", "V0-", "V0", "V0+", "V1", "V2", "V3", "V4", "V5",
            "V6", "V7", "V8", "V9", "V10", "V11", "V12", "V13",
            "V14", "V15", "V16", "V17", "V18",
        )
    }

    data class QuickPreset(val label: String, val grade: String)

    fun quickPresetsFor(scale: GradeScale): List<QuickPreset> = when (scale) {
        GradeScale.FRENCH -> listOf(
            QuickPreset("Start · 4b", "4b"),
            QuickPreset("6a", "6a"),
            QuickPreset("7a", "7a"),
            QuickPreset("8a", "8a"),
            QuickPreset("9a", "9a"),
            QuickPreset("Max · 9c", "9c"),
            QuickPreset("10a", "10a"),
        )
        GradeScale.KURTYKA -> listOf(
            QuickPreset("Start · IV", "IV"),
            QuickPreset("VI", "VI"),
            QuickPreset("VI.3", "VI.3"),
            QuickPreset("VI.5+", "VI.5+"),
            QuickPreset("VI.8", "VI.8"),
            QuickPreset("Max · VI.9+", "VI.9+"),
        )
        GradeScale.FONT -> listOf(
            QuickPreset("Start · 4", "4"),
            QuickPreset("6A", "6A"),
            QuickPreset("6C", "6C"),
            QuickPreset("7B+", "7B+"),
            QuickPreset("8B", "8B"),
            QuickPreset("Max · 9A+", "9A+"),
        )
        GradeScale.V_SCALE -> listOf(
            QuickPreset("Start · VB", "VB"),
            QuickPreset("V3", "V3"),
            QuickPreset("V6", "V6"),
            QuickPreset("V10", "V10"),
            QuickPreset("V14", "V14"),
            QuickPreset("Max · V18", "V18"),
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
            listOf(bands[11]) // fallback 7a / VI.2+ – VI.3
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
