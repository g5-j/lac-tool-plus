package io.github.aliernfrog.shared.ui.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SizedButton(
    onClick: () -> Unit,
    size: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.(textStyle: TextStyle, iconSpacing: Dp, iconSize: Dp) -> Unit
) {
    if (LocalMiuixUiEnabled.current) {
        val hapticFeedback = LocalHapticFeedback.current
        MiuixButton(
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
            enabled = enabled,
            modifier = modifier.sizeIn(minWidth = size, minHeight = size),
            colors = MiuixButtonDefaults.buttonColorsPrimary()
        ) {
            content(
                ButtonDefaults.textStyleFor(size),
                ButtonDefaults.iconSpacingFor(size),
                ButtonDefaults.iconSizeFor(size)
            )
        }
    } else {
        Button(
            onClick = onClick,
            shapes = ButtonDefaults.shapesFor(size),
            contentPadding = ButtonDefaults.contentPaddingFor(size),
            enabled = enabled,
            modifier = modifier.sizeIn(size)
        ) {
            content(
                ButtonDefaults.textStyleFor(size),
                ButtonDefaults.iconSpacingFor(size),
                ButtonDefaults.iconSizeFor(size)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OutlinedSizedButton(
    onClick: () -> Unit,
    size: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.(textStyle: TextStyle, iconSpacing: Dp, iconSize: Dp) -> Unit
) {
    if (LocalMiuixUiEnabled.current) {
        val hapticFeedback = LocalHapticFeedback.current
        MiuixButton(
            onClick = {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
            enabled = enabled,
            modifier = modifier.sizeIn(minWidth = size, minHeight = size),
            colors = MiuixButtonDefaults.buttonColors()
        ) {
            content(
                ButtonDefaults.textStyleFor(size),
                ButtonDefaults.iconSpacingFor(size),
                ButtonDefaults.iconSizeFor(size)
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shapes = ButtonDefaults.shapesFor(size),
            contentPadding = ButtonDefaults.contentPaddingFor(size),
            enabled = enabled,
            modifier = modifier.sizeIn(size)
        ) {
            content(
                ButtonDefaults.textStyleFor(size),
                ButtonDefaults.iconSpacingFor(size),
                ButtonDefaults.iconSizeFor(size)
            )
        }
    }
}
