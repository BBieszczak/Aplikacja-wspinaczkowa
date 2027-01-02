package pl.ur.wspinaczka.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PL }

@Composable
@ReadOnlyComposable
fun isEnglish(): Boolean = LocalAppLanguage.current == AppLanguage.EN

@Composable
@ReadOnlyComposable
fun tr(pl: String, en: String): String = if (isEnglish()) en else pl

enum class AppLanguage(val code: String, val nativeLabel: String) {
    PL("pl", "Polski"),
    EN("en", "English"),
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            SYSTEM -> "Systemowy"
            LIGHT -> "Jasny"
            DARK -> "Ciemny"
        }
        AppLanguage.EN -> when (this) {
            SYSTEM -> "System"
            LIGHT -> "Light"
            DARK -> "Dark"
        }
    }
}

enum class PrimaryFocus {
    BOTH,
    ROPE,
    BOULDER;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            BOTH -> "Obie"
            ROPE -> "Lina"
            BOULDER -> "Bouldering"
        }
        AppLanguage.EN -> when (this) {
            BOTH -> "Both"
            ROPE -> "Rope"
            BOULDER -> "Boulder"
        }
    }

    fun description(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            BOTH -> "Wspinam się z liną i na boulderach"
            ROPE -> "Głównie prowadzenie, wędka lub góry"
            BOULDER -> "Głównie buldery na panelu lub w skałach"
        }
        AppLanguage.EN -> when (this) {
            BOTH -> "I climb both ropes and boulders"
            ROPE -> "Mostly lead, top-rope or alpine"
            BOULDER -> "Mostly indoor or outdoor bouldering"
        }
    }
}

enum class ClimberLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED,
    EXPERT;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            BEGINNER -> "Początkujący"
            INTERMEDIATE -> "Średniozaawansowany"
            ADVANCED -> "Zaawansowany"
            EXPERT -> "Ekspert"
        }
        AppLanguage.EN -> when (this) {
            BEGINNER -> "Beginner"
            INTERMEDIATE -> "Intermediate"
            ADVANCED -> "Advanced"
            EXPERT -> "Expert"
        }
    }

    fun hint(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            BEGINNER -> "Pierwsze drogi i nauka podstaw"
            INTERMEDIATE -> "Regularne sesje, buduję bazę"
            ADVANCED -> "Świadome projektowanie i praca nad techniką"
            EXPERT -> "Trudne projekty i optymalizacja formy"
        }
        AppLanguage.EN -> when (this) {
            BEGINNER -> "First climbs and learning basics"
            INTERMEDIATE -> "Consistent sessions, building a base"
            ADVANCED -> "Intentional projecting and technique work"
            EXPERT -> "Hard projects and peak optimization"
        }
    }

    fun suggestedRopeGrade(scale: GradeScale): String = when (scale) {
        GradeScale.FRENCH -> when (this) {
            BEGINNER -> "5c"
            INTERMEDIATE -> "6b+"
            ADVANCED -> "7b"
            EXPERT -> "8a"
        }
        else -> when (this) {
            BEGINNER -> "V+"
            INTERMEDIATE -> "VI.1+"
            ADVANCED -> "VI.4"
            EXPERT -> "VI.6"
        }
    }

    fun suggestedBoulderGrade(scale: GradeScale): String = when (scale) {
        GradeScale.V_SCALE -> when (this) {
            BEGINNER -> "V1"
            INTERMEDIATE -> "V4"
            ADVANCED -> "V6"
            EXPERT -> "V9"
        }
        else -> when (this) {
            BEGINNER -> "5+"
            INTERMEDIATE -> "6B"
            ADVANCED -> "7A"
            EXPERT -> "7C"
        }
    }
}

enum class MeasurementUnit {
    METRIC,
    IMPERIAL;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.PL -> when (this) {
            METRIC -> "Metryczne (m, °C)"
            IMPERIAL -> "Imperialne (ft, °F)"
        }
        AppLanguage.EN -> when (this) {
            METRIC -> "Metric (m, °C)"
            IMPERIAL -> "Imperial (ft, °F)"
        }
    }

    fun shortLabel(): String = when (this) {
        METRIC -> "m / °C"
        IMPERIAL -> "ft / °F"
    }
}

@Immutable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val authSkippedOffline: Boolean = false,
    val lastSignedInUid: String = "",
    val displayName: String = "",
    val homeRegion: String = "",
    val language: AppLanguage = AppLanguage.PL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val preferredRopeScale: GradeScale = GradeScale.KURTYKA,
    val preferredBoulderScale: GradeScale = GradeScale.FONT,
    val primaryFocus: PrimaryFocus = PrimaryFocus.BOTH,
    val climberLevel: ClimberLevel = ClimberLevel.INTERMEDIATE,
    val measurementUnit: MeasurementUnit = MeasurementUnit.METRIC,
    val showBeginnerStyleHints: Boolean = true,
    val seasonGoalRopeCount: Int = 50,
    val seasonGoalRopeCompleted: Int = 0,
    val seasonGoalRopeGrade: String = "VI.4",
    val seasonGoalBoulderCount: Int = 80,
    val seasonGoalBoulderCompleted: Int = 0,
    val seasonGoalBoulderGrade: String = "7A",
) {
    val effectiveDisplayName: String
        get() = displayName.trim().ifEmpty {
            if (language == AppLanguage.EN) "Climber" else "Wspinacz"
        }

    val effectiveHomeRegion: String
        get() = homeRegion.trim().ifEmpty {
            if (language == AppLanguage.EN) "Add your home crag or gym in Settings"
            else "Ustaw swój główny rejon lub ściankę w Ustawieniach"
        }

    val initials: String
        get() {
            val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> if (language == AppLanguage.EN) "CL" else "WS"
                parts.size == 1 -> parts.first().take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }

    val defaultCategory: ClimbingCategory
        get() = if (primaryFocus == PrimaryFocus.BOULDER) ClimbingCategory.BOULDER else ClimbingCategory.ROPE

    val preferredDefaultScale: GradeScale
        get() = if (primaryFocus == PrimaryFocus.BOULDER) preferredBoulderScale else preferredRopeScale

    val defaultConverterGrade: String
        get() = when (preferredDefaultScale) {
            GradeScale.KURTYKA -> "VI.3"
            GradeScale.FRENCH -> "7a"
            GradeScale.FONT -> "6C"
            GradeScale.V_SCALE -> "V5"
        }
}

object UserPreferencesStore {
    private const val PREFS_NAME = "wspinaczka_user_prefs"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_AUTH_SKIPPED_OFFLINE = "auth_skipped_offline"
    private const val KEY_LAST_SIGNED_IN_UID = "last_signed_in_uid"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_HOME_REGION = "home_region"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ROPE_SCALE = "rope_scale"
    private const val KEY_BOULDER_SCALE = "boulder_scale"
    private const val KEY_PRIMARY_FOCUS = "primary_focus"
    private const val KEY_CLIMBER_LEVEL = "climber_level"
    private const val KEY_UNIT = "unit"
    private const val KEY_STYLE_HINTS = "style_hints"
    private const val KEY_GOAL_ROPE_COUNT = "goal_rope_count"
    private const val KEY_GOAL_ROPE_COMPLETED = "goal_rope_completed"
    private const val KEY_GOAL_ROPE_GRADE = "goal_rope_grade"
    private const val KEY_GOAL_BOULDER_COUNT = "goal_boulder_count"
    private const val KEY_GOAL_BOULDER_COMPLETED = "goal_boulder_completed"
    private const val KEY_GOAL_BOULDER_GRADE = "goal_boulder_grade"

    fun load(context: Context): UserPreferences {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ropeScale = sp.getString(KEY_ROPE_SCALE, GradeScale.KURTYKA.name)
            ?.let { runCatching { GradeScale.valueOf(it) }.getOrNull() }
            ?.takeIf { it == GradeScale.KURTYKA || it == GradeScale.FRENCH }
            ?: GradeScale.KURTYKA
        val boulderScale = sp.getString(KEY_BOULDER_SCALE, GradeScale.FONT.name)
            ?.let { runCatching { GradeScale.valueOf(it) }.getOrNull() }
            ?.takeIf { it == GradeScale.FONT || it == GradeScale.V_SCALE }
            ?: GradeScale.FONT

        return UserPreferences(
            onboardingCompleted = sp.getBoolean(KEY_ONBOARDING_DONE, false),
            authSkippedOffline = sp.getBoolean(KEY_AUTH_SKIPPED_OFFLINE, false),
            lastSignedInUid = sp.getString(KEY_LAST_SIGNED_IN_UID, "") ?: "",
            displayName = sp.getString(KEY_DISPLAY_NAME, "") ?: "",
            homeRegion = sp.getString(KEY_HOME_REGION, "") ?: "",
            language = sp.getString(KEY_LANGUAGE, AppLanguage.PL.name)
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.PL,
            themeMode = sp.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            preferredRopeScale = ropeScale,
            preferredBoulderScale = boulderScale,
            primaryFocus = sp.getString(KEY_PRIMARY_FOCUS, PrimaryFocus.BOTH.name)
                ?.let { runCatching { PrimaryFocus.valueOf(it) }.getOrNull() } ?: PrimaryFocus.BOTH,
            climberLevel = sp.getString(KEY_CLIMBER_LEVEL, ClimberLevel.INTERMEDIATE.name)
                ?.let { runCatching { ClimberLevel.valueOf(it) }.getOrNull() } ?: ClimberLevel.INTERMEDIATE,
            measurementUnit = sp.getString(KEY_UNIT, MeasurementUnit.METRIC.name)
                ?.let { runCatching { MeasurementUnit.valueOf(it) }.getOrNull() } ?: MeasurementUnit.METRIC,
            showBeginnerStyleHints = sp.getBoolean(KEY_STYLE_HINTS, true),
            seasonGoalRopeCount = sp.getInt(KEY_GOAL_ROPE_COUNT, 50).coerceAtLeast(5),
            seasonGoalRopeCompleted = sp.getInt(KEY_GOAL_ROPE_COMPLETED, 0).coerceAtLeast(0),
            seasonGoalRopeGrade = sp.getString(KEY_GOAL_ROPE_GRADE, "VI.4") ?: "VI.4",
            seasonGoalBoulderCount = sp.getInt(KEY_GOAL_BOULDER_COUNT, 80).coerceAtLeast(5),
            seasonGoalBoulderCompleted = sp.getInt(KEY_GOAL_BOULDER_COMPLETED, 0).coerceAtLeast(0),
            seasonGoalBoulderGrade = sp.getString(KEY_GOAL_BOULDER_GRADE, "7A") ?: "7A",
        )
    }

    fun save(context: Context, prefs: UserPreferences) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sp.edit()
            .putBoolean(KEY_ONBOARDING_DONE, prefs.onboardingCompleted)
            .putBoolean(KEY_AUTH_SKIPPED_OFFLINE, prefs.authSkippedOffline)
            .putString(KEY_LAST_SIGNED_IN_UID, prefs.lastSignedInUid)
            .putString(KEY_DISPLAY_NAME, prefs.displayName)
            .putString(KEY_HOME_REGION, prefs.homeRegion)
            .putString(KEY_LANGUAGE, prefs.language.name)
            .putString(KEY_THEME_MODE, prefs.themeMode.name)
            .putString(KEY_ROPE_SCALE, prefs.preferredRopeScale.name)
            .putString(KEY_BOULDER_SCALE, prefs.preferredBoulderScale.name)
            .putString(KEY_PRIMARY_FOCUS, prefs.primaryFocus.name)
            .putString(KEY_CLIMBER_LEVEL, prefs.climberLevel.name)
            .putString(KEY_UNIT, prefs.measurementUnit.name)
            .putBoolean(KEY_STYLE_HINTS, prefs.showBeginnerStyleHints)
            .putInt(KEY_GOAL_ROPE_COUNT, prefs.seasonGoalRopeCount)
            .putInt(KEY_GOAL_ROPE_COMPLETED, prefs.seasonGoalRopeCompleted)
            .putString(KEY_GOAL_ROPE_GRADE, prefs.seasonGoalRopeGrade)
            .putInt(KEY_GOAL_BOULDER_COUNT, prefs.seasonGoalBoulderCount)
            .putInt(KEY_GOAL_BOULDER_COMPLETED, prefs.seasonGoalBoulderCompleted)
            .putString(KEY_GOAL_BOULDER_GRADE, prefs.seasonGoalBoulderGrade)
            .apply()
    }

    fun reset(context: Context): UserPreferences {
        val defaults = UserPreferences(onboardingCompleted = true)
        save(context, defaults)
        return defaults
    }
}

@Immutable
data class LocalizedChromeStrings(
    val routesTab: String,
    val routesTitle: String,
    val projectsTab: String,
    val projectsTitle: String,
    val skillsTab: String,
    val skillsTitle: String,
    val converterTab: String,
    val converterTitle: String,
    val profileTitle: String,
    val settingsTitle: String,
    val quickLogFab: String,
    val newProjectFab: String,
    val backContentDesc: String,
    val settingsContentDesc: String,
    val themeContentDesc: String,
)

fun chromeStringsFor(language: AppLanguage): LocalizedChromeStrings = when (language) {
    AppLanguage.PL -> LocalizedChromeStrings(
        routesTab = "Drogi",
        routesTitle = "Rejestr Dróg",
        projectsTab = "Projekty",
        projectsTitle = "Lista Projektów",
        skillsTab = "Umiejętności",
        skillsTitle = "Baza Umiejętności",
        converterTab = "Konwerter",
        converterTitle = "Konwerter Skali",
        profileTitle = "Profil i Predykcja",
        settingsTitle = "Ustawienia",
        quickLogFab = "Quick-Log",
        newProjectFab = "Nowy projekt",
        backContentDesc = "Wróć",
        settingsContentDesc = "Ustawienia",
        themeContentDesc = "Przełącz motyw",
    )
    AppLanguage.EN -> LocalizedChromeStrings(
        routesTab = "Routes",
        routesTitle = "Routes Log",
        projectsTab = "Projects",
        projectsTitle = "Projects",
        skillsTab = "Skills",
        skillsTitle = "Skills Base",
        converterTab = "Converter",
        converterTitle = "Grade Converter",
        profileTitle = "Profile & Forecast",
        settingsTitle = "Settings",
        quickLogFab = "Quick-Log",
        newProjectFab = "New project",
        backContentDesc = "Back",
        settingsContentDesc = "Settings",
        themeContentDesc = "Toggle theme",
    )
}
