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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.ConversionResult
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    initialScale: GradeScale = GradeScale.FRENCH,
    initialGrade: String = "7a",
    modifier: Modifier = Modifier,
) {
    var sourceScale by remember { mutableStateOf(initialScale) }
    var selectedGrade by remember { mutableStateOf(initialGrade) }
    var showScaleDetailsSheet by remember { mutableStateOf(false) }

    val isEn = isEnglish()
    val grades = remember(sourceScale) { ScaleConverter.gradesFor(sourceScale) }
    val presets = remember(sourceScale) { ScaleConverter.quickPresetsFor(sourceScale) }
    val currentIndex = remember(grades, selectedGrade) {
        grades.indexOf(selectedGrade).coerceAtLeast(0)
    }
    val conversion = remember(sourceScale, selectedGrade, isEn) {
        ScaleConverter.convert(sourceScale, selectedGrade, isEn = isEn)
    }
    val targetScales = remember(sourceScale) {
        GradeScale.entries.filter { it != sourceScale }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Karta wyboru skali źródłowej i wyceny (bez wypisywania liczby stopni)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = tr("Skala wejściowa", "Input scale"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    // 4 systemy wycen
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        val isEn = isEnglish()
                        GradeScale.entries.forEach { scale ->
                            FilterChip(
                                selected = sourceScale == scale,
                                onClick = {
                                    sourceScale = scale
                                    selectedGrade = ScaleConverter.defaultGradeFor(scale)
                                },
                                label = { Text(scale.displayShortLabel(isEn)) },
                            )
                        }
                    }

                    // Aktualnie wybrana wycena
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sourceScale.displayLabel(isEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = conversion.tierTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Text(
                                text = selectedGrade,
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    // Szybkie skoki po skali
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        presets.forEach { preset ->
                            AssistChip(
                                onClick = { selectedGrade = preset.grade },
                                label = {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }

                    // Suwak do płynnego przeliczania
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Slider(
                            value = currentIndex.toFloat(),
                            onValueChange = { value ->
                                val idx = value.roundToInt().coerceIn(0, grades.lastIndex)
                                selectedGrade = grades[idx]
                            },
                            valueRange = 0f..grades.lastIndex.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(grades.first(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(tr("Przesuń lub wybierz wycenę", "Slide or pick a grade"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(grades.last(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Pasek wszystkich wycen
                    val gradeListState = rememberLazyListState(
                        initialFirstVisibleItemIndex = (currentIndex - 2).coerceAtLeast(0),
                    )
                    LaunchedEffect(sourceScale, currentIndex) {
                        gradeListState.animateScrollToItem((currentIndex - 2).coerceAtLeast(0))
                    }
                    LazyRow(
                        state = gradeListState,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(grades) { grade ->
                            FilterChip(
                                selected = selectedGrade == grade,
                                onClick = { selectedGrade = grade },
                                label = { Text(grade) },
                            )
                        }
                    }
                }
            }
        }

        // Wyraźnie wyróżniona, klikalna karta informacji o skali i stopniu (tuż pod wyborem wyceny!)
        item {
            Surface(
                onClick = { showScaleDetailsSheet = true },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "${sourceScale.displayLabel(isEn)} · ${tr("stopień", "grade")} $selectedGrade",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = conversion.tierTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = tr("Więcej informacji o skali", "More info about this scale"),
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }

                    Text(
                        text = conversion.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f),
                    ) {
                        Text(
                            text = tr(
                                "Dotknij, aby poznać historię skali, wymagania stopnia $selectedGrade i znane drogi →",
                                "Tap to explore scale history, grade $selectedGrade demands & classic routes →",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Nagłówek wyników przedziałowych (bez zbędnego przycisku Reset)
        item {
            Text(
                text = tr("Odpowiadające przedziały", "Equivalent ranges"),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        // 3 karty wynikowe dla pozostałych skal
        items(targetScales.size) { idx ->
            val targetScale = targetScales[idx]
            val rangeValue = conversion.rangesByScale[targetScale] ?: "—"
            val isKurtyka = targetScale == GradeScale.KURTYKA
            Surface(
                onClick = { showScaleDetailsSheet = true },
                shape = RoundedCornerShape(20.dp),
                color = if (isKurtyka) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = targetScale.displayLabel(isEn),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isKurtyka) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = targetScale.displayDescription(isEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isKurtyka) {
                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Text(
                        text = rangeValue,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isKurtyka) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    if (showScaleDetailsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showScaleDetailsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            ScaleDetailsSheetContent(
                conversion = conversion,
                onDismiss = { showScaleDetailsSheet = false },
            )
        }
    }
}

@Composable
fun ScaleDetailsSheetContent(
    conversion: ConversionResult,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = conversion.sourceScale
    val isEn = isEnglish()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${scale.displayLabel(isEn)} · ${tr("stopień", "grade")} ${conversion.selectedGrade}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = conversion.tierTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        }

        // Charakterystyka wybranego stopnia i klasyczne drogi
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tr("Co oznacza poziom ${conversion.selectedGrade}?", "What does grade ${conversion.selectedGrade} mean?"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = conversion.note,
                    style = MaterialTheme.typography.bodyMedium,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text(
                    text = tr("Przykładowe drogi i punkty odniesienia:", "Benchmark routes & references:"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = conversion.typicalRoutesBenchmark,
                    style = MaterialTheme.typography.bodySmall,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column {
                        Text(
                            text = tr("Wymagania fizyczne i techniczne", "Physical & technical demands"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = conversion.physiologicalProfile,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Jak działa wybrana skala i pozostałe systemy
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tr("Historia i budowa: ${scale.label}", "History & structure: ${scale.displayLabel(true)}"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = scale.displayOriginAndRules(isEn),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = scale.displayStructureNote(isEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Dlaczego przeliczenia są przedziałowe + skrót wszystkich 4 systemów
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = tr("Dlaczego skale przeliczają się przedziałami?", "Why do grades convert as ranges?"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tr(
                        "Skale z liną (Kurtyki, Francuska) oceniają sumę trudności całej 20–35 metrowej drogi wraz z wytrzymałością, podczas gdy skale boulderowe (Font, V-Scale) mierzą intensywność kilku maksymalnych przechwytów. Dodatkowo różne rejony stosują inną surowość wycen, dlatego np. 7a odpowiada przedziałowi VI.2+ – VI.3.",
                        "Rope scales (Kurtyka, French) rate the combined effort and endurance of a full 20–35 m pitch, while boulder scales (Font, V-Scale) rate a handful of maximal moves. Crags also vary in grading style, so French 7a spans roughly VI.2+ to VI.3.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                GradeScale.entries.filter { it != scale }.forEach { other ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = other.displayLabel(isEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = conversion.rangesByScale[other] ?: "—",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = other.displayOriginAndRules(isEn),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onDismiss,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(tr("Rozumiem", "Got it"))
        }
    }
}
