package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

data class OwnershipReminderItem(
    val id: String,
    val title: String,
    val vehicleLabel: String,
    val dueDateOrKm: String,
    val dealershipName: String,
    val isServiceBooked: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleOwnershipVaultSheet(
    onDismiss: () -> Unit,
) {
    var reminders by remember {
        mutableStateOf(
            listOf(
                OwnershipReminderItem(
                    id = "own_1",
                    title = "1st Free Service & Oil Inspection",
                    vehicleLabel = "Maruti Suzuki Swift ZXi+ AMT (KA-01-MW-2026)",
                    dueDateOrKm = "Due at 1,000 km or 30 Days",
                    dealershipName = "Pratham Motors • Koramangala",
                ),
                OwnershipReminderItem(
                    id = "own_2",
                    title = "Zero-Depreciation Insurance Renewal",
                    vehicleLabel = "Maruti Suzuki Swift ZXi+ AMT",
                    dueDateOrKm = "Compare 4 Insurers 15 Days Before Expiry",
                    dealershipName = "I WANT Multi-Insurer Desk",
                ),
                OwnershipReminderItem(
                    id = "own_3",
                    title = "Extended Warranty & RSA Coverage (5 Years)",
                    vehicleLabel = "Chassis Verified • Digital Vault Active",
                    dueDateOrKm = "Valid up to 1,00,000 km",
                    dealershipName = "Pratham Motors • Koramangala",
                ),
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Gold)
                Text(
                    text = "My Garage, Service & Insurance Vault",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Track free services, zero-dep insurance renewals, and warranty coverage after showroom delivery.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(reminders, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Build, contentDescription = null, tint = Gold)
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Text(item.vehicleLabel, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            Text(item.dueDateOrKm, color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(item.dealershipName, color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                                OutlinedButton(
                                    onClick = {
                                        reminders = reminders.map {
                                            if (it.id == item.id) it.copy(isServiceBooked = !it.isServiceBooked) else it
                                        }
                                    },
                                    border = BorderStroke(1.dp, if (item.isServiceBooked) Color(0xFF66BB6A) else Gold),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = if (item.isServiceBooked) "Slot Requested ✓" else "Schedule / Compare",
                                        color = if (item.isServiceBooked) Color(0xFF66BB6A) else Gold,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
