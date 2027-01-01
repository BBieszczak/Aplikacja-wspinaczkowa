package pl.ur.wspinaczka.data

import kotlin.math.roundToInt

enum class ClimbingCategory(val label: String) {
    ROPE("Lina"),
    BOULDER("Bouldering"),
}

enum class Discipline(
    val label: String,
    val shortLabel: String,
    val defaultCategory: ClimbingCategory,
) {
    ROPE_OUTDOOR("Skały / Góry", "Skały", ClimbingCategory.ROPE),
    BOULDERING("Bouldering", "Baldy", ClimbingCategory.BOULDER),
    INDOOR("Ścianka Indoor", "Indoor", ClimbingCategory.ROPE),
}

enum class AscentStyle(
    val code: String,
    val label: String,
    val beginnerHint: String,
    val description: String,
    val detailedExample: String,
) {
    OS(
        code = "OS",
        label = "On-Sight",
        beginnerHint = "1. próba bez znajomości",
        description = "Przejście drogi w pierwszej próbie bez wcześniejszej znajomości ruchów, bez oglądania innych wspinaczy i bez podpowiedzi.",
        detailedExample = "Podchodzisz pod skałę po raz pierwszy, czytasz chwyty tylko z ziemi i przechodzisz całość bez obciążania liny.",
    ),
    FL(
        code = "FL",
        label = "Flash",
        beginnerHint = "1. próba z podpowiedzią",
        description = "Przejście w pierwszej próbie, ale po wcześniejszym obejrzeniu kogoś na drodze, filmu lub otrzymaniu wskazówek (tzw. bety).",
        detailedExample = "Partner pokazuje Ci, gdzie jest ukryty chwyt w trudnościach, po czym wchodzisz i robisz drogę w 1. podejściu.",
    ),
    RP(
        code = "RP",
        label = "Redpoint",
        beginnerHint = "Po wypracowaniu",
        description = "Czyste przejście całej drogi (lub baldu) bez odpadnięcia i odpoczywania na linie, poprzedzone wcześniejszymi próbami i ćwiczeniem ruchów.",
        detailedExample = "W poprzednich wstawkach spadałeś na trudnym ruchu, ale po wyćwiczeniu sekwencji przechodzisz całość od startu do topu.",
    ),
}

enum class GradeScale(
    val label: String,
    val shortLabel: String,
    val description: String,
    val originAndRules: String,
    val structureNote: String,
) {
    KURTYKA(
        label = "Skala Kurtyki",
        shortLabel = "Kurtyki",
        description = "Polska skala skałkowa i tatrzańska",
        originAndRules = "Opracowana przez Wojciecha Kurtykę na przełomie lat 70. i 80. XX w. jako otwarte rozwinięcie skali UIAA dla polskich skałek (Jura, Sokoliki). Od stopnia VI wprowadza zapis arabski po kropce (VI.1, VI.2...) z plusami.",
        structureNote = "Stopnie I–V opisują teren łatwy i kursowy, VI-/VI/VI+ to próg sportowy, a od VI.1 w górę skala jest otwarta (obecnie w Polsce do VI.8+, światowo odpowiada do VI.9+).",
    ),
    FRENCH(
        label = "Skala Francuska",
        shortLabel = "Francuska",
        description = "Międzynarodowa skala dla dróg z liną",
        originAndRules = "Najpopularniejszy na świecie system wyceny dróg sportowych z liną. Uwzględnia łączny wysiłek fizyczny całej drogi: zarówno trudność najtrudniejszego ruchu, jak i długość ciągu oraz brak odpoczynków.",
        structureNote = "Cyfry arabskie (1, 2, 3), a od stopnia 4 podział na litery a, b, c oraz znaki „+” (np. 6a, 6a+, 6b, 6b+... aż do 9c i projektowego 9c+/10a).",
    ),
    FONT(
        label = "Skala Fontainebleau",
        shortLabel = "Font",
        description = "Europejska skala boulderowa",
        originAndRules = "Wyewoluowała w podparyskim rejonie piaskowcowym Fontainebleau. Opisuje maksymalną trudność krótkiej, skondensowanej sekwencji ruchów bez liny. Zapisywana WIELKIMI literami (np. 7A), aby odróżnić ją od francuskiej skali z liną (7a).",
        structureNote = "Ten sam zapis liczbowo-literowy w Font jest wyraźnie trudniejszy siłowo niż w skali francuskiej z liną (np. boulder 7A to pojedyncze ruchy jak na drodze ok. 7b/7b+).",
    ),
    V_SCALE(
        label = "V-Scale (Hueco)",
        shortLabel = "V-Scale",
        description = "Amerykańska skala boulderowa",
        originAndRules = "Stworzona pod koniec lat 80. w Hueco Tanks (Teksas) przez Johna „Vermina” Shermana (stąd litera V). Jest standardem dla boulderingu w Ameryce Północnej i w wielu aplikacjach treningowych.",
        structureNote = "Zaczyna się od VB (Beginner) i V0, a następnie rośnie liniowo: V1, V2, V3... aż do potwierdzonego na świecie V17 (i otwartych projektów V18).",
    ),
}

enum class SegmentUnit(
    val singular: String,
    val plural2to4: String,
    val plural5plus: String,
    val genitiveLabel: String,
) {
    BOLTS("wpinka", "wpinki", "wpinek", "wpinek"),
    MOVES("ruch", "ruchy", "ruchów", "ruchów");

    fun formatCount(count: Int): String = when {
        count == 1 -> "$count $singular"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "$count $plural2to4"
        else -> "$count $plural5plus"
    }
}

enum class SkillTier(
    val title: String,
    private val kurtykaRange: String,
    private val frenchRange: String,
    private val fontRange: String,
    private val vScaleRange: String,
) {
    FOUNDATION(
        title = "Podstawy",
        kurtykaRange = "I – V+",
        frenchRange = "1 – 5c+",
        fontRange = "3 – 5",
        vScaleRange = "VB – V1",
    ),
    INTERMEDIATE(
        title = "Średni",
        kurtykaRange = "VI- – VI.1+",
        frenchRange = "6a – 6b+",
        fontRange = "5+ – 6B",
        vScaleRange = "V2 – V4",
    ),
    ADVANCED(
        title = "Zaawansowany",
        kurtykaRange = "VI.2 – VI.3+",
        frenchRange = "6c – 7a+",
        fontRange = "6B+ – 6C+",
        vScaleRange = "V4 – V6",
    ),
    EXPERT(
        title = "Ekspert",
        kurtykaRange = "VI.4 – VI.5+",
        frenchRange = "7b – 7c+",
        fontRange = "7A – 7B+",
        vScaleRange = "V7 – V9",
    ),
    ELITE(
        title = "Wyczynowy",
        kurtykaRange = "VI.6 – VI.9+",
        frenchRange = "8a – 9c+",
        fontRange = "7C – 9A+",
        vScaleRange = "V10 – V18",
    );

    fun rangeFor(scale: GradeScale): String = when (scale) {
        GradeScale.KURTYKA -> kurtykaRange
        GradeScale.FRENCH -> frenchRange
        GradeScale.FONT -> fontRange
        GradeScale.V_SCALE -> vScaleRange
    }
}

data class ClimbEntry(
    val id: String,
    val name: String,
    val gradeDisplay: String,
    val secondaryGrade: String,
    val scale: GradeScale,
    val category: ClimbingCategory,
    val discipline: Discipline,
    val style: AscentStyle,
    val region: String,
    val sector: String,
    val attempts: Int,
    val dateLabel: String,
    val gpsTagged: Boolean = false,
    val formation: String = "Pion i lekkie przewieszenie",
    val lengthOrMoves: String = "18 m · 7 wpinek",
    val conditions: String = "12°C · Dobre tarcie, sucho",
    val perceivedFeel: String = "W punkt dla wyceny",
    val betaNotes: String = "Kluczowe ustawienie stóp przed wyjściem z trudności i spokojny oddech na reście.",
    val coordinatesLabel: String = "50.5739°N, 19.5276°E",
)

data class ProjectUpdateLog(
    val id: String,
    val dateLabel: String,
    val previousCompletedSegments: Int,
    val newCompletedSegments: Int,
    val totalSegments: Int,
    val segmentUnit: SegmentUnit,
    val sessionAttempts: Int,
    val note: String,
) {
    val previousPercent: Int
        get() = ((previousCompletedSegments.toFloat() / totalSegments.coerceAtLeast(1)) * 100f).roundToInt().coerceIn(0, 100)

    val newPercent: Int
        get() = ((newCompletedSegments.toFloat() / totalSegments.coerceAtLeast(1)) * 100f).roundToInt().coerceIn(0, 100)
}

data class ProjectRoute(
    val id: String,
    val name: String,
    val grade: String,
    val secondaryGrade: String,
    val scale: GradeScale = GradeScale.KURTYKA,
    val category: ClimbingCategory,
    val discipline: Discipline,
    val region: String,
    val sector: String,
    val attempts: Int,
    /** Jednostka podziału projektu: wpinki lub ruchy */
    val segmentUnit: SegmentUnit,
    /** Łączna liczba wpinek lub ruchów na całym projekcie (regulowana przez użytkownika) */
    val totalSegments: Int,
    /** Ile wpinek lub ruchów użytkownik już przewspinał / połączył (regulowane przez użytkownika) */
    val completedSegments: Int,
    val highPointLabel: String,
    val cruxNote: String,
    val betaNotes: String,
    val gearAndConditionsNote: String,
    val history: List<ProjectUpdateLog>,
) {
    /** Procent postępu wyliczany bezpośrednio z liczby zrobionych wpinek lub ruchów */
    val routeCompletionPercent: Int
        get() = ((completedSegments.coerceIn(0, totalSegments.coerceAtLeast(1)).toFloat() /
            totalSegments.coerceAtLeast(1)) * 100f).roundToInt().coerceIn(0, 100)

    val segmentsProgressLabel: String
        get() = "$completedSegments / ${segmentUnit.formatCount(totalSegments)}"
}

data class SkillItem(
    val id: String,
    val tier: SkillTier,
    val specificRangeByScale: Map<GradeScale, String>,
    val categoryLabel: String,
    val title: String,
    val shortSummary: String,
    val biomechanicsDetail: String,
    val stepByStepExecution: List<String>,
    val whenToUse: String,
    val commonMistakes: List<String>,
    val trainingDrills: List<String>,
    val masteryBenchmark: String,
    val mastered: Boolean,
) {
    fun gradeRangeFor(scale: GradeScale): String =
        specificRangeByScale[scale] ?: tier.rangeFor(scale)
}

data class SafetyGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val equipmentNeeded: String,
    val steps: List<String>,
    val verificationChecklist: List<String>,
    val criticalWarnings: List<String>,
)

data class SafetyTopic(
    val id: String,
    val title: String,
    val group: String,
    val summary: String,
    val guides: List<SafetyGuide>,
    val referenceStandard: String,
)

data class CragRegion(
    val id: String,
    val region: String,
    val sector: String,
    val discipline: Discipline,
    val latitude: Double?,
    val longitude: Double?,
    val rockType: String,
    val isCustom: Boolean = false,
)

data class TrendPoint(
    val label: String,
    val gradeLabel: String,
    val value: Float,
    val isPrediction: Boolean = false,
    val lowerBound: Float = value,
    val upperBound: Float = value,
)

data class GradePyramidBar(
    val grade: String,
    val count: Int,
)

data class CategoryAnalytics(
    val category: ClimbingCategory,
    val currentLevel: String,
    val predictedLevel: String,
    val predictedWindow: String,
    val totalAscents: Int,
    val osFlashRatePercent: Int,
    val sessionsPerWeek: String,
    val avgAttemptsToSend: String,
    val summaryNote: String,
    val trendPoints: List<TrendPoint>,
    val pyramid: List<GradePyramidBar>,
)
