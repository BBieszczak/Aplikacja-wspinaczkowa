package pl.ur.wspinaczka.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.SafetyTopic
import pl.ur.wspinaczka.data.SkillItem
import pl.ur.wspinaczka.data.SkillTier
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillsScreen(
    skills: List<SkillItem>,
    preferredScale: GradeScale,
    onSelectPreferredScale: (GradeScale) -> Unit,
    safetyTopics: List<SafetyTopic>,
    disclaimerAccepted: Boolean,
    onToggleSkill: (String) -> Unit,
    onAcceptDisclaimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTier by remember { mutableStateOf<SkillTier?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedSkillId by remember { mutableStateOf<String?>(null) }
    var pendingTopic by remember { mutableStateOf<SafetyTopic?>(null) }
    var openedTopic by remember { mutableStateOf<SafetyTopic?>(null) }

    val categories = remember(skills) {
        skills.map { it.categoryLabel }.distinct()
    }
    val selectedSkill = remember(skills, selectedSkillId) {
        skills.find { it.id == selectedSkillId }
    }

    val filteredSkills = remember(skills, selectedTier, selectedCategory) {
        skills.filter { item ->
            val tierOk = selectedTier == null || item.tier == selectedTier
            val catOk = selectedCategory == null || item.categoryLabel == selectedCategory
            tierOk && catOk
        }
    }
    val masteredCount = remember(skills) { skills.count { it.mastered } }
    val masteryRatio = remember(skills, masteredCount) {
        if (skills.isEmpty()) 0f else masteredCount.toFloat() / skills.size
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Karta postępu + wybór preferowanej skali przez użytkownika
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FitnessCenter,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Baza Techniki i Biomechaniki",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Opanowano $masteredCount z ${skills.size} umiejętności · dotknij karty po pełny przewodnik",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { masteryRatio },
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Twoja preferowana skala wycen:",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            GradeScale.entries.forEachIndexed { idx, scale ->
                                SegmentedButton(
                                    selected = preferredScale == scale,
                                    onClick = { onSelectPreferredScale(scale) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = GradeScale.entries.size,
                                    ),
                                    label = {
                                        Text(
                                            text = scale.shortLabel,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filtry poziomów w wybranej przez użytkownika skali
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        selected = selectedTier == null,
                        onClick = { selectedTier = null },
                        label = { Text("Wszystkie poziomy (${skills.size})") },
                    )
                    SkillTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = if (selectedTier == tier) null else tier },
                            label = { Text("${tier.title}: ${tier.rangeFor(preferredScale)}") },
                        )
                    }
                }

                // Filtry kategorii technicznych
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Wszystkie działy") },
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat) },
                        )
                    }
                }
            }
        }

        // Lista szczegółowych kart kompetencji
        items(filteredSkills, key = { it.id }) { skill ->
            SkillCard(
                skill = skill,
                preferredScale = preferredScale,
                onOpenDetails = { selectedSkillId = skill.id },
                onToggleMastered = { onToggleSkill(skill.id) },
            )
        }

        // Sekcja ze szkicu: Węzły i Asekuracja + obowiązkowy disclaimer PZA/UIAA
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Węzły i Asekuracja",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        item {
            SafetyWarningBanner(
                accepted = disclaimerAccepted,
                onReviewClick = { pendingTopic = safetyTopics.firstOrNull() },
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                safetyTopics.forEach { topic ->
                    SafetyTopicCard(
                        topic = topic,
                        locked = !disclaimerAccepted,
                        onClick = {
                            if (disclaimerAccepted) {
                                openedTopic = topic
                            } else {
                                pendingTopic = topic
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Rozbudowany przewodnik po umiejętności po kliknięciu w kafelek
    selectedSkill?.let { skill ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedSkillId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            SkillDetailSheetContent(
                skill = skill,
                preferredScale = preferredScale,
                onToggleMastered = { onToggleSkill(skill.id) },
                onDismiss = { selectedSkillId = null },
            )
        }
    }

    // Dialog obowiązkowego ostrzeżenia PZA/UIAA
    pendingTopic?.let { topicToOpen ->
        SafetyDisclaimerDialog(
            onDismiss = { pendingTopic = null },
            onAccept = {
                onAcceptDisclaimer()
                pendingTopic = null
                openedTopic = topicToOpen
            },
        )
    }

    // Podgląd wybranego tematu bezpieczeństwa po akceptacji disclaimera
    openedTopic?.let { topic ->
        SafetyTopicDetailsDialog(
            topic = topic,
            onDismiss = { openedTopic = null },
        )
    }
}

@Composable
private fun SkillCard(
    skill: SkillItem,
    preferredScale: GradeScale,
    onOpenDetails: () -> Unit,
    onToggleMastered: () -> Unit,
) {
    Surface(
        onClick = onOpenDetails,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            IconButton(
                onClick = onToggleMastered,
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = if (skill.mastered) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (skill.mastered) "Opanowane" else "Do wypracowania",
                    tint = if (skill.mastered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "${preferredScale.shortLabel}: ${skill.gradeRangeFor(preferredScale)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = skill.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Pełny opis umiejętności",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Text(
                    text = skill.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    text = skill.shortSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "${skill.stepByStepExecution.size} kroki wykonania · ${skill.commonMistakes.size} typowe błędy · ${skill.trainingDrills.size} ćwiczenia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkillDetailSheetContent(
    skill: SkillItem,
    preferredScale: GradeScale,
    onToggleMastered: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Nagłówek przewodnika
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${skill.tier.title} · ${skill.gradeRangeFor(preferredScale)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = skill.categoryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = skill.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Zamknij")
            }
        }

        // Przedział trudności we wszystkich 4 skalach (z podświetleniem preferowanej)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Zakres trudności w 4 skalach",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GradeScale.entries.forEach { scale ->
                        val isPreferred = scale == preferredScale
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPreferred) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            ) {
                                Text(
                                    text = scale.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPreferred) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Text(
                                    text = skill.gradeRangeFor(scale),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPreferred) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Biomechanika i zasada działania
        SkillSectionCard(title = "Biomechanika i mechanika ruchu") {
            Text(
                text = skill.biomechanicsDetail,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Gdzie stosować: ${skill.whenToUse}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
            )
        }

        // Wykonanie krok po kroku
        SkillSectionCard(title = "Jak wykonać krok po kroku") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                skill.stepByStepExecution.forEachIndexed { idx, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Najczęstsze błędy
        SkillSectionCard(title = "Najczęstsze błędy do unikania") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                skill.commonMistakes.forEach { mistake ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Text(
                            text = mistake,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Ćwiczenia praktyczne i kryterium opanowania
        SkillSectionCard(title = "Ćwiczenia treningowe (drille)") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                skill.trainingDrills.forEach { drill ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "• $drill",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Kryterium zaliczenia",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            text = skill.masteryBenchmark,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Button(
            onClick = onToggleMastered,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Icon(
                imageVector = if (skill.mastered) Icons.Outlined.RadioButtonUnchecked else Icons.Outlined.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (skill.mastered) "Cofnij oznaczenie „Opanowane”" else "Oznacz umiejętność jako opanowaną"
            )
        }
    }
}

@Composable
private fun SkillSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun SafetyWarningBanner(
    accepted: Boolean,
    onReviewClick: () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (accepted) MaterialTheme.colorScheme.tertiaryContainer else semantic.warningContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onReviewClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (accepted) Icons.Outlined.Shield else Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = if (accepted) MaterialTheme.colorScheme.onTertiaryContainer else semantic.onWarningContainer,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (accepted) "Zastrzeżenie PZA/UIAA zaakceptowane" else "Wymagane potwierdzenie bezpieczeństwa",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (accepted) MaterialTheme.colorScheme.onTertiaryContainer else semantic.onWarningContainer,
                )
                Text(
                    text = "Materiały mają wyłącznie charakter poglądowy i nie zastępują kursu pod okiem instruktora PZA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = (if (accepted) MaterialTheme.colorScheme.onTertiaryContainer else semantic.onWarningContainer).copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
private fun SafetyTopicCard(
    topic: SafetyTopic,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Icon(
                        imageVector = if (locked) Icons.Outlined.Lock else Icons.Outlined.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = topic.group,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (locked) "Dotknij, aby przeczytać zastrzeżenie PZA/UIAA." else "Wytyczne poglądowe PZA / UIAA",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SafetyDisclaimerDialog(
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = semantic.warningContainer,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = semantic.onWarningContainer,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(28.dp),
                )
            }
        },
        title = {
            Text(
                text = "Ważne zastrzeżenie bezpieczeństwa",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Wspinaczka i asekuracja wiążą się z bezpośrednim ryzykiem poważnego wypadku. Błąd w wiązaniu węzła lub obsłudze przyrządu grozi utratą zdrowia albo życia.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = "• Treści w aplikacji mają wyłącznie charakter poglądowy.\n• Nie zastępują szkolenia pod okiem instruktora PZA.\n• Materiały opieramy o wytyczne PZA / UIAA.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onAccept) {
                Text("Rozumiem i akceptuję")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        },
    )
}

@Composable
private fun SafetyTopicDetailsDialog(
    topic: SafetyTopic,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(topic.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(topic.summary, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                topic.keyRules.forEach { rule ->
                    Text(
                        text = "• $rule",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = topic.referenceStandard,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Zamknij")
            }
        },
    )
}
