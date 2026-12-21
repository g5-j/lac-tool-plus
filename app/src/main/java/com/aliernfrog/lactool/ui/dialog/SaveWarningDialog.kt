package com.aliernfrog.lactool.ui.dialog

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aliernfrog.lactool.R
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SaveWarningDialog(
    onDismissRequest: () -> Unit,
    onKeepEditing: () -> Unit,
    onDiscardChanges: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    if (LocalMiuixUiEnabled.current) {
        GlassDialog(
            show = true,
            onDismissRequest = onDismissRequest,
            backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null,
            title = stringResource(R.string.mapsEdit_saveWarning_title)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = stringResource(R.string.mapsEdit_saveWarning_description)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDiscardChanges()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        top.yukonga.miuix.kmp.basic.Text(
                            stringResource(R.string.mapsEdit_saveWarning_discardChanges)
                        )
                    }
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onKeepEditing()
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary
                    ) {
                        top.yukonga.miuix.kmp.basic.Text(
                            stringResource(R.string.mapsEdit_saveWarning_keepEditing)
                        )
                    }
                }
            }
        }
    } else AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                shapes = ButtonDefaults.shapes(),
                onClick = onKeepEditing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(stringResource(R.string.mapsEdit_saveWarning_keepEditing))
            }
        },
        dismissButton = {
            OutlinedButton(
                shapes = ButtonDefaults.shapes(),
                onClick = onDiscardChanges
            ) {
                Text(stringResource(R.string.mapsEdit_saveWarning_discardChanges))
            }
        },
        icon = {
            Icon(
                painter = rememberVectorPainter(Icons.Rounded.Warning),
                contentDescription = null
            )
        },
        title = {
            Text(stringResource(R.string.mapsEdit_saveWarning_title))
        },
        text = {
            Text(
                text = stringResource(R.string.mapsEdit_saveWarning_description),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        }
    )
}