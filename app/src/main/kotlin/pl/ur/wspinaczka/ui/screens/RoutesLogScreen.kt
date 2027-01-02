package pl.ur.wspinaczka.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.CategoryAnalytics
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.DateFormatter
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.LocalMeasurementUnit
import pl.ur.wspinaczka.data.RouteDateFilter
import pl.ur.wspinaczka.data.SampleDataEn
import pl.ur.wspinaczka.data.ScaleConverter
import pl.ur.wspinaczka.data.UnitConverter
import pl.ur.wspinaczka.data.isEnglish
import pl.ur.wspinaczka.data.tr
import pl.ur.wspinaczka.ui.components.AddCustomLocationDialog
import pl.ur.wspinaczka.ui.components.AscentStyleBadge
import pl.ur.wspinaczka.ui.components.AscentStyleGuideDialog
import pl.ur.wspinaczka.ui.components.DisciplinePill
import pl.ur.wspinaczka.ui.components.GpsSectorLine
import pl.ur.wspinaczka.ui.components.GradeSquareBadge
import pl.ur.wspinaczka.ui.components.RegionPickerBottomSheet
import pl.ur.wspinaczka.ui.components.RegionPickerField
import pl.ur.wspinaczka.ui.components.TrendLineCanvas
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

enum class RouteSortOrder(val label: String) {
    RECENT("Najnowsze"),
    FEWEST_ATTEMPTS("1. próba"),
    ALPHABETICAL("A–Z");

    fun displayLabel(isEn: Boolean): String = if (isEn) {
        when (this) {
            RECENT -> "Newest"
            FEWEST_ATTEMPTS -> "1st try"
            ALPHABETICAL -> "A–Z"
        }
    } else label
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutesLogScreen(
    entries: List<ClimbEntry>,
    crags: List<CragRegion>,
    ropeAnalytics: CategoryAnalytics,
    boulderAnalytics: CategoryAnalytics,
    onOpenProfile: (ClimbingCategory) -> Unit,
    onAddCustomCrag: (CragRegion) -> Unit = {},
    onUpdateEntry: (ClimbEntry) -> Unit = {},
    onDeleteEntry: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    showFriendlyStyleLabels: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isEnCardList = isEnglish()
    var query by remember { mutableStateOf("") }
    var selectedDiscipline by remember { mutableStateOf<Discipline?>(null) }
    var selectedStyle by remember { mutableStateOf<AscentStyle?>(null) }
    var selectedRegion by remember { mutableStateOf<String?>(null) }
    var selectedDateFilter by remember { mutableStateOf(RouteDateFilter.ALL) }
    var sortOrder by remember { mutableStateOf(RouteSortOrder.RECENT) }

    var showFilterSheet by remember { mutableStateOf(false) }
    var showStyleGuideDialog by remember { mutableStateOf(false) }
    var showAddLocationDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var selectedEntryId by remember { mutableStateOf<String?>(null) }

    val selectedEntry = remember(entries, selectedEntryId) {
        entries.find { it.id == selectedEntryId }
    }

    val allRegions = remember(entries, crags) {
        (entries.map { it.region } + crags.map { it.region }).distinct()
    }

    val activeFilterCount = listOfNotNull(
        selectedDiscipline,
        selectedStyle,
        selectedRegion,
        selectedDateFilter.takeIf { it != RouteDateFilter.ALL },
        sortOrder.takeIf { it != RouteSortOrder.RECENT },
    ).size

    val filteredEntries = remember(entries, query, selectedDiscipline, selectedStyle, selectedRegion, selectedDateFilter, sortOrder) {
        val base = entries.filter { entry ->
            val matchesQuery = query.isBlank() ||
                entry.name.contains(query, ignoreCase = true) ||
                entry.region.contains(query, ignoreCase = true) ||
                entry.sector.contains(query, ignoreCase = true) ||
                entry.gradeDisplay.contains(query, ignoreCase = true)
            val matchesDiscipline = selectedDiscipline == null || entry.discipline == selectedDiscipline
            val matchesStyle = selectedStyle == null || entry.style == selectedStyle
            val matchesRegion = selectedRegion == null || entry.region.equals(selectedRegion, ignoreCase = true)
            val matchesDate = selectedDateFilter.matches(entry.recordedAtMillis)
            matchesQuery && matchesDiscipline && matchesStyle && matchesRegion && matchesDate
        }
        when (sortOrder) {
            RouteSortOrder.RECENT -> base.sortedByDescending { it.recordedAtMillis }
            RouteSortOrder.FEWEST_ATTEMPTS -> base.sortedBy { it.attempts }
            RouteSortOrder.ALPHABETICAL -> base.sortedBy { it.name.lowercase() }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Wyszukiwarka M3 z działającym przyciskiem filtrowania po prawej stronie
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
                    modifier = Modifier.padding(start = 6.dp, end = 6.dp),
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                tr("Szukaj drogi, regionu lub wyceny...", "Search route, crag or grade..."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = tr("Szukaj", "Search"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        trailingIcon = if (query.isNotEmpty()) {
                            {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = tr("Wyczyść", "Clear"))
                                }
                            }
                        } else {
                            null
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

                    // Działający przycisk zaawansowanego filtrowania i lokalizacji
                    IconButton(onClick = { showFilterSheet = true }) {
                        if (activeFilterCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text(activeFilterCount.toString())
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = tr("Filtry i regiony", "Filters & regions"),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = tr("Filtry i regiony", "Filters & regions"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Karuzela M3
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
                        boulderCount = boulderAnalytics.totalAscents,
                        boulderMax = boulderAnalytics.currentLevel,
                        ropeCount = ropeAnalytics.totalAscents,
                        ropeMax = ropeAnalytics.currentLevel,
                        onOpenBoulder = { onOpenProfile(ClimbingCategory.BOULDER) },
                        onOpenRope = { onOpenProfile(ClimbingCategory.ROPE) },
                    )
                }
                item {
                    StyleRateCarouselCard(
                        ropeRate = ropeAnalytics.osFlashRatePercent,
                        boulderRate = boulderAnalytics.osFlashRatePercent,
                        onClick = { showStyleGuideDialog = true },
                    )
                }
            }
        }

        // Szybkie filtry z przyjaznymi wyjaśnieniami stylów + dodawanie własnej lokalizacji + pomoc
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                val isEn = isEnglish()
                FilterChip(
                    selected = activeFilterCount == 0,
                    onClick = {
                        selectedDiscipline = null
                        selectedStyle = null
                        selectedRegion = null
                        sortOrder = RouteSortOrder.RECENT
                    },
                    label = { Text(tr("Wszystkie", "All")) },
                )
                Discipline.entries.forEach { discipline ->
                    FilterChip(
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            selectedDiscipline = if (selectedDiscipline == discipline) null else discipline
                        },
                        label = { Text(discipline.displayShortLabel(isEn)) },
                    )
                }
                AscentStyle.entries.forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = {
                            selectedStyle = if (selectedStyle == style) null else style
                        },
                        label = { Text(style.label) },
                    )
                }
            }
        }

        // Pasek informacyjny jeśli wybrano filtr regionu lub sortowanie
        if (selectedRegion != null || sortOrder != RouteSortOrder.RECENT) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    selectedRegion?.let { reg ->
                        FilterChip(
                            selected = true,
                            onClick = { selectedRegion = null },
                            label = { Text("Region: $reg ✕") },
                        )
                    }
                    if (sortOrder != RouteSortOrder.RECENT) {
                        FilterChip(
                            selected = true,
                            onClick = { sortOrder = RouteSortOrder.RECENT },
                            label = { Text("${tr("Sortowanie", "Sort")}: ${sortOrder.displayLabel(isEnglish())} ✕") },
                        )
                    }
                }
            }
        }

        // Nagłówek listy przejść (kompaktowy — więcej miejsca na listę dróg)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = tr("Ostatnie przejścia", "Recent sends"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = if (isEnglish()) "(${filteredEntries.size})" else "(${filteredEntries.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = { showExportDialog = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.height(30.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Eksport", "Export"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Lista klikalnych dróg i baldów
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
                        if (entries.isEmpty()) {
                            Text(
                                tr("Twój rejestr jest jeszcze pusty", "Your logbook is empty"),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr(
                                    "Dotknij „Quick-Log” poniżej, aby zapisać pierwszą drogę lub boulder — wykresy i piramida zaktualizują się automatycznie.",
                                    "Tap “Quick-Log” below to record your first route or boulder — charts and pyramid update automatically.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                tr("Brak przejść dla wybranych filtrów", "No climbs match selected filters"),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr(
                                    "Wyczyść filtry lub dodaj nowe przejście z dowolnego rejonu przez Quick-Log.",
                                    "Clear filters or add a new climb from any crag via Quick-Log.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else {
            items(filteredEntries, key = { it.id }) { rawEntry ->
                val entry = SampleDataEn.localizeEntry(rawEntry, isEnCardList)
                ClimbEntryCard(
                    entry = entry,
                    showFriendlyStyleLabel = showFriendlyStyleLabels,
                    onClick = { selectedEntryId = rawEntry.id },
                    onStyleHelpClick = { showStyleGuideDialog = true },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }

    // Arkusz filtrowania po kliknięciu ikony po prawej stronie wyszukiwarki
    if (showFilterSheet) {
        val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = filterSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            RoutesFilterSheetContent(
                selectedDiscipline = selectedDiscipline,
                onSelectDiscipline = { selectedDiscipline = it },
                selectedStyle = selectedStyle,
                onSelectStyle = { selectedStyle = it },
                regions = allRegions,
                selectedRegion = selectedRegion,
                onSelectRegion = { selectedRegion = it },
                selectedDateFilter = selectedDateFilter,
                onSelectDateFilter = { selectedDateFilter = it },
                sortOrder = sortOrder,
                onSelectSortOrder = { sortOrder = it },
                onOpenAddLocation = {
                    showFilterSheet = false
                    showAddLocationDialog = true
                },
                onOpenStyleGuide = { showStyleGuideDialog = true },
                onClearAll = {
                    selectedDiscipline = null
                    selectedStyle = null
                    selectedRegion = null
                    selectedDateFilter = RouteDateFilter.ALL
                    sortOrder = RouteSortOrder.RECENT
                },
                onApply = { showFilterSheet = false },
            )
        }
    }

    // Arkusz pełnych szczegółów przejścia
    selectedEntry?.let { entry ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedEntryId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            RouteDetailSheetContent(
                entry = entry,
                onDismiss = { selectedEntryId = null },
                onOpenStyleGuide = { showStyleGuideDialog = true },
                onSaveDetails = { updated ->
                    onUpdateEntry(updated)
                    selectedEntryId = null
                },
                onDelete = {
                    onDeleteEntry(entry.id)
                    selectedEntryId = null
                },
            )
        }
    }

    if (showStyleGuideDialog) {
        AscentStyleGuideDialog(onDismiss = { showStyleGuideDialog = false })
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

    if (showExportDialog) {
        val isEn = isEnglish()
        val exportText = remember(filteredEntries, isEn) {
            formatRoutesExportText(filteredEntries, isEn)
        }
        ExportRoutesDialog(
            routeCount = filteredEntries.size,
            exportText = exportText,
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clipLabel = if (isEn) "Routes log" else "Lista przejść"
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, exportText))
                showExportDialog = false
                onShowMessage(
                    if (isEn) "Copied routes log (${filteredEntries.size} climbs)"
                    else "Skopiowano listę przejść (${filteredEntries.size} wpisów)",
                )
            },
            onShare = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, if (isEn) "My climbing log" else "Moja lista przejść")
                    putExtra(Intent.EXTRA_TEXT, exportText)
                }
                context.startActivity(
                    Intent.createChooser(shareIntent, if (isEn) "Share routes log" else "Udostępnij listę przejść"),
                )
                showExportDialog = false
            },
            onDismiss = { showExportDialog = false },
        )
    }
}

private fun formatRoutesExportText(entries: List<ClimbEntry>, isEn: Boolean): String = buildString {
    appendLine(if (isEn) "Climbing log (${entries.size} sends)" else "Lista przejść (${entries.size} wpisów)")
    appendLine("────────────────────────")
    entries.forEachIndexed { idx, rawEntry ->
        val entry = SampleDataEn.localizeEntry(rawEntry, isEn)
        val attemptsWord = if (isEn) {
            if (entry.attempts == 1) "1 try" else "${entry.attempts} tries"
        } else {
            when {
                entry.attempts == 1 -> "1 próba"
                entry.attempts % 10 in 2..4 && entry.attempts % 100 !in 12..14 -> "${entry.attempts} próby"
                else -> "${entry.attempts} prób"
            }
        }
        val dateText = DateFormatter.formatRelativeDate(entry.recordedAtMillis, entry.dateLabel, isEn)
        appendLine("${idx + 1}. ${entry.name} · ${entry.gradeDisplay} (${entry.secondaryGrade}) · ${entry.style.code}")
        appendLine("   ${entry.sector} · $attemptsWord · $dateText")
    }
}

@Composable
private fun ExportRoutesDialog(
    routeCount: Int,
    exportText: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Eksport listy przejść", "Export routes log")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEnglish()) {
                        "Preview text to copy or share ($routeCount sends):"
                    } else {
                        "Podgląd tekstu do skopiowania lub udostępnienia ($routeCount wpisów):"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = exportText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier
                            .height(180.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onShare, shape = CircleShape) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Udostępnij", "Share"))
                }
                Button(onClick = onCopy, shape = CircleShape) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Kopiuj", "Copy"))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        },
    )
}

@Composable
fun RoutesFilterSheetContent(
    selectedDiscipline: Discipline?,
    onSelectDiscipline: (Discipline?) -> Unit,
    selectedStyle: AscentStyle?,
    onSelectStyle: (AscentStyle?) -> Unit,
    regions: List<String>,
    selectedRegion: String?,
    onSelectRegion: (String?) -> Unit,
    selectedDateFilter: RouteDateFilter = RouteDateFilter.ALL,
    onSelectDateFilter: (RouteDateFilter) -> Unit = {},
    sortOrder: RouteSortOrder,
    onSelectSortOrder: (RouteSortOrder) -> Unit,
    onOpenAddLocation: () -> Unit,
    onOpenStyleGuide: () -> Unit,
    onClearAll: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tr("Filtry i lokalizacje", "Filters & locations"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = onClearAll) {
                Text(tr("Wyczyść wszystko", "Clear all"))
            }
        }

        // Sortowanie
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val isEnSort = isEnglish()
            Text(tr("Sortowanie listy", "Sort order"), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                RouteSortOrder.entries.forEachIndexed { idx, order ->
                    SegmentedButton(
                        selected = sortOrder == order,
                        onClick = { onSelectSortOrder(order) },
                        shape = SegmentedButtonDefaults.itemShape(idx, RouteSortOrder.entries.size),
                        label = { Text(order.displayLabel(isEnSort), style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
        }

        // Okres czasu (na bazie prawdziwych dat wpisów)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val isEnDate = isEnglish()
            Text(tr("Okres czasu", "Time range"), style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                RouteDateFilter.entries.forEachIndexed { idx, filter ->
                    SegmentedButton(
                        selected = selectedDateFilter == filter,
                        onClick = { onSelectDateFilter(filter) },
                        shape = SegmentedButtonDefaults.itemShape(idx, RouteDateFilter.entries.size),
                        label = { Text(filter.label(isEnDate), maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }

        // Dyscyplina
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val isEnDisc = isEnglish()
            Text(tr("Dyscyplina", "Discipline"), style = MaterialTheme.typography.labelLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = selectedDiscipline == null,
                    onClick = { onSelectDiscipline(null) },
                    label = { Text(tr("Wszystkie", "All")) },
                )
                Discipline.entries.forEach { discipline ->
                    FilterChip(
                        selected = selectedDiscipline == discipline,
                        onClick = {
                            onSelectDiscipline(if (selectedDiscipline == discipline) null else discipline)
                        },
                        label = { Text(discipline.displayLabel(isEnDisc)) },
                    )
                }
            }
        }

        // Styl przejścia z wyjaśnieniem
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Styl przejścia", "Ascent style"), style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = onOpenStyleGuide) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(tr("Wyjaśnienie stylów", "Style guide"), style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AscentStyle.entries.forEach { style ->
                    val isSelected = selectedStyle == style
                    Surface(
                        onClick = { onSelectStyle(if (isSelected) null else style) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = style.displayDescription(isEnglish()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Regiony i dodawanie własnej lokalizacji (skalowalny selektor z wyszukiwarką)
        var showRegionPicker by remember { mutableStateOf(false) }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Region / Kraj / Miasto", "Region / Country / City"), style = MaterialTheme.typography.labelLarge)
                AssistChip(
                    onClick = onOpenAddLocation,
                    leadingIcon = {
                        Icon(Icons.Outlined.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(tr("Dodaj własny region", "Add custom region"), style = MaterialTheme.typography.labelSmall) },
                )
            }
            RegionPickerField(
                selectedRegion = selectedRegion,
                totalRegionsCount = regions.size,
                onClick = { showRegionPicker = true },
            )
        }
        if (showRegionPicker) {
            RegionPickerBottomSheet(
                regions = regions,
                selectedRegion = selectedRegion,
                onSelectRegion = onSelectRegion,
                onAddNewLocation = {
                    showRegionPicker = false
                    onOpenAddLocation()
                },
                onDismiss = { showRegionPicker = false },
            )
        }

        Button(
            onClick = onApply,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text(tr("Pokaż wyniki", "Show results"))
        }
    }
}

@Composable
fun RouteDetailSheetContent(
    entry: ClimbEntry,
    onDismiss: () -> Unit,
    onOpenStyleGuide: () -> Unit = {},
    onSaveDetails: (ClimbEntry) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEn = isEnglish()
    val displayEntry = remember(entry, isEn) { SampleDataEn.localizeEntry(entry, isEn) }
    val isBoulder = displayEntry.category == ClimbingCategory.BOULDER
    val badgeBg = if (isBoulder) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val badgeFg = if (isBoulder) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer

    val convertedAllScales = remember(displayEntry.scale, displayEntry.gradeDisplay, isEn) {
        ScaleConverter.convert(displayEntry.scale, displayEntry.gradeDisplay, isEn)
    }

    var isEditing by remember(entry.id) { mutableStateOf(false) }
    var editedBeta by remember(displayEntry.id, displayEntry.betaNotes) { mutableStateOf(displayEntry.betaNotes) }
    var editedConditions by remember(displayEntry.id, displayEntry.conditions) { mutableStateOf(displayEntry.conditions) }
    var editedFeel by remember(displayEntry.id, displayEntry.perceivedFeel) { mutableStateOf(displayEntry.perceivedFeel) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GradeSquareBadge(
                grade = displayEntry.gradeDisplay,
                secondaryGrade = displayEntry.secondaryGrade,
                containerColor = badgeBg,
                contentColor = badgeFg,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayEntry.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${displayEntry.region} · ${displayEntry.sector}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onDismiss) {
                Text(tr("Zamknij", "Close"))
            }
        }

        // Styl przejścia z wyjaśnieniem
        Surface(
            onClick = onOpenStyleGuide,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AscentStyleBadge(style = displayEntry.style, showFriendlyLabel = false)
                        Text(
                            text = "${displayEntry.style.label} (${displayEntry.style.displayHint(isEn)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    val attemptsTxt = if (isEn) {
                        if (displayEntry.attempts == 1) "1 try" else "${displayEntry.attempts} tries"
                    } else {
                        "${displayEntry.attempts} ${attemptsWord(displayEntry.attempts)}"
                    }
                    val dateTxt = DateFormatter.formatRelativeDate(displayEntry.recordedAtMillis, displayEntry.dateLabel, isEn)
                    Text(
                        text = "$attemptsTxt · $dateTxt",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = displayEntry.style.displayDescription(isEn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Porównanie wyceny we wszystkich 4 skalach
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
                    text = tr("Wycena w 4 systemach", "Grade across 4 scales"),
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GradeScale.entries.forEach { scale ->
                        val isNative = scale == displayEntry.scale
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isNative) {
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
                                    color = if (isNative) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Text(
                                    text = convertedAllScales.rangesByScale[scale] ?: displayEntry.gradeDisplay,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNative) {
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

        // Szczegółowe parametry przejścia
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val activeUnit = LocalMeasurementUnit.current
                DetailInfoRow(
                    icon = Icons.Outlined.Landscape,
                    label = tr("Formacja i typ skały", "Formation & rock type"),
                    value = displayEntry.formation,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DetailInfoRow(
                    icon = Icons.Outlined.Straighten,
                    label = tr("Długość / asekuracja / ruchy", "Length / protection / moves"),
                    value = UnitConverter.formatMeasurementsInText(displayEntry.lengthOrMoves, activeUnit),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DetailInfoRow(
                    icon = Icons.Outlined.Thermostat,
                    label = tr("Warunki przejścia", "Conditions"),
                    value = UnitConverter.formatMeasurementsInText(editedConditions, activeUnit),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                DetailInfoRow(
                    icon = Icons.Outlined.Explore,
                    label = tr("Lokalizacja / GPS i odczucie", "Location / GPS & feel"),
                    value = "${displayEntry.coordinatesLabel} · ${tr("Odczucie", "Feel")}: $editedFeel",
                )
            }
        }

        // Notatki i patenty (beta) + tryb edycji
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tr("Notatki z przejścia i beta", "Ascent notes & beta"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { isEditing = !isEditing }) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEditing) tr("Podgląd", "Preview") else tr("Edytuj", "Edit"))
                    }
                }

                if (isEditing) {
                    OutlinedTextField(
                        value = editedBeta,
                        onValueChange = { editedBeta = it },
                        label = { Text(tr("Opis patentu / przebieg przejścia", "Beta / sequence notes")) },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedConditions,
                        onValueChange = { editedConditions = it },
                        label = { Text(tr("Warunki (temperatura, tarcie)", "Conditions (temp, friction)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedFeel,
                        onValueChange = { editedFeel = it },
                        label = { Text(tr("Odczuwalna wycena", "Perceived grade")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onSaveDetails(
                                entry.copy(
                                    betaNotes = editedBeta.trim().ifEmpty { entry.betaNotes },
                                    conditions = editedConditions.trim().ifEmpty { entry.conditions },
                                    perceivedFeel = editedFeel.trim().ifEmpty { entry.perceivedFeel },
                                )
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Zapisz zmiany w przejściu", "Save changes"))
                    }
                } else {
                    Text(
                        text = editedBeta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onDelete,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(tr("Usuń wpis z rejestru", "Delete climb from log"), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
            )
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
        shape = RoundedCornerShape(18.dp),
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
                        text = tr("Trend · Lina", "Trend · Rope"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = if (analytics.totalAscents == 0) {
                            tr("Brak danych", "No data")
                        } else {
                            "${analytics.currentLevel} → ${analytics.predictedLevel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            if (analytics.trendPoints.size >= 2) {
                TrendLineCanvas(
                    points = analytics.trendPoints,
                    actualColor = MaterialTheme.colorScheme.primary,
                    predictionColor = MaterialTheme.colorScheme.tertiary,
                    gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    showUncertaintyBand = true,
                    modifier = Modifier.height(68.dp),
                )
            } else {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                ) {
                    Text(
                        text = tr(
                            "Dodaj 2+ przejścia z liną,\naby zobaczyć wykres postępu.",
                            "Log 2+ rope climbs\nto see your trend chart.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val windowLabel = if (isEnglish()) {
                    analytics.predictedWindow.replace("tygodni", "weeks").replace("tygodnie", "weeks")
                } else analytics.predictedWindow
                Text(
                    text = "${tr("Prognoza", "Forecast")}: $windowLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = tr("Otwórz profil", "Open profile"),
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
        shape = RoundedCornerShape(18.dp),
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
                    text = tr("LINA (SKAŁY / GÓRY)", "ROPE (CRAG / ALPINE)"),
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr("1. próba (OS/FL)", "1st try (OS/FL)"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = tr("Wyjaśnienie stylów", "Style guide"),
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(tr("Lina", "Rope"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$ropeRate%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(tr("Baldy", "Boulders"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$boulderRate%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            Text(
                text = tr("Dotknij po opis OS/FL/RP", "Tap for OS/FL/RP guide"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun ClimbEntryCard(
    entry: ClimbEntry,
    showFriendlyStyleLabel: Boolean,
    onClick: () -> Unit,
    onStyleHelpClick: () -> Unit,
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
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        tonalElevation = 0.dp,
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
                    AscentStyleBadge(
                        style = entry.style,
                        showFriendlyLabel = showFriendlyStyleLabel,
                        onClick = onStyleHelpClick,
                    )
                }

                GpsSectorLine(
                    sector = entry.sector,
                    gpsTagged = entry.gpsTagged,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DisciplinePill(discipline = entry.discipline)
                        val isEn = isEnglish()
                        val attemptsText = if (isEn) {
                            if (entry.attempts == 1) "1 try" else "${entry.attempts} tries"
                        } else {
                            "${entry.attempts} ${attemptsWord(entry.attempts)}"
                        }
                        val dateText = DateFormatter.formatRelativeDate(
                            recordedAtMillis = entry.recordedAtMillis,
                            fallbackLabel = entry.dateLabel,
                            isEn = isEn,
                        )
                        Text(
                            text = "$attemptsText · $dateText",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (dateText == "Dzisiaj" || dateText == "Today") semantic.ropeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = tr("Szczegóły przejścia", "Climb details"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

private fun attemptsWord(count: Int): String = when {
    count == 1 -> "próba"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "próby"
    else -> "prób"
}
