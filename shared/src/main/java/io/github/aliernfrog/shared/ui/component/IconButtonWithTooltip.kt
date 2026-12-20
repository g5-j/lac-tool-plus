package io.github.aliernfrog.shared.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import top.yukonga.miuix.kmp.glass.GlassIconButton
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun IconButtonWithTooltip(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tooltipPositioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors()
) {
    val useMiuix = LocalMiuixUiEnabled.current
    val haptic = LocalHapticFeedback.current
    PlainTextTooltipContainer(
        tooltipText = contentDescription,
        modifier = modifier,
        positioning = tooltipPositioning
    ) {
        if (useMiuix) {
            GlassIconButton(
                onClick = {
                    if (enabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    }
                },
                backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        } else {
            IconButton(
                onClick = onClick,
                shapes = IconButtonDefaults.shapes(),
                enabled = enabled,
                colors = colors
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FilledIconButtonWithTooltip(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tooltipPositioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors()
) {
    val useMiuix = LocalMiuixUiEnabled.current
    val haptic = LocalHapticFeedback.current
    PlainTextTooltipContainer(
        tooltipText = contentDescription,
        modifier = modifier,
        positioning = tooltipPositioning
    ) {
        if (useMiuix) {
            GlassIconButton(
                onClick = {
                    if (enabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    }
                },
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        } else {
            FilledIconButton(
                onClick = onClick,
                shapes = IconButtonDefaults.shapes(),
                enabled = enabled,
                colors = colors
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FilledTonalIconButtonWithTooltip(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors()
) {
    val useMiuix = LocalMiuixUiEnabled.current
    val haptic = LocalHapticFeedback.current
    PlainTextTooltipContainer(
        tooltipText = contentDescription,
        modifier = modifier
    ) {
        if (useMiuix) {
            GlassIconButton(
                onClick = {
                    if (enabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    }
                },
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        } else {
            FilledTonalIconButton(
                onClick = onClick,
                shapes = IconButtonDefaults.shapes(),
                enabled = enabled,
                colors = colors
            ) {
                Icon(painter = icon, contentDescription = contentDescription)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlainTextTooltipContainer(
    tooltipText: String,
    modifier: Modifier = Modifier,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    content: @Composable () -> Unit
) {
    val tooltipState = rememberTooltipState()
    Box(modifier) {
        TooltipBox(
            tooltip = {
                PlainTooltip {
                    if (LocalMiuixUiEnabled.current) {
                        MiuixText(text = tooltipText)
                    } else {
                        Text(tooltipText)
                    }
                }
            },
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                positioning = positioning
            ),
            state = tooltipState,
            content = content
        )
    }
}