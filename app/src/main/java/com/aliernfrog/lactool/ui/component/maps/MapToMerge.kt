package com.aliernfrog.lactool.ui.component.maps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.aliernfrog.laclib.util.LACLibUtil
import com.aliernfrog.lactool.R
import com.aliernfrog.lactool.impl.laclib.MutableMapToMerge
import io.github.aliernfrog.shared.ui.component.ButtonIcon
import io.github.aliernfrog.shared.ui.component.LocalMiuixUiEnabled
import io.github.aliernfrog.shared.ui.component.MiuixGlassCard
import io.github.aliernfrog.shared.ui.component.MiuixTextInput
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveRowIcon
import io.github.aliernfrog.shared.ui.component.expressive.ExpressiveSection
import io.github.aliernfrog.shared.ui.component.form.ExpandableRow
import io.github.aliernfrog.shared.ui.component.form.getExpandableRowDefaultExpandedContainerColor
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MapToMerge(
    mapToMerge: MutableMapToMerge,
    modifier: Modifier = Modifier,
    isBaseMap: Boolean = false,
    expanded: Boolean = false,
    onUpdateState: () -> Unit,
    onMakeBase: () -> Unit,
    onRemove: () -> Unit,
    onClickHeader: () -> Unit
) {
    val isCoordsValid = LACLibUtil.parseAsXYZ(mapToMerge.mergePosition) != null
    val useMiuix = LocalMiuixUiEnabled.current
    val haptic = LocalHapticFeedback.current
    ExpandableRow(
        expanded = expanded,
        title = mapToMerge.mapName,
        description = if (!isBaseMap) null else stringResource(R.string.mapsMerge_base_description),
        icon = {
            ExpressiveRowIcon(
                painter = rememberVectorPainter(
                    if (isBaseMap) Icons.Rounded.Home else Icons.Rounded.PinDrop
                )
            )
        },
        showTrailingComponent = !isBaseMap,
        expandedContainerColor = if (isBaseMap) MaterialTheme.colorScheme.surfaceContainerHigh else
            getExpandableRowDefaultExpandedContainerColor(),
        onClickHeader = onClickHeader,
        modifier = modifier
    ) {
        Column {
            if (!isBaseMap) {
                if (useMiuix) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        MiuixTextInput(
                            value = mapToMerge.mergePosition,
                            onValueChange = {
                                mapToMerge.mergePosition = it
                                onUpdateState()
                            },
                            label = stringResource(R.string.mapsMerge_map_position),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Decimal,
                                autoCorrectEnabled = false
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        MiuixText(
                            text = stringResource(
                                if (isCoordsValid) R.string.mapsMerge_map_position_description
                                else R.string.mapsMerge_map_position_invalid
                            ),
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                        )
                    }
                } else OutlinedTextField(
                    value = mapToMerge.mergePosition,
                    onValueChange = {
                        mapToMerge.mergePosition = it
                        onUpdateState()
                    },
                    label = { Text(stringResource(R.string.mapsMerge_map_position)) },
                    supportingText = { Text(stringResource(
                        if (isCoordsValid) R.string.mapsMerge_map_position_description
                        else R.string.mapsMerge_map_position_invalid
                    )) },
                    isError = !isCoordsValid,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal,
                        autoCorrectEnabled = false
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (useMiuix) {
                MiuixGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    MiuixText(
                        text = stringResource(R.string.mapsMerge_map_objects),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    CheckboxPreference(
                        title = stringResource(R.string.mapsMerge_map_objects_spawnpoints),
                        checked = mapToMerge.mergeSpawnpoints,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            mapToMerge.mergeSpawnpoints = it
                            onUpdateState()
                        }
                    )
                    CheckboxPreference(
                        title = stringResource(R.string.mapsMerge_map_objects_racingCheckpoints),
                        checked = mapToMerge.mergeRacingCheckpoints,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            mapToMerge.mergeRacingCheckpoints = it
                            onUpdateState()
                        }
                    )
                    CheckboxPreference(
                        title = stringResource(R.string.mapsMerge_map_objects_tdmSpawnpoints),
                        checked = mapToMerge.mergeTDMSpawnpoints,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            mapToMerge.mergeTDMSpawnpoints = it
                            onUpdateState()
                        }
                    )
                }
            } else ExpressiveSection(stringResource(R.string.mapsMerge_map_objects)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    FilterChip(
                        selected = mapToMerge.mergeSpawnpoints,
                        label = { Text(stringResource(R.string.mapsMerge_map_objects_spawnpoints)) },
                        onClick = {
                            mapToMerge.mergeSpawnpoints = !mapToMerge.mergeSpawnpoints
                            onUpdateState()
                        }
                    )
                    FilterChip(
                        selected = mapToMerge.mergeRacingCheckpoints,
                        label = { Text(stringResource(R.string.mapsMerge_map_objects_racingCheckpoints)) },
                        onClick = {
                            mapToMerge.mergeRacingCheckpoints = !mapToMerge.mergeRacingCheckpoints
                            onUpdateState()
                        }
                    )
                    FilterChip(
                        selected = mapToMerge.mergeTDMSpawnpoints,
                        label = { Text(stringResource(R.string.mapsMerge_map_objects_tdmSpawnpoints)) },
                        onClick = {
                            mapToMerge.mergeTDMSpawnpoints = !mapToMerge.mergeTDMSpawnpoints
                            onUpdateState()
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                if (useMiuix) {
                    if (!isBaseMap) MiuixButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onMakeBase()
                        }
                    ) {
                        MiuixIcon(Icons.Default.Home, contentDescription = null)
                        MiuixText(stringResource(R.string.mapsMerge_map_makeBase))
                    }
                    MiuixButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRemove()
                        }
                    ) {
                        MiuixIcon(Icons.Default.Close, contentDescription = null)
                        MiuixText(stringResource(R.string.mapsMerge_map_remove))
                    }
                } else {
                    if (!isBaseMap) OutlinedButton(
                        onClick = onMakeBase,
                        shapes = ButtonDefaults.shapes()
                    ) {
                        ButtonIcon(rememberVectorPainter(Icons.Default.Home))
                        Text(stringResource(R.string.mapsMerge_map_makeBase))
                    }
                    Button(
                        onClick = onRemove,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        ButtonIcon(rememberVectorPainter(Icons.Default.Close))
                        Text(stringResource(R.string.mapsMerge_map_remove))
                    }
                }
            }
        }
    }
}