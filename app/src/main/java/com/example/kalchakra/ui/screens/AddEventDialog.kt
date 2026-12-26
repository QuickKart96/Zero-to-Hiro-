package com.example.kalchakra.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.kalchakra.model.PersonalEventType
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.ui.theme.CreamCard
import com.example.ui.theme.MaroonPrimary

@Composable
fun AddEventDialog(
    uiState: KalchakraUiState,
    viewModel: KalchakraViewModel
) {
    if (!uiState.showAddEventDialog) return
    val isBn = uiState.isBn
    val preset = uiState.addEventPresetDate ?: Triple(
        uiState.todayPanjika.gregYear,
        uiState.todayPanjika.gregMonth,
        uiState.todayPanjika.gregDay
    )

    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(PersonalEventType.BIRTHDAY) }
    var dayText by remember { mutableStateOf(preset.third.toString()) }
    var monthText by remember { mutableStateOf(preset.second.toString()) }
    var yearText by remember { mutableStateOf(preset.first.toString()) }

    AlertDialog(
        onDismissRequest = { viewModel.closeAddEventDialog() },
        containerColor = CreamCard,
        shape = RoundedCornerShape(22.dp),
        title = { Text(if (isBn) "নতুন স্মরণিকা / ইভেন্ট" else "Add Personal Event", color = MaroonPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isBn) "নাম / শিরোনাম" else "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("event_title_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isBn) "মন্তব্য (ঐচ্ছিক)" else "Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PersonalEventType.entries) { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(if (isBn) t.labelBn else t.labelEn) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayText, onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        label = { Text(if (isBn) "দিন" else "Day") }, singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthText, onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                        label = { Text(if (isBn) "মাস" else "Mon") }, singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearText, onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        label = { Text(if (isBn) "সাল" else "Year") }, singleLine = true, modifier = Modifier.weight(1.3f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = dayText.toIntOrNull()?.coerceIn(1, 31) ?: preset.third
                    val m = monthText.toIntOrNull()?.coerceIn(1, 12) ?: preset.second
                    val y = yearText.toIntOrNull()?.coerceIn(1900, 2100) ?: preset.first
                    viewModel.savePersonalEvent(title, note, type, y, m, d)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary, contentColor = CreamCard),
                modifier = Modifier.testTag("save_event_button")
            ) {
                Text(if (isBn) "সংরক্ষণ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.closeAddEventDialog() }) {
                Text(if (isBn) "বাতিল" else "Cancel", color = MaroonPrimary)
            }
        }
    )
}
