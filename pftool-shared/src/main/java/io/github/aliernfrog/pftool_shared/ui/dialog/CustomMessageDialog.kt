package io.github.aliernfrog.pftool_shared.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import io.github.aliernfrog.shared.util.SharedString
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import io.github.aliernfrog.shared.util.sharedStringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CustomMessageDialog(
    title: String?,
    text: String?,
    icon: ImageVector? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButtonText: String = sharedStringResource(SharedString::actionDismiss),
    onDismissRequest: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    if (LocalMiuixUiEnabled.current && confirmButton == null) {
        GlassDialog(
            show = true,
            onDismissRequest = onDismissRequest,
            backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null,
            title = title.orEmpty()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                icon?.let {
                    top.yukonga.miuix.kmp.basic.Icon(
                        imageVector = it,
                        contentDescription = null
                    )
                }
                text?.let {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = it,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
                GlassDialogButton(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDismissRequest()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    top.yukonga.miuix.kmp.basic.Text(dismissButtonText)
                }
            }
        }
        return
    }

    @Composable
    fun DismissButton() {
        TextButton(
            shapes = ButtonDefaults.shapes(),
            onClick = onDismissRequest
        ) {
            Text(dismissButtonText)
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            confirmButton?.invoke() ?: DismissButton()
        },
        dismissButton = if (confirmButton != null) { {
            DismissButton()
        } } else null,
        title = title?.let { {
            Text(title)
        } },
        text = text?.let { {
            Text(
                text = text,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        } },
        icon = icon?.let { {
            Icon(
                imageVector = it,
                contentDescription = null
            )
        } }
    )
}