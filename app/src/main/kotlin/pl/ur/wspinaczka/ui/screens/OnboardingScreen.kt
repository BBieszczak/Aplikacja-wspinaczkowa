package pl.ur.wspinaczka.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.ClimberLevel
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.MeasurementUnit
import pl.ur.wspinaczka.data.PrimaryFocus
import pl.ur.wspinaczka.data.ThemeMode
import pl.ur.wspinaczka.data.UserPreferences
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun OnboardingScreen(
    preferences: UserPreferences,
    onPreferencesChange: (UserPreferences) -> Unit,
    onFinish: (UserPreferences) -> Unit,
    initialStep: Int = 0,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = preferences.language == AppLanguage.EN
    var step by remember { mutableIntStateOf(initialStep.coerceIn(0, 2)) }
    val totalSteps = 3

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top progress & skip bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isEn) "Step ${step + 1} of $totalSteps" else "Krok ${step + 1} z $totalSteps",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = { onFinish(preferences.copy(onboardingCompleted = true)) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (isEn) "Skip" else "Pomiń",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (step + 1).toFloat() / totalSteps },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                )
            }

            // Animated content body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                    },
                    label = "onboardingStep",
                ) { activeStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        when (activeStep) {
                            0 -> OnboardingStepBasics(
                                prefs = preferences,
                                onUpdate = onPreferencesChange,
                            )
                            1 -> OnboardingStepScales(
                                prefs = preferences,
                                onUpdate = onPreferencesChange,
                            )
                            else -> OnboardingStepLevelAndGoal(
                                prefs = preferences,
                                onUpdate = onPreferencesChange,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            // Sticky bottom action bar
            HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, semantic.hairline),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Back" else "Wstecz")
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) {
                            step += 1
                        } else {
                            onFinish(preferences.copy(onboardingCompleted = true))
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text(
                        text = when {
                            step < totalSteps - 1 && isEn -> "Continue"
                            step < totalSteps - 1 -> "Dalej"
                            isEn -> "Start climbing"
                            else -> "Zacznij wspinanie"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (step < totalSteps - 1) {
                            Icons.AutoMirrored.Outlined.ArrowForward
                        } else {
                            Icons.Outlined.Check
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepBasics(
    prefs: UserPreferences,
    onUpdate: (UserPreferences) -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = prefs.language == AppLanguage.EN

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isEn) "Set up your logbook" else "Skonfiguruj swój dziennik",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = if (isEn) {
                "Pick your language, profile name and look. You can change everything anytime in Settings."
            } else {
                "Wybierz język, nazwę profilu i motyw. Wszystkie ustawienia zmienisz później w zakładce Ustawienia."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // Język
    OnboardingCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = if (isEn) "App language" else "Język aplikacji",
                style = MaterialTheme.typography.titleSmall,
            )
        }
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AppLanguage.entries.forEachIndexed { idx, lang ->
                SegmentedButton(
                    selected = prefs.language == lang,
                    onClick = { onUpdate(prefs.copy(language = lang)) },
                    shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                    label = { Text(lang.nativeLabel) },
                )
            }
        }
    }

    // Imię / pseudonim + podgląd awatara
    OnboardingCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, semantic.hairline, CircleShape),
            ) {
                Text(
                    text = prefs.initials,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEn) "Your name or nickname" else "Twoje imię lub pseudonim",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = if (isEn) "Shown on your profile card and avatar" else "Widoczne na karcie profilu i awatarze",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        OutlinedTextField(
            value = prefs.displayName,
            onValueChange = { onUpdate(prefs.copy(displayName = it)) },
            placeholder = { Text(if (isEn) "e.g. Alex Taylor" else "np. Jan Kowalski") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }

    // Motyw
    OnboardingCard {
        Text(
            text = if (isEn) "Appearance" else "Motyw aplikacji",
            style = MaterialTheme.typography.titleSmall,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { idx, mode ->
                SegmentedButton(
                    selected = prefs.themeMode == mode,
                    onClick = { onUpdate(prefs.copy(themeMode = mode)) },
                    shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                    label = { Text(mode.label(prefs.language), maxLines = 1) },
                )
            }
        }
    }
}

@Composable
private fun OnboardingStepScales(
    prefs: UserPreferences,
    onUpdate: (UserPreferences) -> Unit,
) {
    val isEn = prefs.language == AppLanguage.EN

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isEn) "Preferred grade scales" else "Preferowane skale wycen",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = if (isEn) {
                "Choose the scales you read most naturally for rope routes and bouldering."
            } else {
                "Wybierz skale, z których korzystasz najczęściej na drogach z liną i na boulderach."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // Skala dla liny / lead
    OnboardingCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Terrain,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = if (isEn) "Lead / Rope routes" else "Lina (prowadzenie / wędka)",
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ScaleOptionTile(
                title = GradeScale.KURTYKA.displayLabel(isEn),
                example = "np. VI.2, VI.3+",
                selected = prefs.preferredRopeScale == GradeScale.KURTYKA,
                onClick = {
                    val suggested = prefs.climberLevel.suggestedRopeGrade(GradeScale.KURTYKA)
                    onUpdate(
                        prefs.copy(
                            preferredRopeScale = GradeScale.KURTYKA,
                            seasonGoalRopeGrade = suggested,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
            ScaleOptionTile(
                title = GradeScale.FRENCH.displayLabel(isEn),
                example = "np. 6c, 7a+",
                selected = prefs.preferredRopeScale == GradeScale.FRENCH,
                onClick = {
                    val suggested = prefs.climberLevel.suggestedRopeGrade(GradeScale.FRENCH)
                    onUpdate(
                        prefs.copy(
                            preferredRopeScale = GradeScale.FRENCH,
                            seasonGoalRopeGrade = suggested,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    // Skala dla boulderingu
    OnboardingCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Landscape,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = "Bouldering",
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ScaleOptionTile(
                title = "Fontainebleau",
                example = "np. 6B+, 7A",
                selected = prefs.preferredBoulderScale == GradeScale.FONT,
                onClick = {
                    val suggested = prefs.climberLevel.suggestedBoulderGrade(GradeScale.FONT)
                    onUpdate(
                        prefs.copy(
                            preferredBoulderScale = GradeScale.FONT,
                            seasonGoalBoulderGrade = suggested,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
            ScaleOptionTile(
                title = "V-Scale (Hueco)",
                example = "np. V4, V6",
                selected = prefs.preferredBoulderScale == GradeScale.V_SCALE,
                onClick = {
                    val suggested = prefs.climberLevel.suggestedBoulderGrade(GradeScale.V_SCALE)
                    onUpdate(
                        prefs.copy(
                            preferredBoulderScale = GradeScale.V_SCALE,
                            seasonGoalBoulderGrade = suggested,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    // Główna aktywność
    OnboardingCard {
        Text(
            text = if (isEn) "Main climbing focus" else "Na czym głównie się skupiasz?",
            style = MaterialTheme.typography.titleSmall,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PrimaryFocus.entries.forEachIndexed { idx, focus ->
                SegmentedButton(
                    selected = prefs.primaryFocus == focus,
                    onClick = { onUpdate(prefs.copy(primaryFocus = focus)) },
                    shape = SegmentedButtonDefaults.itemShape(idx, PrimaryFocus.entries.size),
                    label = { Text(focus.label(prefs.language), maxLines = 1) },
                )
            }
        }
        Text(
            text = prefs.primaryFocus.description(prefs.language),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // Jednostki
    OnboardingCard {
        Text(
            text = if (isEn) "Units" else "Jednostki miary",
            style = MaterialTheme.typography.titleSmall,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            MeasurementUnit.entries.forEachIndexed { idx, unit ->
                SegmentedButton(
                    selected = prefs.measurementUnit == unit,
                    onClick = { onUpdate(prefs.copy(measurementUnit = unit)) },
                    shape = SegmentedButtonDefaults.itemShape(idx, MeasurementUnit.entries.size),
                    label = { Text(unit.shortLabel()) },
                )
            }
        }
    }
}

@Composable
private fun OnboardingStepLevelAndGoal(
    prefs: UserPreferences,
    onUpdate: (UserPreferences) -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = prefs.language == AppLanguage.EN

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (isEn) "Your level & start goal" else "Twój poziom i cel na start",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = if (isEn) {
                "We'll tune hints and your first seasonal goal to match where you are today."
            } else {
                "Dopasujemy podpowiedzi oraz pierwszy cel sezonowy do Twojego obecnego poziomu."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // Poziom zaawansowania
    OnboardingCard {
        Text(
            text = if (isEn) "Current climbing level" else "Obecny poziom wspinania",
            style = MaterialTheme.typography.titleSmall,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClimberLevel.entries.forEach { level ->
                val isSelected = prefs.climberLevel == level
                Surface(
                    onClick = {
                        onUpdate(
                            prefs.copy(
                                climberLevel = level,
                                seasonGoalRopeGrade = level.suggestedRopeGrade(prefs.preferredRopeScale),
                                seasonGoalBoulderGrade = level.suggestedBoulderGrade(prefs.preferredBoulderScale),
                                showBeginnerStyleHints = level == ClimberLevel.BEGINNER || prefs.showBeginnerStyleHints,
                            ),
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else semantic.hairline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = level.label(prefs.language),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                            Text(
                                text = level.hint(prefs.language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    // Główny rejon / ścianka
    OnboardingCard {
        Text(
            text = if (isEn) "Home crag or gym (optional)" else "Główny rejon lub ścianka (opcjonalnie)",
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedTextField(
            value = prefs.homeRegion,
            onValueChange = { onUpdate(prefs.copy(homeRegion = it)) },
            placeholder = { Text(if (isEn) "e.g. Frankenjura, Arco, local gym" else "np. Jura, Tatry, lokalna ścianka") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }

    // Prosty cel sezonowy
    OnboardingCard {
        Text(
            text = if (isEn) "Season goal (routes)" else "Cel sezonowy (liczba przejść)",
            style = MaterialTheme.typography.titleSmall,
        )
        val isBoulderFocus = prefs.primaryFocus == PrimaryFocus.BOULDER
        val currentGoal = if (isBoulderFocus) prefs.seasonGoalBoulderCount else prefs.seasonGoalRopeCount
        val currentGrade = if (isBoulderFocus) prefs.seasonGoalBoulderGrade else prefs.seasonGoalRopeGrade

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = if (isEn) "Target sends" else "Docelowa liczba przejść",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = if (isEn) "Suggested grade: $currentGrade" else "Sugerowana wycena: $currentGrade",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val updated = (currentGoal - 5).coerceAtLeast(5)
                        onUpdate(
                            if (isBoulderFocus) prefs.copy(seasonGoalBoulderCount = updated)
                            else prefs.copy(seasonGoalRopeCount = updated),
                        )
                    },
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = null)
                }
                Text(
                    text = currentGoal.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                IconButton(
                    onClick = {
                        val updated = currentGoal + 5
                        onUpdate(
                            if (isBoulderFocus) prefs.copy(seasonGoalBoulderCount = updated)
                            else prefs.copy(seasonGoalRopeCount = updated),
                        )
                    },
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                }
            }
        }
    }

    // Przyjazne opisy stylów przejść
    OnboardingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = if (isEn) "Friendly style labels" else "Przyjazne opisy stylów",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = if (isEn) {
                        "Show plain explanations instead of short codes on route cards."
                    } else {
                        "Pokazuj zrozumiałe opisy (np. 1. próba) zamiast samych skrótów na kafelkach dróg."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = prefs.showBeginnerStyleHints,
                onCheckedChange = { onUpdate(prefs.copy(showBeginnerStyleHints = it)) },
            )
        }
    }
}

@Composable
private fun OnboardingCard(
    content: @Composable () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, semantic.hairline),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ScaleOptionTile(
    title: String,
    example: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else semantic.hairline,
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = example,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
