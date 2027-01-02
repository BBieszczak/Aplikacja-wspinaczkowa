package pl.ur.wspinaczka.data

data class ConversionResult(
    val sourceScale: GradeScale,
    val selectedGrade: String,
    val rangesByScale: Map<GradeScale, String>,
    val note: String,
    val tierTitle: String,
    val typicalRoutesBenchmark: String,
    val physiologicalProfile: String,
)

/**
 * Pełny konwerter przedziałowy dla wszystkich 4 skal (Kurtyki, Francuska, Font, V-Scale),
 * od najłatwiejszych dróg (I / 1 / 3 / VB) aż do 9c / 9c+ / 10a.
 */
object ScaleConverter {

    private data class GradeBand(
        val id: Int,
        val kurtyka: List<String>,
        val french: List<String>,
        val font: List<String>,
        val vScale: List<String>,
        val tierTitle: String,
        val note: String,
        val benchmark: String,
        val physiology: String,
    )

    private val bands: List<GradeBand> = listOf(
        GradeBand(
            id = 0,
            kurtyka = listOf("I", "II"),
            french = listOf("1", "2"),
            font = listOf("3"),
            vScale = listOf("VB"),
            tierTitle = "Teren łatwy / tatrzański",
            note = "Łatwy teren górski i kursowy: nauka poruszania się w skale i równowagi trójpunktowej.",
            benchmark = "Drogi wejściowe i zejściowe w Tatrach (np. najłatwiejsze warianty na Mnichu czy Kościelcu).",
            physiology = "Sprawność ogólna, brak specyficznych wymagań siły palców — liczy się pewność kroków i obycie z ekspozycją.",
        ),
        GradeBand(
            id = 1,
            kurtyka = listOf("III"),
            french = listOf("3"),
            font = listOf("3", "4-"),
            vScale = listOf("VB"),
            tierTitle = "Wprowadzenie do wspinaczki",
            note = "Drogi podstawowe w górach i skałach: duże chwyty, wyraźne stopnie i wygodne półki odpoczynkowe.",
            benchmark = "Klasyczne drogi kursowe na Jurze i w Tatrach (np. Grań Kościelców w trudniejszych miejscach).",
            physiology = "Nauka obciążania nóg zamiast podciągania się na rękach oraz kontrola środka ciężkości.",
        ),
        GradeBand(
            id = 2,
            kurtyka = listOf("IV", "IV+"),
            french = listOf("4a", "4b"),
            font = listOf("4-", "4"),
            vScale = listOf("VB", "V0-"),
            tierTitle = "Poziom podstawowy",
            note = "Świadoma praca stóp i płynne przenoszenie ciężaru ciała nad nogę wykroczną.",
            benchmark = "Pierwsze samodzielne prowadzenia skałkowe i rozgrzewkowe obwody na ściankach indoor.",
            physiology = "Niskie obciążenie zginaczy palców, nauka płynnego oddechu i bezpiecznego wpinania ekspresów.",
        ),
        GradeBand(
            id = 3,
            kurtyka = listOf("V-", "V"),
            french = listOf("4c", "5a", "5a+"),
            font = listOf("4+"),
            vScale = listOf("V0-", "V0"),
            tierTitle = "Solidne podstawy skałkowe",
            note = "Utrzymanie stabilnej pozycji w pionie, pierwsze mniejsze stopnie i czytanie drogi z ziemi.",
            benchmark = "Klasyki tatrzańskie (np. Droga Klasyczna na Zamarłej Turni — V) i popularne drogi rekreacyjne.",
            physiology = "Rozwój wytrzymałości lokalnej przedramion oraz precyzji stawiania czubka buta.",
        ),
        GradeBand(
            id = 4,
            kurtyka = listOf("V+"),
            french = listOf("5b", "5b+", "5c", "5c+"),
            font = listOf("5-", "5"),
            vScale = listOf("V0+", "V1"),
            tierTitle = "Górny próg rekreacyjny",
            note = "Wstęp do skrętów bioder, flagowania i pokonywania pierwszych stromych odcinków.",
            benchmark = "Trudniejsze drogi kursowe na Jurze i Sokolikach, wymagające już przemyślanej sekwencji nóg.",
            physiology = "Podstawowa adaptacja ścięgien palców i umiejętność odpoczynku na prostych rękach.",
        ),
        GradeBand(
            id = 5,
            kurtyka = listOf("VI-", "VI"),
            french = listOf("6a"),
            font = listOf("5+", "6A"),
            vScale = listOf("V2"),
            tierTitle = "Próg szóstkowy (średniozaawansowany)",
            note = "Historyczna bariera VI w skali Kurtyki: ciągowe trudności w pionie oraz pierwsze lekkie przewieszenia.",
            benchmark = "Klasyczne szóstki jurajskie i tatrzańskie (np. Wariant R w łatwiejszych wyciągach, klasyki Podlesic).",
            physiology = "Konieczna umiejętność pracy na tarciu oraz utrzymywania bioder blisko ściany.",
        ),
        GradeBand(
            id = 6,
            kurtyka = listOf("VI+"),
            french = listOf("6a+"),
            font = listOf("6A", "6A+"),
            vScale = listOf("V3"),
            tierTitle = "Rozwinięty poziom średni",
            note = "Rosnące znaczenie precyzji stawiania krawędzi buta, odciągów i kontroli oddechu na reście.",
            benchmark = "Popularne drogi skałkowe w Dolinie Kobylańskiej i Rzędkowicach z wyraźnym miejscem kluczowym.",
            physiology = "Dobra koordynacja wzrokowo-ruchowa i pierwsza wyraźna praca mięśni głębokich tułowia (core).",
        ),
        GradeBand(
            id = 7,
            kurtyka = listOf("VI.1"),
            french = listOf("6b"),
            font = listOf("6A+", "6B"),
            vScale = listOf("V3", "V4"),
            tierTitle = "Wspinanie świadome technicznie",
            note = "Ekonomia ruchu i aktywne flagowanie decydują o zachowaniu zapasu sił na końcówkę drogi.",
            benchmark = "Pierwszy stopień arabski w skali Kurtyki — standardowy cel po pierwszym pełnym sezonie treningowym.",
            physiology = "Rosnąca wytrzymałość tlenowa zginaczy palców (zdolność do regeneracji na średnich chwytach).",
        ),
        GradeBand(
            id = 8,
            kurtyka = listOf("VI.1+"),
            french = listOf("6b+"),
            font = listOf("6B"),
            vScale = listOf("V4"),
            tierTitle = "Stabilny poziom skałkowy",
            note = "Wymagana technika skrętna (drop-knee), praca w opozycji oraz zaufanie do małych stopni wapiennych i granitowych.",
            benchmark = "Techniczne płyty i zacięcia w Sokolikach oraz dłuższe linie jurajskie.",
            physiology = "Lepsza stabilizacja łopatkowa i odporność na „pompę” w ciągach 15–25 metrów.",
        ),
        GradeBand(
            id = 9,
            kurtyka = listOf("VI.2"),
            french = listOf("6c"),
            font = listOf("6B", "6B+"),
            vScale = listOf("V4", "V5"),
            tierTitle = "Wstęp do poziomu zaawansowanego",
            note = "Wyraźny cruks techniczny lub siłowy — konieczne zaplanowanie sekwencji przed wejściem w trudności.",
            benchmark = "Solidne drogi sportowe na Jurze Północnej i Południowej wymagające czytania mikro-chwytów.",
            physiology = "Wzrost siły kontaktowej w chwycie otwartym i pół-łuku oraz sprawne wpinanie z trudnych pozycji.",
        ),
        GradeBand(
            id = 10,
            kurtyka = listOf("VI.2+"),
            french = listOf("6c+"),
            font = listOf("6B+", "6C"),
            vScale = listOf("V5"),
            tierTitle = "Strefa przejściowa przed 7a",
            note = "Mocne 6c+ często zazębia się z dolnym zakresem VI.3 w zależności od charakteru formacji.",
            benchmark = "Wymagające klasyki jurajskie o wyślizganych stopniach i atletycznych wyjściach z okapików.",
            physiology = "Połączenie siły korpusu w przewieszeniu z precyzyjnym zarządzaniem tempem wspinania.",
        ),
        GradeBand(
            id = 11,
            kurtyka = listOf("VI.2+", "VI.3"),
            french = listOf("7a"),
            font = listOf("6B+", "6C"),
            vScale = listOf("V4", "V5"),
            tierTitle = "Próg sportowy 7a / VI.3",
            note = "Klasyczny brak przeliczenia 1:1 — francuskie 7a odpowiada w Polsce przedziałowi VI.2+ – VI.3.",
            benchmark = "Międzynarodowy symbol zaawansowanego wspinacza sportowego; na Jurze drogi z technicznymi dziurkami i krawądkami.",
            physiology = "Wymaga regularnego treningu (2–3× w tygodniu), dobrej siły palców i automatycznej pracy stóp.",
        ),
        GradeBand(
            id = 12,
            kurtyka = listOf("VI.3", "VI.3+"),
            french = listOf("7a+"),
            font = listOf("6C", "6C+"),
            vScale = listOf("V5", "V6"),
            tierTitle = "Zaawansowane wspinanie sportowe",
            note = "Aktywne haczenie pięty i palców, napięcie korpusu oraz efektywne strząsanie w przewieszeniu.",
            benchmark = "Drogi w Podlesicach, Mirowie i Rzędkowicach wymagające pełnego repertuaru technik przewieszonych.",
            physiology = "Wysoka wytrzymałość siłowa (power endurance) i odporność troczków na mniejsze krawądki.",
        ),
        GradeBand(
            id = 13,
            kurtyka = listOf("VI.3+", "VI.4"),
            french = listOf("7b"),
            font = listOf("6C+", "7A"),
            vScale = listOf("V6"),
            tierTitle = "Próg ekspercki VI.4 / 7b",
            note = "Wysokie wymagania stabilizacji łopatkowej, ruchów dynamicznych (deadpoint) i taktyki patentowania.",
            benchmark = "Poważne cele sezonowe w polskich skałach oraz próg 7A w boulderingu (np. Ciężkowice, Zimny Dół).",
            physiology = "Konieczna periodyzacja treningu, wysoka siła względna palców i pełne napięcie łańcucha tylnego.",
        ),
        GradeBand(
            id = 14,
            kurtyka = listOf("VI.4", "VI.4+"),
            french = listOf("7b+"),
            font = listOf("7A", "7A+"),
            vScale = listOf("V7"),
            tierTitle = "Poziom ekspercki",
            note = "Połączenie długiego ciągu wytrzymałościowo-siłowego z ruchami boulderowymi o wysokiej intensywności.",
            benchmark = "Słynne linie na Pochylcu, Okienniku Wielkim czy w europejskich rejonach (Kalymnos, Siurana).",
            physiology = "Zdolność do generowania dużej mocy po kilkunastu ruchach bez pełnego odpoczynku.",
        ),
        GradeBand(
            id = 15,
            kurtyka = listOf("VI.4+", "VI.5"),
            french = listOf("7c"),
            font = listOf("7A+", "7B"),
            vScale = listOf("V8"),
            tierTitle = "Wysoki poziom ekspercki (VI.5 / 7c)",
            note = "Minimalny margines błędu w ustawieniu stóp, mikro-becie oraz tempie przejścia przez kluczową sekwencję.",
            benchmark = "Historycznie wyczynowe klasyki jurajskie (np. drogi z lat 80. otwierające polskie VI.5).",
            physiology = "Bardzo wysoka siła pół-łuku i otwartego chwytu oraz wytrenowana tolerancja na zakwaszenie.",
        ),
        GradeBand(
            id = 16,
            kurtyka = listOf("VI.5", "VI.5+"),
            french = listOf("7c+"),
            font = listOf("7B", "7B+"),
            vScale = listOf("V8", "V9"),
            tierTitle = "Przedproże 8a",
            note = "Duża siła kontaktowa na małych listewkach i dziurkach oraz wielosesyjna taktyka Redpoint (linkowanie).",
            benchmark = "Trudne drogi na Jurze i w światowych rejonach wapiennych z wieloruchowymi cruksami.",
            physiology = "Specyficzna adaptacja ścięgien budowana latami oraz świadome zarządzanie regeneracją skóry.",
        ),
        GradeBand(
            id = 17,
            kurtyka = listOf("VI.5+", "VI.6"),
            french = listOf("8a"),
            font = listOf("7B+", "7C"),
            vScale = listOf("V9", "V10"),
            tierTitle = "Poziom wyczynowy (8a / VI.6)",
            note = "Międzynarodowy próg wyczynowego wspinania sportowego.",
            benchmark = "Klasyczne polskie VI.5+/VI.6 (np. Chiński Maharadża VI.5+, pierwsze polskie VI.6) oraz światowe 8a.",
            physiology = "Wysoka szybkość narastania siły (RFD), niski procent tkanki tłuszczowej lub wybitna siła względna palców.",
        ),
        GradeBand(
            id = 18,
            kurtyka = listOf("VI.6", "VI.6+"),
            french = listOf("8a+"),
            font = listOf("7C", "7C+"),
            vScale = listOf("V10"),
            tierTitle = "Zaawansowany poziom wyczynowy",
            note = "Długie ciągi wytrzymałościowo-siłowe z krótkimi, warunkowymi miejscami odpoczynkowymi (np. knee-bar).",
            benchmark = "Wymagające linie na Pochylcu, Jastrzębniku oraz w rejonach takich jak Frankenjura czy Oliana.",
            physiology = "Zdolność do powtarzania ruchów na poziomie ~7B/7B+ w ciągu z liną.",
        ),
        GradeBand(
            id = 19,
            kurtyka = listOf("VI.6+", "VI.7"),
            french = listOf("8b"),
            font = listOf("7C+", "8A"),
            vScale = listOf("V11"),
            tierTitle = "Poziom mistrzowski (8b / VI.7)",
            note = "Wymaga wielotygodniowego dopracowywania mikro-ruchów oraz idealnego okna temperatury i tarcia.",
            benchmark = "Polskie drogi klasy VI.7 oraz próg 8A w boulderingu.",
            physiology = "Ekstremalna siła palców (zwisy jednorącz / duże dociążenia na listwie 20 mm) i żelazna psychika RP.",
        ),
        GradeBand(
            id = 20,
            kurtyka = listOf("VI.7"),
            french = listOf("8b+"),
            font = listOf("8A", "8A+"),
            vScale = listOf("V11", "V12"),
            tierTitle = "Wysoki poziom mistrzowski",
            note = "Sekwencje boulderowe klasy 7C+/8A wplecione bezpośrednio w długi ciąg wytrzymałościowy.",
            benchmark = "Historyczny poziom najtrudniejszych dróg świata połowy lat 80. (np. Punks in the Gym 8b+).",
            physiology = "Wybitna moc beztlenowa połączona z błyskawiczną mikro-regeneracją między przechwytami.",
        ),
        GradeBand(
            id = 21,
            kurtyka = listOf("VI.7+", "VI.8"),
            french = listOf("8c"),
            font = listOf("8A+", "8B"),
            vScale = listOf("V12", "V13"),
            tierTitle = "Krajowa czołówka (8c / VI.7+–VI.8)",
            note = "Ścisła czołówka polskich dróg skałkowych — ekstremalna siła palców i wytrzymałość specjalna.",
            benchmark = "Słynne ekstremy jurajskie (np. Pochylec, Podzamcze, Dolina Będkowska) i klasyk HubbLe / Liquid Ambar.",
            physiology = "Wielosezonowa specjalizacja pod konkretny typ chwytów (np. jednopulczaste dziurki lub mikro-listewki).",
        ),
        GradeBand(
            id = 22,
            kurtyka = listOf("VI.8"),
            french = listOf("8c+"),
            font = listOf("8B"),
            vScale = listOf("V13"),
            tierTitle = "Przedproże 9a",
            note = "Granica światowej elity końcówki lat 80. i najtrudniejszych klasyków wapiennych w Polsce.",
            benchmark = "Ben Moon — Hubble (8c+/9a), najtrudniejsze linie w Jaskini Mamutowej i na Pochylcu.",
            physiology = "Maksymalna rekrutacja jednostek motorycznych przy skrajnie niskim marginesie na uślizg czy błąd.",
        ),
        GradeBand(
            id = 23,
            kurtyka = listOf("VI.8"),
            french = listOf("9a"),
            font = listOf("8B", "8B+"),
            vScale = listOf("V13", "V14"),
            tierTitle = "Światowa klasa mistrzowska (9a)",
            note = "Historyczny kamień milowy wspinania sportowego. Zestawienie z boulderingiem określa przybliżoną trudność głównego cruksa.",
            benchmark = "Action Directe (Wolfgang Güllich, Frankenjura — 9a), polskie drogi VI.8 (np. Sprawa Honoru, Stalowe Mieśnie).",
            physiology = "Poziom zawodniczy Pucharu Świata: ekstremalna moc kontaktowa na dziurkach i mikro-krawądkach.",
        ),
        GradeBand(
            id = 24,
            kurtyka = listOf("VI.8+"),
            french = listOf("9a+"),
            font = listOf("8B+", "8C"),
            vScale = listOf("V14", "V15"),
            tierTitle = "Światowa elita (9a+ / VI.8+)",
            note = "Ekstremalne ciągi wytrzymałościowe lub kilka następujących po sobie boulderów klasy 8A+/8B.",
            benchmark = "Biographie / Realization (Chris Sharma, Céüse — 9a+) oraz najtrudniejsze drogi w Polsce (VI.8+).",
            physiology = "Wieloletni trening profesjonalny i ścisła specjalizacja pod docelowy projekt.",
        ),
        GradeBand(
            id = 25,
            kurtyka = listOf("VI.8+", "VI.9"),
            french = listOf("9b"),
            font = listOf("8C"),
            vScale = listOf("V15"),
            tierTitle = "Ekstremalna elita światowa (9b)",
            note = "Poziom osiągalny dla kilkudziesięciu najlepszych wspinaczy w historii dyscypliny.",
            benchmark = "Jumbo Love (Chris Sharma), Fight or Flight (Oliana) — połączenie kilku problemów 8B/8B+ pod rząd.",
            physiology = "Graniczna wytrzymałość siłowa i odporność tkanek łącznych na wielomiesięczne oblężenie projektu.",
        ),
        GradeBand(
            id = 26,
            kurtyka = listOf("VI.9"),
            french = listOf("9b+"),
            font = listOf("8C", "8C+"),
            vScale = listOf("V15", "V16"),
            tierTitle = "Przedostatni potwierdzony stopień świata (9b+)",
            note = "Ścisły szczyt wspinania sportowego pokonany przez zaledwie kilku wspinaczy na świecie.",
            benchmark = "Change (Adam Ondra, Flatanger), La Dura Dura (Ondra / Sharma), Bibliographie (Alex Megos).",
            physiology = "Absolutna światowa czołówka mocy, gibkości (np. ekstremalne drop-knee i kliny) oraz wytrzymałości.",
        ),
        GradeBand(
            id = 27,
            kurtyka = listOf("VI.9", "VI.9+"),
            french = listOf("9c"),
            font = listOf("8C+", "9A"),
            vScale = listOf("V16", "V17"),
            tierTitle = "Najtrudniejsze potwierdzone drogi świata (9c / 9A)",
            note = "Aktualny potwierdzony rekord trudności w historii wspinaczki z liną (9c) oraz boulderingu (9A / V17).",
            benchmark = "Lina: Silence (Adam Ondra, 2017), DNA (Seb Bouin, 2022), B.I.G. (Jakob Schubert, 2023). Bouldering: Burden of Dreams (Nalle Hukkataival, 9A / V17).",
            physiology = "Szczyt obecnych możliwości biomechanicznych człowieka — lata dedykowanego przygotowania pod pojedynczą linię.",
        ),
        GradeBand(
            id = 28,
            kurtyka = listOf("VI.9+"),
            french = listOf("9c+", "10a"),
            font = listOf("9A", "9A+"),
            vScale = listOf("V17", "V18"),
            tierTitle = "Strefa graniczna / projekty przyszłości (9c+ – 10a)",
            note = "Orientacyjne zestawienie otwartych mega-projektów wykraczających poza potwierdzone dziś 9c i 9A.",
            benchmark = "Hipotetyczna bariera 9c+/10a z liną oraz 9A+/V18 w boulderingu (otwarte projekty we Flatanger, Verdon i Fontainebleau).",
            physiology = "Teoretyczny próg kolejnej generacji wspinania sportowego.",
        ),
    )

    fun gradesFor(scale: GradeScale): List<String> = when (scale) {
        GradeScale.KURTYKA -> listOf(
            "I", "II", "III", "IV", "IV+", "V-", "V", "V+",
            "VI-", "VI", "VI+",
            "VI.1", "VI.1+", "VI.2", "VI.2+", "VI.3", "VI.3+",
            "VI.4", "VI.4+", "VI.5", "VI.5+", "VI.6", "VI.6+",
            "VI.7", "VI.7+", "VI.8", "VI.8+", "VI.9", "VI.9+",
        )
        GradeScale.FRENCH -> listOf(
            "1", "2", "3",
            "4a", "4b", "4c",
            "5a", "5a+", "5b", "5b+", "5c", "5c+",
            "6a", "6a+", "6b", "6b+", "6c", "6c+",
            "7a", "7a+", "7b", "7b+", "7c", "7c+",
            "8a", "8a+", "8b", "8b+", "8c", "8c+",
            "9a", "9a+", "9b", "9b+", "9c", "9c+", "10a",
        )
        GradeScale.FONT -> listOf(
            "3", "4-", "4", "4+", "5-", "5", "5+",
            "6A", "6A+", "6B", "6B+", "6C", "6C+",
            "7A", "7A+", "7B", "7B+", "7C", "7C+",
            "8A", "8A+", "8B", "8B+", "8C", "8C+",
            "9A", "9A+",
        )
        GradeScale.V_SCALE -> listOf(
            "VB", "V0-", "V0", "V0+", "V1", "V2", "V3", "V4", "V5",
            "V6", "V7", "V8", "V9", "V10", "V11", "V12", "V13",
            "V14", "V15", "V16", "V17", "V18",
        )
    }

    data class QuickPreset(val label: String, val grade: String)

    fun quickPresetsFor(scale: GradeScale): List<QuickPreset> = when (scale) {
        GradeScale.FRENCH -> listOf(
            QuickPreset("4b", "4b"),
            QuickPreset("6a", "6a"),
            QuickPreset("7a", "7a"),
            QuickPreset("8a", "8a"),
            QuickPreset("9a", "9a"),
            QuickPreset("9c", "9c"),
            QuickPreset("10a", "10a"),
        )
        GradeScale.KURTYKA -> listOf(
            QuickPreset("IV", "IV"),
            QuickPreset("VI", "VI"),
            QuickPreset("VI.3", "VI.3"),
            QuickPreset("VI.5+", "VI.5+"),
            QuickPreset("VI.8", "VI.8"),
            QuickPreset("VI.9+", "VI.9+"),
        )
        GradeScale.FONT -> listOf(
            QuickPreset("4", "4"),
            QuickPreset("6A", "6A"),
            QuickPreset("6C", "6C"),
            QuickPreset("7B+", "7B+"),
            QuickPreset("8B", "8B"),
            QuickPreset("9A+", "9A+"),
        )
        GradeScale.V_SCALE -> listOf(
            QuickPreset("VB", "VB"),
            QuickPreset("V3", "V3"),
            QuickPreset("V6", "V6"),
            QuickPreset("V10", "V10"),
            QuickPreset("V14", "V14"),
            QuickPreset("V18", "V18"),
        )
    }

    fun defaultGradeFor(scale: GradeScale): String = when (scale) {
        GradeScale.FRENCH -> "7a"
        GradeScale.KURTYKA -> "VI.3"
        GradeScale.FONT -> "6B+"
        GradeScale.V_SCALE -> "V4"
    }

    fun convert(sourceScale: GradeScale, selectedGrade: String, isEn: Boolean = false): ConversionResult {
        val matchingBands = bands.filter { band ->
            bandValues(band, sourceScale).contains(selectedGrade)
        }
        val effectiveBands = matchingBands.ifEmpty {
            listOf(bands[11]) // fallback 7a / VI.2+ – VI.3
        }

        val ranges = GradeScale.entries.associateWith { targetScale ->
            if (targetScale == sourceScale) {
                selectedGrade
            } else {
                val orderedUnique = mutableListOf<String>()
                val fullOrder = gradesFor(targetScale)
                for (band in effectiveBands) {
                    for (g in bandValues(band, targetScale)) {
                        if (g !in orderedUnique) orderedUnique.add(g)
                    }
                }
                orderedUnique.sortBy { fullOrder.indexOf(it).takeIf { idx -> idx >= 0 } ?: Int.MAX_VALUE }
                formatRange(orderedUnique)
            }
        }

        val primaryBand = effectiveBands.last()
        val en = if (isEn) ScaleConverterEn.bandsById[primaryBand.id] else null
        return ConversionResult(
            sourceScale = sourceScale,
            selectedGrade = selectedGrade,
            rangesByScale = ranges,
            note = en?.note ?: primaryBand.note,
            tierTitle = en?.tierTitle ?: primaryBand.tierTitle,
            typicalRoutesBenchmark = en?.benchmark ?: primaryBand.benchmark,
            physiologicalProfile = en?.physiology ?: primaryBand.physiology,
        )
    }

    private fun bandValues(band: GradeBand, scale: GradeScale): List<String> = when (scale) {
        GradeScale.KURTYKA -> band.kurtyka
        GradeScale.FRENCH -> band.french
        GradeScale.FONT -> band.font
        GradeScale.V_SCALE -> band.vScale
    }

    private fun formatRange(values: List<String>): String = when {
        values.isEmpty() -> "—"
        values.size == 1 -> values.first()
        else -> "${values.first()} – ${values.last()}"
    }
}
