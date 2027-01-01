package pl.ur.wspinaczka.data

import android.content.Context
import org.json.JSONArray

object SampleData {

    fun loadCragRegions(context: Context): List<CragRegion> {
        return runCatching {
            val raw = context.assets.open("polish_crags.json").bufferedReader().use { it.readText() }
            val json = JSONArray(raw)
            buildList {
                for (i in 0 until json.length()) {
                    val obj = json.getJSONObject(i)
                    add(
                        CragRegion(
                            id = obj.getString("id"),
                            region = obj.getString("region"),
                            sector = obj.getString("sector"),
                            discipline = Discipline.valueOf(obj.getString("discipline")),
                            latitude = obj.getDouble("latitude"),
                            longitude = obj.getDouble("longitude"),
                            rockType = obj.getString("rockType"),
                        )
                    )
                }
            }
        }.getOrElse { fallbackCrags }
    }

    val fallbackCrags: List<CragRegion> = listOf(
        CragRegion("jura_podlesice", "Jura Krakowsko-Częstochowska", "Podlesice · Góra Zborów", Discipline.ROPE_OUTDOOR, 50.5739, 19.5276, "Wapień"),
        CragRegion("jura_kobylanska", "Jura Krakowsko-Częstochowska", "Dolina Kobylańska", Discipline.ROPE_OUTDOOR, 50.1636, 19.7493, "Wapień"),
        CragRegion("sokoliki_sokolik", "Sokoliki (Rudawy Janowickie)", "Sokolik Mały i Duży", Discipline.ROPE_OUTDOOR, 50.8698, 15.8648, "Granit"),
        CragRegion("tatry_mnich", "Tatry Wysokie", "Morskie Oko · Mnich", Discipline.ROPE_OUTDOOR, 49.1933, 20.0561, "Granit"),
        CragRegion("boulder_ciezkowice", "Pogórze Ciężkowickie", "Skamieniałe Miasto · Ciężkowice", Discipline.BOULDERING, 49.7767, 20.9639, "Piaskowiec"),
        CragRegion("boulder_zimny_dol", "Jura Krakowsko-Częstochowska", "Zimny Dół · Czułów", Discipline.BOULDERING, 50.0574, 19.7082, "Wapień"),
        CragRegion("indoor_flywall", "Rzeszów", "FlyWall Rzeszów (Indoor)", Discipline.INDOOR, 50.0412, 21.9991, "Panel"),
    )

    val initialEntries: List<ClimbEntry> = listOf(
        ClimbEntry(
            id = "e1",
            name = "Krowie Kopyto",
            gradeDisplay = "VI.3",
            secondaryGrade = "7a",
            scale = GradeScale.KURTYKA,
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            style = AscentStyle.RP,
            region = "Jura Krakowsko-Częstochowska",
            sector = "Podlesice · Góra Zborów",
            attempts = 4,
            dateLabel = "2 dni temu",
            gpsTagged = true,
        ),
        ClimbEntry(
            id = "e2",
            name = "Skok Samobójcy",
            gradeDisplay = "6C",
            secondaryGrade = "V5",
            scale = GradeScale.FONT,
            category = ClimbingCategory.BOULDER,
            discipline = Discipline.BOULDERING,
            style = AscentStyle.FL,
            region = "Pogórze Ciężkowickie",
            sector = "Skamieniałe Miasto · Ciężkowice",
            attempts = 1,
            dateLabel = "5 dni temu",
            gpsTagged = true,
        ),
        ClimbEntry(
            id = "e3",
            name = "Filar Pokutników (wariant)",
            gradeDisplay = "VI.2+",
            secondaryGrade = "6c+",
            scale = GradeScale.KURTYKA,
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            style = AscentStyle.OS,
            region = "Jura Krakowsko-Częstochowska",
            sector = "Dolina Kobylańska",
            attempts = 1,
            dateLabel = "Tydzień temu",
            gpsTagged = true,
        ),
        ClimbEntry(
            id = "e4",
            name = "Rysa na Szybie",
            gradeDisplay = "VI.1+",
            secondaryGrade = "6b+",
            scale = GradeScale.KURTYKA,
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            style = AscentStyle.OS,
            region = "Sokoliki (Rudawy Janowickie)",
            sector = "Sokolik Mały i Duży",
            attempts = 1,
            dateLabel = "2 tyg. temu",
            gpsTagged = true,
        ),
        ClimbEntry(
            id = "e5",
            name = "Żółty Kancik #14",
            gradeDisplay = "6B+",
            secondaryGrade = "V4–V5",
            scale = GradeScale.FONT,
            category = ClimbingCategory.BOULDER,
            discipline = Discipline.INDOOR,
            style = AscentStyle.FL,
            region = "Rzeszów",
            sector = "FlyWall Rzeszów (Indoor)",
            attempts = 1,
            dateLabel = "2 tyg. temu",
            gpsTagged = false,
        ),
        ClimbEntry(
            id = "e6",
            name = "Lewy Filar Okiennika",
            gradeDisplay = "VI.2",
            secondaryGrade = "6c",
            scale = GradeScale.KURTYKA,
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            style = AscentStyle.RP,
            region = "Jura Krakowsko-Częstochowska",
            sector = "Skały Rzędkowickie · Okiennik",
            attempts = 3,
            dateLabel = "3 tyg. temu",
            gpsTagged = true,
        ),
    )

    val initialProjects: List<ProjectRoute> = listOf(
        ProjectRoute(
            id = "p1",
            name = "Direttissima Sokolika",
            grade = "VI.4",
            secondaryGrade = "7b – 7b+",
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            region = "Jura Krakowsko-Częstochowska",
            sector = "Dolina Będkowska · Sokolica",
            attempts = 6,
            targetProgress = 0.72f,
            cruxNote = "Haczenie pięty nad 4. wpinką i dynamiczny strzał do oblaka.",
            statusNote = "Ostatnia próba: 1 spadnięcie przed łańcuchem",
        ),
        ProjectRoute(
            id = "p2",
            name = "Cień Mchu",
            grade = "7A",
            secondaryGrade = "V6",
            category = ClimbingCategory.BOULDER,
            discipline = Discipline.BOULDERING,
            region = "Jura Krakowsko-Częstochowska",
            sector = "Zimny Dół · Czułów",
            attempts = 11,
            targetProgress = 0.58f,
            cruxNote = "Dociśnięcie palca na krawądce i płynny heel-hook na wyjściu.",
            statusNote = "Zrobione wszystkie pojedyncze ruchy",
        ),
        ProjectRoute(
            id = "p3",
            name = "Droga przez Płytę Mnicha",
            grade = "VI.3+",
            secondaryGrade = "7a+ – 7b",
            category = ClimbingCategory.ROPE,
            discipline = Discipline.ROPE_OUTDOOR,
            region = "Tatry Wysokie",
            sector = "Morskie Oko · Mnich",
            attempts = 2,
            targetProgress = 0.35f,
            cruxNote = "Delikatna praca na tarciu i pewne czytanie rysy pod przewieszką.",
            statusNote = "Cel główny na sezon letni",
        ),
        ProjectRoute(
            id = "p4",
            name = "Czarne Oblaki Spray-Wall",
            grade = "6C+",
            secondaryGrade = "V5 – V6",
            category = ClimbingCategory.BOULDER,
            discipline = Discipline.INDOOR,
            region = "Rzeszów",
            sector = "FlyWall Rzeszów (Indoor)",
            attempts = 4,
            targetProgress = 0.85f,
            cruxNote = "Przeniesienie ciężaru na lewe biodro przed krzyżem na oblaku.",
            statusNote = "Blisko przejścia – kolejna sesja",
        ),
    )

    val initialSkills: List<SkillItem> = listOf(
        SkillItem(
            id = "s1",
            levelRange = "VI.1–VI.2",
            categoryLabel = "Praca stóp",
            title = "Precyzja stawiania palców i ciche lądowanie",
            biomechanicsDetail = "Obciążanie krawędzi buta bez poprawiania i przenoszenie środka ciężkości nad stopień.",
            drillHint = "Rozgrzewka na łatwych drogach z zasadą: zero dźwięku z nóg.",
            mastered = true,
        ),
        SkillItem(
            id = "s2",
            levelRange = "VI.1–VI.2",
            categoryLabel = "Pozycja ciała",
            title = "Technika skrętna (drop-knee / lolotte)",
            biomechanicsDetail = "Rotacja kolana w dół zbliża biodra do ściany, zmniejszając obciążenie przedramion.",
            drillHint = "3 serie po 4 ruchy skrętne w lekkim przewieszeniu na panelu.",
            mastered = true,
        ),
        SkillItem(
            id = "s3",
            levelRange = "VI.1–VI.2",
            categoryLabel = "Ekonomia",
            title = "Świadomy wybór chwytu restowego i oddech",
            biomechanicsDetail = "Rozluźnianie chwytu do minimum na prostych rękach i wyrównanie tętna przed cruksem.",
            drillHint = "Zatrzymaj się na 15 sekund co 4 wpinki i policz 4 spokojne oddechy.",
            mastered = false,
        ),
        SkillItem(
            id = "s4",
            levelRange = "VI.3–VI.4",
            categoryLabel = "Biomechanika",
            title = "Haczenie pięty i palców (heel / toe hook)",
            biomechanicsDetail = "Aktywne ciągnięcie mięśniem dwugłowym uda odciąża ręce w stromym przewieszeniu.",
            drillHint = "Wybierz 3 krótkie sekwencje boulderowe wymagające trzymania pięty przez 2 sekundy.",
            mastered = false,
        ),
        SkillItem(
            id = "s5",
            levelRange = "VI.3–VI.4",
            categoryLabel = "Stabilizacja",
            title = "Stabilizacja łopatkowa w przewieszeniu",
            biomechanicsDetail = "Retrakcja i depresja łopatek chronią stawy barkowe podczas długich sięgnięć i wpinek.",
            drillHint = "Zwis aktywny + kontrolowane ściągnięcie łopatek 3×8 powtórzeń po sesji.",
            mastered = false,
        ),
        SkillItem(
            id = "s6",
            levelRange = "VI.3–VI.4",
            categoryLabel = "Taktyka",
            title = "Zarządzanie restem i sekwencją wpinek",
            biomechanicsDetail = "Wpinanie ekspresa na odpowiedniej wysokości bioder oraz szybki powrót do pozycji odpoczynkowej.",
            drillHint = "Wizualizuj miejsca wpinek i odpoczynku na ziemi przed próbą RP.",
            mastered = false,
        ),
        SkillItem(
            id = "s7",
            levelRange = "VI.5+",
            categoryLabel = "Zaawansowane",
            title = "Kontrola oscylacji i dynamiczne lądowanie",
            biomechanicsDetail = "Kompensacja bezwładności korpusem (core) natychmiast po dalekim ruchu lub strzale.",
            drillHint = "Interwały koordynacyjne na ścianie systemowej z krótkim odpoczynkiem.",
            mastered = false,
        ),
    )

    val safetyTopics: List<SafetyTopic> = listOf(
        SafetyTopic(
            id = "sec_knots",
            title = "Węzły wspinaczkowe",
            group = "Węzły",
            summary = "Podstawowe węzły używane do wiązania się liną, budowania stanowisk i podchodzenia po linie.",
            keyRules = listOf(
                "Ósemka podwójna (do uprzęży): sprawdź równoległy przebieg wszystkich żył i pozostaw min. 15–20 cm wolnej końcówki.",
                "Półwyblinka i wyblinka: używaj wyłącznie na zakręcanym karabinku HMS zgodnie z kierunkiem obciążenia.",
                "Partner check przed każdym startem: uprząż, węzeł ósemka, przyrząd asekuracyjny, zamek karabinka i węzeł na końcu liny.",
            ),
            referenceStandard = "Opracowane poglądowo na podstawie zaleceń PZA / UIAA",
        ),
        SafetyTopic(
            id = "sec_belay",
            title = "Asekuracja i stanowiska",
            group = "Asekuracja",
            summary = "Zasady bezpiecznej asekuracji na wędkę, z dołem oraz zjazdu na własnym sprzęcie.",
            keyRules = listOf(
                "Ręka hamująca nigdy nie opuszcza wolnej liny — nawet przy korzystaniu z przyrządu ze wspomaganiem hamowania.",
                "Dostosuj miękkość wyłapania lotu do różnicy masy partnerów oraz terenu pod wspinaczem (półki, ziemia).",
                "Przy przewiązywaniu lub zjeździe stosuj autoasekurację i weryfikuj poprawne ułożenie liny w obu punktach stanowiska.",
            ),
            referenceStandard = "Opracowane poglądowo na podstawie zaleceń PZA / UIAA",
        ),
    )

    // Osobne statystyki i nieliniowa predykcja formy (Audyt #2: bez nierealistycznej linii prostej)
    val ropeAnalytics = CategoryAnalytics(
        category = ClimbingCategory.ROPE,
        currentLevel = "VI.3+",
        predictedLevel = "VI.4",
        predictedWindow = "6–8 tygodni",
        totalAscents = 348,
        osFlashRatePercent = 41,
        sessionsPerWeek = "2,8 / tydz.",
        avgAttemptsToSend = "3,4 próby",
        summaryNote = "Po krótkim plateau w 4–5 miesiącu rośnie skuteczność RP na drogach VI.3. Model zakłada stopniowe wyhamowanie przy progu VI.4.",
        trendPoints = listOf(
            TrendPoint("M1", "VI.1", 1.0f),
            TrendPoint("M2", "VI.1+", 1.5f),
            TrendPoint("M3", "VI.2", 2.0f),
            TrendPoint("M4", "VI.2", 2.05f), // plateau
            TrendPoint("M5", "VI.2+", 2.5f),
            TrendPoint("M6", "VI.3", 3.1f),
            TrendPoint("Teraz", "VI.3+", 3.45f),
            TrendPoint("Prog. +4t", "VI.4-", 3.75f, isPrediction = true, lowerBound = 3.45f, upperBound = 4.05f),
            TrendPoint("Prog. +8t", "VI.4", 3.95f, isPrediction = true, lowerBound = 3.55f, upperBound = 4.35f),
        ),
        pyramid = listOf(
            GradePyramidBar("VI.3+", 4),
            GradePyramidBar("VI.3", 12),
            GradePyramidBar("VI.2+", 24),
            GradePyramidBar("VI.2", 46),
            GradePyramidBar("VI.1+", 68),
            GradePyramidBar("VI.1", 84),
        ),
    )

    val boulderAnalytics = CategoryAnalytics(
        category = ClimbingCategory.BOULDER,
        currentLevel = "6C",
        predictedLevel = "7A",
        predictedWindow = "7–10 tygodni",
        totalAscents = 756,
        osFlashRatePercent = 54,
        sessionsPerWeek = "3,1 / tydz.",
        avgAttemptsToSend = "2,9 próby",
        summaryNote = "Wysoki udział Flash na 6B–6B+ oraz coraz szybsze patentowanie problemów 6C+ sugerują gotowość do pierwszego 7A w warunkach optymalnego tarcia.",
        trendPoints = listOf(
            TrendPoint("M1", "6A", 1.0f),
            TrendPoint("M2", "6A+", 1.6f),
            TrendPoint("M3", "6B", 2.15f),
            TrendPoint("M4", "6B+", 2.65f),
            TrendPoint("M5", "6B+", 2.6f), // lekki spadek / regeneracja
            TrendPoint("M6", "6C", 3.1f),
            TrendPoint("Teraz", "6C", 3.35f),
            TrendPoint("Prog. +5t", "6C+", 3.65f, isPrediction = true, lowerBound = 3.30f, upperBound = 3.95f),
            TrendPoint("Prog. +10t", "7A", 3.95f, isPrediction = true, lowerBound = 3.50f, upperBound = 4.35f),
        ),
        pyramid = listOf(
            GradePyramidBar("6C+", 6),
            GradePyramidBar("6C", 18),
            GradePyramidBar("6B+", 41),
            GradePyramidBar("6B", 79),
            GradePyramidBar("6A+", 134),
            GradePyramidBar("6A", 182),
        ),
    )
}
