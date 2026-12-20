package io.github.aliernfrog.shared.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import io.github.aliernfrog.shared.ui.component.LocalMiuixBackdrop
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.sharedStringResource
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import io.github.aliernfrog.shared.ui.component.MiuixGlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DeleteConfirmationDialog(
    name: String,
    onDismissRequest: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    if (LocalMiuixUiEnabled.current) {
        GlassDialog(
            show = true,
            onDismissRequest = onDismissRequest,
            backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null,
            title = sharedStringResource(SharedString::actionDelete)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MiuixGlassCard {
                    MiuixText(
                        text = sharedStringResource(SharedString::infoDeleteQuestion).replace("{NAME}", name),
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismissRequest()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        MiuixText(sharedStringResource(SharedString::actionCancel))
                    }
                    GlassDialogButton(
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirmDelete()
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Destructive
                    ) {
                        MiuixText(sharedStringResource(SharedString::actionDelete))
                    }
                }
            }
        }
        return
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(sharedStringResource(SharedString::actionDelete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(sharedStringResource(SharedString::actionCancel))
            }
        },
        icon = {
            Icon(
                painter = rememberVectorPainter(Icons.Rounded.DeleteForever),
                contentDescription = null
            )
        },
        text = {
            Text(
                text = sharedStringResource(SharedString::infoDeleteQuestion).replace("{NAME}", name),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        }
    )
}