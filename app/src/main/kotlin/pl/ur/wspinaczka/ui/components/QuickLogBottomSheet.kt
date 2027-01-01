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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Remove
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogBottomSheet(
    crags: List<CragRegion>,
    onDismiss: () -> Unit,
    onSave: (ClimbEntry) -> Unit,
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
            onDismiss = onDismiss,
            onSave = onSave,
        )
    }
}

@Composable
fun QuickLogSheetContent(
    crags: List<CragRegion>,
    onDismiss: () -> Unit,
    onSave: (ClimbEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDiscipline by remember { mutableStateOf(Discipline.ROPE_OUTDOOR) }
    var routeName by remember { mutableStateOf("") }
    var selectedScale by remember { mutableStateOf(GradeScale.KURTYKA) }
    var selectedGrade by remember { mutableStateOf("VI.3") }
    var selectedStyle by remember { mutableStateOf(AscentStyle.RP) }
    var attempts by remember { mutableIntStateOf(1) }

    val matchingCrags = remember(selectedDiscipline, crags) {
        crags.filter { it.discipline == selectedDiscipline }.ifEmpty { crags }
    }
    var selectedCrag by remember(matchingCrags) { mutableStateOf(matchingCrags.first()) }

    val availableGrades = remember(selectedScale) {
        when (selectedScale) {
            GradeScale.KURTYKA -> listOf("VI", "VI+", "VI.1", "VI.1+", "VI.2", "VI.2+", "VI.3", "VI.3+", "VI.4")
            GradeScale.FRENCH -> listOf("6a", "6a+", "6b", "6b+", "6c", "6c+", "7a", "7a+", "7b")
            GradeScale.FONT -> listOf("6A", "6A+", "6B", "6B+", "6C", "6C+", "7A", "7A+")
            GradeScale.V_SCALE -> listOf("V2", "V3", "V4", "V5", "V6", "V7")
        }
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        text = "Quick-Log · 10 sekund",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Szybki wpis przejścia z podpowiedzią GPS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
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
                            selectedGrade = "VI.2+"
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = Discipline.entries.size,
                    ),
                    label = { Text(discipline.shortLabel, maxLines = 1) },
                )
            }
        }

        // Nazwa drogi / problemu
        OutlinedTextField(
            value = routeName,
            onValueChange = { routeName = it },
            label = { Text("Nazwa drogi lub baldu") },
            placeholder = { Text("np. Rysa z Okapem") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        // Podpowiedź GPS z lokalnego JSON (Audyt #4)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    text = "Rejon / sektor (lokalna baza GPS)",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                matchingCrags.forEach { crag ->
                    val isSelected = selectedCrag.id == crag.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCrag = crag },
                        label = { Text(crag.sector, maxLines = 1) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else {
                            null
                        },
                    )
                }
            }
            Text(
                text = "GPS offline: ${"%.4f".format(selectedCrag.latitude)}°N, ${"%.4f".format(selectedCrag.longitude)}°E · ${selectedCrag.rockType}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Skala i wycena
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Skala i wycena", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "≈ ${converted.rangesByScale[secondaryScale]} (${secondaryScale.shortLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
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
            val gradeListState = rememberLazyListState(
                initialFirstVisibleItemIndex = (availableGrades.indexOf(selectedGrade) - 2).coerceAtLeast(0),
            )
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

        // Styl przejścia + liczba wstawek (Audyt: wymagane pola OS/FL/RP)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Styl przejścia", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AscentStyle.entries.forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = {
                                selectedStyle = style
                                if (style == AscentStyle.OS || style == AscentStyle.FL) {
                                    attempts = 1
                                }
                            },
                            label = { Text(style.code, fontWeight = FontWeight.Bold) },
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("Wstawki", style = MaterialTheme.typography.labelLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { if (attempts > 1) attempts -= 1 },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Mniej prób", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = attempts.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    FilledTonalIconButton(
                        onClick = { attempts += 1 },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Więcej prób", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = {
                val entry = ClimbEntry(
                    id = "quick_${System.currentTimeMillis()}",
                    name = routeName.trim().ifEmpty { "Nowe przejście (${selectedCrag.sector.substringBefore(" ·")})" },
                    gradeDisplay = selectedGrade,
                    secondaryGrade = converted.rangesByScale[secondaryScale] ?: "—",
                    scale = selectedScale,
                    category = category,
                    discipline = selectedDiscipline,
                    style = selectedStyle,
                    region = selectedCrag.region,
                    sector = selectedCrag.sector,
                    attempts = attempts,
                    dateLabel = "Dzisiaj",
                    gpsTagged = selectedDiscipline != Discipline.INDOOR,
                )
                onSave(entry)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Zapisz przejście", style = MaterialTheme.typography.titleSmall)
        }
    }
}
