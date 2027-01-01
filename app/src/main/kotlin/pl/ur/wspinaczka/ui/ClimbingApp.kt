package pl.ur.wspinaczka.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.ProjectRoute
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.data.SkillItem
import pl.ur.wspinaczka.ui.components.QuickLogBottomSheet
import pl.ur.wspinaczka.ui.screens.ConverterScreen
import pl.ur.wspinaczka.ui.screens.ProfilePredictionScreen
import pl.ur.wspinaczka.ui.screens.ProjectsScreen
import pl.ur.wspinaczka.ui.screens.RoutesLogScreen
import pl.ur.wspinaczka.ui.screens.SkillsScreen

enum class AppTab(
    val label: String,
    val title: String,
    val icon: ImageVector,
) {
    ROUTES("Drogi", "Rejestr Dróg", Icons.Outlined.Terrain),
    PROJECTS("Projekty", "Lista Projektów", Icons.Outlined.Flag),
    SKILLS("Umiejętności", "Baza Umiejętności", Icons.Outlined.FitnessCenter),
    CONVERTER("Konwerter", "Konwerter Skali", Icons.Outlined.SwapHoriz),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimbingApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    initialTab: AppTab = AppTab.ROUTES,
    initialProfileOpen: Boolean = false,
    initialProfileCategory: ClimbingCategory = ClimbingCategory.ROPE,
    cragsOverride: List<CragRegion>? = null,
) {
    val context = LocalContext.current
    val crags = remember(cragsOverride) {
        cragsOverride ?: SampleData.loadCragRegions(context)
    }

    var currentTab by remember { mutableStateOf(initialTab) }
    var isProfileOpen by remember { mutableStateOf(initialProfileOpen) }
    var profileCategory by remember { mutableStateOf(initialProfileCategory) }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var disclaimerAccepted by remember { mutableStateOf(false) }

    var entries by remember { mutableStateOf(SampleData.initialEntries) }
    var projects by remember { mutableStateOf(SampleData.initialProjects) }
    var skills by remember { mutableStateOf(SampleData.initialSkills) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showFab = !isProfileOpen && (currentTab == AppTab.ROUTES || currentTab == AppTab.PROJECTS)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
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
                    Text(
                        text = if (isProfileOpen) "Profil i Predykcja" else currentTab.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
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
                                .padding(end = 12.dp, start = 4.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable { isProfileOpen = true },
                        ) {
                            Text(
                                text = "BB",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (showFab) {
                ExtendedFloatingActionButton(
                    onClick = { showQuickLogSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text("Quick-Log") },
                )
            }
        },
        bottomBar = {
            if (!isProfileOpen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                        )
                    }
                }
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
                        ropeAnalytics = SampleData.ropeAnalytics,
                        boulderAnalytics = SampleData.boulderAnalytics,
                        onOpenProfile = { category ->
                            profileCategory = category
                            isProfileOpen = true
                        },
                    )
                    AppTab.PROJECTS -> ProjectsScreen(
                        projects = projects,
                        onAddAttempt = { projectId ->
                            projects = projects.map { proj ->
                                if (proj.id == projectId) {
                                    proj.copy(
                                        attempts = proj.attempts + 1,
                                        targetProgress = (proj.targetProgress + 0.05f).coerceAtMost(0.98f),
                                    )
                                } else {
                                    proj
                                }
                            }
                        },
                        onMarkCompleted = { completedProject ->
                            projects = projects.filterNot { it.id == completedProject.id }
                            val newEntry = ClimbEntry(
                                id = "done_${System.currentTimeMillis()}",
                                name = completedProject.name,
                                gradeDisplay = completedProject.grade,
                                secondaryGrade = completedProject.secondaryGrade,
                                scale = if (completedProject.category == ClimbingCategory.BOULDER) {
                                    GradeScale.FONT
                                } else {
                                    GradeScale.KURTYKA
                                },
                                category = completedProject.category,
                                discipline = completedProject.discipline,
                                style = AscentStyle.RP,
                                region = completedProject.region,
                                sector = completedProject.sector,
                                attempts = completedProject.attempts,
                                dateLabel = "Dzisiaj",
                                gpsTagged = true,
                            )
                            entries = listOf(newEntry) + entries
                            scope.launch {
                                snackbarHostState.showSnackbar("Dodano „${completedProject.name}” do rejestru dróg!")
                            }
                        },
                    )
                    AppTab.SKILLS -> SkillsScreen(
                        skills = skills,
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
}
