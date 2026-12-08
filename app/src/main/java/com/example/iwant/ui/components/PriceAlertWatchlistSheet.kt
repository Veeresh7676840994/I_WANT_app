package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

data class PriceWatchItem(
    val id: String,
    val title: String,
    val category: String,
    val area: String,
    val currentPriceInr: Int,
    val targetPriceInr: Int,
    val alertEnabled: Boolean = true,
    val statusBadge: String,
)

@Composable
fun PriceAlertWatchlistSection(
    modifier: Modifier = Modifier,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var watchItems by remember {
        mutableStateOf(
            listOf(
                PriceWatchItem(
                    id = "w1",
                    title = "Honda SP 125 (Disc • Matte Marvel Blue)",
                    category = "Bikes & Scooters",
                    area = "HSR Layout, Bengaluru",
                    currentPriceInr = 104500,
                    targetPriceInr = 101000,
                    alertEnabled = true,
                    statusBadge = "₹3,500 away from target",
                ),
                PriceWatchItem(
                    id = "w2",
                    title = "Maruti Suzuki Swift ZXi+ AMT",
                    category = "Cars & Vehicles",
                    area = "Koramangala, Bengaluru",
                    currentPriceInr = 995000,
                    targetPriceInr = 980000,
                    alertEnabled = true,
                    statusBadge = "Month-end corporate bonus active",
                ),
                PriceWatchItem(
                    id = "w3",
                    title = "Sony WH-1000XM5 Wireless",
                    category = "Headphones & Audio",
                    area = "Indiranagar, Bengaluru",
                    currentPriceInr = 26990,
                    targetPriceInr = 24990,
                    alertEnabled = false,
                    statusBadge = "Price drop alert paused",
                ),
            ),
        )
    }

    var editingItem by remember { mutableStateOf<PriceWatchItem?>(null) }
    var targetInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Gold)
                Text(
                    text = "Price-Drop & Stock Alerts",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "${watchItems.count { it.alertEnabled }} Active",
                color = Color(0xFF66BB6A),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(watchItems, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(
                        1.dp,
                        if (item.alertEnabled) Gold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.category.uppercase(), color = Gold, style = MaterialTheme.typography.labelSmall)
                                Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(item.area, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = item.alertEnabled,
                                onCheckedChange = { enabled ->
                                    watchItems = watchItems.map {
                                        if (it.id == item.id) it.copy(alertEnabled = enabled) else it
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Current Best: ₹${inrFormat.format(item.currentPriceInr)}", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(16.dp))
                                    Text("Target Alert: ₹${inrFormat.format(item.targetPriceInr)}", color = Color(0xFF66BB6A), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    editingItem = item
                                    targetInput = item.targetPriceInr.toString()
                                },
                                border = BorderStroke(1.dp, Gold),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text("Edit Target", color = Gold, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Text(
                            text = item.statusBadge,
                            color = Color(0xFF90CAF9),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }

    editingItem?.let { current ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = Color(0xFF181818),
            title = { Text("Set Target Price Alert", color = Gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(current.title, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it.filter(Char::isDigit) },
                        label = { Text("Notify me when on-road price drops below (₹)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedTarget = targetInput.toIntOrNull() ?: current.targetPriceInr
                        watchItems = watchItems.map {
                            if (it.id == current.id) {
                                it.copy(
                                    targetPriceInr = updatedTarget,
                                    alertEnabled = true,
                                    statusBadge = "Alert active below ₹${inrFormat.format(updatedTarget)}",
                                )
                            } else it
                        }
                        editingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                ) {
                    Text("Save Alert", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
        )
    }
}
