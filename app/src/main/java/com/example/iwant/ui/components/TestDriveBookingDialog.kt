package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

@Composable
fun TestDriveBookingDialog(
    dealershipName: String,
    onDismiss: () -> Unit,
    onConfirmBooking: (day: String, slot: String, mode: String) -> Unit,
) {
    var selectedDay by remember { mutableStateOf("Tomorrow") }
    var selectedSlot by remember { mutableStateOf("10:30 AM") }
    var selectedMode by remember { mutableStateOf("Doorstep (Home/Office)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF181818),
        title = {
            Text(
                text = "Schedule Test Drive • $dealershipName",
                color = Gold,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Day", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tomorrow", "Saturday", "Sunday").forEach { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(day) },
                        )
                    }
                }

                Text("Select Time Slot", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("10:30 AM", "2:30 PM", "5:30 PM").forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot) },
                        )
                    }
                }

                Text("Location Preference", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Doorstep (Home/Office)", "Showroom Visit").forEach { mode ->
                        Surface(
                            onClick = { selectedMode = mode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedMode == mode) Gold.copy(alpha = 0.18f) else Color(0xFF242424),
                            border = BorderStroke(1.dp, if (selectedMode == mode) Gold else Color.Transparent),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = mode,
                                color = Color.White,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmBooking(selectedDay, selectedSlot, selectedMode) },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
            ) {
                Text("Confirm Slot", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
    )
}
