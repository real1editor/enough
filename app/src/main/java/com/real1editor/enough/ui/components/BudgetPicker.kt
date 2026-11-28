package com.real1editor.enough.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun BudgetPicker(
    minutes: Int,
    onChange: (Int) -> Unit,
) {
    val presets = listOf(15, 30, 60, 90)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { preset ->
            FilterChip(
                selected = minutes == preset,
                onClick = { onChange(preset) },
                label = { Text("$preset m") },
            )
        }
    }

    OutlinedTextField(
        value = minutes.toString(),
        onValueChange = { raw ->
            raw.filter { it.isDigit() }.toIntOrNull()?.let { onChange(it) }
        },
        label = { Text("Minutes per day") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
