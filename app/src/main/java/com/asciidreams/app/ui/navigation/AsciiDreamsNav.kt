package com.asciidreams.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.asciidreams.app.data.PreferencesRepository
import com.asciidreams.app.ui.screens.CustomCreatorScreen
import com.asciidreams.app.ui.screens.EditorScreen
import com.asciidreams.app.ui.screens.FullscreenPreviewScreen
import com.asciidreams.app.ui.screens.GalleryScreen
import com.asciidreams.app.ui.screens.HomeScreen
import com.asciidreams.app.ui.screens.SettingsScreen
import com.asciidreams.app.ui.theme.TerminalColors
import com.asciidreams.app.wallpaper.WallpaperHelper
import com.asciidreams.engine.model.CustomAnimation
import kotlinx.coroutines.launch

sealed class Route(val path: String, val label: String, val icon: ImageVector? = null) {
    data object Home : Route("home", "Home", Icons.Rounded.Home)
    data object Gallery : Route("gallery", "Gallery", Icons.Rounded.GridView)
    data object Editor : Route("editor", "Editor", Icons.Rounded.Tune)
    data object Settings : Route("settings", "Settings", Icons.Rounded.Settings)
    data object CustomCreator : Route("custom_creator", "Creator")
    data object FullscreenPreview : Route("fullscreen_preview", "Preview")
}

private val bottomNavRoutes = listOf(Route.Home, Route.Gallery, Route.Editor, Route.Settings)

@Composable
fun AsciiDreamsAppRoot(
    repository: PreferencesRepository,
    isWallpaperActive: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val activeConfig by repository.configFlow.collectAsStateWithLifecycle()
    val customAnimations by repository.customAnimationsFlow.collectAsStateWithLifecycle()
    val appSettings by repository.settingsFlow.collectAsStateWithLifecycle()

    var editingCustom by remember { mutableStateOf<CustomAnimation?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun applyWallpaper() {
        val ok = WallpaperHelper.launchLiveWallpaperPicker(context)
        if (!ok) {
            showMessage("Unable to open live wallpaper picker on this device")
        }
    }

    fun navigateTab(route: Route) {
        navController.navigate(route.path) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute in bottomNavRoutes.map { it.path }

    Scaffold(
        containerColor = TerminalColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = TerminalColors.Surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    bottomNavRoutes.forEach { tab ->
                        val selected = currentRoute == tab.path
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon!!,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                unselectedIconColor = TerminalColors.TextSecondary,
                                unselectedTextColor = TerminalColors.TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Route.Home.path
            ) {
                composable(Route.Home.path) {
                    HomeScreen(
                        activeConfig = activeConfig,
                        customAnimations = customAnimations,
                        settings = appSettings,
                        isWallpaperActive = isWallpaperActive,
                        onApplyWallpaper = ::applyWallpaper,
                        onOpenQuickPreview = { navController.navigate(Route.FullscreenPreview.path) },
                        onOpenGallery = { navigateTab(Route.Gallery) },
                        onOpenEditor = { navigateTab(Route.Editor) },
                        onOpenCustomCreator = {
                            editingCustom = null
                            navController.navigate(Route.CustomCreator.path)
                        },
                        onSelectFeatured = { animId ->
                            repository.updateConfig(
                                activeConfig.copy(animationId = animId, customAnimationId = null)
                            )
                            showMessage("Selected scene")
                        }
                    )
                }

                composable(Route.Gallery.path) {
                    GalleryScreen(
                        activeConfig = activeConfig,
                        customAnimations = customAnimations,
                        settings = appSettings,
                        onSelectBuiltIn = { animId ->
                            repository.updateConfig(
                                activeConfig.copy(animationId = animId, customAnimationId = null)
                            )
                            showMessage("Loaded scene into preview & wallpaper")
                        },
                        onSelectCustom = { custom ->
                            val base = custom.defaultConfig ?: activeConfig
                            repository.updateConfig(
                                base.copy(
                                    animationId = "custom:${custom.id}",
                                    customAnimationId = custom.id
                                )
                            )
                            showMessage("Loaded '${custom.name}'")
                        },
                        onEditCustom = { custom ->
                            editingCustom = custom
                            navController.navigate(Route.CustomCreator.path)
                        },
                        onDeleteCustom = { id ->
                            repository.deleteCustomAnimation(id)
                            showMessage("Deleted custom animation")
                        },
                        onCreateNewCustom = {
                            editingCustom = null
                            navController.navigate(Route.CustomCreator.path)
                        },
                        onCustomizeActive = {
                            navigateTab(Route.Editor)
                        }
                    )
                }

                composable(Route.Editor.path) {
                    EditorScreen(
                        activeConfig = activeConfig,
                        customAnimations = customAnimations,
                        onSaveConfig = { updated -> repository.updateConfig(updated) },
                        onImportCustomAndConfig = { custom, cfg ->
                            if (custom != null) {
                                repository.saveCustomAnimation(custom)
                            }
                            if (cfg != null) {
                                repository.updateConfig(cfg)
                            } else if (custom != null) {
                                repository.updateConfig(
                                    activeConfig.copy(
                                        animationId = "custom:${custom.id}",
                                        customAnimationId = custom.id
                                    )
                                )
                            }
                        },
                        onApplyWallpaper = ::applyWallpaper,
                        onOpenFullscreenPreview = { navController.navigate(Route.FullscreenPreview.path) },
                        onOpenCustomCreator = {
                            editingCustom = customAnimations.firstOrNull { it.id == activeConfig.customAnimationId }
                            navController.navigate(Route.CustomCreator.path)
                        },
                        onShowMessage = ::showMessage
                    )
                }

                composable(Route.Settings.path) {
                    SettingsScreen(
                        activeConfig = activeConfig,
                        settings = appSettings,
                        isWallpaperActive = isWallpaperActive,
                        isLiveWallpaperSupported = WallpaperHelper.isLiveWallpaperSupported(context),
                        onUpdateConfig = { repository.updateConfig(it) },
                        onUpdateSettings = { repository.updateSettings(it) },
                        onApplyWallpaper = ::applyWallpaper
                    )
                }

                composable(Route.CustomCreator.path) {
                    CustomCreatorScreen(
                        existingCustom = editingCustom,
                        baseConfig = activeConfig,
                        onBack = { navController.popBackStack() },
                        onSaveCustom = { custom, activate ->
                            repository.saveCustomAnimation(custom)
                            if (activate) {
                                repository.updateConfig(
                                    activeConfig.copy(
                                        animationId = "custom:${custom.id}",
                                        customAnimationId = custom.id
                                    )
                                )
                            }
                        },
                        onApplyWallpaper = ::applyWallpaper,
                        onShowMessage = ::showMessage
                    )
                }

                composable(Route.FullscreenPreview.path) {
                    FullscreenPreviewScreen(
                        config = activeConfig,
                        customAnimations = customAnimations,
                        onBack = { navController.popBackStack() },
                        onCustomize = {
                            navController.popBackStack()
                            navigateTab(Route.Editor)
                        },
                        onApplyWallpaper = ::applyWallpaper
                    )
                }
            }
        }
    }
}
