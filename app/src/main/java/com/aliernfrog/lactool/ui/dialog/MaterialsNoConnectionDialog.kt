package com.aliernfrog.lactool.ui.dialog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.aliernfrog.lactool.R
import com.aliernfrog.lactool.util.staticutil.GeneralUtil
import io.github.aliernfrog.pftool_shared.ui.dialog.CustomMessageDialog

@Composable
fun MaterialsNoConnectionDialog() {
    val context = LocalContext.current
    var shown by remember {
        mutableStateOf(!GeneralUtil.isConnectedToInternet(context))
    }

    if (shown) CustomMessageDialog(
        title = stringResource(R.string.mapsMaterials_noConnection),
        text = stringResource(R.string.mapsMaterials_noConnection_description),
        icon = Icons.Rounded.CloudOff,
        onDismissRequest = { shown = false }
    )
}
