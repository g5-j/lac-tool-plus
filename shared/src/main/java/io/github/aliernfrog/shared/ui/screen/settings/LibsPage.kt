package io.github.aliernfrog.shared.ui.screen.settings

import androidx.annotation.RawRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.aliernfrog.shared.ui.component.AppModalBottomSheet
import io.github.aliernfrog.shared.ui.component.AppScaffoldNoContentPadding
import io.github.aliernfrog.shared.ui.component.AppSmallTopBar
import io.github.aliernfrog.shared.ui.component.ButtonIcon
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixCard
import io.github.aliernfrog.shared.ui.component.SizedButton
import io.github.aliernfrog.shared.ui.component.OutlinedSizedButton
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveSection
import io.github.aliernfrog.shared.ui.component.form.DividerRow
import io.github.aliernfrog.shared.ui.component.util.BottomSpacer
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.extension.horizontalFadingEdge
import io.github.aliernfrog.shared.util.sharedStringResource
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibsPage(
    @RawRes librariesJSONRes: Int,
    onNavigateBackRequest: () -> Unit
) {
    val hazeState = rememberHazeState()
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    val libs by produceLibraries(librariesJSONRes)
    val librarySheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var selectedLibrary by remember {
        mutableStateOf<Library?>(null)
    }

    AppScaffoldNoContentPadding(
        topBar = { scrollBehavior ->
            AppSmallTopBar(
                title = sharedStringResource(SharedString::settingsAboutLibs),
                hazeState = hazeState,
                scrollBehavior = scrollBehavior,
                onNavigationClick = onNavigateBackRequest
            )
        },
        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        ) {
            item {
                Spacer(Modifier.height(paddingValues.calculateTopPadding()))
            }

            libs?.libraries?.let { libraries ->
                itemsIndexed(libraries) { index, lib ->
                    val onClick: () -> Unit = {
                        scope.launch {
                            selectedLibrary = lib
                            librarySheetState.show()
                        }
                    }

                    val licenses = rememberSaveable {
                        lib.licenses.joinToString(", ") { it.name }
                    }

                    if (LocalMiuixUiEnabled.current) {
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                                .clickable(onClick = onClick)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                MiuixText(text = lib.name)
                                lib.description?.let {
                                    MiuixText(text = it, modifier = Modifier.padding(top = 4.dp))
                                }
                                MiuixText(
                                    text = licenses,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    } else {
                        if (index != 0) DividerRow()
                        ListItem(
                            overlineContent = { Text(lib.name) },
                            supportingContent = {
                                SuggestionChip(
                                    onClick = onClick,
                                    label = { Text(licenses) },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Balance,
                                            contentDescription = sharedStringResource(SharedString::settingsAboutLibsLicense)
                                        )
                                    }
                                )
                            },
                            modifier = Modifier.clickable(onClick = onClick)
                        ) {
                            lib.description?.let { Text(it) }
                        }
                    }
                }
            }

            item {
                BottomSpacer(Modifier.padding(
                    bottom = paddingValues.calculateBottomPadding()
                ))
            }
        }
    }

    AppModalBottomSheet(sheetState = librarySheetState) {
        selectedLibrary?.let { lib ->
            Column(Modifier.fillMaxWidth()) {
                if (LocalMiuixUiEnabled.current) {
                    MiuixText(
                        text = lib.name,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)
                    )
                } else {
                    Text(
                        text = lib.name,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)
                    )
                }
                lib.description?.let {
                    if (LocalMiuixUiEnabled.current) {
                        MiuixText(
                            text = it,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)
                        )
                    } else {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)
                        )
                    }
                }

                val buttonsScrollState = rememberScrollState()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .horizontalFadingEdge(buttonsScrollState)
                        .horizontalScroll(buttonsScrollState)
                        .padding(horizontal = 16.dp)
                ) {
                    lib.website?.let { url ->
                        if (url.contains("://")) {
                            if (LocalMiuixUiEnabled.current) SizedButton(
                                onClick = { uriHandler.openUri(url) },
                                size = ButtonDefaults.MediumContainerHeight
                            ) { textStyle, _, _ ->
                                ButtonIcon(rememberVectorPainter(Icons.AutoMirrored.Filled.OpenInNew))
                                MiuixText(text = sharedStringResource(SharedString::settingsAboutLibsWebsite))
                            } else Button(
                                shapes = ButtonDefaults.shapes(),
                                onClick = { uriHandler.openUri(url) }
                            ) {
                                ButtonIcon(rememberVectorPainter(Icons.AutoMirrored.Filled.OpenInNew))
                                Text(sharedStringResource(SharedString::settingsAboutLibsWebsite))
                            }
                        }
                    }
                    lib.organization?.url?.let { url ->
                        if (url.contains("://")) {
                            if (LocalMiuixUiEnabled.current) SizedButton(
                                onClick = { uriHandler.openUri(url) },
                                size = ButtonDefaults.MediumContainerHeight
                            ) { _, _, _ ->
                                ButtonIcon(rememberVectorPainter(Icons.Default.CorporateFare))
                                MiuixText(text = sharedStringResource(SharedString::settingsAboutLibsOrganization))
                            } else FilledTonalButton(
                                shapes = ButtonDefaults.shapes(),
                                onClick = { uriHandler.openUri(url) }
                            ) {
                                ButtonIcon(rememberVectorPainter(Icons.Default.CorporateFare))
                                Text(sharedStringResource(SharedString::settingsAboutLibsOrganization))
                            }
                        }
                    }
                    lib.developers.forEach { dev ->
                        if (LocalMiuixUiEnabled.current) OutlinedSizedButton(
                            onClick = {
                                dev.organisationUrl?.let { if (it.contains("://")) uriHandler.openUri(it) }
                            },
                            size = ButtonDefaults.MediumContainerHeight
                        ) { _, _, _ ->
                            ButtonIcon(rememberVectorPainter(Icons.Default.Engineering))
                            MiuixText(text = dev.name ?: "Developer")
                        } else OutlinedButton(
                            shapes = ButtonDefaults.shapes(),
                            onClick = {
                                dev.organisationUrl?.let { if (it.contains("://")) uriHandler.openUri(it) }
                            }
                        ) {
                            ButtonIcon(rememberVectorPainter(Icons.Default.Engineering))
                            Text(dev.name ?: "Developer")
                        }
                    }
                }
            }

            lib.licenses.forEach { license ->
                ExpressiveSection(
                    title = license.name
                ) {
                    if (LocalMiuixUiEnabled.current) {
                        MiuixCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                            MiuixText(
                                text = license.licenseContent ?: "",
                                modifier = Modifier.fillMaxWidth().padding(12.dp)
                            )
                        }
                    } else {
                        Text(
                            text = license.licenseContent ?: "",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}