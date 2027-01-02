package pl.ur.wspinaczka.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.ProjectRoute
import pl.ur.wspinaczka.data.ProjectUpdateLog
import pl.ur.wspinaczka.data.SampleDataEn
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.SegmentUnit
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import pl.ur.wspinaczka.ui.components.AddCustomLocationDialog
import pl.ur.wspinaczka.ui.components.DisciplinePill
import pl.ur.wspinaczka.ui.components.GpsSectorLine
import pl.ur.wspinaczka.ui.components.GradeSquareBadge
import pl.ur.wspinaczka.ui.components.LocationPickerBottomSheet
import pl.ur.wspinaczka.ui.components.LocationPickerField
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    projects: List<ProjectRoute>,
    onUpdateProject: (ProjectRoute) -> Unit,
    onMarkCompleted: (ProjectRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEnList = isEnglish()
    val tabs = listOf(tr("Wszystkie", "All"), tr("Lina", "Rope"), "Bouldering")
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedProjectId by remember { mutableStateOf<String?>(null) }

    val selectedProject = remember(projects, selectedProjectId) {
        projects.find { it.id == selectedProjectId }
    }

    val filteredProjects = remember(projects, selectedTabIndex) {
        when (selectedTabIndex) {
            1 -> projects.filter { it.category == ClimbingCategory.ROPE }
            2 -> projects.filter { it.category == ClimbingCategory.BOULDER }
            else -> projects
        }
    }

    val avgPercent = remember(projects) {
        if (projects.isEmpty()) 0 else projects.map { it.routeCompletionPercent }.average().roundToInt()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Karta podsumowania celów
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish()) {
                                "Active projects: ${projects.size} · avg $avgPercent%"
                            } else {
                                "Aktywne projekty: ${projects.size} · śr. $avgPercent%"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = tr(
                                "Procent wyliczany z liczby zrobionych wpinek lub ruchów. Reguluj je przyciskami -/+ lub w szczegółach.",
                                "Progress is calculated from completed bolts or moves. Adjust with -/+ or inside details.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        // Przełącznik kategorii
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        label = { Text(label) },
                    )
                }
            }
        }

        if (filteredProjects.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text(
                            text = tr("Wszystkie cele w tej kategorii zaliczone!", "All goals in this category are done!"),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr(
                                "Przełącz zakładkę lub dodaj nowy cel przyciskiem „Nowy projekt”.",
                                "Switch tabs or add a new goal using “New project”.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredProjects, key = { it.id }) { rawProject ->
                val project = SampleDataEn.localizeProject(rawProject, isEnList)
                ProjectCard(
                    project = project,
                    onAdjustCompletedSegments = { newDone ->
                        val clamped = newDone.coerceIn(0, rawProject.totalSegments)
                        if (clamped != rawProject.completedSegments) {
                            val quickLog = ProjectUpdateLog(
                                id = "quick_seg_${System.currentTimeMillis()}",
                                dateLabel = if (isEnList) "Today" else "Dzisiaj",
                                previousCompletedSegments = rawProject.completedSegments,
                                newCompletedSegments = clamped,
                                totalSegments = rawProject.totalSegments,
                                segmentUnit = rawProject.segmentUnit,
                                sessionAttempts = 0,
                                note = if (isEnList) {
                                    "Quick progress update: $clamped / ${rawProject.segmentUnit.formatCount(rawProject.totalSegments, true)}."
                                } else {
                                    "Szybka zmiana postępu na karcie: $clamped / ${rawProject.segmentUnit.formatCount(rawProject.totalSegments)}."
                                },
                            )
                            onUpdateProject(
                                rawProject.copy(
                                    completedSegments = clamped,
                                    highPointLabel = if (isEnList) {
                                        "$clamped of ${rawProject.segmentUnit.formatCount(rawProject.totalSegments, true)}"
                                    } else {
                                        "$clamped z ${rawProject.segmentUnit.formatCount(rawProject.totalSegments)}"
                                    },
                                    history = listOf(quickLog) + rawProject.history,
                                )
                            )
                        }
                    },
                    onOpenDetails = { selectedProjectId = rawProject.id },
                    onMarkCompleted = { onMarkCompleted(rawProject) },
                )
            }
        }
    }

    // Arkusz szczegółów projektu, regulacji wpinek/ruchów, dodatkowych informacji i historii zmian
    selectedProject?.let { project ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedProjectId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            ProjectDetailSheetContent(
                project = project,
                onDismiss = { selectedProjectId = null },
                onSaveProject = { updated ->
                    onUpdateProject(updated)
                },
                onMarkCompleted = {
                    selectedProjectId = null
                    onMarkCompleted(project)
                },
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: ProjectRoute,
    onAdjustCompletedSegments: (Int) -> Unit,
    onOpenDetails: () -> Unit,
    onMarkCompleted: () -> Unit,
) {
    val isBoulder = project.category == ClimbingCategory.BOULDER
    val accentColor = if (isBoulder) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val badgeBg = if (isBoulder) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val badgeFg = if (isBoulder) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val percent = project.routeCompletionPercent

    Surface(
        onClick = onOpenDetails,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GradeSquareBadge(
                    grade = project.grade,
                    secondaryGrade = project.secondaryGrade,
                    containerColor = badgeBg,
                    contentColor = badgeFg,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = tr("Szczegóły projektu", "Project details"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    GpsSectorLine(sector = project.sector, gpsTagged = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isEnCard = isEnglish()
                        DisciplinePill(discipline = project.discipline)
                        val attemptsTxt = if (isEnCard) {
                            if (project.attempts == 1) "1 try" else "${project.attempts} tries"
                        } else {
                            "${project.attempts} ${projectAttemptsWord(project.attempts)}"
                        }
                        Text(
                            text = "${project.segmentUnit.formatCount(project.totalSegments, isEnCard)} · $attemptsTxt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Bezpośrednia regulacja zrobionych wpinek / ruchów + automatycznie wyliczony %
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val isEnCard = isEnglish()
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tr("Zrobione", "Done")}: ${project.displaySegmentsProgressLabel(isEnCard)} ($percent%)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                            )
                            Text(
                                text = project.highPointLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilledTonalIconButton(
                                onClick = { onAdjustCompletedSegments(project.completedSegments - 1) },
                                enabled = project.completedSegments > 0,
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = tr("Mniej", "Less"), modifier = Modifier.size(16.dp))
                            }
                            FilledTonalIconButton(
                                onClick = { onAdjustCompletedSegments(project.completedSegments + 1) },
                                enabled = project.completedSegments < project.totalSegments,
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = tr("Więcej", "More"), modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (percent / 100f).coerceIn(0f, 1f) },
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Crux: ${project.cruxNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isEnglish()) {
                        "History: ${project.history.size} ${if (project.history.size == 1) "entry" else "entries"} · tap to edit bolts/moves & beta"
                    } else {
                        "Historia zmian: ${project.history.size} ${historyEntriesWord(project.history.size)} · dotknij po edycję wpinek/ruchów i bety"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onOpenDetails,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(5.dp))
                    Text(tr("Wpinki / Info", "Progress / Info"))
                }
                Button(
                    onClick = onMarkCompleted,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(5.dp))
                    Text(tr("Zaliczone!", "Sent!"))
                }
            }
        }
    }
}

@Composable
fun ProjectDetailSheetContent(
    project: ProjectRoute,
    onDismiss: () -> Unit,
    onSaveProject: (ProjectRoute) -> Unit,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = listOf("Wpinki / Ruchy", "Dodatkowe info", "Historia (${project.history.size})")
    var activeSection by remember { mutableIntStateOf(0) }

    // Regulowane przez użytkownika wpinki lub ruchy -> automatycznie obliczają %
    var editedUnit by remember(project.id, project.segmentUnit) {
        mutableStateOf(project.segmentUnit)
    }
    var editedTotalSegments by remember(project.id, project.totalSegments) {
        mutableIntStateOf(project.totalSegments.coerceAtLeast(1))
    }
    var editedCompletedSegments by remember(project.id, project.completedSegments) {
        mutableIntStateOf(project.completedSegments.coerceIn(0, project.totalSegments.coerceAtLeast(1)))
    }
    var newHighPoint by remember(project.id, project.highPointLabel) {
        mutableStateOf(project.highPointLabel)
    }
    var sessionAttempts by remember(project.id) { mutableIntStateOf(1) }
    var sessionNote by remember(project.id) { mutableStateOf("") }

    val calculatedPercent = remember(editedCompletedSegments, editedTotalSegments) {
        ((editedCompletedSegments.toFloat() / editedTotalSegments.coerceAtLeast(1)) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
    }

    // Pola dodatkowych informacji o projekcie
    var editedCrux by remember(project.id, project.cruxNote) {
        mutableStateOf(project.cruxNote)
    }
    var editedBeta by remember(project.id, project.betaNotes) {
        mutableStateOf(project.betaNotes)
    }
    var editedGear by remember(project.id, project.gearAndConditionsNote) {
        mutableStateOf(project.gearAndConditionsNote)
    }

    val isBoulder = project.category == ClimbingCategory.BOULDER
    val badgeBg = if (isBoulder) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val badgeFg = if (isBoulder) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Nagłówek projektu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GradeSquareBadge(
                grade = project.grade,
                secondaryGrade = project.secondaryGrade,
                containerColor = badgeBg,
                contentColor = badgeFg,
            )
            val isEnSheet = isEnglish()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                val attemptsTxt = if (isEnSheet) {
                    if (project.attempts == 1) "1 try" else "${project.attempts} tries"
                } else {
                    "${project.attempts} ${projectAttemptsWord(project.attempts)}"
                }
                Text(
                    text = "${project.displaySegmentsProgressLabel(isEnSheet)} (${project.routeCompletionPercent}%) · $attemptsTxt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        }

        // Przełącznik zakładek w szczegółach projektu
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            sections.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = activeSection == idx,
                    onClick = { activeSection = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = sections.size),
                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }

        when (activeSection) {
            // 0: Regulacja liczby wpinek / ruchów -> automatyczny % drogi
            0 -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Wybór jednostki: Wpinki vs Ruchy
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = tr("Jednostka podziału drogi", "Progress unit"),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "$editedCompletedSegments/$editedTotalSegments = $calculatedPercent%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentUnit.entries.forEachIndexed { idx, unit ->
                                SegmentedButton(
                                    selected = editedUnit == unit,
                                    onClick = { editedUnit = unit },
                                    shape = SegmentedButtonDefaults.itemShape(idx, SegmentUnit.entries.size),
                                    label = {
                                        Text(
                                            if (unit == SegmentUnit.BOLTS) tr("Wpinki / przeloty", "Bolts / draws")
                                            else tr("Ruchy / przechwyty", "Moves / holds"),
                                        )
                                    },
                                )
                            }
                        }

                        // Łączna liczba wpinek / ruchów na całym projekcie (regulowana przez użytkownika)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEnglish()) "Total ${editedUnit.displayGenitive(true)} on route" else "Łącznie ${editedUnit.genitiveLabel} na drodze",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = tr("Ustaw całkowitą liczbę dla tego projektu", "Set the total count for this project"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        if (editedTotalSegments > 1) {
                                            editedTotalSegments -= 1
                                            if (editedCompletedSegments > editedTotalSegments) {
                                                editedCompletedSegments = editedTotalSegments
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Remove, contentDescription = tr("Mniej", "Less"), modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = editedTotalSegments.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                FilledTonalIconButton(
                                    onClick = { editedTotalSegments += 1 },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = tr("Więcej", "More"), modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Ile wpinek / ruchów użytkownik zrobił (suwak + przyciski -/+)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEnglish()) "Completed ${editedUnit.displayGenitive(true)}" else "Zrobione ${editedUnit.plural2to4}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = tr("Automatycznie wylicza $calculatedPercent% postępu", "Automatically calculates $calculatedPercent% progress"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        if (editedCompletedSegments > 0) editedCompletedSegments -= 1
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Remove, contentDescription = tr("Mniej", "Less"), modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = editedCompletedSegments.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                FilledTonalIconButton(
                                    onClick = {
                                        if (editedCompletedSegments < editedTotalSegments) editedCompletedSegments += 1
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = tr("Więcej", "More"), modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Slider(
                            value = editedCompletedSegments.toFloat(),
                            onValueChange = {
                                editedCompletedSegments = it.roundToInt().coerceIn(0, editedTotalSegments)
                            },
                            valueRange = 0f..editedTotalSegments.toFloat(),
                            steps = (editedTotalSegments - 1).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )

                        OutlinedTextField(
                            value = newHighPoint,
                            onValueChange = { newHighPoint = it },
                            label = { Text(tr("Opis najwyższego punktu (opcjonalnie)", "High-point description (optional)")) },
                            placeholder = { Text(tr("np. Połączony dół do 8. wpinki przed strzałem", "e.g. Linked to bolt 8 before top throw")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Liczba prób na danej sesji (informacyjna, nie zmienia %)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(tr("Wstawki na tej sesji", "Tries this session"), style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = tr("Tylko statystyka prób (nie wpływa na %)", "Stats only (does not affect %)"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalIconButton(
                                    onClick = { if (sessionAttempts > 0) sessionAttempts -= 1 },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Outlined.Remove, contentDescription = tr("Mniej", "Less"), modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = sessionAttempts.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                FilledTonalIconButton(
                                    onClick = { sessionAttempts += 1 },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = tr("Więcej", "More"), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = sessionNote,
                            onValueChange = { sessionNote = it },
                            label = { Text(tr("Notatka z sesji", "Session note")) },
                            placeholder = { Text(tr("np. Zrobione 8/10 wpinek po zmianie ustawienia stóp", "e.g. Linked 8/10 bolts after new foot beta")) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        val isEnSave = isEnglish()
                        Button(
                            onClick = {
                                if (editedCompletedSegments >= editedTotalSegments) {
                                    onMarkCompleted()
                                } else {
                                    val logEntry = ProjectUpdateLog(
                                        id = "log_${System.currentTimeMillis()}",
                                        dateLabel = if (isEnSave) "Today" else "Dzisiaj",
                                        previousCompletedSegments = project.completedSegments.coerceAtMost(editedTotalSegments),
                                        newCompletedSegments = editedCompletedSegments,
                                        totalSegments = editedTotalSegments,
                                        segmentUnit = editedUnit,
                                        sessionAttempts = sessionAttempts,
                                        note = sessionNote.trim().ifEmpty {
                                            if (isEnSave) "Progress: $editedCompletedSegments / ${editedUnit.formatCount(editedTotalSegments, true)} ($calculatedPercent%)."
                                            else "Postęp: $editedCompletedSegments / ${editedUnit.formatCount(editedTotalSegments)} ($calculatedPercent%)."
                                        },
                                    )
                                    val updated = project.copy(
                                        segmentUnit = editedUnit,
                                        totalSegments = editedTotalSegments,
                                        completedSegments = editedCompletedSegments,
                                        highPointLabel = newHighPoint.trim().ifEmpty {
                                            if (isEnSave) "$editedCompletedSegments of ${editedUnit.formatCount(editedTotalSegments, true)}"
                                            else "$editedCompletedSegments z ${editedUnit.formatCount(editedTotalSegments)}"
                                        },
                                        attempts = project.attempts + sessionAttempts,
                                        history = listOf(logEntry) + project.history,
                                    )
                                    onSaveProject(updated)
                                    sessionNote = ""
                                    activeSection = 2
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (editedCompletedSegments >= editedTotalSegments) {
                                    if (isEnSave) "$editedTotalSegments/$editedTotalSegments (100%) — Mark as sent!"
                                    else "$editedTotalSegments/$editedTotalSegments (100%) — Oznacz jako zaliczone!"
                                } else {
                                    if (isEnSave) "Save progress ($editedCompletedSegments/$editedTotalSegments · $calculatedPercent%)"
                                    else "Zapisz postęp ($editedCompletedSegments/$editedTotalSegments · $calculatedPercent%)"
                                },
                            )
                        }
                    }
                }
            }

            // 1: Dodatkowe informacje o projekcie
            1 -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = tr("Szczegółowe informacje i patenty", "Details & beta notes"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedTextField(
                            value = editedCrux,
                            onValueChange = { editedCrux = it },
                            label = { Text(tr("Kluczowa trudność (Crux)", "Key difficulty (Crux)")) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = editedBeta,
                            onValueChange = { editedBeta = it },
                            label = { Text(tr("Rozpisana beta (odcinki, resty, sekwencje)", "Detailed beta (links, rests, sequences)")) },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = editedGear,
                            onValueChange = { editedGear = it },
                            label = { Text(tr("Sprzęt, ekspresy, pora dnia i warunki", "Gear, quickdraws, time of day & conditions")) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        val isEnInfo = isEnglish()
                        Button(
                            onClick = {
                                val infoLog = ProjectUpdateLog(
                                    id = "info_${System.currentTimeMillis()}",
                                    dateLabel = if (isEnInfo) "Today" else "Dzisiaj",
                                    previousCompletedSegments = project.completedSegments,
                                    newCompletedSegments = project.completedSegments,
                                    totalSegments = project.totalSegments,
                                    segmentUnit = project.segmentUnit,
                                    sessionAttempts = 0,
                                    note = if (isEnInfo) "Updated project details (beta, crux or gear)."
                                    else "Zaktualizowano dodatkowe informacje (betę, crux lub sprzęt).",
                                )
                                onSaveProject(
                                    project.copy(
                                        cruxNote = editedCrux.trim().ifEmpty { project.cruxNote },
                                        betaNotes = editedBeta.trim().ifEmpty { project.betaNotes },
                                        gearAndConditionsNote = editedGear.trim().ifEmpty { project.gearAndConditionsNote },
                                        history = listOf(infoLog) + project.history,
                                    )
                                )
                                activeSection = 2
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Zapisz dodatkowe informacje", "Save details"))
                        }
                    }
                }
            }

            // 2: Historia zmian wpinek/ruchów i sesji
            2 -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = tr("Historia zmian wpinek / ruchów", "Progress history"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        project.history.forEachIndexed { index, log ->
                            val deltaSeg = log.newCompletedSegments - log.previousCompletedSegments
                            val badgeLabel = if (deltaSeg != 0) {
                                "${log.previousCompletedSegments}/${log.totalSegments} → ${log.newCompletedSegments}/${log.totalSegments} (${log.newPercent}%)"
                            } else {
                                "${log.newCompletedSegments}/${log.totalSegments} (${log.newPercent}%)"
                            }
                            val badgeColor = when {
                                deltaSeg > 0 -> MaterialTheme.colorScheme.secondaryContainer
                                deltaSeg < 0 -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                            val badgeTextColor = when {
                                deltaSeg > 0 -> MaterialTheme.colorScheme.onSecondaryContainer
                                deltaSeg < 0 -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (log.sessionAttempts > 0) {
                                            "${log.dateLabel} · +${log.sessionAttempts} ${projectAttemptsWord(log.sessionAttempts)}"
                                        } else {
                                            "${log.dateLabel} · Aktualizacja"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = badgeColor,
                                    ) {
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeTextColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = log.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (index < project.history.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProjectBottomSheet(
    crags: List<CragRegion>,
    defaultRopeScale: GradeScale = GradeScale.KURTYKA,
    defaultBoulderScale: GradeScale = GradeScale.FONT,
    onAddCustomCrag: (CragRegion) -> Unit,
    onDismiss: () -> Unit,
    onAddProject: (ProjectRoute) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddLocationDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        var selectedDiscipline by remember { mutableStateOf(Discipline.ROPE_OUTDOOR) }
        var name by remember { mutableStateOf("") }
        var selectedScale by remember { mutableStateOf(defaultRopeScale) }
        var selectedGrade by remember { mutableStateOf(ScaleConverter.defaultGradeFor(defaultRopeScale)) }
        var segmentUnit by remember { mutableStateOf(SegmentUnit.BOLTS) }
        var totalSegments by remember { mutableIntStateOf(10) }
        var completedSegments by remember { mutableIntStateOf(0) }
        var highPoint by remember { mutableStateOf("") }
        var crux by remember { mutableStateOf("") }
        var betaAndGear by remember { mutableStateOf("") }
        var showMoreOptions by remember { mutableStateOf(false) }

        val matchingCrags = remember(selectedDiscipline, crags) {
            crags.filter { it.discipline == selectedDiscipline }.ifEmpty { crags }
        }
        var selectedCragId by remember(matchingCrags.firstOrNull()?.id) {
            mutableStateOf(matchingCrags.first().id)
        }
        val selectedCrag = remember(matchingCrags, selectedCragId) {
            matchingCrags.find { it.id == selectedCragId } ?: matchingCrags.first()
        }
        var showLocationPickerSheet by remember { mutableStateOf(false) }

        val grades = remember(selectedScale) { ScaleConverter.gradesFor(selectedScale) }
        val category = if (selectedDiscipline == Discipline.BOULDERING) ClimbingCategory.BOULDER else ClimbingCategory.ROPE
        val secondaryScale = when (selectedScale) {
            GradeScale.KURTYKA -> GradeScale.FRENCH
            GradeScale.FRENCH -> GradeScale.KURTYKA
            GradeScale.FONT -> GradeScale.V_SCALE
            GradeScale.V_SCALE -> GradeScale.FONT
        }
        val converted = remember(selectedScale, selectedGrade) {
            ScaleConverter.convert(selectedScale, selectedGrade)
        }
        val initialPercent = ((completedSegments.toFloat() / totalSegments.coerceAtLeast(1)) * 100f).roundToInt()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Nowy projekt wspinaczkowy", "New climbing project"), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) { Text(tr("Anuluj", "Cancel")) }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Discipline.entries.forEachIndexed { idx, discipline ->
                    SegmentedButton(
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            selectedDiscipline = discipline
                            if (discipline == Discipline.BOULDERING) {
                                selectedScale = defaultBoulderScale
                                selectedGrade = ScaleConverter.defaultGradeFor(defaultBoulderScale)
                                segmentUnit = SegmentUnit.MOVES
                                totalSegments = 8
                                completedSegments = 0
                            } else {
                                selectedScale = defaultRopeScale
                                selectedGrade = ScaleConverter.defaultGradeFor(defaultRopeScale)
                                segmentUnit = SegmentUnit.BOLTS
                                totalSegments = 10
                                completedSegments = 0
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = Discipline.entries.size),
                        label = { Text(discipline.shortLabel) },
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr("Nazwa projektu", "Project name")) },
                placeholder = { Text(tr("np. Chiński Maharadża", "e.g. Dream Line")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Skala i docelowa wycena (dopasowane do dyscypliny)
            val visibleProjectScales = remember(selectedDiscipline) {
                when (selectedDiscipline) {
                    Discipline.BOULDERING -> listOf(GradeScale.FONT, GradeScale.V_SCALE)
                    Discipline.ROPE_OUTDOOR -> listOf(GradeScale.KURTYKA, GradeScale.FRENCH)
                    Discipline.INDOOR -> GradeScale.entries
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                val isEnScale = isEnglish()
                visibleProjectScales.forEach { scale ->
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

            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = (grades.indexOf(selectedGrade) - 2).coerceAtLeast(0),
            )
            LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(grades) { g ->
                    FilterChip(
                        selected = selectedGrade == g,
                        onClick = { selectedGrade = g },
                        label = { Text(g) },
                    )
                }
            }

            // Opcjonalne szczegóły ukryte domyślnie (progressive disclosure)
            TextButton(
                onClick = { showMoreOptions = !showMoreOptions },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (showMoreOptions) {
                        tr("▲ Ukryj dodatkowe szczegóły", "▲ Hide optional details")
                    } else {
                        tr("+ Więcej szczegółów (lokalizacja, wpinki, beta)", "+ More details (location, bolts, beta)")
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            if (showMoreOptions) {
            // Lokalizacja + własny region
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Lokalizacja", "Location"), style = MaterialTheme.typography.labelLarge)
                AssistChip(
                    onClick = { showAddLocationDialog = true },
                    leadingIcon = {
                        Icon(Icons.Outlined.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(tr("Dodaj lokalizację", "Add location"), style = MaterialTheme.typography.labelSmall) },
                )
            }

            LocationPickerField(
                selectedCrag = selectedCrag,
                totalCount = matchingCrags.size,
                onClick = { showLocationPickerSheet = true },
            )

            // Wpinki lub ruchy -> automatyczny % projektu
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentUnit.entries.forEachIndexed { idx, unit ->
                            SegmentedButton(
                                selected = segmentUnit == unit,
                                onClick = { segmentUnit = unit },
                                shape = SegmentedButtonDefaults.itemShape(idx, SegmentUnit.entries.size),
                                label = { Text(if (unit == SegmentUnit.BOLTS) tr("Wpinki", "Bolts") else tr("Ruchy", "Moves")) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (isEnglish()) "Total ${segmentUnit.displayGenitive(true)}:" else "Łącznie ${segmentUnit.genitiveLabel}:",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    if (totalSegments > 1) {
                                        totalSegments -= 1
                                        if (completedSegments >= totalSegments) {
                                            completedSegments = (totalSegments - 1).coerceAtLeast(0)
                                        }
                                    }
                                },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Text(totalSegments.toString(), fontWeight = FontWeight.Bold)
                            FilledTonalIconButton(
                                onClick = { totalSegments += 1 },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(tr("Zrobione dotychczas:", "Done so far:"), style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "$completedSegments / $totalSegments ($initialPercent%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = completedSegments.toFloat(),
                        onValueChange = { completedSegments = it.roundToInt().coerceIn(0, (totalSegments - 1).coerceAtLeast(0)) },
                        valueRange = 0f..(totalSegments - 1).coerceAtLeast(1).toFloat(),
                    )
                }
            }

            OutlinedTextField(
                value = highPoint,
                onValueChange = { highPoint = it },
                label = { Text(tr("Opis high-pointu (opcjonalnie)", "High-point note (optional)")) },
                placeholder = { Text(tr("np. Czysto do półki przed cruksem", "e.g. Clean to ledge below crux")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = crux,
                onValueChange = { crux = it },
                label = { Text(tr("Crux (kluczowe miejsce)", "Crux (key move)")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = betaAndGear,
                onValueChange = { betaAndGear = it },
                label = { Text(tr("Dodatkowe informacje (beta, sprzęt, warunki)", "Notes (beta, gear, conditions)")) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            }

            val isEnAdd = isEnglish()
            Button(
                onClick = {
                    val cleanName = name.trim().ifEmpty {
                        val sec = selectedCrag.sector.substringBefore(" ·")
                        if (isEnAdd) "New project ($sec)" else "Nowy projekt ($sec)"
                    }
                    val cleanHighPoint = highPoint.trim().ifEmpty {
                        if (isEnAdd) "$completedSegments of ${segmentUnit.formatCount(totalSegments, true)}"
                        else "$completedSegments z ${segmentUnit.formatCount(totalSegments)}"
                    }
                    val newProj = ProjectRoute(
                        id = "proj_${System.currentTimeMillis()}",
                        name = cleanName,
                        grade = selectedGrade,
                        secondaryGrade = converted.rangesByScale[secondaryScale] ?: "—",
                        scale = selectedScale,
                        category = category,
                        discipline = selectedDiscipline,
                        region = selectedCrag.region,
                        sector = selectedCrag.sector,
                        attempts = if (completedSegments > 0) 1 else 0,
                        segmentUnit = segmentUnit,
                        totalSegments = totalSegments,
                        completedSegments = completedSegments,
                        highPointLabel = cleanHighPoint,
                        cruxNote = crux.trim().ifEmpty {
                            if (isEnAdd) "To be dialed on the next session" else "Do dokładnego rozczytania na kolejnej sesji"
                        },
                        betaNotes = betaAndGear.trim().ifEmpty {
                            if (isEnAdd) "No beta notes yet — add them inside project details."
                            else "Brak spisanej bety — uzupełnij w szczegółach projektu."
                        },
                        gearAndConditionsNote = "${if (isEnAdd) "Area" else "Rejon"}: ${selectedCrag.sector} (${selectedCrag.rockType})",
                        history = listOf(
                            ProjectUpdateLog(
                                id = "init_${System.currentTimeMillis()}",
                                dateLabel = if (isEnAdd) "Today" else "Dzisiaj",
                                previousCompletedSegments = 0,
                                newCompletedSegments = completedSegments,
                                totalSegments = totalSegments,
                                segmentUnit = segmentUnit,
                                sessionAttempts = if (completedSegments > 0) 1 else 0,
                                note = if (isEnAdd) "Project created · start: $completedSegments / ${segmentUnit.formatCount(totalSegments, true)} ($initialPercent%)."
                                else "Utworzono projekt · stan początkowy: $completedSegments / ${segmentUnit.formatCount(totalSegments)} ($initialPercent%).",
                            )
                        ),
                    )
                    onAddProject(newProj)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(tr("Dodaj projekt do listy", "Add project"))
            }
        }

        if (showLocationPickerSheet) {
            LocationPickerBottomSheet(
                crags = matchingCrags,
                selectedCragId = selectedCrag.id,
                onSelectCrag = { picked -> selectedCragId = picked.id },
                onAddNewLocation = {
                    showLocationPickerSheet = false
                    showAddLocationDialog = true
                },
                onDismiss = { showLocationPickerSheet = false },
            )
        }
    }

    if (showAddLocationDialog) {
        AddCustomLocationDialog(
            onDismiss = { showAddLocationDialog = false },
            onSaveLocation = { newCrag ->
                onAddCustomCrag(newCrag)
                showAddLocationDialog = false
            },
        )
    }
}

private fun projectAttemptsWord(count: Int): String = when {
    count == 1 -> "wstawka"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "wstawki"
    else -> "wstawek"
}

private fun historyEntriesWord(count: Int): String = when {
    count == 1 -> "wpis"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "wpisy"
    else -> "wpisów"
}
