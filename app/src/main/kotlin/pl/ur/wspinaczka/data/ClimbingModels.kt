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
    OS("OS", "On-Sight", "Pierwsza próba bez znajomości drogi"),
    FL("FL", "Flash", "Pierwsza próba z patentami (beta)"),
    RP("RP", "Redpoint", "Przejście z dołem po wypracowaniu ruchów"),
}

enum class GradeScale(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    KURTYKA("Skala Kurtyki", "Kurtyki", "Polska skala skałkowa i tatrzańska"),
    FRENCH("Skala Francuska", "Francuska", "Międzynarodowa skala dla dróg z liną"),
    FONT("Skala Fontainebleau", "Font", "Europejska skala boulderowa"),
    V_SCALE("V-Scale (Hueco)", "V-Scale", "Amerykańska skala boulderowa"),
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
)

data class ProjectRoute(
    val id: String,
    val name: String,
    val grade: String,
    val secondaryGrade: String,
    val category: ClimbingCategory,
    val discipline: Discipline,
    val region: String,
    val sector: String,
    val attempts: Int,
    val targetProgress: Float,
    val cruxNote: String,
    val statusNote: String,
)

data class SkillItem(
    val id: String,
    val levelRange: String,
    val categoryLabel: String,
    val title: String,
    val biomechanicsDetail: String,
    val drillHint: String,
    val mastered: Boolean,
)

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
