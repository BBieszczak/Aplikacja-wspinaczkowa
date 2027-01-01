# Aplikacja wspinaczkowa

Aplikacja mobilna na system Android wspierająca wspinaczy w logowaniu przejść, zarządzaniu projektami, rozwijaniu umiejętności oraz przeliczaniu skal wspinaczkowych. Projekt powstał w ramach prac na Uniwersytecie Rzeszowskim (`pl.ur.wspinaczka`).

## Główne moduły i ekrany

Na podstawie struktury projektu aplikacja obejmuje następujące obszary:
* **Dziennik przejść (`RoutesLogScreen`)** – rejestrowanie i przeglądanie ukończonych dróg wspinaczkowych, w tym szybkie dodawanie wpisów (`QuickLogBottomSheet`).
* **Projekty (`ProjectsScreen`)** – śledzenie dróg w trakcie realizacji.
* **Przelicznik skal (`ConverterScreen` / `ScaleConverter`)** – konwersja wycen pomiędzy różnymi skalami wspinaczkowymi.
* **Umiejętności (`SkillsScreen`)** – monitorowanie i rozwój umiejętności wspinaczkowych.
* **Profil i predykcja (`ProfilePredictionScreen`)** – profil użytkownika oraz przewidywanie wyników/poziomu.
* **Odznaki (`ClimbingBadges`)** – system wyróżnień i osiągnięć.
* **Baza rejonów (`polish_crags.json`)** – lokalne dane dotyczące polskich rejonów wspinaczkowych.

## Struktura projektu

* `app/src/main/kotlin/pl/ur/wspinaczka/` – kod źródłowy aplikacji (nawigacja, warstwa danych `data/`, interfejs użytkownika `ui/`).
* `app/src/main/assets/` – zasoby lokalne (m.in. `polish_crags.json`).
* `app/src/test/` – testy jednostkowe (np. `MainScreenViewModelTest.kt`).
* `app/src/androidTest/` – testy instrumentalne UI (np. `MainScreenTest.kt`).
* `Założenia/` – dokumentacja projektowa w formacie PDF (założenia, szkielet aplikacji, przegląd konkurencji, audyt).

## Technologie

* **Język:** Kotlin
* **System budowania:** Gradle (Kotlin DSL – `build.gradle.kts`, katalog wersji `libs.versions.toml`)
* **Platforma:** Android

## Jak uruchomić projekt

1. Sklonuj repozytorium:
   ```bash
   git clone [https://github.com/bbieszczak/aplikacja-wspinaczkowa.git](https://github.com/bbieszczak/aplikacja-wspinaczkowa.git)
