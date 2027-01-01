package pl.ur.wspinaczka.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.ui.components.QuickLogBottomSheet
import pl.ur.wspinaczka.ui.screens.AddProjectBottomSheet
import pl.ur.wspinaczka.ui.screens.ConverterScreen
import pl.ur.wspinaczka.ui.screens.ProfilePredictionScreen
import pl.ur.wspinaczka.ui.screens.ProjectsScreen
import pl.ur.wspinaczka.ui.screens.RoutesLogScreen
import pl.ur.wspinaczka.ui.screens.SkillsScreen
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

enum class AppTab(
    val label: String,
    val title: String,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    ROUTES("Drogi", "Rejestr Dróg", Icons.Outlined.Terrain, Icons.Filled.Terrain),
    PROJECTS("Projekty", "Lista Projektów", Icons.Outlined.Flag, Icons.Filled.Flag),
    SKILLS("Umiejętności", "Baza Umiejętności", Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    CONVERTER("Konwerter", "Konwerter Skali", Icons.Outlined.SwapHoriz, Icons.Filled.SwapHoriz),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimbingApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    initialTab: AppTab = AppTab.ROUTES,
    initialProfileOpen: Boolean = false,
    initialProfileCategory: ClimbingCategory = ClimbingCategory.ROPE,
    initialPreferredSkillScale: GradeScale = GradeScale.KURTYKA,
    cragsOverride: List<CragRegion>? = null,
) {
    val context = LocalContext.current
    val semantic = WspinaczkaThemeTokens.semantic
    var crags by remember(cragsOverride) {
        mutableStateOf(cragsOverride ?: SampleData.loadCragRegions(context))
    }

    var currentTab by remember { mutableStateOf(initialTab) }
    var isProfileOpen by remember { mutableStateOf(initialProfileOpen) }
    var profileCategory by remember { mutableStateOf(initialProfileCategory) }
    var preferredSkillScale by remember { mutableStateOf(initialPreferredSkillScale) }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var showAddProjectSheet by remember { mutableStateOf(false) }
    var disclaimerAccepted by remember { mutableStateOf(false) }

    var entries by remember { mutableStateOf(SampleData.initialEntries) }
    var projects by remember { mutableStateOf(SampleData.initialProjects) }
    var skills by remember { mutableStateOf(SampleData.initialSkills) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val addCustomCrag: (CragRegion) -> Unit = { newCrag ->
        crags = listOf(newCrag) + crags
        scope.launch {
            snackbarHostState.showSnackbar("Dodano lokalizację: ${newCrag.sector}")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    navigationIcon = {
                        if (isProfileOpen) {
                            IconButton(onClick = { isProfileOpen = false }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Wróć",
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Ukośno-pionowy sportowy znacznik La Sportiva P3 (Yellow + Red)
                            Column(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.62f)
                                        .background(semantic.sportivaYellow),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.38f)
                                        .background(semantic.sportivaRed),
                                )
                            }
                            Text(
                                text = if (isProfileOpen) "Profil i Predykcja" else currentTab.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Przełącz motyw",
                            )
                        }
                        if (!isProfileOpen) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 14.dp, start = 4.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(semantic.dockContainer)
                                    .border(1.5.dp, semantic.sportivaYellow, CircleShape)
                                    .clickable { isProfileOpen = true },
                            ) {
                                Text(
                                    text = "BB",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = semantic.sportivaYellow,
                                )
                            }
                        }
                    },
                )
                // Subtelny trójsegmentowy pasek akcentowy inspirowany rantem P3 La Sportiva
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(2.5.dp)
                        .clip(CircleShape),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.22f)
                            .fillMaxHeight()
                            .background(semantic.sportivaYellow),
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.14f)
                            .fillMaxHeight()
                            .background(semantic.sportivaRed),
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    )
                }
            }
        },
        floatingActionButton = {
            if (!isProfileOpen) {
                when (currentTab) {
                    AppTab.ROUTES -> {
                        ExtendedFloatingActionButton(
                            onClick = { showQuickLogSheet = true },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text("Quick-Log", fontWeight = FontWeight.Bold) },
                        )
                    }
                    AppTab.PROJECTS -> {
                        ExtendedFloatingActionButton(
                            onClick = { showAddProjectSheet = true },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = semantic.sportivaYellow,
                            contentColor = semantic.onSportivaYellow,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text("Nowy projekt", fontWeight = FontWeight.Bold) },
                        )
                    }
                    else -> Unit
                }
            }
        },
        bottomBar = {
            if (!isProfileOpen) {
                SportivaFloatingBottomBar(
                    currentTab = currentTab,
                    onSelectTab = { currentTab = it },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isProfileOpen) {
                ProfilePredictionScreen(
                    selectedCategory = profileCategory,
                    onSelectCategory = { profileCategory = it },
                    ropeAnalytics = SampleData.ropeAnalytics,
                    boulderAnalytics = SampleData.boulderAnalytics,
                )
            } else {
                when (currentTab) {
                    AppTab.ROUTES -> RoutesLogScreen(
                        entries = entries,
                        crags = crags,
                        ropeAnalytics = SampleData.ropeAnalytics,
                        boulderAnalytics = SampleData.boulderAnalytics,
                        onOpenProfile = { category ->
                            profileCategory = category
                            isProfileOpen = true
                        },
                        onAddCustomCrag = addCustomCrag,
                        onUpdateEntry = { updated ->
                            entries = entries.map { if (it.id == updated.id) updated else it }
                            scope.launch {
                                snackbarHostState.showSnackbar("Zaktualizowano szczegóły przejścia „${updated.name}”")
                            }
                        },
                        onDeleteEntry = { id ->
                            val removed = entries.find { it.id == id }
                            entries = entries.filterNot { it.id == id }
                            scope.launch {
                                snackbarHostState.showSnackbar("Usunięto wpis „${removed?.name ?: ""}”")
                            }
                        },
                    )
                    AppTab.PROJECTS -> ProjectsScreen(
                        projects = projects,
                        onUpdateProject = { updated ->
                            projects = projects.map { if (it.id == updated.id) updated else it }
                            scope.launch {
                                snackbarHostState.showSnackbar("Zapisano: ${updated.name} (${updated.segmentsProgressLabel} · ${updated.routeCompletionPercent}%)")
                            }
                        },
                        onMarkCompleted = { completedProject ->
                            projects = projects.filterNot { it.id == completedProject.id }
                            val newEntry = ClimbEntry(
                                id = "done_${System.currentTimeMillis()}",
                                name = completedProject.name,
                                gradeDisplay = completedProject.grade,
                                secondaryGrade = completedProject.secondaryGrade,
                                scale = completedProject.scale,
                                category = completedProject.category,
                                discipline = completedProject.discipline,
                                style = AscentStyle.RP,
                                region = completedProject.region,
                                sector = completedProject.sector,
                                attempts = completedProject.attempts.coerceAtLeast(1),
                                dateLabel = "Dzisiaj",
                                gpsTagged = completedProject.discipline != Discipline.INDOOR,
                                formation = completedProject.discipline.label,
                                lengthOrMoves = completedProject.segmentUnit.formatCount(completedProject.totalSegments),
                                conditions = completedProject.gearAndConditionsNote,
                                perceivedFeel = "Zrealizowany projekt (100%)",
                                betaNotes = "Crux: ${completedProject.cruxNote}\n${completedProject.betaNotes}",
                            )
                            entries = listOf(newEntry) + entries
                            scope.launch {
                                snackbarHostState.showSnackbar("Gratulacje! „${completedProject.name}” przeniesiono do Rejestru Dróg!")
                            }
                        },
                    )
                    AppTab.SKILLS -> SkillsScreen(
                        skills = skills,
                        preferredScale = preferredSkillScale,
                        onSelectPreferredScale = { preferredSkillScale = it },
                        safetyTopics = SampleData.safetyTopics,
                        disclaimerAccepted = disclaimerAccepted,
                        onToggleSkill = { skillId ->
                            skills = skills.map { item ->
                                if (item.id == skillId) item.copy(mastered = !item.mastered) else item
                            }
                        },
                        onAcceptDisclaimer = { disclaimerAccepted = true },
                    )
                    AppTab.CONVERTER -> ConverterScreen()
                }
            }
        }
    }

    if (showQuickLogSheet) {
        QuickLogBottomSheet(
            crags = crags,
            onAddCustomCrag = addCustomCrag,
            onDismiss = { showQuickLogSheet = false },
            onSave = { newEntry ->
                entries = listOf(newEntry) + entries
                showQuickLogSheet = false
                currentTab = AppTab.ROUTES
                scope.launch {
                    snackbarHostState.showSnackbar("Zapisano: ${newEntry.name} (${newEntry.gradeDisplay} ${newEntry.style.code})")
                }
            },
        )
    }

    if (showAddProjectSheet) {
        AddProjectBottomSheet(
            crags = crags,
            onAddCustomCrag = addCustomCrag,
            onDismiss = { showAddProjectSheet = false },
            onAddProject = { newProject ->
                projects = listOf(newProject) + projects
                showAddProjectSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("Dodano projekt: ${newProject.name} (${newProject.segmentsProgressLabel})")
                }
            },
        )
    }
}

/**
 * Nowoczesny pływający pasek nawigacji w stylu Material Design 3 Expressive (Floating Capsule Toolbar),
 * z kontrastem gumy Vibram i rozwijaną żółtą pigułką La Sportiva dla aktywnej zakładki.
 */
@Composable
private fun SportivaFloatingBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = WspinaczkaThemeTokens.semantic

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = semantic.dockContainer,
            border = BorderStroke(1.dp, semantic.dockBorder),
            shadowElevation = 12.dp,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = currentTab == tab
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) semantic.sportivaYellow else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navPillColor",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) semantic.onSportivaYellow else semantic.onDockMuted,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navContentColor",
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .height(46.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = tab.label
                            }
                            .padding(
                                horizontal = if (isSelected) 16.dp else 14.dp,
                                vertical = 8.dp,
                            ),
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = contentColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
