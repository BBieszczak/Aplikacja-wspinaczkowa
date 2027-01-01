package pl.ur.wspinaczka.ui.screens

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Save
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
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.ProjectRoute
import pl.ur.wspinaczka.data.ProjectUpdateLog
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.ui.components.DisciplinePill
import pl.ur.wspinaczka.ui.components.GpsSectorLine
import pl.ur.wspinaczka.ui.components.GradeSquareBadge
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    projects: List<ProjectRoute>,
    onUpdateProject: (ProjectRoute) -> Unit,
    onMarkCompleted: (ProjectRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf("Wszystkie", "Lina", "Bouldering")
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Karta podsumowania celów
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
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
                            text = "Aktywne projekty: ${projects.size} · śr. $avgPercent% drogi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Postęp mierzony realnym % przewspinanej drogi. Dotknij karty, aby edytować info i sprawdzić historię zmian.",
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
                        Text("Wszystkie cele w tej kategorii zaliczone!", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Przełącz zakładkę lub dodaj nowy cel przyciskiem „Nowy projekt”.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredProjects, key = { it.id }) { project ->
                ProjectCard(
                    project = project,
                    onOpenDetails = { selectedProjectId = project.id },
                    onMarkCompleted = { onMarkCompleted(project) },
                )
            }
        }
    }

    // Arkusz szczegółów projektu, edycji % drogi, dodatkowych informacji i historii zmian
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

    val lastDelta = project.history.firstOrNull()?.let { it.newPercent - it.previousPercent }

    Surface(
        onClick = onOpenDetails,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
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
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Szczegóły projektu",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    GpsSectorLine(sector = project.sector, gpsTagged = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DisciplinePill(discipline = project.discipline)
                        Text(
                            text = "${project.totalSegmentsLabel} · ${project.attempts} ${projectAttemptsWord(project.attempts)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Pasek postępu oparty na realnym % przewspinanej drogi (nie na wstawkach!)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Zrobione odcinki drogi: ${project.highPointLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (lastDelta != null && lastDelta != 0) {
                            val sign = if (lastDelta > 0) "+" else ""
                            Text(
                                text = "($sign$lastDelta%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        Text(
                            text = "${project.routeCompletionPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (project.routeCompletionPercent / 100f).coerceIn(0f, 1f) },
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Crux: ${project.cruxNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                    )
                    Text(
                        text = "Historia zmian: ${project.history.size} sesji · dotknij, aby dodać info lub zmienić %",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
                    Text("Postęp % i info")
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
                    Text("Zaliczone!")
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
    val sections = listOf("Sesja i %", "Dodatkowe info", "Historia (${project.history.size})")
    var activeSection by remember { mutableIntStateOf(0) }

    // Pola aktualizacji postępu (% zrobionej drogi niezależnie od wstawek)
    var newPercent by remember(project.id, project.routeCompletionPercent) {
        mutableIntStateOf(project.routeCompletionPercent)
    }
    var newHighPoint by remember(project.id, project.highPointLabel) {
        mutableStateOf(project.highPointLabel)
    }
    var sessionAttempts by remember(project.id) { mutableIntStateOf(1) }
    var sessionNote by remember(project.id) { mutableStateOf("") }

    // Pola dodatkowych informacji o projekcie
    var editedSegments by remember(project.id, project.totalSegmentsLabel) {
        mutableStateOf(project.totalSegmentsLabel)
    }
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${project.sector} · ${project.routeCompletionPercent}% drogi (${project.attempts} ${projectAttemptsWord(project.attempts)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Zamknij")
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
            // 0: Aktualizacja % zrobionej drogi i zapis nowej sesji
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Ile % drogi masz przewspinane?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Wstawki nie zmieniają automatycznie % postępu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "$newPercent%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        Slider(
                            value = newPercent.toFloat(),
                            onValueChange = { newPercent = (it / 5f).roundToInt() * 5 },
                            valueRange = 0f..100f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )

                        // Szybkie progi procentowe
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                        ) {
                            listOf(25, 50, 65, 75, 85, 95, 100).forEach { pct ->
                                FilterChip(
                                    selected = newPercent == pct,
                                    onClick = { newPercent = pct },
                                    label = { Text("$pct%") },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = newHighPoint,
                            onValueChange = { newHighPoint = it },
                            label = { Text("Osiągnięty odcinek / high-point") },
                            placeholder = { Text("np. 8 z 10 wpinek · połączony dół z cruksem") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Liczba prób na danej sesji (informacyjna)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Wstawki na tej sesji", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = "Doliczane wyłącznie do licznika prób",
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
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Remove, contentDescription = "Mniej", modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = sessionAttempts.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                FilledTonalIconButton(
                                    onClick = { sessionAttempts += 1 },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Więcej", modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = sessionNote,
                            onValueChange = { sessionNote = it },
                            label = { Text("Notatka z sesji (co zmieniono / wypracowano)") },
                            placeholder = { Text("np. Nowa sekwencja stóp przed 7. wpinką dała +10% drogi") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Button(
                            onClick = {
                                if (newPercent >= 100) {
                                    onMarkCompleted()
                                } else {
                                    val logEntry = ProjectUpdateLog(
                                        id = "log_${System.currentTimeMillis()}",
                                        dateLabel = "Dzisiaj",
                                        previousPercent = project.routeCompletionPercent,
                                        newPercent = newPercent,
                                        sessionAttempts = sessionAttempts,
                                        note = sessionNote.trim().ifEmpty {
                                            "Aktualizacja postępu drogi: ${project.routeCompletionPercent}% → $newPercent% (${newHighPoint.trim()})"
                                        },
                                    )
                                    val updated = project.copy(
                                        routeCompletionPercent = newPercent,
                                        highPointLabel = newHighPoint.trim().ifEmpty { project.highPointLabel },
                                        attempts = project.attempts + sessionAttempts,
                                        history = listOf(logEntry) + project.history,
                                    )
                                    onSaveProject(updated)
                                    sessionNote = ""
                                    activeSection = 2 // pokaż dopisaną zmianę w historii
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (newPercent >= 100) "100% — Oznacz projekt jako zaliczony!" else "Zapisz sesję i aktualizuj % drogi")
                        }
                    }
                }
            }

            // 1: Dodatkowe informacje o projekcie (beta, crux, sprzęt i warunki)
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
                                text = "Szczegółowe informacje i patenty",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedTextField(
                            value = editedSegments,
                            onValueChange = { editedSegments = it },
                            label = { Text("Długość / wpinki / ruchy") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = editedCrux,
                            onValueChange = { editedCrux = it },
                            label = { Text("Kluczowa trudność (Crux)") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = editedBeta,
                            onValueChange = { editedBeta = it },
                            label = { Text("Rozpisana beta (odcinki, resty, sekwencje)") },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = editedGear,
                            onValueChange = { editedGear = it },
                            label = { Text("Sprzęt, ekspresy, pora dnia i warunki") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Button(
                            onClick = {
                                val infoLog = ProjectUpdateLog(
                                    id = "info_${System.currentTimeMillis()}",
                                    dateLabel = "Dzisiaj",
                                    previousPercent = project.routeCompletionPercent,
                                    newPercent = project.routeCompletionPercent,
                                    sessionAttempts = 0,
                                    note = "Zaktualizowano dodatkowe informacje (betę, crux lub sprzęt).",
                                )
                                onSaveProject(
                                    project.copy(
                                        totalSegmentsLabel = editedSegments.trim().ifEmpty { project.totalSegmentsLabel },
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
                            Text("Zapisz dodatkowe informacje")
                        }
                    }
                }
            }

            // 2: Historia zmian i sesji na projekcie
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
                                text = "Historia zmian i postępu % drogi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        project.history.forEachIndexed { index, log ->
                            val delta = log.newPercent - log.previousPercent
                            val deltaLabel = when {
                                delta > 0 -> "${log.previousPercent}% → ${log.newPercent}% (+$delta%)"
                                delta < 0 -> "${log.previousPercent}% → ${log.newPercent}% ($delta%)"
                                else -> "${log.newPercent}% (bez zmiany %)"
                            }
                            val badgeColor = when {
                                delta > 0 -> MaterialTheme.colorScheme.secondaryContainer
                                delta < 0 -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                            val badgeTextColor = when {
                                delta > 0 -> MaterialTheme.colorScheme.onSecondaryContainer
                                delta < 0 -> MaterialTheme.colorScheme.onErrorContainer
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
                                            "${log.dateLabel} · Edycja notatek"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = badgeColor,
                                    ) {
                                        Text(
                                            text = deltaLabel,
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
    onDismiss: () -> Unit,
    onAddProject: (ProjectRoute) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        var selectedDiscipline by remember { mutableStateOf(Discipline.ROPE_OUTDOOR) }
        var name by remember { mutableStateOf("") }
        var selectedScale by remember { mutableStateOf(GradeScale.KURTYKA) }
        var selectedGrade by remember { mutableStateOf("VI.4") }
        var initialPercent by remember { mutableIntStateOf(25) }
        var segments by remember { mutableStateOf("") }
        var highPoint by remember { mutableStateOf("") }
        var crux by remember { mutableStateOf("") }
        var betaAndGear by remember { mutableStateOf("") }

        val matchingCrags = remember(selectedDiscipline, crags) {
            crags.filter { it.discipline == selectedDiscipline }.ifEmpty { crags }
        }
        var selectedCrag by remember(matchingCrags) { mutableStateOf(matchingCrags.first()) }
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
                Text("Nowy projekt wspinaczkowy", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onDismiss) { Text("Anuluj") }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Discipline.entries.forEachIndexed { idx, discipline ->
                    SegmentedButton(
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            selectedDiscipline = discipline
                            if (discipline == Discipline.BOULDERING) {
                                selectedScale = GradeScale.FONT
                                selectedGrade = "7A"
                            } else {
                                selectedScale = GradeScale.KURTYKA
                                selectedGrade = "VI.4"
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
                label = { Text("Nazwa projektu") },
                placeholder = { Text("np. Chiński Maharadża") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                matchingCrags.forEach { crag ->
                    FilterChip(
                        selected = selectedCrag.id == crag.id,
                        onClick = { selectedCrag = crag },
                        label = { Text(crag.sector) },
                    )
                }
            }

            // Skala i docelowa wycena
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                GradeScale.entries.forEach { scale ->
                    FilterChip(
                        selected = selectedScale == scale,
                        onClick = {
                            selectedScale = scale
                            selectedGrade = ScaleConverter.defaultGradeFor(scale)
                        },
                        label = { Text(scale.shortLabel) },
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

            // Początkowy % zrobionej drogi
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Początkowy postęp (% zrobionej drogi)", style = MaterialTheme.typography.labelLarge)
                    Text("$initialPercent%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = initialPercent.toFloat(),
                    onValueChange = { initialPercent = (it / 5f).roundToInt() * 5 },
                    valueRange = 0f..95f,
                    steps = 18,
                )
            }

            OutlinedTextField(
                value = segments,
                onValueChange = { segments = it },
                label = { Text("Długość / liczba wpinek lub ruchów") },
                placeholder = { Text("np. 22 m · 9 wpinek") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = highPoint,
                onValueChange = { highPoint = it },
                label = { Text("Aktualny high-point / zrobione odcinki") },
                placeholder = { Text("np. Do 4. wpinki czysto, rozpoznana góra") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = crux,
                onValueChange = { crux = it },
                label = { Text("Crux (kluczowe miejsce)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = betaAndGear,
                onValueChange = { betaAndGear = it },
                label = { Text("Dodatkowe informacje (beta, sprzęt, warunki)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    val cleanName = name.trim().ifEmpty { "Nowy projekt (${selectedCrag.sector.substringBefore(" ·")})" }
                    val cleanHighPoint = highPoint.trim().ifEmpty { "$initialPercent% przewspinanej drogi" }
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
                        attempts = if (initialPercent > 0) 1 else 0,
                        routeCompletionPercent = initialPercent,
                        highPointLabel = cleanHighPoint,
                        totalSegmentsLabel = segments.trim().ifEmpty {
                            if (category == ClimbingCategory.BOULDER) "Problem boulderowy" else "Droga skałkowa"
                        },
                        cruxNote = crux.trim().ifEmpty { "Do dokładnego rozczytania na kolejnej sesji" },
                        betaNotes = betaAndGear.trim().ifEmpty { "Brak spisanej bety — uzupełnij w szczegółach projektu po patentowaniu." },
                        gearAndConditionsNote = "Rejon: ${selectedCrag.sector} (${selectedCrag.rockType})",
                        history = listOf(
                            ProjectUpdateLog(
                                id = "init_${System.currentTimeMillis()}",
                                dateLabel = "Dzisiaj",
                                previousPercent = 0,
                                newPercent = initialPercent,
                                sessionAttempts = if (initialPercent > 0) 1 else 0,
                                note = "Utworzono projekt · początkowy stan: $cleanHighPoint.",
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
                Text("Dodaj projekt do listy")
            }
        }
    }
}

private fun projectAttemptsWord(count: Int): String = when {
    count == 1 -> "wstawka"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "wstawki"
    else -> "wstawek"
}
