package com.real1editor.enough.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.real1editor.enough.R

@Composable
fun BudgetPicker(
    minutes: Int,
    onChange: (Int) -> Unit,
) {
    var useHours by rememberSaveable { mutableStateOf(false) }
    val displayValue = if (useHours) minutes / 60 else minutes
    var input by remember(useHours, displayValue) { mutableStateOf(displayValue.toString()) }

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

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !useHours,
                onClick = { useHours = false },
                label = { Text(stringResource(R.string.budget_unit_minutes)) },
            )
            FilterChip(
                selected = useHours,
                onClick = { useHours = true },
                label = { Text(stringResource(R.string.budget_unit_hours)) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = displayValue == preset,
                    onClick = {
                        val value = if (useHours) preset * 60 else preset
                        onChange(value)
                    },
                    label = { Text("$preset $unit") },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }
                input = digits
                digits.toIntOrNull()?.let { value ->
                    onChange(if (useHours) value * 60 else value)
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
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
