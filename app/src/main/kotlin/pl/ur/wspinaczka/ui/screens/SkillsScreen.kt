package pl.ur.wspinaczka.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TaskAlt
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
import androidx.compose.runtime.mutableIntStateOf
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
import pl.ur.wspinaczka.data.SampleDataEn
import pl.ur.wspinaczka.data.SkillItem
import pl.ur.wspinaczka.data.SkillTier
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillsScreen(
    skills: List<SkillItem>,
    preferredScale: GradeScale,
    onSelectPreferredScale: (GradeScale) -> Unit,
    safetyTopics: List<SafetyTopic>,
    disclaimerAccepted: Boolean,
    warmupDoneIds: Set<String>? = null,
    onWarmupDoneIdsChange: ((Set<String>) -> Unit)? = null,
    onToggleSkill: (String) -> Unit,
    onAcceptDisclaimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEn = isEnglish()
    val localizedSkills = remember(skills, isEn) {
        skills.map { SampleDataEn.localizeSkill(it, isEn) }
    }
    val localizedSafetyTopics = remember(safetyTopics, isEn) {
        safetyTopics.map { SampleDataEn.localizeSafetyTopic(it, isEn) }
    }

    var selectedTier by remember { mutableStateOf<SkillTier?>(null) }
    var selectedCategory by remember(isEn) { mutableStateOf<String?>(null) }
    var selectedSkillId by remember { mutableStateOf<String?>(null) }
    var pendingTopic by remember(isEn) { mutableStateOf<SafetyTopic?>(null) }
    var openedTopic by remember(isEn) { mutableStateOf<SafetyTopic?>(null) }
    var showWarmupSheet by remember { mutableStateOf(false) }
    var localWarmupDoneIds by remember { mutableStateOf(setOf<String>()) }
    val activeWarmupDoneIds = warmupDoneIds ?: localWarmupDoneIds
    val updateWarmupDoneIds: (Set<String>) -> Unit = { updated ->
        localWarmupDoneIds = updated
        onWarmupDoneIdsChange?.invoke(updated)
    }

    val categories = remember(localizedSkills) {
        localizedSkills.map { it.categoryLabel }.distinct()
    }
    val selectedSkill = remember(localizedSkills, selectedSkillId) {
        localizedSkills.find { it.id == selectedSkillId }
    }

    val filteredSkills = remember(localizedSkills, selectedTier, selectedCategory) {
        localizedSkills.filter { item ->
            val tierOk = selectedTier == null || item.tier == selectedTier
            val catOk = selectedCategory == null || item.categoryLabel == selectedCategory
            tierOk && catOk
        }
    }
    val masteredCount = remember(localizedSkills) { localizedSkills.count { it.mastered } }
    val masteryRatio = remember(localizedSkills, masteredCount) {
        if (localizedSkills.isEmpty()) 0f else masteredCount.toFloat() / localizedSkills.size
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Wyeksponowany hero kafelek rozgrzewki na samej górze
        item {
            WarmupChecklistCard(
                doneCount = activeWarmupDoneIds.size,
                totalCount = DefaultWarmupSteps.size,
                onClick = { showWarmupSheet = true },
            )
        }

        // Karta postępu + wybór preferowanej skali przez użytkownika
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
                                text = tr("Baza Techniki i Biomechaniki", "Technique & Biomechanics Base"),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (isEnglish()) {
                                    "Mastered $masteredCount of ${skills.size} skills · tap a card for the full guide"
                                } else {
                                    "Opanowano $masteredCount z ${skills.size} umiejętności · dotknij karty po pełny przewodnik"
                                },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${tr("Skala", "Scale")}: ${preferredScale.displayLabel(isEnglish())}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = {
                                val scales = GradeScale.entries
                                val next = scales[(scales.indexOf(preferredScale) + 1) % scales.size]
                                onSelectPreferredScale(next)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        ) {
                            Text(tr("Zmień", "Switch"), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Poradniki do Węzłów i Asekuracji wyeksponowane od razu na górze (z ochroną disclaimerem PZA/UIAA)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr("Poradniki: Węzły i Asekuracja", "Guides: Knots & Belaying"),
                    style = MaterialTheme.typography.titleMedium,
                )
                SafetyWarningBanner(
                    accepted = disclaimerAccepted,
                    onReviewClick = { pendingTopic = localizedSafetyTopics.firstOrNull() },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    localizedSafetyTopics.forEach { topic ->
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

        // Filtry poziomów w wybranej przez użytkownika skali
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tr("Umiejętności techniczne wg wyceny", "Technical skills by grade"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    val isEn = isEnglish()
                    FilterChip(
                        selected = selectedTier == null,
                        onClick = { selectedTier = null },
                        label = { Text(if (isEn) "All levels (${skills.size})" else "Wszystkie poziomy (${skills.size})") },
                    )
                    SkillTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = if (selectedTier == tier) null else tier },
                            label = { Text("${tier.displayTitle(isEn)}: ${tier.rangeFor(preferredScale)}") },
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(tr("Wszystkie działy", "All categories")) },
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
    }

    // Rozbudowany przewodnik po umiejętności technicznej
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

    // Rozbudowany arkusz poradników Węzłów lub Asekuracji po akceptacji disclaimera
    openedTopic?.let { topic ->
        val safetySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { openedTopic = null },
            sheetState = safetySheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            SafetyGuidesSheetContent(
                topic = topic,
                onDismiss = { openedTopic = null },
            )
        }
    }

    if (showWarmupSheet) {
        val warmupSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showWarmupSheet = false },
            sheetState = warmupSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            WarmupChecklistSheetContent(
                doneIds = activeWarmupDoneIds,
                onToggleStep = { stepId ->
                    updateWarmupDoneIds(
                        if (stepId in activeWarmupDoneIds) activeWarmupDoneIds - stepId else activeWarmupDoneIds + stepId,
                    )
                },
                onReset = { updateWarmupDoneIds(emptySet()) },
                onDismiss = { showWarmupSheet = false },
            )
        }
    }
}

private data class WarmupStep(
    val id: String,
    val titlePl: String,
    val detailPl: String,
    val titleEn: String,
    val detailEn: String,
)

private val DefaultWarmupSteps = listOf(
    WarmupStep("w1", "Mobilność stawów", "Krążenia nadgarstków, łokci, barków i bioder (ok. 2–3 min).", "Joint mobility", "Wrist, elbow, shoulder and hip circles (~2–3 min)."),
    WarmupStep("w2", "Aktywacja łopatek", "2 × 10 s spokojnego zwisu aktywnego na drążku lub dużych chwytach.", "Scapular activation", "2 × 10s calm active hang on a bar or jugs."),
    WarmupStep("w3", "Rozgrzanie palców", "Delikatne obciążanie dużych krawądek (2 × 8 s) z pełnym odpoczynkiem.", "Finger warm-up", "Gentle loading on big edges (2 × 8s) with full rest."),
    WarmupStep("w4", "Łatwe przejścia", "2–3 drogi lub baldy wyraźnie poniżej Twojego maksa, skupione na cichych stopach.", "Easy climbs", "2–3 easy routes or boulders focused on quiet footwork."),
    WarmupStep("w5", "Gotowość do wstawek", "Spokojny oddech, magnezja i sprawdzenie węzła przed trudniejszą próbą.", "Ready to try hard", "Calm breathing, chalk up, and partner/knot check before harder tries."),
)

@Composable
private fun WarmupChecklistCard(
    doneCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = isEnglish()
    val progress = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount
    val allDone = doneCount == totalCount && totalCount > 0

    // Wyrazisty kafelek hero (Apple alternating high-contrast tile) — nie sposób go przeoczyć przed sesją
    val cardColor = if (allDone) semantic.styleOsContainer else MaterialTheme.colorScheme.primary
    val contentColor = if (allDone) semantic.onStyleOsContainer else MaterialTheme.colorScheme.onPrimary
    val mutedColor = contentColor.copy(alpha = 0.85f)
    val badgeBg = contentColor.copy(alpha = 0.16f)
    val trackColor = contentColor.copy(alpha = 0.24f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        shape = CircleShape,
                        color = badgeBg,
                    ) {
                        Icon(
                            imageVector = if (allDone) Icons.Outlined.CheckCircle else Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(20.dp),
                        )
                    }
                    Text(
                        text = tr("PRZED SESJĄ", "BEFORE YOU CLIMB"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = mutedColor,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                ) {
                    Text(
                        text = "$doneCount / $totalCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = tr("Rozgrzewka przed sesją", "Pre-session warm-up"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
                Text(
                    text = if (allDone) {
                        tr("Gotowe! Możesz bezpiecznie zacząć trudniejsze próby.", "All set! You're warmed up for harder climbs.")
                    } else {
                        tr("5 szybkich kroków · ok. 10 min · odhacz przed pierwszą wstawką", "5 quick steps · ~10 min · check off before your first try")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedColor,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                color = contentColor,
                trackColor = trackColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
            )

            Surface(
                shape = CircleShape,
                color = contentColor,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = when {
                            allDone && isEn -> "Review warm-up"
                            allDone -> "Podgląd rozgrzewki"
                            doneCount > 0 && isEn -> "Continue warm-up"
                            doneCount > 0 -> "Kontynuuj rozgrzewkę"
                            isEn -> "Start warm-up"
                            else -> "Rozpocznij rozgrzewkę"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = cardColor,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (allDone) Icons.Outlined.CheckCircle else Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = cardColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun WarmupChecklistSheetContent(
    doneIds: Set<String>,
    onToggleStep: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = isEnglish()
    val doneCount = doneIds.size
    val totalCount = DefaultWarmupSteps.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Rozgrzewka przed sesją", "Pre-session warm-up"),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = if (isEn) "Check off each step ($doneCount / $totalCount)" else "Odhacz kolejne kroki ($doneCount / $totalCount)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (doneCount > 0) {
                TextButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Resetuj", "Reset"))
                }
            }
        }

        LinearProgressIndicator(
            progress = { if (totalCount == 0) 0f else doneCount.toFloat() / totalCount },
            color = if (doneCount == totalCount) semantic.onStyleOsContainer else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
        )

        DefaultWarmupSteps.forEach { step ->
            val checked = step.id in doneIds
            Surface(
                onClick = { onToggleStep(step.id) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else semantic.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isEn) step.titleEn else step.titlePl,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isEn) step.detailEn else step.detailPl,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Button(
            onClick = onDismiss,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (doneCount == totalCount) tr("Zaczynam wspinanie!", "Ready to climb!")
                else tr("Zamknij", "Close"),
            )
        }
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
        tonalElevation = 0.dp,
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
                        contentDescription = tr("Pełny opis umiejętności", "Full skill guide"),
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
                            text = if (isEnglish()) {
                                "${skill.stepByStepExecution.size} steps · ${skill.commonMistakes.size} mistakes · ${skill.trainingDrills.size} drills"
                            } else {
                                "${skill.stepByStepExecution.size} kroki wykonania · ${skill.commonMistakes.size} typowe błędy · ${skill.trainingDrills.size} ćwiczenia"
                            },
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
    val isEn = isEnglish()
    val displaySkill = remember(skill, isEn) { SampleDataEn.localizeSkill(skill, isEn) }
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
                            text = "${displaySkill.tier.displayTitle(isEn)} · ${displaySkill.gradeRangeFor(preferredScale)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = displaySkill.categoryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = displaySkill.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        }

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
                    text = tr("Zakres trudności w 4 skalach", "Grade range across 4 scales"),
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
                                    text = scale.displayShortLabel(isEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isPreferred) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Text(
                                    text = displaySkill.gradeRangeFor(scale),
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

        SkillSectionCard(title = tr("Biomechanika i mechanika ruchu", "Biomechanics & movement")) {
            Text(
                text = displaySkill.biomechanicsDetail,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${tr("Gdzie stosować", "When to use")}: ${displaySkill.whenToUse}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
            )
        }

        SkillSectionCard(title = tr("Jak wykonać krok po kroku", "Step-by-step execution")) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displaySkill.stepByStepExecution.forEachIndexed { idx, step ->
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

        SkillSectionCard(title = tr("Najczęstsze błędy do unikania", "Common mistakes to avoid")) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displaySkill.commonMistakes.forEach { mistake ->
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

        SkillSectionCard(title = tr("Ćwiczenia treningowe (drille)", "Training drills")) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displaySkill.trainingDrills.forEach { drill ->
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
                            text = tr("Kryterium zaliczenia", "Mastery benchmark"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            text = displaySkill.masteryBenchmark,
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
                imageVector = if (displaySkill.mastered) Icons.Outlined.RadioButtonUnchecked else Icons.Outlined.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                if (displaySkill.mastered) tr("Cofnij oznaczenie „Opanowane”", "Remove “Mastered” mark")
                else tr("Oznacz umiejętność jako opanowaną", "Mark skill as mastered"),
            )
        }
    }
}

@Composable
fun SafetyGuidesSheetContent(
    topic: SafetyTopic,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEn = isEnglish()
    val displayTopic = remember(topic, isEn) { SampleDataEn.localizeSafetyTopic(topic, isEn) }
    var selectedGuideIndex by remember(displayTopic.id) { mutableIntStateOf(0) }
    val activeGuide = displayTopic.guides.getOrElse(selectedGuideIndex) { displayTopic.guides.first() }
    val semantic = WspinaczkaThemeTokens.semantic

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
                    text = displayTopic.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = displayTopic.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        }

        // Przypomnienie PZA / UIAA
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = semantic.warningContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = semantic.onWarningContainer,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "${displayTopic.referenceStandard} · ${tr("nie zastępuje kursu z instruktorem.", "does not replace hands-on instruction.")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.onWarningContainer,
                )
            }
        }

        // Wybór konkretnego poradnika w danym dziale (np. 4 węzły lub 4 procedury asekuracji)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            displayTopic.guides.forEachIndexed { idx, guide ->
                FilterChip(
                    selected = selectedGuideIndex == idx,
                    onClick = { selectedGuideIndex = idx },
                    label = { Text(guide.title.substringBefore(" (")) },
                )
            }
        }

        // Treść wybranego poradnika
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = activeGuide.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = activeGuide.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Construction,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Column {
                            Text(
                                text = tr("Wymagany sprzęt", "Required gear"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = activeGuide.equipmentNeeded,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Instrukcja krok po kroku
                Text(
                    text = tr("Instrukcja krok po kroku", "Step-by-step instructions"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeGuide.steps.forEachIndexed { idx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Lista kontrolna po zawiązaniu / przed startem
                Text(
                    text = tr("Lista kontrolna (sprawdź zawsze!)", "Safety checklist (always verify!)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeGuide.verificationChecklist.forEach { checkItem ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TaskAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp),
                            )
                            Text(
                                text = checkItem,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Ostrzeżenia krytyczne
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tr("Krytyczne błędy i zagrożenia", "Critical mistakes & hazards"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        activeGuide.criticalWarnings.forEach { warning ->
                            Text(
                                text = "• $warning",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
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
            modifier = Modifier.padding(12.dp),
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
                    text = if (accepted) {
                        tr("Poradniki odblokowane (PZA/UIAA)", "Guides unlocked (PZA/UIAA)")
                    } else {
                        tr("Odblokuj poradniki Węzłów i Asekuracji", "Unlock Knots & Belaying guides")
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (accepted) MaterialTheme.colorScheme.onTertiaryContainer else semantic.onWarningContainer,
                )
                Text(
                    text = tr(
                        "Materiały poglądowe — nie zastępują praktycznego kursu pod okiem instruktora PZA.",
                        "Reference material only — does not replace hands-on instruction with a certified guide.",
                    ),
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
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = if (locked) Icons.Outlined.Lock else Icons.Outlined.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                text = tr("Poradnik: ${topic.group}", "Guide: ${topic.group}"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (isEnglish()) {
                    "${topic.guides.size} step-by-step guides + checklists"
                } else {
                    "${topic.guides.size} instrukcje krok po kroku + listy kontrolne"
                },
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
                text = tr("Ważne zastrzeżenie bezpieczeństwa", "Important safety disclaimer"),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(
                        "Wspinaczka i asekuracja wiążą się z bezpośrednim ryzykiem poważnego wypadku. Błąd w wiązaniu węzła lub obsłudze przyrządu grozi utratą zdrowia albo życia.",
                        "Climbing and belaying carry an inherent risk of serious injury or death. Mistakes with knots or belay devices can be fatal.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = tr(
                            "• Poradniki w aplikacji mają wyłącznie charakter poglądowy.\n• Nie zastępują praktycznego szkolenia pod okiem instruktora PZA.\n• Materiały opracowano na podstawie wytycznych PZA / UIAA.",
                            "• Guides in this app are for reference only.\n• They do not replace hands-on training with a certified instructor.\n• Based on PZA / UIAA safety recommendations.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onAccept) {
                Text(tr("Rozumiem i otwieram poradnik", "I understand, open guide"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Anuluj", "Cancel"))
            }
        },
    )
}
