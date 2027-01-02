package pl.ur.wspinaczka.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pl.ur.wspinaczka.data.AnalyticsCalculator
import pl.ur.wspinaczka.data.AppBackupCodec
import pl.ur.wspinaczka.data.AppBackupPayload
import pl.ur.wspinaczka.data.AppLanguage
import pl.ur.wspinaczka.data.AscentStyle
import pl.ur.wspinaczka.data.ClimbEntry
import pl.ur.wspinaczka.data.ClimbingCategory
import pl.ur.wspinaczka.data.CloudAccountRepository
import pl.ur.wspinaczka.data.CloudSyncPhase
import pl.ur.wspinaczka.data.CloudSyncStatus
import pl.ur.wspinaczka.data.CloudUser
import pl.ur.wspinaczka.data.CragRegion
import pl.ur.wspinaczka.data.Discipline
import pl.ur.wspinaczka.data.GradeScale
import pl.ur.wspinaczka.data.LocalAppDataStore
import pl.ur.wspinaczka.data.LocalAppLanguage
import pl.ur.wspinaczka.data.LocalMeasurementUnit
import pl.ur.wspinaczka.data.LocalizedChromeStrings
import pl.ur.wspinaczka.data.SampleData
import pl.ur.wspinaczka.data.UserPreferences
import pl.ur.wspinaczka.data.chromeStringsFor
import pl.ur.wspinaczka.ui.components.QuickLogBottomSheet
import pl.ur.wspinaczka.ui.screens.AddProjectBottomSheet
import pl.ur.wspinaczka.ui.screens.AuthScreen
import pl.ur.wspinaczka.ui.screens.ConverterScreen
import pl.ur.wspinaczka.ui.screens.OnboardingScreen
import pl.ur.wspinaczka.ui.screens.ProfilePredictionScreen
import pl.ur.wspinaczka.ui.screens.ProjectsScreen
import pl.ur.wspinaczka.ui.screens.RoutesLogScreen
import pl.ur.wspinaczka.ui.screens.SettingsScreen
import pl.ur.wspinaczka.ui.screens.SkillsScreen
import pl.ur.wspinaczka.ui.theme.WspinaczkaThemeTokens

enum class AppTab(
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    ROUTES(Icons.Outlined.Terrain, Icons.Filled.Terrain),
    PROJECTS(Icons.Outlined.Flag, Icons.Filled.Flag),
    SKILLS(Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    CONVERTER(Icons.Outlined.SwapHoriz, Icons.Filled.SwapHoriz);

    fun label(strings: LocalizedChromeStrings): String = when (this) {
        ROUTES -> strings.routesTab
        PROJECTS -> strings.projectsTab
        SKILLS -> strings.skillsTab
        CONVERTER -> strings.converterTab
    }

    fun title(strings: LocalizedChromeStrings): String = when (this) {
        ROUTES -> strings.routesTitle
        PROJECTS -> strings.projectsTitle
        SKILLS -> strings.skillsTitle
        CONVERTER -> strings.converterTitle
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimbingApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    userPreferences: UserPreferences = UserPreferences(onboardingCompleted = true, authSkippedOffline = true),
    onUpdatePreferences: (UserPreferences) -> Unit = {},
    onResetPreferences: () -> Unit = {},
    initialTab: AppTab = AppTab.ROUTES,
    initialProfileOpen: Boolean = false,
    initialSettingsOpen: Boolean = false,
    initialShowAuth: Boolean? = null,
    initialCloudUser: CloudUser? = null,
    initialShowOnboarding: Boolean? = null,
    initialOnboardingStep: Int = 0,
    initialProfileCategory: ClimbingCategory? = null,
    initialPreferredSkillScale: GradeScale? = null,
    initialEmptyState: Boolean = false,
    cragsOverride: List<CragRegion>? = null,
) {
    val context = LocalContext.current
    val semantic = WspinaczkaThemeTokens.semantic
    var localPrefs by remember(userPreferences) { mutableStateOf(userPreferences) }
    val strings = remember(localPrefs.language) {
        chromeStringsFor(localPrefs.language)
    }
    val updatePrefs: (UserPreferences) -> Unit = { updated ->
        localPrefs = updated
        onUpdatePreferences(updated)
    }

    var cloudUser by remember(cragsOverride, initialCloudUser) {
        mutableStateOf(
            if (cragsOverride != null) initialCloudUser
            else CloudAccountRepository.currentUser(context),
        )
    }
    var cloudSyncStatus by remember { mutableStateOf(CloudSyncStatus()) }
    var hydratedUid by remember { mutableStateOf<String?>(null) }
    var showAuthScreen by remember(initialShowAuth) {
        mutableStateOf(
            initialShowAuth ?: (cragsOverride == null && cloudUser == null && !userPreferences.authSkippedOffline),
        )
    }
    var authOpenedFromSettings by remember { mutableStateOf(false) }
    var isAuthBusy by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    var authInfoMessage by remember { mutableStateOf<String?>(null) }

    var showOnboarding by remember(initialShowOnboarding, userPreferences.onboardingCompleted) {
        mutableStateOf(initialShowOnboarding ?: !userPreferences.onboardingCompleted)
    }
    var onboardingStartStep by remember { mutableStateOf(initialOnboardingStep) }

    var crags by remember(cragsOverride) {
        mutableStateOf(cragsOverride ?: SampleData.loadCragRegions(context))
    }

    var currentTab by remember { mutableStateOf(initialTab) }
    var isProfileOpen by remember { mutableStateOf(initialProfileOpen) }
    var isSettingsOpen by remember { mutableStateOf(initialSettingsOpen) }
    var profileCategory by remember {
        mutableStateOf(initialProfileCategory ?: localPrefs.defaultCategory)
    }
    var preferredSkillScale by remember(localPrefs.preferredDefaultScale) {
        mutableStateOf(initialPreferredSkillScale ?: localPrefs.preferredDefaultScale)
    }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var showAddProjectSheet by remember { mutableStateOf(false) }
    var disclaimerAccepted by remember { mutableStateOf(false) }

    val savedBackup = remember(cragsOverride) {
        if (cragsOverride == null) LocalAppDataStore.load(context) else null
    }
    // Nowy użytkownik na prawdziwym urządzeniu (brak zapisu) startuje z czystym kontem;
    // @Preview (cragsOverride != null) używa danych pokazowych chyba że initialEmptyState == true.
    val startEmpty = savedBackup == null && (cragsOverride == null || initialEmptyState)
    var entries by remember {
        mutableStateOf(
            when {
                savedBackup != null -> savedBackup.entries
                startEmpty -> emptyList()
                else -> SampleData.initialEntries
            },
        )
    }
    var projects by remember {
        mutableStateOf(
            when {
                savedBackup != null -> savedBackup.projects
                startEmpty -> emptyList()
                else -> SampleData.initialProjects
            },
        )
    }
    var skills by remember {
        mutableStateOf(
            if (savedBackup != null) {
                SampleData.initialSkills.map { it.copy(mastered = it.id in savedBackup.masteredSkillIds) }
            } else if (startEmpty) {
                SampleData.initialSkills.map { it.copy(mastered = false) }
            } else {
                SampleData.initialSkills
            },
        )
    }
    var warmupDoneIds by remember { mutableStateOf(savedBackup?.warmupDoneIds ?: emptySet()) }

    // Automatyczny zapis zmian w pamięci urządzenia (nie uruchamia się w @Preview gdzie cragsOverride != null)
    LaunchedEffect(entries, projects, crags, skills, warmupDoneIds, localPrefs) {
        if (cragsOverride == null) {
            val payload = AppBackupPayload(
                preferences = localPrefs,
                entries = entries,
                projects = projects,
                customCrags = crags.filter { it.isCustom },
                masteredSkillIds = skills.filter { it.mastered }.mapTo(mutableSetOf()) { it.id },
                warmupDoneIds = warmupDoneIds,
            )
            LocalAppDataStore.save(context, payload)
        }
    }

    val dynamicRopeAnalytics = remember(entries, localPrefs.language) {
        AnalyticsCalculator.computeFromEntries(
            category = ClimbingCategory.ROPE,
            entries = entries,
            isEn = localPrefs.language == AppLanguage.EN,
        )
    }
    val dynamicBoulderAnalytics = remember(entries, localPrefs.language) {
        AnalyticsCalculator.computeFromEntries(
            category = ClimbingCategory.BOULDER,
            entries = entries,
            isEn = localPrefs.language == AppLanguage.EN,
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val buildCurrentPayload: () -> AppBackupPayload = {
        AppBackupPayload(
            preferences = localPrefs,
            entries = entries,
            projects = projects,
            customCrags = crags.filter { it.isCustom },
            masteredSkillIds = skills.filter { it.mastered }.mapTo(mutableSetOf()) { it.id },
            warmupDoneIds = warmupDoneIds,
        )
    }

    val applyRemoteBackup: (AppBackupPayload, CloudUser) -> Unit = { remotePayload, user ->
        entries = remotePayload.entries
        projects = remotePayload.projects
        val builtInCrags = crags.filterNot { it.isCustom }
        val builtInIds = builtInCrags.mapTo(mutableSetOf()) { it.id }
        crags = remotePayload.customCrags.filterNot { it.id in builtInIds } + builtInCrags
        skills = SampleData.initialSkills.map { item ->
            item.copy(mastered = item.id in remotePayload.masteredSkillIds)
        }
        warmupDoneIds = remotePayload.warmupDoneIds
        val mergedPrefs = remotePayload.preferences.copy(
            onboardingCompleted = true,
            authSkippedOffline = false,
            lastSignedInUid = user.uid,
            displayName = remotePayload.preferences.displayName.ifBlank { user.displayName },
        )
        updatePrefs(mergedPrefs)
        profileCategory = mergedPrefs.defaultCategory
        preferredSkillScale = mergedPrefs.preferredDefaultScale
        showOnboarding = false
    }

    // Subskrypcja stanu uwierzytelnienia Firebase (poza @Preview)
    LaunchedEffect(cragsOverride) {
        if (cragsOverride == null) {
            CloudAccountRepository.observeAuthState(context).collect { observed ->
                if (!isAuthBusy) {
                    cloudUser = observed
                    if (observed == null) {
                        hydratedUid = null
                    }
                }
            }
        }
    }

    // Automatyczne pobranie danych przypisanych do zalogowanego konta przy starcie aplikacji
    LaunchedEffect(cloudUser?.uid, cragsOverride, isAuthBusy) {
        val activeUser = cloudUser
        if (cragsOverride == null && activeUser != null && hydratedUid != activeUser.uid && !isAuthBusy) {
            val isEn = localPrefs.language == AppLanguage.EN
            cloudSyncStatus = CloudSyncStatus(phase = CloudSyncPhase.SYNCING)
            val fetchRes = CloudAccountRepository.fetchUserBackup(activeUser.uid, isEn)
            fetchRes.onSuccess { snapshot ->
                if (snapshot != null) {
                    applyRemoteBackup(snapshot.payload, activeUser)
                    cloudSyncStatus = CloudSyncStatus(
                        phase = CloudSyncPhase.SYNCED,
                        lastSyncedAtMillis = snapshot.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    )
                } else {
                    val switchedAccount = localPrefs.lastSignedInUid.isNotBlank() &&
                        localPrefs.lastSignedInUid != activeUser.uid
                    if (switchedAccount) {
                        entries = emptyList()
                        projects = emptyList()
                        crags = crags.filterNot { it.isCustom }
                        skills = skills.map { it.copy(mastered = false) }
                        warmupDoneIds = emptySet()
                        val freshPrefs = UserPreferences(
                            onboardingCompleted = false,
                            authSkippedOffline = false,
                            lastSignedInUid = activeUser.uid,
                            displayName = activeUser.displayName,
                            language = localPrefs.language,
                            themeMode = localPrefs.themeMode,
                        )
                        updatePrefs(freshPrefs)
                        showOnboarding = true
                    } else {
                        val upgradedPrefs = localPrefs.copy(
                            authSkippedOffline = false,
                            lastSignedInUid = activeUser.uid,
                            displayName = localPrefs.displayName.ifBlank { activeUser.displayName },
                        )
                        updatePrefs(upgradedPrefs)
                    }
                    val initialSave = CloudAccountRepository.saveUserBackup(
                        user = activeUser,
                        payload = AppBackupPayload(
                            preferences = localPrefs,
                            entries = entries,
                            projects = projects,
                            customCrags = crags.filter { it.isCustom },
                            masteredSkillIds = skills.filter { it.mastered }.mapTo(mutableSetOf()) { it.id },
                            warmupDoneIds = warmupDoneIds,
                        ),
                        isEn = isEn,
                    )
                    cloudSyncStatus = initialSave.fold(
                        onSuccess = { ts -> CloudSyncStatus(CloudSyncPhase.SYNCED, ts) },
                        onFailure = { err -> CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage) },
                    )
                }
                hydratedUid = activeUser.uid
            }.onFailure { err ->
                cloudSyncStatus = CloudSyncStatus(
                    phase = CloudSyncPhase.ERROR,
                    errorMessage = err.localizedMessage,
                )
            }
        }
    }

    // Automatyczny zapis w chmurze Cloud Firestore przy każdej zmianie danych zalogowanego użytkownika
    LaunchedEffect(entries, projects, crags, skills, warmupDoneIds, localPrefs, cloudUser?.uid, hydratedUid) {
        val activeUser = cloudUser
        if (cragsOverride == null && activeUser != null && hydratedUid == activeUser.uid && !isAuthBusy) {
            delay(700L)
            cloudSyncStatus = cloudSyncStatus.copy(phase = CloudSyncPhase.SYNCING, errorMessage = null)
            val saveRes = CloudAccountRepository.saveUserBackup(
                user = activeUser,
                payload = buildCurrentPayload(),
                isEn = localPrefs.language == AppLanguage.EN,
            )
            cloudSyncStatus = saveRes.fold(
                onSuccess = { ts -> CloudSyncStatus(CloudSyncPhase.SYNCED, ts) },
                onFailure = { err -> CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage) },
            )
        }
    }

    val handlePostLoginHydration: suspend (CloudUser, Boolean) -> Unit = { signedInUser, isNewAccount ->
        val isEn = localPrefs.language == AppLanguage.EN
        cloudUser = signedInUser
        cloudSyncStatus = CloudSyncStatus(phase = CloudSyncPhase.SYNCING)

        if (isNewAccount) {
            // Nowe konto zawsze startuje z czystymi danymi i dokładnie taką nazwą, jaką podał użytkownik
            val cleanPrefs = UserPreferences(
                onboardingCompleted = false,
                authSkippedOffline = false,
                lastSignedInUid = signedInUser.uid,
                displayName = signedInUser.displayName,
                language = localPrefs.language,
                themeMode = localPrefs.themeMode,
            )
            entries = emptyList()
            projects = emptyList()
            crags = crags.filterNot { it.isCustom }
            skills = skills.map { it.copy(mastered = false) }
            warmupDoneIds = emptySet()
            updatePrefs(cleanPrefs)
            onboardingStartStep = 0
            showOnboarding = true

            val initialPayload = AppBackupPayload(
                preferences = cleanPrefs,
                entries = emptyList(),
                projects = emptyList(),
                customCrags = emptyList(),
                masteredSkillIds = emptySet(),
                warmupDoneIds = emptySet(),
            )
            val saveRes = CloudAccountRepository.saveUserBackup(signedInUser, initialPayload, isEn)
            hydratedUid = signedInUser.uid
            cloudSyncStatus = saveRes.fold(
                onSuccess = { ts -> CloudSyncStatus(CloudSyncPhase.SYNCED, ts) },
                onFailure = { err -> CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage) },
            )
            showAuthScreen = false
            authOpenedFromSettings = false
            val msg = if (signedInUser.displayName.isNotBlank()) {
                if (isEn) "Welcome, ${signedInUser.displayName}!" else "Witaj, ${signedInUser.displayName}!"
            } else {
                if (isEn) "Account created" else "Konto utworzone"
            }
            scope.launch { snackbarHostState.showSnackbar(msg) }
        } else {
            val fetchRes = CloudAccountRepository.fetchUserBackup(signedInUser.uid, isEn)
            fetchRes.onSuccess { snapshot ->
                if (snapshot != null) {
                    applyRemoteBackup(snapshot.payload, signedInUser)
                    hydratedUid = signedInUser.uid
                    cloudSyncStatus = CloudSyncStatus(
                        phase = CloudSyncPhase.SYNCED,
                        lastSyncedAtMillis = snapshot.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    )
                    showAuthScreen = false
                    authOpenedFromSettings = false
                    val msg = if (isEn) "Welcome back!" else "Zalogowano"
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                } else {
                    val switchedFromOtherAccount = localPrefs.lastSignedInUid.isNotBlank() &&
                        localPrefs.lastSignedInUid != signedInUser.uid
                    val targetEntries = if (switchedFromOtherAccount) emptyList() else entries
                    val targetProjects = if (switchedFromOtherAccount) emptyList() else projects
                    val targetCrags = if (switchedFromOtherAccount) crags.filterNot { it.isCustom } else crags
                    val targetSkills = if (switchedFromOtherAccount) skills.map { it.copy(mastered = false) } else skills
                    val targetWarmup = if (switchedFromOtherAccount) emptySet() else warmupDoneIds
                    val targetPrefs = if (switchedFromOtherAccount) {
                        UserPreferences(
                            onboardingCompleted = false,
                            authSkippedOffline = false,
                            lastSignedInUid = signedInUser.uid,
                            displayName = signedInUser.displayName,
                            language = localPrefs.language,
                            themeMode = localPrefs.themeMode,
                        )
                    } else {
                        localPrefs.copy(
                            authSkippedOffline = false,
                            lastSignedInUid = signedInUser.uid,
                            displayName = localPrefs.displayName.ifBlank { signedInUser.displayName },
                        )
                    }
                    entries = targetEntries
                    projects = targetProjects
                    crags = targetCrags
                    skills = targetSkills
                    warmupDoneIds = targetWarmup
                    updatePrefs(targetPrefs)
                    if (!targetPrefs.onboardingCompleted) {
                        onboardingStartStep = 0
                        showOnboarding = true
                    }
                    val initialPayload = AppBackupPayload(
                        preferences = targetPrefs,
                        entries = targetEntries,
                        projects = targetProjects,
                        customCrags = targetCrags.filter { it.isCustom },
                        masteredSkillIds = targetSkills.filter { it.mastered }.mapTo(mutableSetOf()) { it.id },
                        warmupDoneIds = targetWarmup,
                    )
                    val saveRes = CloudAccountRepository.saveUserBackup(signedInUser, initialPayload, isEn)
                    hydratedUid = signedInUser.uid
                    cloudSyncStatus = saveRes.fold(
                        onSuccess = { ts -> CloudSyncStatus(CloudSyncPhase.SYNCED, ts) },
                        onFailure = { err -> CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage) },
                    )
                    showAuthScreen = false
                    authOpenedFromSettings = false
                    val msg = if (isEn) "Signed in" else "Zalogowano"
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            }.onFailure { err ->
                cloudSyncStatus = CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage)
                showAuthScreen = false
                authOpenedFromSettings = false
                scope.launch {
                    snackbarHostState.showSnackbar(err.localizedMessage ?: if (isEn) "Sync failed" else "Błąd synchronizacji")
                }
            }
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val payload = AppBackupPayload(
                preferences = localPrefs,
                entries = entries,
                projects = projects,
                customCrags = crags.filter { it.isCustom },
                masteredSkillIds = skills.filter { it.mastered }.mapTo(mutableSetOf()) { it.id },
                warmupDoneIds = warmupDoneIds,
            )
            val result = AppBackupCodec.writeToUri(context, uri, payload)
            scope.launch {
                val msg = if (result.isSuccess) {
                    if (localPrefs.language == AppLanguage.EN) "Backup exported (${entries.size} routes, ${projects.size} projects)"
                    else "Zapisano kopię zapasową (${entries.size} dróg, ${projects.size} proj.)"
                } else {
                    if (localPrefs.language == AppLanguage.EN) "Export failed: ${result.exceptionOrNull()?.localizedMessage}"
                    else "Błąd eksportu: ${result.exceptionOrNull()?.localizedMessage}"
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val result = AppBackupCodec.readFromUri(context, uri)
            scope.launch {
                result.onSuccess { backup ->
                    updatePrefs(backup.preferences.copy(onboardingCompleted = true))
                    entries = backup.entries
                    projects = backup.projects
                    if (backup.customCrags.isNotEmpty()) {
                        val existingIds = crags.mapTo(mutableSetOf()) { it.id }
                        crags = backup.customCrags.filterNot { it.id in existingIds } + crags
                    }
                    skills = skills.map { item -> item.copy(mastered = item.id in backup.masteredSkillIds) }
                    warmupDoneIds = backup.warmupDoneIds
                    val msg = if (backup.preferences.language == AppLanguage.EN) {
                        "Backup restored (${backup.entries.size} routes, ${backup.projects.size} projects)"
                    } else {
                        "Przywrócono kopię (${backup.entries.size} dróg, ${backup.projects.size} proj.)"
                    }
                    snackbarHostState.showSnackbar(msg)
                }.onFailure { err ->
                    val msg = if (localPrefs.language == AppLanguage.EN) {
                        "Invalid backup file: ${err.localizedMessage}"
                    } else {
                        "Nieprawidłowy plik kopii: ${err.localizedMessage}"
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    BackHandler(enabled = (showAuthScreen && authOpenedFromSettings) || showQuickLogSheet || showAddProjectSheet || isProfileOpen || isSettingsOpen) {
        when {
            showAuthScreen && authOpenedFromSettings -> {
                showAuthScreen = false
                authOpenedFromSettings = false
            }
            showQuickLogSheet -> showQuickLogSheet = false
            showAddProjectSheet -> showAddProjectSheet = false
            isSettingsOpen -> isSettingsOpen = false
            isProfileOpen -> isProfileOpen = false
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides localPrefs.language,
        LocalMeasurementUnit provides localPrefs.measurementUnit,
    ) {
    if (showAuthScreen) {
        AuthScreen(
            language = localPrefs.language,
            onToggleLanguage = { newLang ->
                updatePrefs(localPrefs.copy(language = newLang))
            },
            isBusy = isAuthBusy,
            errorMessage = authErrorMessage,
            infoMessage = authInfoMessage,
            isModalFromSettings = authOpenedFromSettings,
            onSignInEmail = { email, password ->
                authErrorMessage = null
                authInfoMessage = null
                isAuthBusy = true
                scope.launch {
                    val res = CloudAccountRepository.signInWithEmail(
                        email = email,
                        password = password,
                        isEn = localPrefs.language == AppLanguage.EN,
                    )
                    res.onSuccess { user ->
                        handlePostLoginHydration(user, false)
                    }.onFailure { err ->
                        authErrorMessage = err.localizedMessage
                    }
                    isAuthBusy = false
                }
            },
            onSignUpEmail = { email, password, displayName ->
                authErrorMessage = null
                authInfoMessage = null
                isAuthBusy = true
                scope.launch {
                    val res = CloudAccountRepository.signUpWithEmail(
                        email = email,
                        password = password,
                        displayName = displayName,
                        isEn = localPrefs.language == AppLanguage.EN,
                    )
                    res.onSuccess { user ->
                        handlePostLoginHydration(user, true)
                    }.onFailure { err ->
                        authErrorMessage = err.localizedMessage
                    }
                    isAuthBusy = false
                }
            },
            onSignInGoogle = {
                authErrorMessage = null
                authInfoMessage = null
                isAuthBusy = true
                scope.launch {
                    val res = CloudAccountRepository.signInWithGoogle(
                        activityContext = context,
                        isEn = localPrefs.language == AppLanguage.EN,
                    )
                    res.onSuccess { user ->
                        handlePostLoginHydration(user, false)
                    }.onFailure { err ->
                        authErrorMessage = err.localizedMessage
                    }
                    isAuthBusy = false
                }
            },
            onResetPassword = { email ->
                authErrorMessage = null
                authInfoMessage = null
                scope.launch {
                    val isEn = localPrefs.language == AppLanguage.EN
                    val res = CloudAccountRepository.sendPasswordReset(email, isEn)
                    res.onSuccess {
                        authInfoMessage = if (isEn) {
                            "Password reset link sent to ${email.trim()}."
                        } else {
                            "Wysłano link do resetu hasła na adres ${email.trim()}."
                        }
                    }.onFailure { err ->
                        authErrorMessage = err.localizedMessage
                    }
                }
            },
            onContinueOffline = {
                authErrorMessage = null
                authInfoMessage = null
                if (!authOpenedFromSettings) {
                    updatePrefs(localPrefs.copy(authSkippedOffline = true))
                }
                authOpenedFromSettings = false
                showAuthScreen = false
            },
        )
    } else if (showOnboarding) {
        OnboardingScreen(
            preferences = localPrefs,
            initialStep = onboardingStartStep,
            onPreferencesChange = updatePrefs,
            onFinish = { completedPrefs ->
                updatePrefs(completedPrefs.copy(onboardingCompleted = true))
                profileCategory = completedPrefs.defaultCategory
                preferredSkillScale = completedPrefs.preferredDefaultScale
                isSettingsOpen = false
                isProfileOpen = false
                showOnboarding = false
                scope.launch {
                    val msg = if (completedPrefs.language == AppLanguage.EN) {
                        "Welcome, ${completedPrefs.effectiveDisplayName}! Your preferences are saved."
                    } else {
                        "Witaj, ${completedPrefs.effectiveDisplayName}! Twoje ustawienia zostały zapisane."
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
        )
    } else {

    val isSubScreenOpen = isProfileOpen || isSettingsOpen
    val addCustomCrag: (CragRegion) -> Unit = { newCrag ->
        crags = listOf(newCrag) + crags
        scope.launch {
            val msg = if (localPrefs.language == AppLanguage.EN) {
                "Added location: ${newCrag.sector}"
            } else {
                "Dodano lokalizację: ${newCrag.sector}"
            }
            snackbarHostState.showSnackbar(msg)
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
                        if (isSubScreenOpen) {
                            IconButton(
                                onClick = {
                                    isProfileOpen = false
                                    isSettingsOpen = false
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = strings.backContentDesc,
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = when {
                                isSettingsOpen -> strings.settingsTitle
                                isProfileOpen -> strings.profileTitle
                                else -> currentTab.title(strings)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    actions = {
                        if (!isSettingsOpen) {
                            IconButton(
                                onClick = {
                                    isProfileOpen = false
                                    isSettingsOpen = true
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = strings.settingsContentDesc,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        if (!isProfileOpen && !isSettingsOpen) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 14.dp, start = 2.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .border(1.dp, semantic.hairline, CircleShape)
                                    .clickable {
                                        isSettingsOpen = false
                                        isProfileOpen = true
                                    },
                            ) {
                                Text(
                                    text = localPrefs.initials,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    },
                )
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = semantic.hairline,
                )
            }
        },
        floatingActionButton = {
            if (!isSubScreenOpen) {
                when (currentTab) {
                    AppTab.ROUTES -> {
                        ExtendedFloatingActionButton(
                            onClick = { showQuickLogSheet = true },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp,
                            ),
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text(strings.quickLogFab, style = MaterialTheme.typography.labelLarge) },
                        )
                    }
                    AppTab.PROJECTS -> {
                        ExtendedFloatingActionButton(
                            onClick = { showAddProjectSheet = true },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp,
                            ),
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text(strings.newProjectFab, style = MaterialTheme.typography.labelLarge) },
                        )
                    }
                    else -> Unit
                }
            }
        },
        bottomBar = {
            if (!isSubScreenOpen) {
                AppleFloatingBottomBar(
                    currentTab = currentTab,
                    strings = strings,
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
            when {
                isSettingsOpen -> SettingsScreen(
                    preferences = localPrefs,
                    onUpdatePreferences = updatePrefs,
                    cloudUser = cloudUser,
                    cloudSyncStatus = cloudSyncStatus,
                    onOpenSignIn = {
                        authErrorMessage = null
                        authInfoMessage = null
                        authOpenedFromSettings = true
                        showAuthScreen = true
                    },
                    onSyncCloudNow = {
                        val activeUser = cloudUser
                        if (activeUser != null) {
                            scope.launch {
                                val isEn = localPrefs.language == AppLanguage.EN
                                cloudSyncStatus = cloudSyncStatus.copy(phase = CloudSyncPhase.SYNCING, errorMessage = null)
                                val res = CloudAccountRepository.saveUserBackup(
                                    user = activeUser,
                                    payload = buildCurrentPayload(),
                                    isEn = isEn,
                                )
                                res.onSuccess { ts ->
                                    hydratedUid = activeUser.uid
                                    cloudSyncStatus = CloudSyncStatus(CloudSyncPhase.SYNCED, ts)
                                    val msg = if (isEn) "Saved" else "Dane zapisane"
                                    snackbarHostState.showSnackbar(msg)
                                }.onFailure { err ->
                                    cloudSyncStatus = CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage)
                                    snackbarHostState.showSnackbar(err.localizedMessage ?: if (isEn) "Sync failed" else "Błąd synchronizacji")
                                }
                            }
                        }
                    },
                    onReloadFromCloud = {
                        val activeUser = cloudUser
                        if (activeUser != null) {
                            scope.launch {
                                val isEn = localPrefs.language == AppLanguage.EN
                                cloudSyncStatus = cloudSyncStatus.copy(phase = CloudSyncPhase.SYNCING, errorMessage = null)
                                val res = CloudAccountRepository.fetchUserBackup(activeUser.uid, isEn)
                                res.onSuccess { snapshot ->
                                    if (snapshot != null) {
                                        applyRemoteBackup(snapshot.payload, activeUser)
                                        hydratedUid = activeUser.uid
                                        cloudSyncStatus = CloudSyncStatus(
                                            phase = CloudSyncPhase.SYNCED,
                                            lastSyncedAtMillis = snapshot.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
                                        )
                                        val msg = if (isEn) "Data refreshed" else "Dane odświeżone"
                                        snackbarHostState.showSnackbar(msg)
                                    } else {
                                        cloudSyncStatus = CloudSyncStatus(CloudSyncPhase.SYNCED, System.currentTimeMillis())
                                        val msg = if (isEn) "No saved data yet" else "Brak zapisanych danych"
                                        snackbarHostState.showSnackbar(msg)
                                    }
                                }.onFailure { err ->
                                    cloudSyncStatus = CloudSyncStatus(CloudSyncPhase.ERROR, errorMessage = err.localizedMessage)
                                    snackbarHostState.showSnackbar(err.localizedMessage ?: "Load failed")
                                }
                            }
                        }
                    },
                    onSignOut = {
                        scope.launch {
                            hydratedUid = null
                            CloudAccountRepository.signOut(context)
                            cloudUser = null
                            cloudSyncStatus = CloudSyncStatus()
                            entries = emptyList()
                            projects = emptyList()
                            crags = crags.filterNot { it.isCustom }
                            skills = skills.map { it.copy(mastered = false) }
                            warmupDoneIds = emptySet()
                            val signedOutPrefs = UserPreferences(
                                onboardingCompleted = true,
                                authSkippedOffline = false,
                                lastSignedInUid = "",
                                language = localPrefs.language,
                                themeMode = localPrefs.themeMode,
                            )
                            updatePrefs(signedOutPrefs)
                            isSettingsOpen = false
                            authOpenedFromSettings = false
                            showAuthScreen = true
                        }
                    },
                    onExportBackupJson = {
                        exportBackupLauncher.launch("wspinaczka_backup.json")
                    },
                    onImportBackupJson = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onLoadDemoData = {
                        entries = SampleData.initialEntries
                        projects = SampleData.initialProjects
                        skills = SampleData.initialSkills
                        val ropeDemo = SampleData.initialEntries.count { it.category == ClimbingCategory.ROPE }
                        val boulderDemo = SampleData.initialEntries.count { it.category == ClimbingCategory.BOULDER }
                        updatePrefs(
                            localPrefs.copy(
                                seasonGoalRopeCompleted = ropeDemo,
                                seasonGoalBoulderCompleted = boulderDemo,
                            ),
                        )
                        scope.launch {
                            val msg = if (localPrefs.language == AppLanguage.EN) {
                                "Loaded demo data (${SampleData.initialEntries.size} climbs, ${SampleData.initialProjects.size} projects)"
                            } else {
                                "Wczytano dane przykładowe (${SampleData.initialEntries.size} dróg, ${SampleData.initialProjects.size} proj.)"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onClearAllData = {
                        entries = emptyList()
                        projects = emptyList()
                        skills = skills.map { it.copy(mastered = false) }
                        warmupDoneIds = emptySet()
                        updatePrefs(
                            localPrefs.copy(
                                seasonGoalRopeCompleted = 0,
                                seasonGoalBoulderCompleted = 0,
                            ),
                        )
                        scope.launch {
                            val msg = if (localPrefs.language == AppLanguage.EN) {
                                "All logged data cleared"
                            } else {
                                "Wyczyszczono wszystkie zapisane dane"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                    onRerunOnboarding = {
                        onboardingStartStep = 0
                        showOnboarding = true
                    },
                    onResetDefaults = {
                        val defaults = UserPreferences(onboardingCompleted = true)
                        localPrefs = defaults
                        onResetPreferences()
                        scope.launch {
                            val msg = if (defaults.language == AppLanguage.EN) {
                                "Default settings restored"
                            } else {
                                "Przywrócono ustawienia domyślne"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    },
                )
                isProfileOpen -> ProfilePredictionScreen(
                    selectedCategory = profileCategory,
                    onSelectCategory = { profileCategory = it },
                    ropeAnalytics = dynamicRopeAnalytics,
                    boulderAnalytics = dynamicBoulderAnalytics,
                    displayName = localPrefs.effectiveDisplayName,
                    initials = localPrefs.initials,
                    homeRegion = localPrefs.effectiveHomeRegion,
                    initialRopeGoalCount = localPrefs.seasonGoalRopeCount,
                    initialRopeCompletedCount = localPrefs.seasonGoalRopeCompleted,
                    initialRopeGoalGrade = localPrefs.seasonGoalRopeGrade,
                    initialBoulderGoalCount = localPrefs.seasonGoalBoulderCount,
                    initialBoulderCompletedCount = localPrefs.seasonGoalBoulderCompleted,
                    initialBoulderGoalGrade = localPrefs.seasonGoalBoulderGrade,
                    onSaveSeasonGoal = { category, completedCount, targetCount, targetGrade ->
                        updatePrefs(
                            if (category == ClimbingCategory.ROPE) {
                                localPrefs.copy(
                                    seasonGoalRopeCompleted = completedCount,
                                    seasonGoalRopeCount = targetCount,
                                    seasonGoalRopeGrade = targetGrade,
                                )
                            } else {
                                localPrefs.copy(
                                    seasonGoalBoulderCompleted = completedCount,
                                    seasonGoalBoulderCount = targetCount,
                                    seasonGoalBoulderGrade = targetGrade,
                                )
                            },
                        )
                    },
                )
                else -> when (currentTab) {
                    AppTab.ROUTES -> RoutesLogScreen(
                        entries = entries,
                        crags = crags,
                        ropeAnalytics = dynamicRopeAnalytics,
                        boulderAnalytics = dynamicBoulderAnalytics,
                        showFriendlyStyleLabels = localPrefs.showBeginnerStyleHints,
                        onOpenProfile = { category ->
                            profileCategory = category
                            isProfileOpen = true
                        },
                        onAddCustomCrag = addCustomCrag,
                        onUpdateEntry = { updated ->
                            entries = entries.map { if (it.id == updated.id) updated else it }
                            scope.launch {
                                val msg = if (localPrefs.language == AppLanguage.EN) {
                                    "Updated details for “${updated.name}”"
                                } else {
                                    "Zaktualizowano szczegóły przejścia „${updated.name}”"
                                }
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                        onDeleteEntry = { id ->
                            val idx = entries.indexOfFirst { it.id == id }
                            val removed = entries.getOrNull(idx)
                            entries = entries.filterNot { it.id == id }
                            if (removed != null) {
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = if (localPrefs.language == AppLanguage.EN) "Deleted “${removed.name}”" else "Usunięto „${removed.name}”",
                                        actionLabel = if (localPrefs.language == AppLanguage.EN) "Undo" else "Cofnij",
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        val mutable = entries.toMutableList()
                                        mutable.add(idx.coerceIn(0, mutable.size), removed)
                                        entries = mutable
                                    }
                                }
                            }
                        },
                        onShowMessage = { msg ->
                            scope.launch {
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                    )
                    AppTab.PROJECTS -> ProjectsScreen(
                        projects = projects,
                        onUpdateProject = { updated ->
                            projects = projects.map { if (it.id == updated.id) updated else it }
                            scope.launch {
                                val isEn = localPrefs.language == AppLanguage.EN
                                val msg = if (isEn) {
                                    "Saved: ${updated.name} (${updated.displaySegmentsProgressLabel(true)} · ${updated.routeCompletionPercent}%)"
                                } else {
                                    "Zapisano: ${updated.name} (${updated.segmentsProgressLabel} · ${updated.routeCompletionPercent}%)"
                                }
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                        onMarkCompleted = { completedProject ->
                            val isEn = localPrefs.language == AppLanguage.EN
                            val projectIndex = projects.indexOfFirst { it.id == completedProject.id }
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
                                dateLabel = if (isEn) "Today" else "Dzisiaj",
                                recordedAtMillis = System.currentTimeMillis(),
                                gpsTagged = completedProject.discipline != Discipline.INDOOR,
                                formation = completedProject.discipline.displayLabel(isEn),
                                lengthOrMoves = completedProject.segmentUnit.formatCount(completedProject.totalSegments, isEn),
                                conditions = completedProject.gearAndConditionsNote,
                                perceivedFeel = if (isEn) "Completed project (100%)" else "Zrealizowany projekt (100%)",
                                betaNotes = "Crux: ${completedProject.cruxNote}\n${completedProject.betaNotes}",
                            )
                            entries = listOf(newEntry) + entries
                            updatePrefs(
                                if (completedProject.category == ClimbingCategory.ROPE) {
                                    localPrefs.copy(seasonGoalRopeCompleted = localPrefs.seasonGoalRopeCompleted + 1)
                                } else {
                                    localPrefs.copy(seasonGoalBoulderCompleted = localPrefs.seasonGoalBoulderCompleted + 1)
                                },
                            )
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = if (localPrefs.language == AppLanguage.EN) {
                                        "Sent! “${completedProject.name}” moved to Routes."
                                    } else {
                                        "Gratulacje! „${completedProject.name}” przeniesiono do Dróg!"
                                    },
                                    actionLabel = if (localPrefs.language == AppLanguage.EN) "Undo" else "Cofnij",
                                    duration = SnackbarDuration.Short,
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    val restoredProjects = projects.toMutableList()
                                    restoredProjects.add(projectIndex.coerceIn(0, restoredProjects.size), completedProject)
                                    projects = restoredProjects
                                    entries = entries.filterNot { it.id == newEntry.id }
                                    updatePrefs(
                                        if (completedProject.category == ClimbingCategory.ROPE) {
                                            localPrefs.copy(seasonGoalRopeCompleted = (localPrefs.seasonGoalRopeCompleted - 1).coerceAtLeast(0))
                                        } else {
                                            localPrefs.copy(seasonGoalBoulderCompleted = (localPrefs.seasonGoalBoulderCompleted - 1).coerceAtLeast(0))
                                        },
                                    )
                                }
                            }
                        },
                    )
                    AppTab.SKILLS -> SkillsScreen(
                        skills = skills,
                        preferredScale = preferredSkillScale,
                        onSelectPreferredScale = { preferredSkillScale = it },
                        safetyTopics = SampleData.safetyTopics,
                        disclaimerAccepted = disclaimerAccepted,
                        warmupDoneIds = warmupDoneIds,
                        onWarmupDoneIdsChange = { warmupDoneIds = it },
                        onToggleSkill = { skillId ->
                            skills = skills.map { item ->
                                if (item.id == skillId) item.copy(mastered = !item.mastered) else item
                            }
                        },
                        onAcceptDisclaimer = { disclaimerAccepted = true },
                    )
                    AppTab.CONVERTER -> ConverterScreen(
                        initialScale = localPrefs.preferredDefaultScale,
                        initialGrade = localPrefs.defaultConverterGrade,
                    )
                }
            }
        }
    }

    if (showQuickLogSheet) {
        val defaultDiscipline = if (localPrefs.defaultCategory == ClimbingCategory.BOULDER) {
            Discipline.BOULDERING
        } else {
            Discipline.ROPE_OUTDOOR
        }
        QuickLogBottomSheet(
            crags = crags,
            defaultRopeScale = localPrefs.preferredRopeScale,
            defaultBoulderScale = localPrefs.preferredBoulderScale,
            defaultDiscipline = defaultDiscipline,
            onAddCustomCrag = addCustomCrag,
            onDismiss = { showQuickLogSheet = false },
            onSave = { newEntry ->
                entries = listOf(newEntry) + entries
                updatePrefs(
                    if (newEntry.category == ClimbingCategory.ROPE) {
                        localPrefs.copy(seasonGoalRopeCompleted = localPrefs.seasonGoalRopeCompleted + 1)
                    } else {
                        localPrefs.copy(seasonGoalBoulderCompleted = localPrefs.seasonGoalBoulderCompleted + 1)
                    },
                )
                showQuickLogSheet = false
                currentTab = AppTab.ROUTES
                scope.launch {
                    val msg = if (localPrefs.language == AppLanguage.EN) {
                        "Saved: ${newEntry.name} (${newEntry.gradeDisplay} ${newEntry.style.label})"
                    } else {
                        "Zapisano: ${newEntry.name} (${newEntry.gradeDisplay} ${newEntry.style.label})"
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
            onSaveMultiple = { newEntries ->
                entries = newEntries + entries
                val ropeAdded = newEntries.count { it.category == ClimbingCategory.ROPE }
                val boulderAdded = newEntries.count { it.category == ClimbingCategory.BOULDER }
                updatePrefs(
                    localPrefs.copy(
                        seasonGoalRopeCompleted = localPrefs.seasonGoalRopeCompleted + ropeAdded,
                        seasonGoalBoulderCompleted = localPrefs.seasonGoalBoulderCompleted + boulderAdded,
                    ),
                )
                showQuickLogSheet = false
                currentTab = AppTab.ROUTES
                val sample = newEntries.firstOrNull()
                if (sample != null) {
                    scope.launch {
                        val isEn = localPrefs.language == AppLanguage.EN
                        val msg = if (newEntries.size == 1) {
                            if (isEn) "Added: ${sample.name} (${sample.style.label})"
                            else "Dodano: ${sample.name} (${sample.style.label})"
                        } else {
                            if (isEn) "Added ×${newEntries.size}: ${sample.name} (${sample.style.label})"
                            else "Dodano ×${newEntries.size}: ${sample.name} (${sample.style.label})"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            },
        )
    }

    if (showAddProjectSheet) {
        AddProjectBottomSheet(
            crags = crags,
            defaultRopeScale = localPrefs.preferredRopeScale,
            defaultBoulderScale = localPrefs.preferredBoulderScale,
            onAddCustomCrag = addCustomCrag,
            onDismiss = { showAddProjectSheet = false },
            onAddProject = { newProject ->
                projects = listOf(newProject) + projects
                showAddProjectSheet = false
                scope.launch {
                    val msg = if (localPrefs.language == AppLanguage.EN) {
                        "Added project: ${newProject.name}"
                    } else {
                        "Dodano projekt: ${newProject.name}"
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            },
        )
    }
    }
    }
}

/**
 * Pływający pasek nawigacji inspirowany Apple DESIGN.md (`floating-sticky-bar` / frosted pill):
 * płaska powierzchnia Parchment/Tile z subtelną linią hairline 1.dp i pojedynczym akcentem Action Blue.
 */
@Composable
private fun AppleFloatingBottomBar(
    currentTab: AppTab,
    strings: LocalizedChromeStrings,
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
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = currentTab == tab
                    val label = tab.label(strings)
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navPillColor",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) semantic.onDockActive else semantic.onDockMuted,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navContentColor",
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = label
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
                            modifier = Modifier.size(21.dp),
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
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
