package pl.ur.wspinaczka.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogBottomSheet(
    crags: List<CragRegion>,
    defaultRopeScale: GradeScale = GradeScale.KURTYKA,
    defaultBoulderScale: GradeScale = GradeScale.FONT,
    defaultDiscipline: Discipline = Discipline.BOULDERING,
    onAddCustomCrag: (CragRegion) -> Unit,
    onDismiss: () -> Unit,
    onSave: (ClimbEntry) -> Unit,
    onSaveMultiple: ((List<ClimbEntry>) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        QuickLogSheetContent(
            crags = crags,
            defaultRopeScale = defaultRopeScale,
            defaultBoulderScale = defaultBoulderScale,
            defaultDiscipline = defaultDiscipline,
            onAddCustomCrag = onAddCustomCrag,
            onDismiss = onDismiss,
            onSave = onSave,
            onSaveMultiple = onSaveMultiple,
        )
    }
}

@Composable
fun QuickLogSheetContent(
    crags: List<CragRegion>,
    defaultRopeScale: GradeScale = GradeScale.KURTYKA,
    defaultBoulderScale: GradeScale = GradeScale.FONT,
    defaultDiscipline: Discipline = Discipline.BOULDERING,
    onAddCustomCrag: (CragRegion) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (ClimbEntry) -> Unit,
    onSaveMultiple: ((List<ClimbEntry>) -> Unit)? = null,
    initialQuickStatsOnly: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var quickStatsOnly by remember { mutableStateOf(initialQuickStatsOnly) }
    var batchCount by remember { mutableIntStateOf(1) }
    var selectedDiscipline by remember { mutableStateOf(defaultDiscipline) }
    var routeName by remember { mutableStateOf("") }
    val initialScale = if (defaultDiscipline == Discipline.BOULDERING) defaultBoulderScale else defaultRopeScale
    var selectedScale by remember { mutableStateOf(initialScale) }
    var selectedGrade by remember { mutableStateOf(ScaleConverter.defaultGradeFor(initialScale)) }
    var selectedStyle by remember { mutableStateOf(AscentStyle.RP) }
    var attempts by remember { mutableIntStateOf(1) }
    var formationAndLength by remember { mutableStateOf("") }
    var betaNotes by remember { mutableStateOf("") }

    var showAddLocationDialog by remember { mutableStateOf(false) }
    var showLocationPickerSheet by remember { mutableStateOf(false) }
    var showStyleGuideDialog by remember { mutableStateOf(false) }

    val matchingCrags = remember(selectedDiscipline, crags) {
        crags.filter { it.discipline == selectedDiscipline }.ifEmpty { crags }
    }
    var selectedCragId by remember(matchingCrags.firstOrNull()?.id) {
        mutableStateOf(matchingCrags.first().id)
    }
    val selectedCrag = remember(matchingCrags, selectedCragId) {
        matchingCrags.find { it.id == selectedCragId } ?: matchingCrags.first()
    }

    val availableGrades = remember(selectedScale) {
        ScaleConverter.gradesFor(selectedScale)
    }

    val category = if (selectedDiscipline == Discipline.BOULDERING) {
        ClimbingCategory.BOULDER
    } else {
        ClimbingCategory.ROPE
    }

    val converted = remember(selectedScale, selectedGrade) {
        ScaleConverter.convert(selectedScale, selectedGrade)
    }
    val secondaryScale = when (selectedScale) {
        GradeScale.KURTYKA -> GradeScale.FRENCH
        GradeScale.FRENCH -> GradeScale.KURTYKA
        GradeScale.FONT -> GradeScale.V_SCALE
        GradeScale.V_SCALE -> GradeScale.FONT
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = tr("Quick-Log · Nowe przejście", "Quick-Log · New climb"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = tr("Dowolny rejon lub ścianka · szybki zapis", "Any crag or gym · quick log"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Anuluj", "Cancel"))
            }
        }

        // Przełącznik trybu: Tylko wycena (statystyki) vs Pełne szczegóły
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = quickStatsOnly,
                onClick = { quickStatsOnly = true },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                label = { Text(tr("Tylko wycena", "Grade only"), maxLines = 1) },
            )
            SegmentedButton(
                selected = !quickStatsOnly,
                onClick = { quickStatsOnly = false },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                label = { Text(tr("Szczegóły", "Detailed"), maxLines = 1) },
            )
        }

        // Dyscyplina
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Discipline.entries.forEachIndexed { index, discipline ->
                SegmentedButton(
                    selected = selectedDiscipline == discipline,
                    onClick = {
                        selectedDiscipline = discipline
                        if (discipline == Discipline.BOULDERING && selectedScale == GradeScale.KURTYKA) {
                            selectedScale = GradeScale.FONT
                            selectedGrade = "6B+"
                        } else if (discipline == Discipline.ROPE_OUTDOOR && selectedScale == GradeScale.FONT) {
                            selectedScale = GradeScale.KURTYKA
                            selectedGrade = "VI.3"
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = Discipline.entries.size,
                    ),
                    label = { Text(discipline.displayShortLabel(isEnglish()), maxLines = 1) },
                )
            }
        }

        if (!quickStatsOnly) {
        // Nazwa drogi / problemu
        OutlinedTextField(
            value = routeName,
            onValueChange = { routeName = it },
            label = { Text(tr("Nazwa drogi lub baldu", "Route or boulder name")) },
            placeholder = { Text(tr("np. Rysa z Okapem", "e.g. Overhang Crack")) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        // Lokalizacja + opcja dodania dowolnego rejonu/ścianki na świecie
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = tr("Lokalizacja / rejon", "Location / region"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                AssistChip(
                    onClick = { showAddLocationDialog = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddLocationAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = {
                        Text(
                            text = tr("Dodaj lokalizację", "Add location"),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
            }

            LocationPickerField(
                selectedCrag = selectedCrag,
                totalCount = matchingCrags.size,
                onClick = { showLocationPickerSheet = true },
            )

            val locationDetails = if (selectedCrag.latitude != null && selectedCrag.longitude != null) {
                "GPS: ${"%.4f".format(selectedCrag.latitude)}°N, ${"%.4f".format(selectedCrag.longitude)}°E · ${selectedCrag.rockType}"
            } else {
                "${selectedCrag.region} · ${selectedCrag.rockType}"
            }
            Text(
                text = locationDetails,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        }

        // Skala i pełny zakres wycen
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Skala i wycena", "Scale & grade"), style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "≈ ${converted.rangesByScale[secondaryScale]} (${secondaryScale.displayShortLabel(isEnglish())})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val visibleScales = remember(selectedDiscipline) {
                when (selectedDiscipline) {
                    Discipline.BOULDERING -> listOf(GradeScale.FONT, GradeScale.V_SCALE)
                    Discipline.ROPE_OUTDOOR -> listOf(GradeScale.KURTYKA, GradeScale.FRENCH)
                    Discipline.INDOOR -> GradeScale.entries
                }
            }
            LaunchedEffect(selectedDiscipline) {
                if (selectedScale !in visibleScales) {
                    val targetScale = if (selectedDiscipline == Discipline.BOULDERING) defaultBoulderScale else defaultRopeScale
                    selectedScale = targetScale
                    selectedGrade = ScaleConverter.defaultGradeFor(targetScale)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                val isEnScale = isEnglish()
                visibleScales.forEach { scale ->
                    FilterChip(
                        selected = selectedScale == scale,
                        onClick = {
                            selectedScale = scale
                            selectedGrade = ScaleConverter.defaultGradeFor(scale)
                        },
                        label = { Text(scale.displayShortLabel(isEnScale)) },
                    )
                }
            }
            val gradeListState = rememberLazyListState(
                initialFirstVisibleItemIndex = (availableGrades.indexOf(selectedGrade) - 2).coerceAtLeast(0),
            )
            LaunchedEffect(selectedScale) {
                val target = (availableGrades.indexOf(selectedGrade) - 2).coerceAtLeast(0)
                gradeListState.scrollToItem(target)
            }
            LazyRow(
                state = gradeListState,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(availableGrades) { grade ->
                    FilterChip(
                        selected = selectedGrade == grade,
                        onClick = { selectedGrade = grade },
                        label = { Text(grade) },
                    )
                }
            }
        }

        // Styl przejścia z przyjaznym opisem dla początkujących + liczba prób
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Styl przejścia", "Style"), style = MaterialTheme.typography.labelLarge)
                if (!quickStatsOnly) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(tr("Próby:", "Tries:"), style = MaterialTheme.typography.labelMedium)
                        FilledTonalIconButton(
                            onClick = { if (attempts > 1) attempts -= 1 },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = attempts.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        FilledTonalIconButton(
                            onClick = { attempts += 1 },
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    TextButton(
                        onClick = { showStyleGuideDialog = true },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(tr("Co oznaczają?", "What are these?"), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                AscentStyle.entries.forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = {
                            selectedStyle = style
                            if (style == AscentStyle.OS || style == AscentStyle.FL) {
                                attempts = 1
                            }
                        },
                        label = {
                            Text(
                                text = style.label,
                                fontWeight = if (selectedStyle == style) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                    )
                }
            }

            if (!quickStatsOnly) {
                Text(
                    text = "${selectedStyle.label}: ${selectedStyle.displayDescription(isEnglish())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (quickStatsOnly) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (category == ClimbingCategory.BOULDER) {
                                tr("Liczba boulderów", "Number of boulders")
                            } else {
                                tr("Liczba dróg", "Number of routes")
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = tr("Dodaj kilka sztuk jednej wyceny naraz", "Log multiple climbs of this grade at once"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        FilledTonalIconButton(
                            onClick = { batchCount = (batchCount - 1).coerceAtLeast(1) },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "×$batchCount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        FilledTonalIconButton(
                            onClick = { batchCount = (batchCount + 1).coerceAtMost(25) },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
        // Opcjonalne szczegóły przejścia
        OutlinedTextField(
            value = formationAndLength,
            onValueChange = { formationAndLength = it },
            label = { Text(tr("Długość / wpinki / formacja (opcjonalnie)", "Length / bolts / angle (optional)")) },
            placeholder = {
                Text(
                    if (category == ClimbingCategory.BOULDER) {
                        tr("np. 8 ruchów · przewieszony kant", "e.g. 8 moves · overhanging arête")
                    } else {
                        tr("np. 20 m · 8 wpinek · przewieszenie", "e.g. 20 m · 8 bolts · overhang")
                    },
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = betaNotes,
            onValueChange = { betaNotes = it },
            label = { Text(tr("Notatki z przejścia / patent (opcjonalnie)", "Notes / beta (optional)")) },
            placeholder = { Text(tr("np. Kluczowa pięta przed 5. wpinką, dobre tarcie", "e.g. Key heel hook before bolt 5")) },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        }

        Spacer(Modifier.height(2.dp))

        val isEn = isEnglish()
        Button(
            onClick = {
                val now = System.currentTimeMillis()
                if (quickStatsOnly) {
                    val baseLabel = if (category == ClimbingCategory.BOULDER) "Boulder $selectedGrade" else "${if (isEn) "Route" else "Droga"} $selectedGrade"
                    val list = List(batchCount) { idx ->
                        ClimbEntry(
                            id = "stat_${now}_$idx",
                            name = baseLabel,
                            gradeDisplay = selectedGrade,
                            secondaryGrade = converted.rangesByScale[secondaryScale] ?: "—",
                            scale = selectedScale,
                            category = category,
                            discipline = selectedDiscipline,
                            style = selectedStyle,
                            region = if (isEn) "Stats" else "Statystyki",
                            sector = if (selectedDiscipline == Discipline.INDOOR) {
                                if (isEn) "Gym · quick stat" else "Ścianka · szybki wpis"
                            } else {
                                if (isEn) "Quick stat" else "Szybki wpis"
                            },
                            attempts = attempts,
                            dateLabel = "Dzisiaj",
                            recordedAtMillis = now,
                            gpsTagged = false,
                            formation = selectedDiscipline.displayLabel(isEn),
                            lengthOrMoves = if (category == ClimbingCategory.BOULDER) "Boulder" else if (isEn) "Route" else "Droga",
                            conditions = if (isEn) "Quick stat entry" else "Szybki wpis do statystyk",
                            perceivedFeel = "—",
                            betaNotes = "",
                            coordinatesLabel = "—",
                        )
                    }
                    if (onSaveMultiple != null) {
                        onSaveMultiple(list)
                    } else {
                        list.forEach(onSave)
                    }
                } else {
                    val coordsText = if (selectedCrag.latitude != null && selectedCrag.longitude != null) {
                        "${"%.4f".format(selectedCrag.latitude)}°N, ${"%.4f".format(selectedCrag.longitude)}°E"
                    } else {
                        "${selectedCrag.region} · ${selectedCrag.rockType}"
                    }
                    val entry = ClimbEntry(
                        id = "quick_$now",
                        name = routeName.trim().ifEmpty {
                            val sec = selectedCrag.sector.substringBefore(" ·")
                            if (isEn) "New climb ($sec)" else "Nowe przejście ($sec)"
                        },
                        gradeDisplay = selectedGrade,
                        secondaryGrade = converted.rangesByScale[secondaryScale] ?: "—",
                        scale = selectedScale,
                        category = category,
                        discipline = selectedDiscipline,
                        style = selectedStyle,
                        region = selectedCrag.region,
                        sector = selectedCrag.sector,
                        attempts = attempts,
                        dateLabel = if (isEn) "Today" else "Dzisiaj",
                        recordedAtMillis = now,
                        gpsTagged = selectedCrag.latitude != null && selectedDiscipline != Discipline.INDOOR,
                        formation = "${selectedDiscipline.displayLabel(isEn)} · ${selectedCrag.rockType}",
                        lengthOrMoves = formationAndLength.trim().ifEmpty {
                            if (category == ClimbingCategory.BOULDER) {
                                if (isEn) "Boulder problem" else "Problem boulderowy"
                            } else {
                                if (isEn) "Rope route" else "Droga z liną"
                            }
                        },
                        conditions = if (isEn) "Logged via Quick-Log" else "Zapisano przez Quick-Log",
                        perceivedFeel = if (isEn) "True to grade" else "W punkt dla wyceny",
                        betaNotes = betaNotes.trim().ifEmpty {
                            if (isEn) "No notes yet — tap this card to add beta later."
                            else "Brak dodatkowych notatek z przejścia — możesz je uzupełnić po kliknięciu w kafelek drogi."
                        },
                        coordinatesLabel = coordsText,
                    )
                    onSave(entry)
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(
                text = if (quickStatsOnly) {
                    if (batchCount > 1) tr("Dodaj ×$batchCount do statystyk", "Add ×$batchCount to stats")
                    else tr("Dodaj do statystyk", "Add to stats")
                } else {
                    tr("Zapisz przejście", "Save climb")
                },
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }

    if (showLocationPickerSheet) {
        LocationPickerBottomSheet(
            crags = matchingCrags,
            selectedCragId = selectedCrag.id,
            onSelectCrag = { picked ->
                selectedCragId = picked.id
            },
            onAddNewLocation = {
                showLocationPickerSheet = false
                showAddLocationDialog = true
            },
            onDismiss = { showLocationPickerSheet = false },
        )
    }

    if (showAddLocationDialog) {
        AddCustomLocationDialog(
            initialDiscipline = selectedDiscipline,
            onDismiss = { showAddLocationDialog = false },
            onSaveLocation = { newCrag ->
                onAddCustomCrag(newCrag)
                selectedDiscipline = newCrag.discipline
                selectedCragId = newCrag.id
                showAddLocationDialog = false
            },
        )
    }

    if (showStyleGuideDialog) {
        AscentStyleGuideDialog(onDismiss = { showStyleGuideDialog = false })
    }
}
