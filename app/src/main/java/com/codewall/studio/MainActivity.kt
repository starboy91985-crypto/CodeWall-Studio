package com.codewall.studio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.codewall.studio.ads.RewardedAdManager
import com.codewall.studio.runtime.DeviceStateProvider
import com.codewall.studio.ui.screens.EditorScreen
import com.codewall.studio.ui.screens.FullscreenPreviewScreen
import com.codewall.studio.ui.screens.GalleryScreen
import com.codewall.studio.ui.screens.LoadingScreen
import com.codewall.studio.ui.screens.SettingsScreen
import com.codewall.studio.ui.screens.WelcomeScreen
import com.codewall.studio.ui.theme.CodeWallTheme
import com.codewall.studio.ui.viewmodel.StudioViewModel

private object Routes {
    const val WELCOME = "welcome"
    const val GALLERY = "gallery"
    const val EDITOR = "editor"
    const val PREVIEW = "preview"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private lateinit var rewardedAdManager: RewardedAdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureHighRefreshRate()
        rewardedAdManager = RewardedAdManager(this)

        setContent {
            val viewModel: StudioViewModel = viewModel()
            val isInitializing by viewModel.isInitializing.collectAsStateWithLifecycle()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val projects by viewModel.projects.collectAsStateWithLifecycle()
            val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
            val updateProgress by viewModel.updateProgress.collectAsStateWithLifecycle()
            val shouldShowAd by viewModel.shouldShowAd.collectAsStateWithLifecycle()
            val isPremiumUnlocked by viewModel.isPremiumUnlocked.collectAsStateWithLifecycle()
            val admobBannerUnitId by viewModel.admobBannerUnitId.collectAsStateWithLifecycle()
            val admobRewardedUnitId by viewModel.admobRewardedUnitId.collectAsStateWithLifecycle()
            val editorProject by viewModel.editorProject.collectAsStateWithLifecycle()

            LaunchedEffect(isInitializing, admobRewardedUnitId) {
                if (!isInitializing) {
                    rewardedAdManager.preload(admobRewardedUnitId)
                }
            }
            val consoleLogs by viewModel.consoleLogs.collectAsStateWithLifecycle()
            val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                DeviceStateProvider.refreshWeatherInBackground(this@MainActivity)
                viewModel.notifyPendingUpdateIfAny()
            }

            LaunchedEffect(isInitializing, settings.onboardingAccepted) {
                if (!isInitializing && settings.onboardingAccepted) {
                    val toRequest = mutableListOf<String>()
                    val hasLoc = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!hasLoc) {
                        toRequest += Manifest.permission.ACCESS_COARSE_LOCATION
                        toRequest += Manifest.permission.ACCESS_FINE_LOCATION
                    } else {
                        DeviceStateProvider.refreshWeatherInBackground(this@MainActivity)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasNotif = ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!hasNotif) {
                            toRequest += Manifest.permission.POST_NOTIFICATIONS
                        }
                    }
                    if (toRequest.isNotEmpty()) {
                        permissionLauncher.launch(toRequest.toTypedArray())
                    }
                }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(statusMessage) {
                val msg = statusMessage
                if (!msg.isNullOrEmpty()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusMessage()
                }
            }

            CodeWallTheme(darkTheme = settings.darkTheme) {
                if (isInitializing) {
                    LoadingScreen()
                    return@CodeWallTheme
                }

                val navController = rememberNavController()
                val startDestination = if (settings.onboardingAccepted) Routes.GALLERY else Routes.WELCOME

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding() * 0f)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination
                        ) {
                            composable(Routes.WELCOME) {
                                WelcomeScreen(
                                    onContinue = {
                                        viewModel.acceptOnboarding()
                                        navController.navigate(Routes.GALLERY) {
                                            popUpTo(Routes.WELCOME) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Routes.GALLERY) {
                                GalleryScreen(
                                    projects = projects,
                                    availableUpdate = availableUpdate,
                                    updateProgress = updateProgress,
                                    shouldShowAd = shouldShowAd,
                                    isPremiumUnlocked = isPremiumUnlocked,
                                    admobBannerUnitId = admobBannerUnitId,
                                    onAdImpression = viewModel::onAdImpressionTriggered,
                                    onRequestUnlockPremium = { onUnlocked ->
                                        rewardedAdManager.show(
                                            activity = this@MainActivity,
                                            onRewardEarned = {
                                                viewModel.unlockPremiumWithReward()
                                                onUnlocked()
                                            },
                                            onUnavailable = { msg ->
                                                viewModel.showStatusMessage(msg)
                                            }
                                        )
                                    },
                                    onSyncNow = viewModel::syncNow,
                                    onRotateDaily = viewModel::rotateDailyWallpaperNow,
                                    onStartUpdate = viewModel::startInAppUpdate,
                                    onDismissUpdate = viewModel::dismissUpdate,
                                    onOpenEditor = { project ->
                                        viewModel.openProject(project)
                                        navController.navigate(Routes.EDITOR)
                                    },
                                    onPreviewProject = { project ->
                                        viewModel.openProject(project)
                                        navController.navigate(Routes.PREVIEW)
                                    },
                                    onNewProject = {
                                        viewModel.createNewProject()
                                        navController.navigate(Routes.EDITOR)
                                    },
                                    onDeleteProject = { project ->
                                        viewModel.deleteProject(project)
                                    },
                                    onOpenSettings = {
                                        navController.navigate(Routes.SETTINGS)
                                    }
                                )
                            }

                            composable(Routes.EDITOR) {
                                EditorScreen(
                                    project = editorProject,
                                    consoleLogs = consoleLogs,
                                    isDarkTheme = settings.darkTheme,
                                    onBack = { navController.popBackStack() },
                                    onUpdateProject = viewModel::updateEditor,
                                    onConsoleMessage = viewModel::addConsoleMessage,
                                    onClearConsole = viewModel::clearConsole,
                                    onFullscreenPreview = { navController.navigate(Routes.PREVIEW) },
                                    onSaveOnly = viewModel::saveProject,
                                    onApplyLiveWallpaper = viewModel::saveAndApplyLiveWallpaper,
                                    onApplyStaticWallpaper = viewModel::saveAndApplyStaticWallpaper,
                                    onImportUri = viewModel::importFromUri,
                                    onExportProject = viewModel::exportCurrentProject
                                )
                            }

                            composable(Routes.PREVIEW) {
                                FullscreenPreviewScreen(
                                    project = editorProject,
                                    onBack = { navController.popBackStack() },
                                    onThumbnailCaptured = viewModel::saveCapturedThumbnail,
                                    onApplyLiveWallpaper = viewModel::saveAndApplyLiveWallpaper,
                                    onApplyDirectEngine = viewModel::applyWithDirectEngine,
                                    onApplyStaticWallpaper = viewModel::saveAndApplyStaticWallpaper
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    settings = settings,
                                    integrityTrusted = viewModel.integrityReport.isTrusted,
                                    onBack = { navController.popBackStack() },
                                    onDarkThemeChange = viewModel::setDarkTheme,
                                    onDefaultFpsChange = viewModel::setDefaultFps,
                                    onDefaultTouchChange = viewModel::setDefaultTouch,
                                    onNotificationsChange = viewModel::setNotificationsEnabled,
                                    onAutoSyncChange = viewModel::setAutoSyncEnabled,
                                    onAutoDailyChange = viewModel::setAutoDailyChangeEnabled,
                                    onDailyCategoryChange = viewModel::setDailyChangeCategory,
                                    onRotateNow = viewModel::rotateDailyWallpaperNow,
                                    onAllowNetworkChange = viewModel::setAllowExternalNetwork,
                                    onClearCache = viewModel::clearThumbnailCache
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun configureHighRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                windowManager.defaultDisplay
            }
            val bestMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                val params: WindowManager.LayoutParams = window.attributes
                params.preferredDisplayModeId = bestMode.modeId
                window.attributes = params
            }
        }
    }
}
