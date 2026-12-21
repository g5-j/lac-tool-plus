package com.aliernfrog.lactool.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.aliernfrog.lactool.SettingsConstant.supportLinks
import com.aliernfrog.lactool.crashReportURL
import com.aliernfrog.lactool.ui.component.MainDestinationContent
import com.aliernfrog.lactool.ui.screen.SettingsScreen
import com.aliernfrog.lactool.ui.screen.maps.MapsEditScreen
import com.aliernfrog.lactool.ui.screen.maps.MapsMaterialsScreen
import com.aliernfrog.lactool.ui.screen.maps.MapsMergeScreen
import com.aliernfrog.lactool.ui.screen.maps.MapsRolesScreen
import com.aliernfrog.lactool.ui.theme.LACToolTheme
import com.aliernfrog.lactool.ui.viewmodel.MainViewModel
import com.aliernfrog.lactool.ui.viewmodel.MapsEditViewModel
import com.aliernfrog.lactool.util.MainDestinationGroup
import com.aliernfrog.lactool.util.SubDestination
import com.aliernfrog.lactool.util.UpdateScreenDestination
import com.aliernfrog.lactool.util.extension.removeLastIfMultiple
import com.aliernfrog.lactool.util.slideTransitionMetadata
import com.aliernfrog.lactool.util.slideVerticalTransitionMetadata
import com.aliernfrog.toptoast.component.TopToast
import com.aliernfrog.toptoast.component.TopToastHost
import com.aliernfrog.toptoast.util.TopToastDefaults
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.pftool_shared.impl.SAFFileCreator
import io.github.aliernfrog.pftool_shared.ui.dialog.ProgressDialog
import io.github.aliernfrog.pftool_shared.util.LocalPFToolSharedString
import io.github.aliernfrog.pftool_shared.util.PFToolSharedString
import io.github.aliernfrog.shared.ui.component.MediaOverlay
import io.github.aliernfrog.shared.ui.component.util.AppContainer
import io.github.aliernfrog.shared.ui.component.util.InsetsObserver
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.ui.screen.UpdatesScreen
import io.github.aliernfrog.shared.ui.screen.settings.SettingsDestination
import io.github.aliernfrog.shared.ui.sheet.CrashDetailsSheet
import io.github.aliernfrog.shared.ui.theme.Theme
import io.github.aliernfrog.shared.ui.theme.supportsMaterialYou
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import io.github.aliernfrog.shared.util.LocalSharedString
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.toggledHazeBlur
import org.koin.android.ext.android.inject
import org.koin.androidx.compose.koinViewModel
import org.koin.androidx.viewmodel.ext.android.getViewModel
import org.koin.core.parameter.parametersOf
import kotlin.getValue

class MainActivity : AppCompatActivity() {
    private lateinit var safTxtFileCreator: SAFFileCreator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        safTxtFileCreator = SAFFileCreator(this, mimeType = "text/plain")
        installSplashScreen()

        val vm = getViewModel<MainViewModel>()
        val sharedString by inject<SharedString>()
        val pfToolSharedString by inject<PFToolSharedString>()

        setContent {
            val context = LocalContext.current
            val view = LocalView.current
            val useDarkTheme = shouldUseDarkTheme(vm.prefs.theme.value)
            val useMiuixUi = vm.prefs.uiStyle.value == 1 && android.os.Build.VERSION.SDK_INT >= 33
            val miuixColorSchemeMode = when (vm.prefs.theme.value) {
                Theme.LIGHT.ordinal -> if (vm.prefs.materialYou.value && supportsMaterialYou) {
                    ColorSchemeMode.MonetLight
                } else ColorSchemeMode.Light
                Theme.DARK.ordinal -> if (vm.prefs.materialYou.value && supportsMaterialYou) {
                    ColorSchemeMode.MonetDark
                } else ColorSchemeMode.Dark
                else -> if (vm.prefs.materialYou.value && supportsMaterialYou) {
                    ColorSchemeMode.MonetSystem
                } else ColorSchemeMode.System
            }
            val miuixThemeController = remember(miuixColorSchemeMode) {
                ThemeController(miuixColorSchemeMode)
            }
            var lastHandledIntentId by rememberSaveable { mutableStateOf<String?>(null) }

            @Composable
            fun AppTheme(content: @Composable () -> Unit) {
                val themedContent: @Composable () -> Unit = {
                    LACToolTheme(
                        darkTheme = useDarkTheme,
                        useLightSystemBars = !useDarkTheme && vm.mediaOverlayData == null,
                        dynamicColors = vm.prefs.materialYou.value,
                        pitchBlack = vm.prefs.pitchBlack.value,
                        content = content
                    )
                }
                if (useMiuixUi) {
                    MiuixTheme(controller = miuixThemeController, content = themedContent)
                } else {
                    themedContent()
                }
            }

            AppTheme {
                CompositionLocalProvider(
                    LocalSharedString provides sharedString,
                    LocalPFToolSharedString provides pfToolSharedString,
                    LocalBlurEnabledValue provides vm.prefs.blur.value,
                    LocalMiuixUiEnabled provides useMiuixUi
                ) {
                    App(vm)
                }
            }

            DisposableEffect(context) {
                val activity = this@MainActivity
                val listener = Consumer<Intent> { intent ->
                    vm.handleIntent(intent, context = context)
                }
                activity.addOnNewIntentListener(listener)
                onDispose {
                    activity.removeOnNewIntentListener(listener)
                }
            }

            LaunchedEffect(Unit) {
                vm.setSafTxtFileCreator(safTxtFileCreator)
                vm.topToastState.setComposeView(view)
                vm.topToastState.setAppTheme { AppTheme(it) }
                this@MainActivity.intent?.let {
                    val id = it.toUri(0)
                    if (id != lastHandledIntentId) vm.handleIntent(it, context = context)
                    lastHandledIntentId = id
                }
            }
        }
    }

    @Composable
    private fun App(vm: MainViewModel) {
        val context = LocalContext.current
        val hazeState = rememberHazeState()
        val miuixBackdrop = if (LocalMiuixUiEnabled.current) rememberLayerBackdrop() else null

        val availableUpdates = vm.availableUpdates.collectAsStateWithLifecycle().value
        val currentVersionInfo = vm.currentVersionInfo.collectAsStateWithLifecycle().value
        val isCheckingForUpdates = vm.isCheckingForUpdates.collectAsStateWithLifecycle().value

        val onNavigateRequest: (Any) -> Unit = {
            vm.navigationBackStack.add(it)
        }

        val onNavigateBackRequest: () -> Unit = {
            vm.navigationBackStack.removeLastIfMultiple()
        }

        /**
         * This is because the current version of navigation3 stores the ViewModel instance
         * in memory unless a different key is used.
         * This may be a bug fixed in later updates, we are currently on a outdated version
         * which is the last version with minSdk 21 so:
         * TODO: take a look at this when minSdk and navigation3 is bumped
         */
        fun getUniqueNavKey() = System.nanoTime().toString()

        InsetsObserver()
        val appContent: @Composable () -> Unit = {
        AppContainer {
            Box(
                modifier = Modifier.hazeSource(hazeState).then(
                    if (LocalMiuixUiEnabled.current && LocalBlurEnabledValue.current) miuixBackdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier else Modifier
                )
            ) {
                NavDisplay(
                    backStack = vm.navigationBackStack,
                    modifier = Modifier.fillMaxSize(),
                    entryProvider = entryProvider {
                        entry<MainDestinationGroup> {
                            MainDestinationContent(vm)
                        }

                        entry<SubDestination.MapsEdit.Root>(
                            metadata = slideTransitionMetadata
                        ) { key ->
                            val vmKey = rememberSaveable { getUniqueNavKey() }
                            MapsEditScreen(
                                vm = koinViewModel(
                                    key = vmKey
                                ) {
                                    parametersOf(key.map, onNavigateBackRequest)
                                },
                                vmKey = vmKey,
                                onNavigateRequest = onNavigateRequest
                            )
                        }

                        entry<SubDestination.MapsEdit.Roles>(
                            metadata = slideTransitionMetadata
                        ) { key ->
                            val mapsEditViewModel = koinViewModel<MapsEditViewModel>(
                                key = key.vmKey
                            )
                            MapsRolesScreen(
                                topToastState = vm.topToastState,
                                roles = mapsEditViewModel.mapEditor?.mapRoles ?: emptyList(),
                                onAddRoleRequest = {
                                    mapsEditViewModel.addRole(it, context)
                                },
                                onDeleteRoleRequest = {
                                    mapsEditViewModel.deleteRole(it, context)
                                },
                                onRoleUpdateRequest = { oldRole, newRole ->
                                    mapsEditViewModel.updateRole(oldRole, newRole, context)
                                },
                                onNavigateBackRequest = onNavigateBackRequest
                            )
                        }

                        entry<SubDestination.MapsEdit.Materials>(
                            metadata = slideTransitionMetadata
                        ) { key ->
                            val mapsEditViewModel = koinViewModel<MapsEditViewModel>(
                                key = key.vmKey
                            )
                            MapsMaterialsScreen(
                                listOptions = vm.prefs.mapsMaterialsListOptions,
                                materialsLoadProgress = mapsEditViewModel.materialsLoadProgress,
                                loadedMaterials = mapsEditViewModel.loadedMaterials,
                                onLoadMaterialsRequest = {
                                    mapsEditViewModel.loadDownloadableMaterials(context)
                                },
                                onOpenMaterialOptionsRequest = {
                                    mapsEditViewModel.openDownloadableMaterialOptions(it)
                                },
                                onNavigateBackRequest = onNavigateBackRequest
                            )
                        }

                        entry<SubDestination.MapsMerge>(
                            metadata = slideTransitionMetadata
                        ) { key ->
                            MapsMergeScreen(
                                vm = koinViewModel(
                                    key = rememberSaveable { getUniqueNavKey() }
                                ) {
                                    parametersOf(key.maps, onNavigateBackRequest)
                                },
                                onNavigateBackRequest = onNavigateBackRequest
                            )
                        }

                        entry<SettingsDestination>(
                            metadata = slideTransitionMetadata
                        ) { destination ->
                            SettingsScreen(
                                destination = destination,
                                onNavigateBackRequest = onNavigateBackRequest,
                                onNavigateRequest = { vm.navigationBackStack.add(it) },
                                onCheckUpdatesRequest = { skipVersionCheck ->
                                    vm.checkUpdates(skipVersionCheck = skipVersionCheck)
                                },
                                onNavigateUpdatesScreenRequest = {
                                    vm.navigationBackStack.add(UpdateScreenDestination)
                                }
                            )
                        }

                        entry<UpdateScreenDestination>(
                            metadata = slideVerticalTransitionMetadata
                        ) {
                            UpdatesScreen(
                                availableUpdates = availableUpdates,
                                currentVersionInfo = currentVersionInfo,
                                isCheckingForUpdates = isCheckingForUpdates,
                                onCheckUpdatesRequest = {
                                    vm.checkUpdates(manuallyTriggered = true)
                                },
                                onNavigateBackRequest = onNavigateBackRequest
                            )
                        }
                    }
                )

                CrashDetailsSheet(
                    throwable = vm.lastCaughtException,
                    crashReportURL = crashReportURL,
                    debugInfo = vm.versionManager.getDebugInfo(),
                    supportLinks = supportLinks
                )

                vm.progressState.currentProgress?.let {
                    ProgressDialog(it) {
                        vm.progressState.currentProgress = null
                    }
                }

                Crossfade(vm.mediaOverlayData) { data ->
                    if (data != null) MediaOverlay(
                        data = data,
                        showMediaOverlayGuidePref = vm.prefs.showMediaOverlayGuide,
                        onDismissRequest = { vm.dismissMediaOverlay() }
                    )
                }
            }

            TopToastHost(
                state = vm.topToastState,
                toast = { state ->
                    TopToast(
                        modifier = Modifier
                            .toggledHazeBlur(
                                containerColor = TopToastDefaults.containerColor,
                                containerOpacity = 0.7f,
                                input = HazeInput.Backdrop(hazeState)
                            ),
                        state = state
                    )
                }
            )
        }
        }
        CompositionLocalProvider(LocalMiuixBackdrop provides miuixBackdrop) {
            if (LocalMiuixUiEnabled.current) {
                MiuixScaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) { appContent() }
                }
            } else {
                appContent()
            }
        }
    }

    @Composable
    private fun shouldUseDarkTheme(theme: Int): Boolean {
        return when(theme) {
            Theme.LIGHT.ordinal -> false
            Theme.DARK.ordinal -> true
            else -> isSystemInDarkTheme()
        }
    }
}