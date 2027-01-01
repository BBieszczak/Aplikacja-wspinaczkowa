package pl.ur.wspinaczka.ui.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.ui.AppTab
import pl.ur.wspinaczka.ui.ClimbingApp
import pl.ur.wspinaczka.ui.components.QuickLogSheetContent
import pl.ur.wspinaczka.ui.screens.SafetyDisclaimerDialog
import pl.ur.wspinaczka.ui.theme.WspinaczkaTheme

private const val PHONE_SPEC = "spec:width=412dp,height=915dp,dpi=420"

@Preview(name = "Rejestr Dróg (Jasny)", showSystemUi = true, device = PHONE_SPEC)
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

@Preview(name = "Rejestr Dróg (Ciemny)", showSystemUi = true, device = PHONE_SPEC)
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

@Preview(name = "Quick-Log Bottom Sheet", showBackground = true, device = PHONE_SPEC)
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

@Preview(name = "Lista Projektów", showSystemUi = true, device = PHONE_SPEC)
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

@Preview(name = "Baza Umiejętności", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SkillsScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialTab = AppTab.SKILLS,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}

@Preview(name = "Zastrzeżenie PZA/UIAA", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun SafetyDisclaimerDialogPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        Box(modifier = Modifier.fillMaxSize()) {
            ClimbingApp(
                isDarkTheme = false,
                onToggleTheme = {},
                initialTab = AppTab.SKILLS,
                cragsOverride = SampleData.fallbackCrags,
            )
            SafetyDisclaimerDialog(
                onDismiss = {},
                onAccept = {},
            )
        }
    }
}

@Preview(name = "Konwerter Skali (na żywo)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ConverterScreenPreview() {
    WspinaczkaTheme(darkTheme = false, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = false,
            onToggleTheme = {},
            initialTab = AppTab.CONVERTER,
            cragsOverride = SampleData.fallbackCrags,
        )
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

@Preview(name = "Profil i Predykcja (Bouldering)", showSystemUi = true, device = PHONE_SPEC)
@Composable
fun ProfilePredictionBoulderPreview() {
    WspinaczkaTheme(darkTheme = true, dynamicColor = false) {
        ClimbingApp(
            isDarkTheme = true,
            onToggleTheme = {},
            initialProfileOpen = true,
            initialProfileCategory = ClimbingCategory.BOULDER,
            cragsOverride = SampleData.fallbackCrags,
        )
    }
}
