package pl.ur.wspinaczka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.CategoryAnalytics
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.ui.components.AscentStyleBadge
import pl.ur.wspinaczka.ui.components.DisciplinePill
import pl.ur.wspinaczka.ui.components.GpsSectorLine
import pl.ur.wspinaczka.ui.components.GradeSquareBadge
import pl.ur.wspinaczka.ui.components.TrendLineCanvas
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun RoutesLogScreen(
    entries: List<ClimbEntry>,
    ropeAnalytics: CategoryAnalytics,
    boulderAnalytics: CategoryAnalytics,
    onOpenProfile: (ClimbingCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var selectedDiscipline by remember { mutableStateOf<Discipline?>(null) }
    var selectedStyle by remember { mutableStateOf<AscentStyle?>(null) }

    val filteredEntries = remember(entries, query, selectedDiscipline, selectedStyle) {
        entries.filter { entry ->
            val matchesQuery = query.isBlank() ||
                entry.name.contains(query, ignoreCase = true) ||
                entry.region.contains(query, ignoreCase = true) ||
                entry.sector.contains(query, ignoreCase = true) ||
                entry.gradeDisplay.contains(query, ignoreCase = true)
            val matchesDiscipline = selectedDiscipline == null || entry.discipline == selectedDiscipline
            val matchesStyle = selectedStyle == null || entry.style == selectedStyle
            matchesQuery && matchesDiscipline && matchesStyle
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Wyszukiwarka M3 (zgodna z "search" na odręcznym szkicu)
        item {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp),
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Szukaj drogi, rejonu lub wyceny...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = "Szukaj",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Wyczyść")
                                }
                            } else {
                                Icon(
                                    Icons.Outlined.Tune,
                                    contentDescription = "Filtry",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Karuzela M3 (wykres + osobne liczniki Bouldering / Lina ze szkicu + skuteczność stylów)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    MiniTrendCarouselCard(
                        analytics = ropeAnalytics,
                        onClick = { onOpenProfile(ClimbingCategory.ROPE) },
                    )
                }
                item {
                    SplitCountersCarouselCard(
                        boulderCount = boulderAnalytics.totalAscents + entries.count { it.category == ClimbingCategory.BOULDER && it.dateLabel == "Dzisiaj" },
                        boulderMax = boulderAnalytics.currentLevel,
                        ropeCount = ropeAnalytics.totalAscents + entries.count { it.category == ClimbingCategory.ROPE && it.dateLabel == "Dzisiaj" },
                        ropeMax = ropeAnalytics.currentLevel,
                        onOpenBoulder = { onOpenProfile(ClimbingCategory.BOULDER) },
                        onOpenRope = { onOpenProfile(ClimbingCategory.ROPE) },
                    )
                }
                item {
                    StyleRateCarouselCard(
                        ropeRate = ropeAnalytics.osFlashRatePercent,
                        boulderRate = boulderAnalytics.osFlashRatePercent,
                        onClick = { onOpenProfile(ClimbingCategory.ROPE) },
                    )
                }
            }
        }

        // Filtry dyscyplin i stylów (OS/FL/RP)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                FilterChip(
                    selected = selectedDiscipline == null && selectedStyle == null,
                    onClick = {
                        selectedDiscipline = null
                        selectedStyle = null
                    },
                    label = { Text("Wszystkie") },
                )
                Discipline.entries.forEach { discipline ->
                    FilterChip(
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            selectedDiscipline = if (selectedDiscipline == discipline) null else discipline
                        },
                        label = { Text(discipline.shortLabel) },
                    )
                }
                AscentStyle.entries.forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = {
                            selectedStyle = if (selectedStyle == style) null else style
                        },
                        label = { Text(style.code, fontWeight = FontWeight.Bold) },
                    )
                }
            }
        }

        // Nagłówek listy przejść
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ostatnie przejścia",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${filteredEntries.size} wpisów",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Lista dróg i baldów
        if (filteredEntries.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("Brak przejść dla wybranych filtrów", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Zmień frazę wyszukiwania lub dodaj nowe przejście przyciskiem Quick-Log.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredEntries, key = { it.id }) { entry ->
                ClimbEntryCard(
                    entry = entry,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun MiniTrendCarouselCard(
    analytics: CategoryAnalytics,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        modifier = Modifier
            .width(244.dp)
            .height(148.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoGraph,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Trend · Lina",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "${analytics.currentLevel} → ${analytics.predictedLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            TrendLineCanvas(
                points = analytics.trendPoints,
                actualColor = MaterialTheme.colorScheme.primary,
                predictionColor = MaterialTheme.colorScheme.secondary,
                gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                showUncertaintyBand = true,
                modifier = Modifier.height(68.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Prognoza: ${analytics.predictedWindow}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Otwórz profil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SplitCountersCarouselCard(
    boulderCount: Int,
    boulderMax: String,
    ropeCount: Int,
    ropeMax: String,
    onOpenBoulder: () -> Unit,
    onOpenRope: () -> Unit,
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        modifier = Modifier
            .width(184.dp)
            .height(148.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenBoulder)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "BOULDERING",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = boulderCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "max $boulderMax",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenRope)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "LINA (SKAŁY / GÓRY)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = ropeCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "max $ropeMax",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleRateCarouselCard(
    ropeRate: Int,
    boulderRate: Int,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        ),
        modifier = Modifier
            .width(172.dp)
            .height(148.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "OS / Flash",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Lina", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$ropeRate%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Baldy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$boulderRate%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            Text(
                text = "Statystyki rozdzielone",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun ClimbEntryCard(
    entry: ClimbEntry,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isBoulder = entry.category == ClimbingCategory.BOULDER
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

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            GradeSquareBadge(
                grade = entry.gradeDisplay,
                secondaryGrade = entry.secondaryGrade,
                containerColor = badgeBg,
                contentColor = badgeFg,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(6.dp))
                    AscentStyleBadge(style = entry.style)
                }

                GpsSectorLine(
                    sector = entry.sector,
                    gpsTagged = entry.gpsTagged,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DisciplinePill(discipline = entry.discipline)
                    Text(
                        text = "${entry.attempts} ${attemptsWord(entry.attempts)} · ${entry.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.dateLabel == "Dzisiaj") semantic.ropeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun attemptsWord(count: Int): String = when {
    count == 1 -> "próba"
    count in 2..4 -> "próby"
    else -> "prób"
}
