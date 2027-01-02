package pl.ur.wspinaczka.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pełna kopia zapasowa danych aplikacji w formacie JSON (preferencje, drogi, projekty, własne lokalizacje, umiejętności).
 * Nie wymaga dodatkowych bibliotek — korzysta z wbudowanego w Androida org.json.
 */
data class AppBackupPayload(
    val version: Int = BACKUP_VERSION,
    val preferences: UserPreferences,
    val entries: List<ClimbEntry>,
    val projects: List<ProjectRoute>,
    val customCrags: List<CragRegion>,
    val masteredSkillIds: Set<String>,
    val warmupDoneIds: Set<String>,
) {
    companion object {
        const val BACKUP_VERSION = 1
    }
}

object AppBackupCodec {
    fun encodeToJson(payload: AppBackupPayload): String {
        val root = JSONObject()
        root.put("version", payload.version)
        root.put("preferences", encodePreferences(payload.preferences))
        root.put("entries", JSONArray().apply {
            payload.entries.forEach { put(encodeEntry(it)) }
        })
        root.put("projects", JSONArray().apply {
            payload.projects.forEach { put(encodeProject(it)) }
        })
        root.put("customCrags", JSONArray().apply {
            payload.customCrags.forEach { put(encodeCrag(it)) }
        })
        root.put("masteredSkillIds", JSONArray().apply {
            payload.masteredSkillIds.sorted().forEach { put(it) }
        })
        root.put("warmupDoneIds", JSONArray().apply {
            payload.warmupDoneIds.sorted().forEach { put(it) }
        })
        return root.toString(2)
    }

    fun decodeFromJson(jsonText: String): Result<AppBackupPayload> = runCatching {
        val root = JSONObject(jsonText)
        val version = root.optInt("version", AppBackupPayload.BACKUP_VERSION)
        val prefs = root.optJSONObject("preferences")?.let(::decodePreferences)
            ?: UserPreferences(onboardingCompleted = true)
        val entries = root.optJSONArray("entries")?.let { arr ->
            List(arr.length()) { i -> decodeEntry(arr.getJSONObject(i)) }
        } ?: emptyList()
        val projects = root.optJSONArray("projects")?.let { arr ->
            List(arr.length()) { i -> decodeProject(arr.getJSONObject(i)) }
        } ?: emptyList()
        val customCrags = root.optJSONArray("customCrags")?.let { arr ->
            List(arr.length()) { i -> decodeCrag(arr.getJSONObject(i)) }
        } ?: emptyList()
        val masteredSkills = root.optJSONArray("masteredSkillIds")?.let { arr ->
            (0 until arr.length()).mapTo(mutableSetOf()) { arr.getString(it) }
        } ?: emptySet()
        val warmupDone = root.optJSONArray("warmupDoneIds")?.let { arr ->
            (0 until arr.length()).mapTo(mutableSetOf()) { arr.getString(it) }
        } ?: emptySet()

        AppBackupPayload(
            version = version,
            preferences = prefs,
            entries = entries,
            projects = projects,
            customCrags = customCrags,
            masteredSkillIds = masteredSkills,
            warmupDoneIds = warmupDone,
        )
    }

    fun writeToUri(context: Context, uri: Uri, payload: AppBackupPayload): Result<Unit> = runCatching {
        val json = encodeToJson(payload)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open output stream for backup file")
    }

    fun readFromUri(context: Context, uri: Uri): Result<AppBackupPayload> = runCatching {
        val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
            it.readText()
        } ?: error("Cannot open input stream for backup file")
        decodeFromJson(json).getOrThrow()
    }

    private fun encodePreferences(p: UserPreferences) = JSONObject().apply {
        put("onboardingCompleted", p.onboardingCompleted)
        put("displayName", p.displayName)
        put("homeRegion", p.homeRegion)
        put("language", p.language.name)
        put("themeMode", p.themeMode.name)
        put("preferredRopeScale", p.preferredRopeScale.name)
        put("preferredBoulderScale", p.preferredBoulderScale.name)
        put("primaryFocus", p.primaryFocus.name)
        put("climberLevel", p.climberLevel.name)
        put("measurementUnit", p.measurementUnit.name)
        put("showBeginnerStyleHints", p.showBeginnerStyleHints)
        put("seasonGoalRopeCount", p.seasonGoalRopeCount)
        put("seasonGoalRopeCompleted", p.seasonGoalRopeCompleted)
        put("seasonGoalRopeGrade", p.seasonGoalRopeGrade)
        put("seasonGoalBoulderCount", p.seasonGoalBoulderCount)
        put("seasonGoalBoulderCompleted", p.seasonGoalBoulderCompleted)
        put("seasonGoalBoulderGrade", p.seasonGoalBoulderGrade)
    }

    private fun decodePreferences(o: JSONObject) = UserPreferences(
        onboardingCompleted = o.optBoolean("onboardingCompleted", true),
        displayName = o.optString("displayName", ""),
        homeRegion = o.optString("homeRegion", ""),
        language = enumOrDefault(o.optString("language"), AppLanguage.PL),
        themeMode = enumOrDefault(o.optString("themeMode"), ThemeMode.SYSTEM),
        preferredRopeScale = enumOrDefault(o.optString("preferredRopeScale"), GradeScale.KURTYKA),
        preferredBoulderScale = enumOrDefault(o.optString("preferredBoulderScale"), GradeScale.FONT),
        primaryFocus = enumOrDefault(o.optString("primaryFocus"), PrimaryFocus.BOTH),
        climberLevel = enumOrDefault(o.optString("climberLevel"), ClimberLevel.INTERMEDIATE),
        measurementUnit = enumOrDefault(o.optString("measurementUnit"), MeasurementUnit.METRIC),
        showBeginnerStyleHints = o.optBoolean("showBeginnerStyleHints", true),
        seasonGoalRopeCount = o.optInt("seasonGoalRopeCount", 50).coerceAtLeast(5),
        seasonGoalRopeCompleted = o.optInt("seasonGoalRopeCompleted", 0).coerceAtLeast(0),
        seasonGoalRopeGrade = o.optString("seasonGoalRopeGrade", "VI.4"),
        seasonGoalBoulderCount = o.optInt("seasonGoalBoulderCount", 80).coerceAtLeast(5),
        seasonGoalBoulderCompleted = o.optInt("seasonGoalBoulderCompleted", 0).coerceAtLeast(0),
        seasonGoalBoulderGrade = o.optString("seasonGoalBoulderGrade", "7A"),
    )

    private fun encodeEntry(e: ClimbEntry) = JSONObject().apply {
        put("id", e.id)
        put("name", e.name)
        put("gradeDisplay", e.gradeDisplay)
        put("secondaryGrade", e.secondaryGrade)
        put("scale", e.scale.name)
        put("category", e.category.name)
        put("discipline", e.discipline.name)
        put("style", e.style.name)
        put("region", e.region)
        put("sector", e.sector)
        put("attempts", e.attempts)
        put("dateLabel", e.dateLabel)
        put("recordedAtMillis", e.recordedAtMillis)
        put("gpsTagged", e.gpsTagged)
        put("formation", e.formation)
        put("lengthOrMoves", e.lengthOrMoves)
        put("conditions", e.conditions)
        put("perceivedFeel", e.perceivedFeel)
        put("betaNotes", e.betaNotes)
        put("coordinatesLabel", e.coordinatesLabel)
    }

    private fun decodeEntry(o: JSONObject) = ClimbEntry(
        id = o.getString("id"),
        name = o.getString("name"),
        gradeDisplay = o.getString("gradeDisplay"),
        secondaryGrade = o.optString("secondaryGrade", ""),
        scale = enumOrDefault(o.optString("scale"), GradeScale.KURTYKA),
        category = enumOrDefault(o.optString("category"), ClimbingCategory.ROPE),
        discipline = enumOrDefault(o.optString("discipline"), Discipline.ROPE_OUTDOOR),
        style = enumOrDefault(o.optString("style"), AscentStyle.RP),
        region = o.optString("region", ""),
        sector = o.optString("sector", ""),
        attempts = o.optInt("attempts", 1).coerceAtLeast(1),
        dateLabel = o.optString("dateLabel", ""),
        recordedAtMillis = o.optLong("recordedAtMillis", 0L),
        gpsTagged = o.optBoolean("gpsTagged", false),
        formation = o.optString("formation", ""),
        lengthOrMoves = o.optString("lengthOrMoves", ""),
        conditions = o.optString("conditions", ""),
        perceivedFeel = o.optString("perceivedFeel", ""),
        betaNotes = o.optString("betaNotes", ""),
        coordinatesLabel = o.optString("coordinatesLabel", ""),
    )

    private fun encodeProject(p: ProjectRoute) = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("grade", p.grade)
        put("secondaryGrade", p.secondaryGrade)
        put("scale", p.scale.name)
        put("category", p.category.name)
        put("discipline", p.discipline.name)
        put("region", p.region)
        put("sector", p.sector)
        put("attempts", p.attempts)
        put("segmentUnit", p.segmentUnit.name)
        put("totalSegments", p.totalSegments)
        put("completedSegments", p.completedSegments)
        put("highPointLabel", p.highPointLabel)
        put("cruxNote", p.cruxNote)
        put("betaNotes", p.betaNotes)
        put("gearAndConditionsNote", p.gearAndConditionsNote)
        put("history", JSONArray().apply {
            p.history.forEach { log ->
                put(JSONObject().apply {
                    put("id", log.id)
                    put("dateLabel", log.dateLabel)
                    put("previousCompletedSegments", log.previousCompletedSegments)
                    put("newCompletedSegments", log.newCompletedSegments)
                    put("totalSegments", log.totalSegments)
                    put("segmentUnit", log.segmentUnit.name)
                    put("sessionAttempts", log.sessionAttempts)
                    put("note", log.note)
                })
            }
        })
    }

    private fun decodeProject(o: JSONObject): ProjectRoute {
        val history = o.optJSONArray("history")?.let { arr ->
            List(arr.length()) { i ->
                val l = arr.getJSONObject(i)
                ProjectUpdateLog(
                    id = l.getString("id"),
                    dateLabel = l.optString("dateLabel", ""),
                    previousCompletedSegments = l.optInt("previousCompletedSegments", 0),
                    newCompletedSegments = l.optInt("newCompletedSegments", 0),
                    totalSegments = l.optInt("totalSegments", 1).coerceAtLeast(1),
                    segmentUnit = enumOrDefault(l.optString("segmentUnit"), SegmentUnit.BOLTS),
                    sessionAttempts = l.optInt("sessionAttempts", 0),
                    note = l.optString("note", ""),
                )
            }
        } ?: emptyList()

        return ProjectRoute(
            id = o.getString("id"),
            name = o.getString("name"),
            grade = o.getString("grade"),
            secondaryGrade = o.optString("secondaryGrade", ""),
            scale = enumOrDefault(o.optString("scale"), GradeScale.KURTYKA),
            category = enumOrDefault(o.optString("category"), ClimbingCategory.ROPE),
            discipline = enumOrDefault(o.optString("discipline"), Discipline.ROPE_OUTDOOR),
            region = o.optString("region", ""),
            sector = o.optString("sector", ""),
            attempts = o.optInt("attempts", 0),
            segmentUnit = enumOrDefault(o.optString("segmentUnit"), SegmentUnit.BOLTS),
            totalSegments = o.optInt("totalSegments", 1).coerceAtLeast(1),
            completedSegments = o.optInt("completedSegments", 0),
            highPointLabel = o.optString("highPointLabel", ""),
            cruxNote = o.optString("cruxNote", ""),
            betaNotes = o.optString("betaNotes", ""),
            gearAndConditionsNote = o.optString("gearAndConditionsNote", ""),
            history = history,
        )
    }

    private fun encodeCrag(c: CragRegion) = JSONObject().apply {
        put("id", c.id)
        put("region", c.region)
        put("sector", c.sector)
        put("discipline", c.discipline.name)
        if (c.latitude != null) put("latitude", c.latitude)
        if (c.longitude != null) put("longitude", c.longitude)
        put("rockType", c.rockType)
        put("isCustom", c.isCustom)
    }

    private fun decodeCrag(o: JSONObject) = CragRegion(
        id = o.getString("id"),
        region = o.getString("region"),
        sector = o.getString("sector"),
        discipline = enumOrDefault(o.optString("discipline"), Discipline.ROPE_OUTDOOR),
        latitude = if (o.has("latitude") && !o.isNull("latitude")) o.optDouble("latitude") else null,
        longitude = if (o.has("longitude") && !o.isNull("longitude")) o.optDouble("longitude") else null,
        rockType = o.optString("rockType", ""),
        isCustom = o.optBoolean("isCustom", true),
    )

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T {
        if (value.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
    }
}
