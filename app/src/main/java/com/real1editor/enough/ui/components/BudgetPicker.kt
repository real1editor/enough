package com.real1editor.enough.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.real1editor.enough.R
import com.real1editor.enough.ui.theme.AccentSoft
import com.real1editor.enough.ui.theme.AccentStrong
import com.real1editor.enough.ui.theme.Border
import com.real1editor.enough.ui.theme.EnoughTheme
import com.real1editor.enough.ui.theme.Muted
import com.real1editor.enough.ui.theme.OnBackground
import com.real1editor.enough.ui.theme.SurfaceElevated
import com.real1editor.enough.ui.theme.TabularNumberStyle
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

private fun formatHours(minutes: Int): String =
    BigDecimal(minutes)
        .divide(BigDecimal(60), 2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetPicker(
    minutes: Int,
    onChange: (Int) -> Unit,
) {
    var useHours by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf(minutes.toString()) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val presets = if (useHours) {
        listOf(1, 2, 3, 6)
    } else {
        listOf(15, 30, 60, 90)
    }
    val unit = if (useHours) {
        stringResource(R.string.budget_unit_hours)
    } else {
        stringResource(R.string.budget_unit_minutes)
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = AccentSoft,
        selectedLabelColor = AccentStrong,
        containerColor = SurfaceElevated,
        labelColor = Muted,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !useHours,
                onClick = {
                    useHours = false
                    input = minutes.toString()
                },
                label = { Text(stringResource(R.string.budget_unit_minutes)) },
                colors = chipColors,
            )
            FilterChip(
                selected = useHours,
                onClick = {
                    useHours = true
                    input = formatHours(minutes)
                },
                label = { Text(stringResource(R.string.budget_unit_hours)) },
                colors = chipColors,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = if (useHours) minutes == preset * 60 else minutes == preset,
                    onClick = {
                        val value = if (useHours) preset * 60 else preset
                        input = preset.toString()
                        onChange(value)
                    },
                    label = {
                        Text(
                            text = "$preset $unit",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = chipColors,
                )
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' || it == ',' }
                    .replace(',', '.')
                input = cleaned
                cleaned.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { value ->
                    val total = if (useHours) {
                        (value * 60).roundToInt()
                    } else {
                        value.roundToInt()
                    }
                    if (total in 1..600) onChange(total)
                }
            },
            label = {
                Text(
                    stringResource(
                        if (useHours) R.string.budget_hours else R.string.budget_minutes,
                    ),
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
            ),
            textStyle = MaterialTheme.typography.titleMedium.merge(TabularNumberStyle)
                .copy(textAlign = TextAlign.Start),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentStrong,
                unfocusedBorderColor = Border,
                focusedLabelColor = AccentStrong,
                unfocusedLabelColor = Muted,
                cursorColor = AccentStrong,
                focusedTextColor = OnBackground,
                unfocusedTextColor = OnBackground,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BudgetPickerPreview() {
    EnoughTheme {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().padding(16.dp)) {
            BudgetPicker(minutes = 30, onChange = {})
        }
    }
}
