package io.github.aliernfrog.shared.ui.component.expressive

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixGlassCard
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp

@Composable
fun ExpressiveSection(
    title: String?,
    modifier: Modifier = Modifier,
    leadingIcon: Painter? = null,
    titleColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalMiuixUiEnabled.current) {
        Column(modifier.fillMaxWidth()) {
            MiuixGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    if (title != null || leadingIcon != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            leadingIcon?.let { painter ->
                                Icon(
                                    painter = painter,
                                    contentDescription = null,
                                    tint = titleColor,
                                    modifier = Modifier.padding(end = 8.dp).size(18.dp)
                                )
                            }
                            title?.let { MiuixText(text = it) }
                        }
                    }
                    content()
                }
            }
        }
    } else {
        Column(modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            ) {
                leadingIcon?.let { painter ->
                    Icon(
                        painter = painter,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp)
                    )
                }
                Text(
                    text = title ?: "",
                    color = titleColor,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            content()
        }
    }
}