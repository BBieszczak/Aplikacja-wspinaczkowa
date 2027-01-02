package pl.ur.wspinaczka

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.ur.wspinaczka.data.AnalyticsCalculator
import pl.ur.wspinaczka.data.AppBackupPayload
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimberLevel
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CloudAccountRepository
import pl.ur.wspinaczka.data.CloudUser
import pl.ur.wspinaczka.data.DateFormatter
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.MeasurementUnit
import pl.ur.wspinaczka.data.PrimaryFocus
import pl.ur.wspinaczka.data.RouteDateFilter
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.data.SampleDataEn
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

    @Test
    fun analyticsCalculator_updatesTotalsWhenNewBouldersLogged() {
        val base = SampleData.boulderAnalytics
        val extra = listOf(
            ClimbEntry(
                id = "test_b1",
                name = "Boulder 6B+",
                gradeDisplay = "6B+",
                secondaryGrade = "V4",
                scale = GradeScale.FONT,
                category = ClimbingCategory.BOULDER,
                discipline = Discipline.BOULDERING,
                style = AscentStyle.FL,
                region = "Statystyki",
                sector = "Szybki wpis",
                attempts = 1,
                dateLabel = "Dzisiaj",
            ),
            ClimbEntry(
                id = "test_b2",
                name = "Boulder 6B+",
                gradeDisplay = "6B+",
                secondaryGrade = "V4",
                scale = GradeScale.FONT,
                category = ClimbingCategory.BOULDER,
                discipline = Discipline.BOULDERING,
                style = AscentStyle.OS,
                region = "Statystyki",
                sector = "Szybki wpis",
                attempts = 1,
                dateLabel = "Dzisiaj",
            ),
        )
        val updated = AnalyticsCalculator.compute(
            category = ClimbingCategory.BOULDER,
            entries = SampleData.initialEntries + extra,
            baseline = base,
        )
        assertEquals(base.totalAscents + 2, updated.totalAscents)
    }

    @Test
    fun dateFormatter_formatsRelativeDatesInPolishAndEnglish() {
        val zone = java.time.ZoneId.of("UTC")
        val now = java.time.LocalDate.of(2027, 1, 10).atStartOfDay(zone).toInstant().toEpochMilli()
        val twoDaysAgo = java.time.LocalDate.of(2027, 1, 8).atStartOfDay(zone).toInstant().toEpochMilli()
        val eightDaysAgo = java.time.LocalDate.of(2027, 1, 2).atStartOfDay(zone).toInstant().toEpochMilli()

        assertEquals("Dzisiaj", DateFormatter.formatRelativeDate(now, "", isEn = false, nowMillis = now, zoneId = zone))
        assertEquals("Today", DateFormatter.formatRelativeDate(now, "", isEn = true, nowMillis = now, zoneId = zone))
        assertEquals("2 dni temu", DateFormatter.formatRelativeDate(twoDaysAgo, "", isEn = false, nowMillis = now, zoneId = zone))
        assertEquals("2 days ago", DateFormatter.formatRelativeDate(twoDaysAgo, "", isEn = true, nowMillis = now, zoneId = zone))
        assertEquals("Tydzień temu", DateFormatter.formatRelativeDate(eightDaysAgo, "", isEn = false, nowMillis = now, zoneId = zone))
        assertEquals("1 week ago", DateFormatter.formatRelativeDate(eightDaysAgo, "", isEn = true, nowMillis = now, zoneId = zone))
        assertTrue(RouteDateFilter.LAST_7_DAYS.matches(twoDaysAgo, nowMillis = now))
        assertTrue(!RouteDateFilter.LAST_7_DAYS.matches(eightDaysAgo, nowMillis = now))
    }

    @Test
    fun analyticsCalculator_computeFromEntries_emptyReturnsZeroState() {
        val ropeEmpty = AnalyticsCalculator.computeFromEntries(
            category = ClimbingCategory.ROPE,
            entries = emptyList(),
            isEn = true,
        )
        assertEquals(0, ropeEmpty.totalAscents)
        assertEquals("—", ropeEmpty.currentLevel)
        assertEquals("—", ropeEmpty.predictedLevel)
        assertTrue(ropeEmpty.trendPoints.isEmpty())
        assertTrue(ropeEmpty.pyramid.isEmpty())
    }

    @Test
    fun analyticsCalculator_computeFromEntries_computesRealPyramidAndTrend() {
        val zone = java.time.ZoneId.of("UTC")
        val day1 = java.time.LocalDate.of(2027, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val day2 = java.time.LocalDate.of(2027, 1, 4).atStartOfDay(zone).toInstant().toEpochMilli()
        val day3 = java.time.LocalDate.of(2027, 1, 8).atStartOfDay(zone).toInstant().toEpochMilli()

        val entries = listOf(
            ClimbEntry(
                id = "b1", name = "B1", gradeDisplay = "6A", secondaryGrade = "V3",
                scale = GradeScale.FONT, category = ClimbingCategory.BOULDER,
                discipline = Discipline.BOULDERING, style = AscentStyle.FL,
                region = "Gym", sector = "Main", attempts = 1, dateLabel = "01.01",
                recordedAtMillis = day1,
            ),
            ClimbEntry(
                id = "b2", name = "B2", gradeDisplay = "6B", secondaryGrade = "V4",
                scale = GradeScale.FONT, category = ClimbingCategory.BOULDER,
                discipline = Discipline.BOULDERING, style = AscentStyle.RP,
                region = "Gym", sector = "Main", attempts = 3, dateLabel = "04.01",
                recordedAtMillis = day2,
            ),
            ClimbEntry(
                id = "b3", name = "B3", gradeDisplay = "6B+", secondaryGrade = "V4",
                scale = GradeScale.FONT, category = ClimbingCategory.BOULDER,
                discipline = Discipline.BOULDERING, style = AscentStyle.OS,
                region = "Gym", sector = "Main", attempts = 1, dateLabel = "08.01",
                recordedAtMillis = day3,
            ),
        )
        val result = AnalyticsCalculator.computeFromEntries(
            category = ClimbingCategory.BOULDER,
            entries = entries,
            isEn = false,
            nowMillis = day3,
        )
        assertEquals(3, result.totalAscents)
        assertEquals("6B+", result.currentLevel)
        assertEquals(3, result.pyramid.size)
        assertEquals(5, result.trendPoints.size) // 3 actual + 2 forecast
        assertEquals(3, result.trendPoints.count { !it.isPrediction })
        assertEquals(2, result.trendPoints.count { it.isPrediction })
        assertEquals(67, result.osFlashRatePercent) // 2 of 3 are OS/FL
    }

    @Test
    fun cloudAccountRepository_firestoreDocumentRoundTripMatchesSecurityRulesSchema() {
        val user = CloudUser(
            uid = "uid_abc_123",
            email = "climber@example.com",
            displayName = "Bartek",
            providerId = "google.com",
        )
        val payload = AppBackupPayload(
            preferences = UserPreferences(
                onboardingCompleted = true,
                displayName = "Bartek",
                seasonGoalRopeCompleted = 4,
                seasonGoalBoulderCompleted = 2,
            ),
            entries = SampleData.initialEntries,
            projects = SampleData.initialProjects,
            customCrags = emptyList(),
            masteredSkillIds = setOf("s1", "s2"),
            warmupDoneIds = setOf("w1"),
        )
        val docMap = CloudAccountRepository.buildFirestoreDocumentMap(
            user = user,
            payload = payload,
            nowMillis = 1_800_000_000_000L,
        )

        val allowedKeys = setOf(
            "uid", "email", "displayName", "version",
            "updatedAtMillis", "entriesCount", "projectsCount", "payloadJson",
        )
        assertEquals(allowedKeys, docMap.keys)
        assertEquals("uid_abc_123", docMap["uid"])
        assertEquals(SampleData.initialEntries.size, docMap["entriesCount"])
        assertEquals(SampleData.initialProjects.size, docMap["projectsCount"])

        val restored = CloudAccountRepository.parseFirestoreDocumentMap(docMap).getOrThrow()
        assertEquals("uid_abc_123", restored.uid)
        assertEquals(1_800_000_000_000L, restored.updatedAtMillis)
        assertEquals(SampleData.initialEntries.size, restored.payload.entries.size)
        assertEquals(SampleData.initialProjects.size, restored.payload.projects.size)
        assertEquals(4, restored.payload.preferences.seasonGoalRopeCompleted)
        assertEquals(setOf("s1", "s2"), restored.payload.masteredSkillIds)
    }

    @Test
    fun englishTranslations_coverAllSkillsGuidesAndConverterBands() {
        assertEquals(16, SampleData.initialSkills.size)
        SampleData.initialSkills.forEach { plSkill ->
            val enSkill = SampleDataEn.localizeSkill(plSkill, isEn = true)
            assertTrue("Skill ${plSkill.id} title not translated", enSkill.title != plSkill.title)
            assertTrue("Skill ${plSkill.id} biomechanics empty", enSkill.biomechanicsDetail.isNotBlank())
            assertTrue("Skill ${plSkill.id} steps missing", enSkill.stepByStepExecution.isNotEmpty())
            assertTrue("Skill ${plSkill.id} drills missing", enSkill.trainingDrills.isNotEmpty())
        }

        assertEquals(2, SampleData.safetyTopics.size)
        SampleData.safetyTopics.forEach { plTopic ->
            val enTopic = SampleDataEn.localizeSafetyTopic(plTopic, isEn = true)
            assertTrue("Topic ${plTopic.id} title not translated", enTopic.title != plTopic.title)
            assertEquals(plTopic.guides.size, enTopic.guides.size)
            enTopic.guides.forEachIndexed { idx, enGuide ->
                assertTrue("Guide ${enGuide.id} not translated", enGuide.title != plTopic.guides[idx].title)
                assertTrue("Guide ${enGuide.id} steps empty", enGuide.steps.isNotEmpty())
                assertTrue("Guide ${enGuide.id} checklist empty", enGuide.verificationChecklist.isNotEmpty())
            }
        }

        val plConv = ScaleConverter.convert(GradeScale.FRENCH, "7a", isEn = false)
        val enConv = ScaleConverter.convert(GradeScale.FRENCH, "7a", isEn = true)
        assertTrue("Converter title not translated", enConv.tierTitle != plConv.tierTitle)
        assertTrue("Converter note not translated", enConv.note != plConv.note)
    }
}
