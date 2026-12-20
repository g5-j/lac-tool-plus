package io.github.aliernfrog.pftool_shared.ui.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.github.aliernfrog.pftool_shared.impl.Progress
import io.github.aliernfrog.pftool_shared.ui.component.HorizontalProgressIndicatorWithText
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixProgressIndicator
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.sharedStringResource
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressDialog(
    progress: Progress?,
    onDismissRequest: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    var showDismissButton by remember { mutableStateOf(false) }
    val isIndeterminate = progress?.percentage == null || progress.finished

    fun dismissDialog() {
        if (isIndeterminate) onDismissRequest()
    }

    LaunchedEffect(isIndeterminate) {
        if (!isIndeterminate) return@LaunchedEffect
        delay(10_000.milliseconds)
        showDismissButton = true
    }

    if (LocalMiuixUiEnabled.current) {
        GlassDialog(
            show = true,
            onDismissRequest = {},
            backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null,
            title = sharedStringResource(SharedString::infoPleaseWait)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                MiuixText(
                    text = progress?.description ?: sharedStringResource(SharedString::infoPleaseWait)
                )
                MiuixProgressIndicator(
                    progress = progress?.takeIf { !it.finished }?.float,
                    modifier = Modifier.padding(top = 16.dp)
                )
                AnimatedVisibility(
                    visible = showDismissButton,
                    enter = slideInVertically { it } + scaleIn() + fadeIn(),
                    exit = slideOutVertically { it } + scaleOut() + fadeOut(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            dismissDialog()
                        },
                        role = GlassDialogButtonRole.Destructive
                    ) {
                        MiuixText(sharedStringResource(SharedString::actionCancel))
                    }
                }
            }
        }
        return
    }
    BasicAlertDialog(
        onDismissRequest = {},
        modifier = Modifier
            .clip(AlertDialogDefaults.shape)
            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(AlertDialogDefaults.TonalElevation))
            .padding(
                horizontal = 24.dp,
                vertical = 16.dp
            )
    ) {
        Column {
            HorizontalProgressIndicatorWithText(
                progress = progress,
                textColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.animateContentSize()
            )

            AnimatedVisibility(
                visible = showDismissButton,
                enter = slideInVertically { it } + scaleIn() + fadeIn(),
                exit = slideOutVertically { it } + scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.End)
            ) {
                TextButton(
                    onClick = ::dismissDialog,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(sharedStringResource(SharedString::actionCancel))
                }
            }
        }
    }
}