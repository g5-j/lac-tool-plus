package io.github.aliernfrog.shared.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassCard

@Composable
fun MiuixTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine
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
fun MiuixGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    GlassCard(modifier = modifier) { content() }
}
