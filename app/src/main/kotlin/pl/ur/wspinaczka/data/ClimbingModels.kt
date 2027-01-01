package pl.ur.wspinaczka.data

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
    val description: String,
) {
    OS("OS", "On-Sight", "Pierwsza próba bez wcześniejszej znajomości drogi i patentów"),
    FL("FL", "Flash", "Pierwsza próba po obejrzeniu przejścia lub otrzymaniu podpowiedzi (bety)"),
    RP("RP", "Redpoint", "Czyste przejście z dołem (lub całości baldu) po wcześniejszym wypracowaniu ruchów"),
}

enum class GradeScale(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    KURTYKA("Skala Kurtyki", "Kurtyki", "Polska skala skałkowa i tatrzańska (I – VI.9+)"),
    FRENCH("Skala Francuska", "Francuska", "Międzynarodowa skala dla dróg z liną (1 – 10a)"),
    FONT("Skala Fontainebleau", "Font", "Europejska skala boulderowa (3 – 9A+)"),
    V_SCALE("V-Scale (Hueco)", "V-Scale", "Amerykańska skala boulderowa (VB – V18)"),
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
    val previousPercent: Int,
    val newPercent: Int,
    val sessionAttempts: Int,
    val note: String,
)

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
    /** Realny procent przewspinanej drogi (0..100), niezależny od liczby wstawek */
    val routeCompletionPercent: Int,
    val highPointLabel: String,
    val totalSegmentsLabel: String,
    val cruxNote: String,
    val betaNotes: String,
    val gearAndConditionsNote: String,
    val history: List<ProjectUpdateLog>,
)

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

data class SafetyTopic(
    val id: String,
    val title: String,
    val group: String,
    val summary: String,
    val keyRules: List<String>,
    val referenceStandard: String,
)

data class CragRegion(
    val id: String,
    val region: String,
    val sector: String,
    val discipline: Discipline,
    val latitude: Double,
    val longitude: Double,
    val rockType: String,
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
