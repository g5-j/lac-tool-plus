package com.aliernfrog.lactool.ui.screen.wallpapers

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.aliernfrog.lactool.R
import com.aliernfrog.lactool.ui.screen.permissions.PermissionsScreen
import com.aliernfrog.lactool.ui.viewmodel.WallpapersViewModel
import io.github.aliernfrog.pftool_shared.data.PermissionData
import io.github.aliernfrog.shared.ui.screen.settings.SettingsDestination
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@Composable
fun WallpapersPermissionsScreen(
    bottomPadding: Dp,
    vm: WallpapersViewModel = koinViewModel(),
    onNavigateRequest: (Any) -> Unit
) {
    val permissions = remember { arrayOf(
        PermissionData(
            title = R.string.wallpapers_permissions,
            pref = vm.prefs.lacWallpapersDir,
            recommendedPathDescription = R.string.wallpapers_permissions_recommendedPath_description,
            recommendedPathWarning = R.string.permissions_recommendedFolder_importWallpaperToCreate,
            useUnrecommendedAnywayDescription = R.string.info_useUnrecommendedAnyway_description,
            content = {
                val description = stringResource(R.string.wallpapers_permissions_description)
                if (LocalMiuixUiEnabled.current) MiuixText(text = description)
                else Text(description)
            }
        )
    ) }

    PermissionsScreen(
        *permissions,
        title = stringResource(R.string.wallpapers),
        bottomPadding = bottomPadding,
        onPermissionsGrantedStateChange = {
            vm.permissionsGranted = it
        },
        onNavigateRequest = onNavigateRequest
    ) {
        WallpapersScreen(
            vm = vm,
            bottomPadding = bottomPadding,
            onNavigateSettingsRequest = {
                onNavigateRequest(SettingsDestination.root)
            }
        )
    }
}