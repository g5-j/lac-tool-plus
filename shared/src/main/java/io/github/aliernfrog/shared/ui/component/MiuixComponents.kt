package io.github.aliernfrog.shared.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicatorBase
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator as MiuixInfiniteProgressIndicatorBase
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import io.github.aliernfrog.shared.util.LocalBlurEnabledValue

@Composable
fun MiuixTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    useLabelAsPlaceholder: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon
    )
}

@Composable
fun MiuixGlassTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    useLabelAsPlaceholder: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    GlassTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon
    )
}

@Composable
fun MiuixStatusBadge(
    text: String?,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    content: @Composable () -> Unit
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (text != null) {
                if (containerColor == null) Badge { Text(text) }
                else Badge(containerColor = containerColor) { Text(text) }
            }
        }
    ) {
        content()
    }
}

@Composable
fun MiuixProgressIndicator(
    progress: Float?,
    modifier: Modifier = Modifier
) {
    LinearProgressIndicator(
        progress = progress?.coerceIn(0f, 1f),
        modifier = modifier
    )
}

@Composable
fun MiuixCircularProgressIndicator(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    strokeWidth: Dp = 4.dp
) {
    MiuixCircularProgressIndicatorBase(
        progress = progress?.coerceIn(0f, 1f),
        modifier = modifier,
        size = size,
        strokeWidth = strokeWidth
    )
}

@Composable
fun MiuixInfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = Color.Gray
) {
    MiuixInfiniteProgressIndicatorBase(
        modifier = modifier,
        size = size,
        color = color
    )
}

@Composable
fun MiuixCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        insideMargin = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) { content() }
}

@Composable
fun MiuixGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassCard(modifier = modifier) { content() }
}

data class MiuixGlassMenuItem(
    val text: String,
    val onClick: () -> Unit,
    val summary: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false
)

@Composable
fun BoxScope.MiuixGlassPopupMenu(
    show: Boolean,
    anchorBounds: Rect,
    items: List<MiuixGlassMenuItem>,
    onDismissRequest: () -> Unit
) {
    if (!LocalMiuixUiEnabled.current) return
    val haptic = LocalHapticFeedback.current
    GlassPopup(
        show = show,
        onDismissRequest = onDismissRequest,
        anchorBounds = anchorBounds,
        backdrop = if (LocalBlurEnabledValue.current) LocalMiuixBackdrop.current else null
    ) {
        items.forEach { item ->
            GlassPopupItem(
                text = item.text,
                summary = item.summary,
                enabled = item.enabled,
                selected = item.selected,
                onClick = {
                    if (item.enabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        item.onClick()
                        onDismissRequest()
                    }
                }
            )
        }
    }
}
