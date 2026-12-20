package io.github.aliernfrog.shared.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton

@Composable
fun FloatingActionButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    text: String? = null,
    expanded: Boolean = true,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = MaterialTheme.colorScheme.contentColorFor(containerColor),
    onClick: () -> Unit
) {
    val useMiuix = LocalMiuixUiEnabled.current
    val haptic = LocalHapticFeedback.current
    if (useMiuix) {
        val click = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        }
        if (text == null) {
            if (LocalBlurEnabledValue.current && LocalMiuixBackdrop.current != null) {
                GlassFloatingActionButton(
                    onClick = click,
                    modifier = modifier,
                    backdrop = LocalMiuixBackdrop.current
                ) {
                    MiuixIcon(imageVector = icon, contentDescription = null)
                }
            } else {
                MiuixFloatingActionButton(onClick = click, modifier = modifier) {
                    MiuixIcon(imageVector = icon, contentDescription = null)
                }
            }
        } else {
            MiuixFloatingActionButton(onClick = click, modifier = modifier.sizeIn(minWidth = 56.dp, minHeight = 56.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiuixIcon(imageVector = icon, contentDescription = text)
                    if (expanded) MiuixText(text = text)
                }
            }
        }
        return
    }

    if (text == null) FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor)
    } else SmallExtendedFloatingActionButton(
        text = { Text(text) },
        icon = {
            Icon(imageVector = icon, contentDescription = text, tint = contentColor)
        },
        onClick = onClick,
        modifier = modifier,
        expanded = expanded,
        shape = FloatingActionButtonDefaults.smallExtendedFabShape,
        containerColor = containerColor,
        contentColor = contentColor
    )
}

@Composable
fun ToggleFloatingActionButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (iconSize: Dp) -> Unit
) {
    val density = LocalDensity.current
    var height by remember { mutableStateOf(200.dp) }
    val containerColor by animateColorAsState(
        if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
    )
    val contentColor by animateColorAsState(
        if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
    )
    val roundness by animateDpAsState(if (checked) (height / 2) else 16.dp)
    val haptic = LocalHapticFeedback.current
    if (LocalMiuixUiEnabled.current) {
        val click = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onCheckedChange(!checked)
        }
        if (LocalBlurEnabledValue.current && LocalMiuixBackdrop.current != null) {
            GlassFloatingActionButton(
                onClick = click,
                modifier = modifier.onSizeChanged {
                    with(density) { height = it.height.toDp() }
                },
                backdrop = LocalMiuixBackdrop.current
            ) { icon(24.dp) }
        } else {
            MiuixFloatingActionButton(
                onClick = click,
                modifier = modifier.onSizeChanged {
                    with(density) { height = it.height.toDp() }
                }
            ) { icon(24.dp) }
        }
    } else FloatingActionButton(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(roundness),
        containerColor = containerColor,
        contentColor = contentColor,
        modifier = modifier.onSizeChanged {
            with(density) { height = it.height.toDp() }
        }
    ) {
        icon(24.dp)
    }
}