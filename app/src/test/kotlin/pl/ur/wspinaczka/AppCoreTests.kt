package pl.ur.wspinaczka

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.ClimberLevel
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.MeasurementUnit
import pl.ur.wspinaczka.data.PrimaryFocus
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.UnitConverter
import pl.ur.wspinaczka.data.UserPreferences

class AppCoreTests {

    @Test
    fun unitConverter_metricStaysUnchanged() {
        val raw = "18 m · 7 wpinek · 12°C"
        assertEquals(raw, UnitConverter.formatMeasurementsInText(raw, MeasurementUnit.METRIC))
    }

    @Test
    fun unitConverter_convertsMetersAndCelsiusToImperial() {
        assertEquals(59, UnitConverter.metersToFeet(18.0))
        assertEquals(54, UnitConverter.celsiusToFahrenheit(12.0))
        val converted = UnitConverter.formatMeasurementsInText(
            "18 m · 7 wpinek, 12°C",
            MeasurementUnit.IMPERIAL,
        )
        assertEquals("59 ft · 7 wpinek, 54°F", converted)
    }

    @Test
    fun unitConverter_handlesDecimalCommaAndNegativeTemp() {
        val converted = UnitConverter.formatMeasurementsInText("22,5 m · -2°C", MeasurementUnit.IMPERIAL)
        assertEquals("74 ft · 28°F", converted)
    }

    @Test
    fun scaleConverter_supportsHighFrenchGradesUpTo10a() {
        val frenchGrades = ScaleConverter.gradesFor(GradeScale.FRENCH)
        assertTrue(frenchGrades.contains("9c"))
        assertTrue(frenchGrades.contains("9c+"))
        assertTrue(frenchGrades.contains("10a"))
    }

    @Test
    fun scaleConverter_converts9cToExpectedFontAndVScale() {
        val result = ScaleConverter.convert(GradeScale.FRENCH, "9c")
        val fontRange = result.rangesByScale[GradeScale.FONT] ?: ""
        val vRange = result.rangesByScale[GradeScale.V_SCALE] ?: ""
        assertTrue("Expected 9A in Font range '$fontRange'", fontRange.contains("9A"))
        assertTrue("Expected V17 in V-Scale range '$vRange'", vRange.contains("V17"))
    }

    @Test
    fun userPreferences_generatesInitialsAndScaleDefaults() {
        val prefs = UserPreferences(
            onboardingCompleted = true,
            displayName = "Alex Taylor",
            language = AppLanguage.EN,
            preferredRopeScale = GradeScale.FRENCH,
            preferredBoulderScale = GradeScale.V_SCALE,
            primaryFocus = PrimaryFocus.BOULDER,
            climberLevel = ClimberLevel.ADVANCED,
        )
        assertEquals("AT", prefs.initials)
        assertEquals(GradeScale.V_SCALE, prefs.preferredDefaultScale)
        assertEquals("V6", prefs.climberLevel.suggestedBoulderGrade(GradeScale.V_SCALE))
    }

    @Test
    fun userPreferences_emptyNameFallsBackByLanguage() {
        val pl = UserPreferences(displayName = "", language = AppLanguage.PL)
        val en = UserPreferences(displayName = "   ", language = AppLanguage.EN)
        assertEquals("WS", pl.initials)
        assertEquals("CL", en.initials)
        assertEquals("Wspinacz", pl.effectiveDisplayName)
        assertEquals("Climber", en.effectiveDisplayName)
    }
}
