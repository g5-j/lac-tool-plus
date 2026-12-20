package com.aliernfrog.lactool.ui.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aliernfrog.lactool.R
import io.github.aliernfrog.shared.ui.theme.AppComponentShape
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.preference.CheckboxPreference

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BackupMapThumbnailDialog(
    onConfirm: (doNotShowAgain: Boolean) -> Unit,
    onDismissRequest: () -> Unit
) {
    var doNotShowAgain by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current

    if (LocalMiuixUiEnabled.current) {
        GlassDialog(
            show = true,
            onDismissRequest = onDismissRequest,
            backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null,
            title = stringResource(R.string.info_reminder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    stringResource(R.string.maps_thumbnail_set_backupReminder_description)
                )
                CheckboxPreference(
                    title = stringResource(R.string.maps_thumbnail_set_backupReminder_doNotShowAgain),
                    checked = doNotShowAgain,
                    onCheckedChange = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        doNotShowAgain = it
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismissRequest()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        top.yukonga.miuix.kmp.basic.Text(stringResource(R.string.action_cancel))
                    }
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirm(doNotShowAgain)
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary
                    ) {
                        top.yukonga.miuix.kmp.basic.Text(stringResource(R.string.action_ok))
                    }
                }
            }
        }
    } else AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = { onConfirm(doNotShowAgain) },
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null
            )
        },
        title = {
            Text(stringResource(R.string.info_reminder))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(stringResource(R.string.maps_thumbnail_set_backupReminder_description))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppComponentShape)
                        .clickable {
                            doNotShowAgain = !doNotShowAgain
                        }
                        .padding(end = 4.dp)
                ) {
                    Checkbox(
                        checked = doNotShowAgain,
                        onCheckedChange = { doNotShowAgain = it }
                    )
                    Text(
                        text = stringResource(R.string.maps_thumbnail_set_backupReminder_doNotShowAgain),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    )
}