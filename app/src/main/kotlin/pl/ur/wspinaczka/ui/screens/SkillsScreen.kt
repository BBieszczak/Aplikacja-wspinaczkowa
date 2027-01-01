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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.SafetyTopic
import pl.ur.wspinaczka.data.SkillItem
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun SkillsScreen(
    skills: List<SkillItem>,
    safetyTopics: List<SafetyTopic>,
    disclaimerAccepted: Boolean,
    onToggleSkill: (String) -> Unit,
    onAcceptDisclaimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val levelOptions = listOf("Wszystkie", "VI.1–VI.2", "VI.3–VI.4", "VI.5+")
    var selectedLevel by remember { mutableStateOf("Wszystkie") }
    var pendingTopic by remember { mutableStateOf<SafetyTopic?>(null) }
    var openedTopic by remember { mutableStateOf<SafetyTopic?>(null) }

    val filteredSkills = remember(skills, selectedLevel) {
        if (selectedLevel == "Wszystkie") skills else skills.filter { it.levelRange == selectedLevel }
    }
    val masteredCount = remember(skills) { skills.count { it.mastered } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Postęp techniczny
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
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
                            text = "Technika i biomechanika",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Opanowano $masteredCount z ${skills.size} kompetencji przypisanych do wycen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Filtry przedziałów wycen
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                levelOptions.forEach { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text(level) },
                    )
                }
            }
        }

        // Lista kompetencji
        items(filteredSkills, key = { it.id }) { skill ->
            SkillCard(
                skill = skill,
                onToggle = { onToggleSkill(skill.id) },
            )
        }

        // Sekcja ze szkicu: Węzły i Asekuracja + obowiązkowy disclaimer PZA/UIAA (Audyt #3)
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

    // Dialog obowiązkowego ostrzeżenia PZA/UIAA (Audyt #3)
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
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = if (skill.mastered) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (skill.mastered) "Opanowane" else "Do wypracowania",
                tint = if (skill.mastered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(24.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                            text = skill.levelRange,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = skill.categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = skill.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = skill.biomechanicsDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Ćwiczenie: ${skill.drillHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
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
