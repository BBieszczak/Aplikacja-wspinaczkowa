package pl.ur.wspinaczka.ui.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CloudSyncPhase
import pl.ur.wspinaczka.data.CloudSyncStatus
import pl.ur.wspinaczka.data.CloudUser
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.LocalAppLanguage
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.UserPreferences
import pl.ur.wspinaczka.ui.AppTab
import pl.ur.wspinaczka.ui.ClimbingApp
import pl.ur.wspinaczka.ui.components.LocationPickerSheetContent
import pl.ur.wspinaczka.ui.components.QuickLogSheetContent
import pl.ur.wspinaczka.ui.screens.ConverterScreen
import pl.ur.wspinaczka.ui.screens.ProjectDetailSheetContent
import pl.ur.wspinaczka.ui.screens.RouteDetailSheetContent
import pl.ur.wspinaczka.ui.screens.RouteSortOrder
import pl.ur.wspinaczka.ui.screens.RoutesFilterSheetContent
import pl.ur.wspinaczka.ui.screens.SafetyGuidesSheetContent
import pl.ur.wspinaczka.ui.screens.ScaleDetailsSheetContent
import pl.ur.wspinaczka.ui.screens.SkillDetailSheetContent
import pl.ur.wspinaczka.ui.theme.WspinaczkaTheme

private const val PHONE_SPEC = "spec:width=412dp,height=915dp,dpi=420"

@Preview(name = "Rejestr Dróg · Apple Light", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun RoutesLogLightPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialTab = AppTab.ROUTES,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Rejestr Dróg · Apple Dark", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun RoutesLogDarkPreview() {
    WspinaczkaTheme(darkTheme = true, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = true,
            onToggleTheme = {},
            initialTab = AppTab.ROUTES,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Filtry i Regiony Dróg", showBackground = true, device = PHONE_SPEC)
@Composable
fun RoutesFilterSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                RoutesFilterSheetContent(
                    selectedDiscipline = null,
                    onSelectDiscipline = {},
                    selectedStyle = null,
                    onSelectStyle = {},
                    regions = SampleData.fallbackCrags.map { it.region }.distinct(),
                    selectedRegion = null,
                    onSelectRegion = {},
                    sortOrder = RouteSortOrder.RECENT,
                    onSelectSortOrder = {},
                    onOpenAddLocation = {},
                    onOpenStyleGuide = {},
                    onClearAll = {},
                    onApply = {},
                )
            }
        }
    }
}

@Preview(name = "Szczegóły Przejścia", showBackground = true, device = PHONE_SPEC)
@Composable
fun RouteDetailSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                RouteDetailSheetContent(
                    entry = SampleData.initialEntries.first(),
                    onDismiss = {},
                    onSaveDetails = {},
                    onDelete = {},
                )
            }
        }
    }
}

@Preview(name = "Quick-Log + Dodaj Lokalizację", showBackground = true, device = PHONE_SPEC)
@Composable
fun QuickLogSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                QuickLogSheetContent(
                    crags = SampleData.fallbackCrags,
                    onDismiss = {},
                    onSave = {},
                )
            }
        }
    }
}

@Preview(name = "Lista Projektów (wpinki/ruchy)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ProjectsScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialTab = AppTab.PROJECTS,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Regulacja Wpinek i Ruchów", showBackground = true, device = PHONE_SPEC)
@Composable
fun ProjectDetailSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                ProjectDetailSheetContent(
                    project = SampleData.initialProjects.first(),
                    onDismiss = {},
                    onSaveProject = {},
                    onMarkCompleted = {},
                )
            }
        }
    }
}

@Preview(name = "Baza Umiejętności + Poradniki", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SkillsScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialTab = AppTab.SKILLS,
            initialPreferredSkillScale = GradeScale.FRENCH,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Poradnik Węzłów PZA/UIAA", showBackground = true, device = PHONE_SPEC)
@Composable
fun SafetyKnotsGuidePreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                SafetyGuidesSheetContent(
                    topic = SampleData.safetyTopics.first(),
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(name = "Poradnik Asekuracji PZA/UIAA", showBackground = true, device = PHONE_SPEC)
@Composable
fun SafetyBelayGuidePreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                SafetyGuidesSheetContent(
                    topic = SampleData.safetyTopics[1],
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(name = "Przewodnik Umiejętności", showBackground = true, device = PHONE_SPEC)
@Composable
fun SkillDetailSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                SkillDetailSheetContent(
                    skill = SampleData.initialSkills[7],
                    preferredScale = GradeScale.FRENCH,
                    onToggleMastered = {},
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(name = "Konwerter Skali", showBackground = true, device = PHONE_SPEC)
@Composable
fun ConverterScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            ConverterScreen(
                initialScale = GradeScale.FRENCH,
                initialGrade = "9c",
            )
        }
    }
}

@Preview(name = "Szczegóły Skali i Stopnia", showBackground = true, device = PHONE_SPEC)
@Composable
fun ScaleDetailsSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                ScaleDetailsSheetContent(
                    conversion = ScaleConverter.convert(GradeScale.FRENCH, "7a"),
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(name = "Profil i Predykcja (Lina)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ProfilePredictionRopePreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialProfileOpen = true,
            initialProfileCategory = ClimbingCategory.ROPE,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Profil i Predykcja · Apple Dark", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ProfilePredictionDarkPreview() {
    WspinaczkaTheme(darkTheme = true, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = true,
            onToggleTheme = {},
            initialProfileOpen = true,
            initialProfileCategory = ClimbingCategory.ROPE,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Onboarding · Krok 1 (Light)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun OnboardingStep1Preview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(onboardingCompleted = false),
            initialShowOnboarding = true,
            initialOnboardingStep = 0,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Onboarding · Krok 2 (Skale)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun OnboardingStep2Preview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(onboardingCompleted = false),
            initialShowOnboarding = true,
            initialOnboardingStep = 1,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Onboarding · Krok 3 (Dark)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun OnboardingStep3DarkPreview() {
    WspinaczkaTheme(darkTheme = true, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = true,
            onToggleTheme = {},
            userPreferences = UserPreferences(onboardingCompleted = false),
            initialShowOnboarding = true,
            initialOnboardingStep = 2,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Ustawienia · Apple Light", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SettingsScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                displayName = "Bartosz Bieszczak",
                homeRegion = "Jura, Sokoliki, Tatry",
                preferredRopeScale = GradeScale.KURTYKA,
                preferredBoulderScale = GradeScale.FONT,
            ),
            initialSettingsOpen = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Routes Log · English", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun RoutesLogEnglishPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                language = AppLanguage.EN,
                displayName = "Alex Taylor",
                preferredRopeScale = GradeScale.FRENCH,
                preferredBoulderScale = GradeScale.V_SCALE,
            ),
            initialTab = AppTab.ROUTES,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Settings · English", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SettingsEnglishPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                language = AppLanguage.EN,
                displayName = "Alex Taylor",
                homeRegion = "Frankenjura, Arco",
                preferredRopeScale = GradeScale.FRENCH,
                preferredBoulderScale = GradeScale.V_SCALE,
            ),
            initialSettingsOpen = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Wybór Lokalizacji (Skalowalny)", showBackground = true, device = PHONE_SPEC)
@Composable
fun LocationPickerSheetPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.padding(top = 24.dp)) {
                LocationPickerSheetContent(
                    crags = SampleData.fallbackCrags,
                    selectedCragId = SampleData.fallbackCrags.firstOrNull()?.id,
                    onSelectCrag = {},
                    onAddNewLocation = {},
                    onDismiss = {},
                )
            }
        }
    }
}

@Preview(name = "Rejestr Dróg · Puste Konto", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun RoutesLogEmptyPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                language = AppLanguage.PL,
                displayName = "Nowy Wspinacz",
                seasonGoalRopeCompleted = 0,
                seasonGoalBoulderCompleted = 0,
            ),
            initialTab = AppTab.ROUTES,
            initialEmptyState = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Profil · Puste Konto (EN)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ProfileEmptyPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                authSkippedOffline = true,
                language = AppLanguage.EN,
                displayName = "Alex Taylor",
                seasonGoalRopeCompleted = 0,
                seasonGoalBoulderCompleted = 0,
            ),
            initialProfileOpen = true,
            initialEmptyState = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Logowanie Chmura · Apple Light", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun AuthScreenLightPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialShowAuth = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Logowanie Chmura · Apple Dark", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun AuthScreenDarkPreview() {
    WspinaczkaTheme(darkTheme = true, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = true,
            onToggleTheme = {},
            initialShowAuth = true,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Ustawienia · Konto Zalogowane", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SettingsSignedInPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                authSkippedOffline = false,
                displayName = "Bartek",
                homeRegion = "Jura Krakowsko-Częstochowska",
            ),
            initialSettingsOpen = true,
            initialCloudUser = CloudUser(
                uid = "demo_uid_123",
                email = "bartek54687@gmail.com",
                displayName = "Bartek",
                providerId = "google.com",
            ),
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Skills & Courses · English", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SkillsEnglishPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                authSkippedOffline = true,
                language = AppLanguage.EN,
                displayName = "Alex Taylor",
                preferredRopeScale = GradeScale.FRENCH,
                preferredBoulderScale = GradeScale.V_SCALE,
            ),
            initialTab = AppTab.SKILLS,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Knots Course · English", showBackground = true, device = PHONE_SPEC)
@Composable
fun SafetyKnotsGuideEnglishPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        CompositionLocalProvider(LocalAppLanguage provides AppLanguage.EN) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(modifier = Modifier.padding(top = 24.dp)) {
                    SafetyGuidesSheetContent(
                        topic = SampleData.safetyTopics.first(),
                        onDismiss = {},
                    )
                }
            }
        }
    }
}

@Preview(name = "Converter · English", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ConverterEnglishPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            userPreferences = UserPreferences(
                onboardingCompleted = true,
                authSkippedOffline = true,
                language = AppLanguage.EN,
                displayName = "Alex Taylor",
                preferredRopeScale = GradeScale.FRENCH,
                preferredBoulderScale = GradeScale.V_SCALE,
            ),
            initialTab = AppTab.CONVERTER,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}
