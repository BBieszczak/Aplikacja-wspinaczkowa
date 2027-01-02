# Aplikacja wspinaczkowa (Climb Log)

Minimalistyczna aplikacja mobilna na system Android (Kotlin + Jetpack Compose) wspierająca wspinaczy w szybkim logowaniu przejść, prowadzeniu projektów, nauce techniki i bezpieczeństwa oraz przeliczaniu wycen. Interfejs powstał zgodnie z wytycznymi **Apple Design (`DESIGN.md`)** oraz **Material Design 3** (tryb jasny i ciemny).

## Główne funkcje

- **Rejestr Dróg (`RoutesLogScreen`)**
  - Wyszukiwanie, sortowanie oraz filtrowanie po dyscyplinie, stylu (`On-Sight`, `Flash`, `Redpoint`), regionie i **okresie czasu** (`7 dni`, `30 dni`, `Rok`).
  - **Quick-Log (`QuickLogBottomSheet`)** z dwoma trybami:
    - *Tylko wycena* — błyskawiczny zapis na ściance z licznikiem sztuk (`×1..×25`), bez zbędnych pól.
    - *Szczegóły* — pełne dane drogi, lokalizacja, liczba prób, długość/formacja i notatki.
  - Skalowalny selektor lokalizacji (`LocationPicker`) z wyszukiwarką, grupami regionów (`stickyHeader`) i możliwością dodania dowolnego rejonu/ścianki na świecie.
  - Eksport listy przejść jako czysty tekst (kopiuj / udostępnij).
- **Lista Projektów (`ProjectsScreen`)**
  - Procent postępu wyliczany bezpośrednio z liczby zrobionych **wpinek lub ruchów** (`-` / `+` na karcie).
  - Odchudzony formularz dodawania nowego projektu (szczegóły ukryte pod rozwijanym przyciskiem).
  - Jedno kliknięcie `Zaliczone!` przenosi projekt do Rejestru Dróg (z opcją **Cofnij** w snackbarze).
- **Baza Umiejętności i Bezpieczeństwo (`SkillsScreen`)**
  - Wyraźna **checklista rozgrzewki przed sesją** (5 kroków do odhaczania z paskiem postępu).
  - 16 rozbudowanych umiejętności technicznych (biomechanika, wykonanie krok po kroku, typowe błędy, ćwiczenia).
  - Poradniki **Węzłów** i **Asekuracji** z klauzulą bezpieczeństwa PZA/UIAA.
- **Konwerter Skali (`ConverterScreen`)**
  - Przeliczanie na żywo pomiędzy: **Kurtyki**, **Francuską** (do `9c`/`10a`), **Fontainebleau** (`3`–`9A+`) oraz **V-Scale** (`VB`–`V18`).
- **Profil, Predykcja i Cel Sezonowy (`ProfilePredictionScreen`)**
  - Rozdzielone statystyki dla **Liny** i **Boulderingu** przeliczane dynamicznie z wpisów (`AnalyticsCalculator`).
  - Wykres trendu z pasmem niepewności oraz piramida trudności.
  - Edytowalny cel sezonowy z trwałym zapisem postępu.
- **Onboarding, Ustawienia i Kopia Zapasowa (`OnboardingScreen`, `SettingsScreen`)**
  - 2-krokowy konfigurator przy pierwszym uruchomieniu.
  - Wybór języka (**Polski / English**), motywu (`Systemowy / Jasny / Ciemny`), jednostek (`m / °C` lub `ft / °F`) oraz osobnych skal dla liny i boulderingu.
  - Automatyczny lokalny zapis danych (`wspinaczka_data.json`) oraz ręczny eksport/import kopii zapasowej **JSON**.

## Technologie

- **Język:** Kotlin 2.3
- **UI:** Jetpack Compose, Material 3, Compose BOM `2026.03.01`
- **Build:** Gradle (Kotlin DSL, Version Catalog `gradle/libs.versions.toml`), AGP `9.0.1`
- **Android:** `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`
- **Testy:** JUnit 4 (`AppCoreTests.kt`)

## Struktura projektu

- `app/src/main/kotlin/pl/ur/wspinaczka/data/` — modele danych, konwertery skal/jednostek/dat, preferencje, auto-zapis (`LocalAppDataStore`), kopia JSON (`AppBackupCodec`), dynamiczne statystyki (`AnalyticsCalculator`).
- `app/src/main/kotlin/pl/ur/wspinaczka/ui/screens/` — ekrany (`RoutesLogScreen`, `ProjectsScreen`, `SkillsScreen`, `ConverterScreen`, `ProfilePredictionScreen`, `OnboardingScreen`, `SettingsScreen`).
- `app/src/main/kotlin/pl/ur/wspinaczka/ui/components/` — wspólne komponenty (`QuickLogBottomSheet`, `LocationPicker`, `ClimbingBadges`).
- `app/src/main/kotlin/pl/ur/wspinaczka/ui/theme/` — paleta kolorów, typografia i kształty (`Color.kt`, `Type.kt`, `Theme.kt`).
- `app/src/main/assets/polish_crags.json` — lokalna baza polskich rejonów skalnych i ścianek.
- `app/src/test/kotlin/pl/ur/wspinaczka/AppCoreTests.kt` — testy jednostkowe.

## Uruchomienie i budowanie

1. Sklonuj repozytorium:
   ```bash
   git clone https://github.com/BBieszczak/Aplikacja-wspinaczkowa.git
   ```
2. Otwórz folder w Android Studio albo zbuduj APK z terminala:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
3. Uruchom testy jednostkowe:
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest
   ```
4. Plik instalacyjny znajdziesz w: `app/build/outputs/apk/debug/app-debug.apk`.
