package io.github.aliernfrog.pftool_shared.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.aliernfrog.pftool_shared.impl.Progress
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixCircularProgressIndicator
import io.github.aliernfrog.shared.util.SharedString
import io.github.aliernfrog.shared.util.sharedStringResource
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@Composable
fun HorizontalProgressIndicatorWithText(
    progress: Progress?,
    modifier: Modifier = Modifier,
    textColor: Color = Color.Unspecified,
    indicatorColor: Color? = null
) {
    val useMiuix = LocalMiuixUiEnabled.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        CircularProgress(progress = progress, color = indicatorColor)
        if (useMiuix) {
            MiuixText(
                text = progress?.description ?: sharedStringResource(SharedString::infoPleaseWait),
                color = textColor
            )
        } else {
            Text(
                text = progress?.description ?: sharedStringResource(SharedString::infoPleaseWait),
                color = textColor
            )
        }
    }
}

@Composable
fun VerticalProgressIndicatorWithText(
    progress: Progress?,
    modifier: Modifier = Modifier,
    textColor: Color = Color.Unspecified,
    indicatorColor: Color? = null
) {
    val useMiuix = LocalMiuixUiEnabled.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        CircularProgress(progress = progress, color = indicatorColor)
        if (useMiuix) {
            MiuixText(
                text = progress?.description ?: sharedStringResource(SharedString::infoPleaseWait),
                color = textColor,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            Text(
                text = progress?.description ?: sharedStringResource(SharedString::infoPleaseWait),
                color = textColor,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CircularProgress(
    progress: Progress?,
    modifier: Modifier = Modifier,
    color: Color? = null
) {
    if (LocalMiuixUiEnabled.current) {
        MiuixCircularProgressIndicator(
            progress = progress?.let { current -> current.float.takeUnless { current.finished } },
            modifier = modifier
        )
        return
    }

    progress?.float.let {
        if (it == null || progress?.finished == true) return@let CircularWavyProgressIndicator(
            trackColor = color ?: ProgressIndicatorDefaults.circularIndeterminateTrackColor,
            modifier = modifier
        )
        val animated by animateFloatAsState(it)
        CircularWavyProgressIndicator(
            progress = { animated },
            color = color ?: ProgressIndicatorDefaults.circularColor,
            modifier = modifier
        )
    }
}
