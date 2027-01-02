package pl.ur.wspinaczka.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.ClimberLevel
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CloudSyncPhase
import pl.ur.wspinaczka.data.CloudSyncStatus
import pl.ur.wspinaczka.data.CloudUser
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.MeasurementUnit
import pl.ur.wspinaczka.data.PrimaryFocus
import pl.ur.wspinaczka.data.ThemeMode
import pl.ur.wspinaczka.data.UserPreferences
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdatePreferences: (UserPreferences) -> Unit,
    cloudUser: CloudUser? = null,
    cloudSyncStatus: CloudSyncStatus = CloudSyncStatus(),
    onOpenSignIn: () -> Unit = {},
    onSyncCloudNow: () -> Unit = {},
    onReloadFromCloud: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onExportBackupJson: () -> Unit = {},
    onImportBackupJson: () -> Unit = {},
    onLoadDemoData: () -> Unit = {},
    onClearAllData: () -> Unit = {},
    onRerunOnboarding: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    val isEn = preferences.language == AppLanguage.EN

    var showEditNameDialog by remember { mutableStateOf(false) }
    var showEditRegionDialog by remember { mutableStateOf(false) }
    var showLevelDialog by remember { mutableStateOf(false) }
    var editGoalCategory by remember { mutableStateOf<ClimbingCategory?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Karta podsumowania profilu
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairline),
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.dp, semantic.hairline, CircleShape),
                    ) {
                        Text(
                            text = preferences.initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preferences.effectiveDisplayName,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${preferences.climberLevel.label(preferences.language)} · ${preferences.preferredRopeScale.displayShortLabel(isEn)} / ${preferences.preferredBoulderScale.displayShortLabel(isEn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Sekcja: Konto w chmurze Firebase
        item {
            SettingsGroup(title = if (isEn) "Account & Cloud Sync" else "Konto i chmura") {
                if (cloudUser == null) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Offline mode (not signed in)" else "Tryb offline (niezalogowany)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (isEn) {
                                        "Sign in with Google or email to back up your climbs in the cloud and restore them on any phone."
                                    } else {
                                        "Zaloguj się przez Google lub e-mail, aby Twoje drogi i projekty zapisywały się automatycznie w chmurze."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Button(
                            onClick = onOpenSignIn,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (isEn) "Sign in or create cloud account" else "Zaloguj się lub załóż konto w chmurze")
                        }
                    }
                } else {
                    val syncSummary = when (cloudSyncStatus.phase) {
                        CloudSyncPhase.SYNCING -> if (isEn) "Syncing with cloud..." else "Synchronizacja z chmurą..."
                        CloudSyncPhase.SYNCED -> if (isEn) "Synced automatically to cloud" else "Dane zsynchronizowane z chmurą"
                        CloudSyncPhase.ERROR -> cloudSyncStatus.errorMessage
                            ?: if (isEn) "Sync error — tap below to retry" else "Błąd synchronizacji — spróbuj ponownie"
                        CloudSyncPhase.IDLE -> if (isEn) "Cloud backup active" else "Chmura aktywna"
                    }
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (cloudSyncStatus.phase == CloudSyncPhase.SYNCING) {
                                Icons.Outlined.CloudSync
                            } else {
                                Icons.Outlined.CloudDone
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cloudUser.email.ifBlank { cloudUser.displayName.ifBlank { cloudUser.uid } },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${cloudUser.providerBadgeLabel(isEn)} · $syncSummary",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (cloudSyncStatus.phase == CloudSyncPhase.ERROR) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                    SettingsRowItem(
                        icon = Icons.Outlined.CloudUpload,
                        label = if (isEn) "Save to cloud now" else "Zapisz w chmurze teraz",
                        value = "",
                        onClick = onSyncCloudNow,
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                    SettingsRowItem(
                        icon = Icons.Outlined.CloudDownload,
                        label = if (isEn) "Reload account data from cloud" else "Wczytaj dane konta z chmury",
                        value = "",
                        onClick = onReloadFromCloud,
                    )
                    HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                    SettingsRowItem(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        label = if (isEn) "Sign out" else "Wyloguj się",
                        value = "",
                        onClick = { showSignOutDialog = true },
                    )
                }
            }
        }

        // Sekcja: Profil
        item {
            SettingsGroup(title = if (isEn) "Profile" else "Profil") {
                SettingsRowItem(
                    icon = Icons.Outlined.Person,
                    label = if (isEn) "Name / Nickname" else "Imię lub pseudonim",
                    value = preferences.displayName.ifBlank { if (isEn) "Not set" else "Nie ustawiono" },
                    onClick = { showEditNameDialog = true },
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                SettingsRowItem(
                    icon = Icons.Outlined.LocationOn,
                    label = if (isEn) "Home crag / gym" else "Główny rejon / ścianka",
                    value = preferences.homeRegion.ifBlank { if (isEn) "Not set" else "Nie ustawiono" },
                    onClick = { showEditRegionDialog = true },
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                SettingsRowItem(
                    icon = Icons.Outlined.Terrain,
                    label = if (isEn) "Level" else "Poziom",
                    value = preferences.climberLevel.label(preferences.language),
                    onClick = { showLevelDialog = true },
                )
            }
        }

        // Sekcja: Język, wygląd i jednostki
        item {
            SettingsGroup(title = if (isEn) "Language & Appearance" else "Język, wygląd i jednostki") {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isEn) "App language" else "Język aplikacji",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { idx, lang ->
                            SegmentedButton(
                                selected = preferences.language == lang,
                                onClick = { onUpdatePreferences(preferences.copy(language = lang)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, AppLanguage.entries.size),
                                label = { Text(lang.nativeLabel) },
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isEn) "Theme" else "Motyw",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = preferences.themeMode == mode,
                                onClick = { onUpdatePreferences(preferences.copy(themeMode = mode)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                                label = { Text(mode.label(preferences.language), maxLines = 1) },
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Straighten,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isEn) "Units" else "Jednostki miary",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        MeasurementUnit.entries.forEachIndexed { idx, unit ->
                            SegmentedButton(
                                selected = preferences.measurementUnit == unit,
                                onClick = { onUpdatePreferences(preferences.copy(measurementUnit = unit)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, MeasurementUnit.entries.size),
                                label = { Text(unit.label(preferences.language), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
            }
        }

        // Sekcja: Preferowane skale i dyscyplina
        item {
            SettingsGroup(title = if (isEn) "Grading Scales" else "Preferowane skale wycen") {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Terrain,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isEn) "Lead / Rope scale" else "Skala dla dróg z liną (Lead)",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    val ropeScales = listOf(GradeScale.KURTYKA, GradeScale.FRENCH)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ropeScales.forEachIndexed { idx, scale ->
                            SegmentedButton(
                                selected = preferences.preferredRopeScale == scale,
                                onClick = { onUpdatePreferences(preferences.copy(preferredRopeScale = scale)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ropeScales.size),
                                label = { Text(scale.displayLabel(isEn), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Landscape,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isEn) "Bouldering scale" else "Skala dla boulderingu",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    val boulderScales = listOf(GradeScale.FONT, GradeScale.V_SCALE)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        boulderScales.forEachIndexed { idx, scale ->
                            SegmentedButton(
                                selected = preferences.preferredBoulderScale == scale,
                                onClick = { onUpdatePreferences(preferences.copy(preferredBoulderScale = scale)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, boulderScales.size),
                                label = { Text(scale.shortLabel, maxLines = 1) },
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (isEn) "Primary focus" else "Główna aktywność",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        PrimaryFocus.entries.forEachIndexed { idx, focus ->
                            SegmentedButton(
                                selected = preferences.primaryFocus == focus,
                                onClick = { onUpdatePreferences(preferences.copy(primaryFocus = focus)) },
                                shape = SegmentedButtonDefaults.itemShape(idx, PrimaryFocus.entries.size),
                                label = { Text(focus.label(preferences.language), maxLines = 1) },
                            )
                        }
                    }
                }
            }
        }

        // Sekcja: Rejestr i wyświetlanie
        item {
            SettingsGroup(title = if (isEn) "Logbook Display" else "Wyświetlanie rejestru") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = if (isEn) "Friendly style labels" else "Przyjazne opisy stylów",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = if (isEn) {
                                "Show plain labels (e.g. 1st try) on route cards"
                            } else {
                                "Pokazuj zrozumiałe opisy (np. 1. próba) na kafelkach dróg"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = preferences.showBeginnerStyleHints,
                        onCheckedChange = {
                            onUpdatePreferences(preferences.copy(showBeginnerStyleHints = it))
                        },
                    )
                }
            }
        }

        // Sekcja: Cele sezonowe
        item {
            SettingsGroup(title = if (isEn) "Season Goals" else "Cele sezonowe") {
                SettingsRowItem(
                    icon = Icons.Outlined.Terrain,
                    label = if (isEn) "Rope goal" else "Cel · Lina",
                    value = "${preferences.seasonGoalRopeCount} · ${preferences.seasonGoalRopeGrade}",
                    onClick = { editGoalCategory = ClimbingCategory.ROPE },
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                SettingsRowItem(
                    icon = Icons.Outlined.Landscape,
                    label = if (isEn) "Bouldering goal" else "Cel · Bouldering",
                    value = "${preferences.seasonGoalBoulderCount} · ${preferences.seasonGoalBoulderGrade}",
                    onClick = { editGoalCategory = ClimbingCategory.BOULDER },
                )
            }
        }

        // Sekcja: Kopia zapasowa JSON
        item {
            SettingsGroup(title = if (isEn) "Backup & Restore (JSON)" else "Kopia zapasowa (JSON)") {
                SettingsRowItem(
                    icon = Icons.Outlined.Download,
                    label = if (isEn) "Export backup (.json)" else "Eksportuj kopię (.json)",
                    value = if (isEn) "Save file" else "Zapisz plik",
                    onClick = onExportBackupJson,
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                SettingsRowItem(
                    icon = Icons.Outlined.UploadFile,
                    label = if (isEn) "Import backup (.json)" else "Importuj kopię (.json)",
                    value = if (isEn) "Restore" else "Przywróć",
                    onClick = onImportBackupJson,
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                SettingsRowItem(
                    icon = Icons.Outlined.Science,
                    label = if (isEn) "Load demo data" else "Wczytaj dane przykładowe",
                    value = if (isEn) "Preview" else "Demo",
                    onClick = onLoadDemoData,
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showClearDataDialog = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (isEn) "Clear all logged data" else "Wyczyść wszystkie wpisy",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Sekcja: Konfigurator i reset
        item {
            SettingsGroup(title = if (isEn) "Setup" else "Konfiguracja") {
                SettingsRowItem(
                    icon = Icons.Outlined.Refresh,
                    label = if (isEn) "Re-run welcome setup" else "Uruchom konfigurator od początku",
                    value = "",
                    onClick = onRerunOnboarding,
                )
                HorizontalDivider(thickness = 0.75.dp, color = semantic.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showResetDialog = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (isEn) "Reset settings to default" else "Przywróć ustawienia domyślne",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showEditNameDialog) {
        SimpleTextEditDialog(
            title = if (isEn) "Name / Nickname" else "Imię lub pseudonim",
            initialValue = preferences.displayName,
            placeholder = if (isEn) "e.g. Alex Taylor" else "np. Jan Kowalski",
            confirmLabel = if (isEn) "Save" else "Zapisz",
            dismissLabel = if (isEn) "Cancel" else "Anuluj",
            onDismiss = { showEditNameDialog = false },
            onSave = {
                onUpdatePreferences(preferences.copy(displayName = it.trim()))
                showEditNameDialog = false
            },
        )
    }

    if (showEditRegionDialog) {
        SimpleTextEditDialog(
            title = if (isEn) "Home crag or gym" else "Główny rejon lub ścianka",
            initialValue = preferences.homeRegion,
            placeholder = if (isEn) "e.g. Frankenjura, local gym" else "np. Jura, Sokoliki, lokalna ścianka",
            confirmLabel = if (isEn) "Save" else "Zapisz",
            dismissLabel = if (isEn) "Cancel" else "Anuluj",
            onDismiss = { showEditRegionDialog = false },
            onSave = {
                onUpdatePreferences(preferences.copy(homeRegion = it.trim()))
                showEditRegionDialog = false
            },
        )
    }

    if (showLevelDialog) {
        AlertDialog(
            onDismissRequest = { showLevelDialog = false },
            title = { Text(if (isEn) "Climbing level" else "Poziom zaawansowania") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClimberLevel.entries.forEach { level ->
                        val selected = preferences.climberLevel == level
                        Surface(
                            onClick = {
                                onUpdatePreferences(preferences.copy(climberLevel = level))
                                showLevelDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else semantic.hairline,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(level.label(preferences.language), style = MaterialTheme.typography.labelLarge)
                                Text(
                                    level.hint(preferences.language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLevelDialog = false }) {
                    Text(if (isEn) "Close" else "Zamknij")
                }
            },
        )
    }

    editGoalCategory?.let { category ->
        val isRope = category == ClimbingCategory.ROPE
        val initialTarget = if (isRope) preferences.seasonGoalRopeCount else preferences.seasonGoalBoulderCount
        val initialGrade = if (isRope) preferences.seasonGoalRopeGrade else preferences.seasonGoalBoulderGrade
        var target by remember(category, initialTarget) { mutableIntStateOf(initialTarget) }
        var grade by remember(category, initialGrade) { mutableStateOf(initialGrade) }

        AlertDialog(
            onDismissRequest = { editGoalCategory = null },
            title = {
                Text(
                    if (isEn) "Season goal · ${category.label}" else "Cel sezonowy · ${category.label}",
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (isEn) "Target sends:" else "Docelowe przejścia:",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { target = (target - 5).coerceAtLeast(5) }) {
                                Icon(Icons.Outlined.Remove, contentDescription = null)
                            }
                            Text(
                                text = target.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            IconButton(onClick = { target += 5 }) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = grade,
                        onValueChange = { grade = it },
                        label = { Text(if (isEn) "Target grade" else "Docelowa wycena") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    onClick = {
                        val cleanGrade = grade.trim().ifEmpty { initialGrade }
                        onUpdatePreferences(
                            if (isRope) {
                                preferences.copy(seasonGoalRopeCount = target, seasonGoalRopeGrade = cleanGrade)
                            } else {
                                preferences.copy(seasonGoalBoulderCount = target, seasonGoalBoulderGrade = cleanGrade)
                            },
                        )
                        editGoalCategory = null
                    },
                ) {
                    Text(if (isEn) "Save" else "Zapisz")
                }
            },
            dismissButton = {
                TextButton(onClick = { editGoalCategory = null }) {
                    Text(if (isEn) "Cancel" else "Anuluj")
                }
            },
        )
    }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(if (isEn) "Clear all logged data?" else "Wyczyścić wszystkie wpisy?") },
            text = {
                Text(
                    if (isEn) {
                        "This removes all routes, projects, and warm-up progress. Your settings stay intact."
                    } else {
                        "Usunie to wszystkie zapisane drogi, projekty i postęp rozgrzewki. Twoje ustawienia pozostaną bez zmian."
                    },
                )
            },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    onClick = {
                        onClearAllData()
                        showClearDataDialog = false
                    },
                ) {
                    Text(if (isEn) "Clear" else "Wyczyść")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text(if (isEn) "Cancel" else "Anuluj")
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(if (isEn) "Reset settings?" else "Przywrócić ustawienia?") },
            text = {
                Text(
                    if (isEn) {
                        "Your personal preferences will return to defaults. Logged routes and projects stay untouched."
                    } else {
                        "Twoje preferencje wrócą do wartości domyślnych. Zapisane drogi i projekty pozostaną bez zmian."
                    },
                )
            },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    onClick = {
                        onResetDefaults()
                        showResetDialog = false
                    },
                ) {
                    Text(if (isEn) "Reset" else "Przywróć")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(if (isEn) "Cancel" else "Anuluj")
                }
            },
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(if (isEn) "Sign out of cloud account?" else "Wylogować się z konta?") },
            text = {
                Text(
                    if (isEn) {
                        "Your climbs remain safely stored in the cloud and will load again whenever you sign back in."
                    } else {
                        "Twoje dane pozostają bezpiecznie zapisane w chmurze i wczytają się automatycznie po ponownym zalogowaniu."
                    },
                )
            },
            confirmButton = {
                Button(
                    shape = CircleShape,
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                ) {
                    Text(if (isEn) "Sign out" else "Wyloguj się")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(if (isEn) "Cancel" else "Anuluj")
                }
            },
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    val semantic = WspinaczkaThemeTokens.semantic
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, semantic.hairline),
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SimpleTextEditDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    confirmLabel: String,
    dismissLabel: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(placeholder) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(
                shape = CircleShape,
                onClick = { onSave(text) },
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel)
            }
        },
    )
}
