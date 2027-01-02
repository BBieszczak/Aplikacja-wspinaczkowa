package pl.ur.wspinaczka.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import pl.ur.wspinaczka.data.CategoryAnalytics
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import pl.ur.wspinaczka.ui.components.TrendLineCanvas
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun ProfilePredictionScreen(
    selectedCategory: ClimbingCategory,
    onSelectCategory: (ClimbingCategory) -> Unit,
    ropeAnalytics: CategoryAnalytics,
    boulderAnalytics: CategoryAnalytics,
    displayName: String = "Bartosz Bieszczak",
    initials: String = "BB",
    homeRegion: String = "Jura, Sokoliki, Tatry · FlyWall",
    initialRopeGoalCount: Int = 50,
    initialRopeCompletedCount: Int = 32,
    initialRopeGoalGrade: String = "VI.4",
    initialBoulderGoalCount: Int = 80,
    initialBoulderCompletedCount: Int = 54,
    initialBoulderGoalGrade: String = "7A",
    onSaveSeasonGoal: (category: ClimbingCategory, completedCount: Int, targetCount: Int, targetGrade: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val analytics = if (selectedCategory == ClimbingCategory.ROPE) ropeAnalytics else boulderAnalytics
    val actualColor = if (selectedCategory == ClimbingCategory.ROPE) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    val predictionColor = MaterialTheme.colorScheme.tertiary
    val maxPyramidCount = (analytics.pyramid.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

    var showEditGoalDialog by remember { mutableStateOf(false) }
    var ropeGoalCount by remember(initialRopeGoalCount) { mutableIntStateOf(initialRopeGoalCount) }
    var ropeCompletedCount by remember(initialRopeCompletedCount) { mutableIntStateOf(initialRopeCompletedCount) }
    var ropeGoalGrade by remember(initialRopeGoalGrade) { mutableStateOf(initialRopeGoalGrade) }
    var boulderGoalCount by remember(initialBoulderGoalCount) { mutableIntStateOf(initialBoulderGoalCount) }
    var boulderCompletedCount by remember(initialBoulderCompletedCount) { mutableIntStateOf(initialBoulderCompletedCount) }
    var boulderGoalGrade by remember(initialBoulderGoalGrade) { mutableStateOf(initialBoulderGoalGrade) }

    val activeGoalCount = if (selectedCategory == ClimbingCategory.ROPE) ropeGoalCount else boulderGoalCount
    val activeCompletedCount = if (selectedCategory == ClimbingCategory.ROPE) ropeCompletedCount else boulderCompletedCount
    val activeGoalGrade = if (selectedCategory == ClimbingCategory.ROPE) ropeGoalGrade else boulderGoalGrade

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Karta profilu wspinacza
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairline),
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.dp, semantic.hairline, CircleShape),
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = homeRegion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Ścisłe rozdzielenie statystyk Lina vs Bouldering (Audyt #2)
        item {
            val isEn = isEnglish()
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ClimbingCategory.entries.forEachIndexed { index, category ->
                    SegmentedButton(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ClimbingCategory.entries.size,
                        ),
                        label = { Text(category.displayLabel(isEn)) },
                    )
                }
            }
        }

        // Prosty cel sezonowy użytkownika
        item {
            SeasonalGoalCard(
                category = selectedCategory,
                completedAscents = activeCompletedCount,
                targetAscents = activeGoalCount,
                targetGrade = activeGoalGrade,
                accentColor = actualColor,
                onEditClick = { showEditGoalDialog = true },
            )
        }

        // Kafelek KPI: predykcja kolejnego poziomu
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selectedCategory == ClimbingCategory.ROPE) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (isEnglish()) {
                            "FORM FORECAST · ${selectedCategory.displayLabel(true).uppercase()}"
                        } else {
                            "PREDYKCJA FORMY · ${selectedCategory.label.uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = analytics.currentLevel,
                            style = MaterialTheme.typography.displaySmall,
                            color = actualColor,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = analytics.predictedLevel,
                            style = MaterialTheme.typography.displaySmall,
                            color = predictionColor,
                        )
                    }
                    Text(
                        text = if (analytics.totalAscents < 2) {
                            tr(
                                "Okno gotowości: ${analytics.predictedWindow} — dodaj przejścia, aby uruchomić prognozę.",
                                "Readiness window: ${analytics.predictedWindow} — log climbs to unlock your forecast.",
                            )
                        } else {
                            tr(
                                "Realistyczne okno gotowości: ${analytics.predictedWindow} (model nieliniowy z pasmem niepewności)",
                                "Realistic readiness window: ${analytics.predictedWindow} (non-linear model with uncertainty band)",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 3 mniejsze kafelki KPI
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SmallKpiCard(
                    icon = Icons.Outlined.AutoGraph,
                    value = "${analytics.osFlashRatePercent}%",
                    label = "OS / Flash",
                    modifier = Modifier.weight(1f),
                )
                SmallKpiCard(
                    icon = Icons.Outlined.Schedule,
                    value = analytics.sessionsPerWeek,
                    label = tr("Częstotliwość", "Frequency"),
                    modifier = Modifier.weight(1f),
                )
                SmallKpiCard(
                    icon = Icons.Outlined.Speed,
                    value = analytics.avgAttemptsToSend,
                    label = tr("Śr. wstawek", "Avg. tries"),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Wykres trendu z nieliniową krzywą i strefą niepewności
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr("Wykres trendu i prognoza", "Trend & forecast"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot(color = actualColor, label = tr("Historia", "History"))
                            LegendDot(color = predictionColor, label = tr("Prognoza", "Forecast"))
                        }
                    }

                    if (analytics.trendPoints.size >= 2) {
                        TrendLineCanvas(
                            points = analytics.trendPoints,
                            actualColor = actualColor,
                            predictionColor = predictionColor,
                            gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                            showUncertaintyBand = true,
                            modifier = Modifier.height(175.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val lastActual = analytics.trendPoints.lastOrNull { !it.isPrediction } ?: analytics.trendPoints.first()
                            val labelsToShow = listOf(
                                analytics.trendPoints.first(),
                                analytics.trendPoints[analytics.trendPoints.size / 2],
                                lastActual,
                                analytics.trendPoints.last(),
                            )
                            labelsToShow.forEach { point ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = point.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (point.label == "Teraz" || point.label == "Now") FontWeight.Bold else FontWeight.Normal,
                                        color = if (point.isPrediction) predictionColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = point.gradeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = tr(
                                    "Dodaj co najmniej 2 przejścia w tej kategorii, aby zobaczyć swój prawdziwy wykres trendu.",
                                    "Log at least 2 climbs in this category to unlock your real trend chart.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }

                    Text(
                        text = analytics.summaryNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Piramida trudności
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr("Piramida trudności", "Grade pyramid"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (isEnglish()) "${analytics.totalAscents} total" else "${analytics.totalAscents} łącznie",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (analytics.pyramid.isEmpty()) {
                        Text(
                            text = tr(
                                "Twoja piramida trudności pojawi się po dodaniu pierwszego wpisu.",
                                "Your grade pyramid will appear after you log your first climb.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        analytics.pyramid.forEachIndexed { idx, bar ->
                            val ratio = (bar.count.toFloat() / maxPyramidCount).coerceIn(0.06f, 1f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = bar.grade,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(46.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(if (idx == 0) predictionColor else actualColor),
                                    )
                                }
                                Text(
                                    text = bar.count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(30.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditGoalDialog) {
        EditSeasonalGoalDialog(
            category = selectedCategory,
            initialCompleted = activeCompletedCount,
            initialTarget = activeGoalCount,
            initialGrade = activeGoalGrade,
            onDismiss = { showEditGoalDialog = false },
            onSave = { newCompleted, newTarget, newGrade ->
                if (selectedCategory == ClimbingCategory.ROPE) {
                    ropeCompletedCount = newCompleted
                    ropeGoalCount = newTarget
                    ropeGoalGrade = newGrade
                } else {
                    boulderCompletedCount = newCompleted
                    boulderGoalCount = newTarget
                    boulderGoalGrade = newGrade
                }
                onSaveSeasonGoal(selectedCategory, newCompleted, newTarget, newGrade)
                showEditGoalDialog = false
            },
        )
    }
}

@Composable
private fun SmallKpiCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SeasonalGoalCard(
    category: ClimbingCategory,
    completedAscents: Int,
    targetAscents: Int,
    targetGrade: String,
    accentColor: Color,
    onEditClick: () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val safeTarget = targetAscents.coerceAtLeast(1)
    val ratio = (completedAscents.toFloat() / safeTarget).coerceIn(0f, 1f)
    val percent = (ratio * 100f).roundToInt()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, semantic.hairline),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${tr("Cel sezonowy", "Season goal")} · ${category.displayLabel(isEnglish())}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(
                    onClick = onEditClick,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Edytuj", "Edit"), style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = if (isEnglish()) {
                            "$completedAscents / $safeTarget sends ($percent%)"
                        } else {
                            "$completedAscents / $safeTarget przejść ($percent%)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${tr("Wycena docelowa", "Target grade")}: $targetGrade",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { ratio },
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
            )
        }
    }
}

@Composable
private fun EditSeasonalGoalDialog(
    category: ClimbingCategory,
    initialCompleted: Int,
    initialTarget: Int,
    initialGrade: String,
    onDismiss: () -> Unit,
    onSave: (completed: Int, target: Int, grade: String) -> Unit,
) {
    var completed by remember(initialCompleted) { mutableIntStateOf(initialCompleted) }
    var target by remember(initialTarget) { mutableIntStateOf(initialTarget) }
    var grade by remember(initialGrade) { mutableStateOf(initialGrade) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${tr("Cel sezonowy", "Season goal")} · ${category.displayLabel(isEnglish())}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = tr("Ustaw prosty cel, który chcesz śledzić w tym sezonie.", "Set a simple goal to track this season."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr("Zrobione przejścia:", "Completed sends:"), style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { completed = (completed - 1).coerceAtLeast(0) }) {
                            Icon(Icons.Outlined.Remove, contentDescription = tr("Zmniejsz", "Decrease"))
                        }
                        Text(
                            text = completed.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        IconButton(onClick = { completed += 1 }) {
                            Icon(Icons.Outlined.Add, contentDescription = tr("Zwiększ", "Increase"))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr("Cel (liczba przejść):", "Target (sends):"), style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { target = (target - 5).coerceAtLeast(5) }) {
                            Icon(Icons.Outlined.Remove, contentDescription = tr("Zmniejsz cel", "Decrease goal"))
                        }
                        Text(
                            text = target.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        IconButton(onClick = { target += 5 }) {
                            Icon(Icons.Outlined.Add, contentDescription = tr("Zwiększ cel", "Increase goal"))
                        }
                    }
                }

                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text(tr("Docelowa wycena", "Target grade")) },
                    placeholder = { Text(tr("np. VI.4, 7b+, 7A", "e.g. 7b+, V7, 7A")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(completed, target, grade.trim().ifEmpty { initialGrade }) },
                shape = CircleShape,
            ) {
                Text(tr("Zapisz", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Anuluj", "Cancel"))
            }
        },
    )
}
