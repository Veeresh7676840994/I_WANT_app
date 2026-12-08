package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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

private enum class TestDriveVenue(val label: String) {
    DOORSTEP_HOME_OFFICE("Doorstep (Home / Tech Park)"),
    SHOWROOM_ROUTE("Showroom (Flyover & Speed-Breaker Loop)"),
}

private data class RoadTestCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val checked: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestDriveSchedulerBottomSheet(
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT",
    dealershipName: String = "Pratham Motors (Koramangala • KA-01)",
    onDismiss: () -> Unit,
) {
    var venue by remember { mutableStateOf(TestDriveVenue.DOORSTEP_HOME_OFFICE) }
    var pickupAreaInput by remember { mutableStateOf("HSR Layout Sector 2 / Outer Ring Road") }
    var selectedSlot by remember { mutableStateOf("Sat • 10:30 AM") }
    var exactVariantConfirmed by remember { mutableStateOf(true) }
    var isSlotBooked by remember { mutableStateOf(false) }

    var roadTestChecks by remember {
        mutableStateOf(
            listOf(
                RoadTestCheckItem(
                    id = "td_crawl",
                    title = "Bumper-to-Bumper Traffic Creep & Gearbox Smoothness",
                    detail = "Test 0–20 km/h stop-and-go crawl without clutch judder or AMT lag",
                ),
                RoadTestCheckItem(
                    id = "td_hump",
                    title = "Unmarked Speed-Breaker Clearance & Suspension",
                    detail = "Check underbody clearance with 3+ occupants over tall Bengaluru humps",
                ),
                RoadTestCheckItem(
                    id = "td_ramp",
                    title = "Flyover Ramp Hill-Hold & AC Cooling Load",
                    detail = "Verify zero rollback on steep flyover inclines with full AC running",
                ),
                RoadTestCheckItem(
                    id = "td_turn",
                    title = "U-Turn Radius & Apartment Basement Parking Visibility",
                    detail = "Check 360°/reverse camera clarity and A-pillar blind spots in tight ramps",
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = Gold)
                Text(
                    text = "Test Drive & Bengaluru Road-Test Kit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $dealershipName",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TestDriveVenue.entries.forEach { option ->
                    FilterChip(
                        selected = venue == option,
                        onClick = { venue = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = pickupAreaInput,
                onValueChange = { pickupAreaInput = it },
                label = { Text("Bengaluru Pickup Point / Landmark") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Sat • 10:30 AM", "Sun • 11:00 AM", "Weekday • 6:30 PM").forEach { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mandate Exact Transmission / Fuel Demo Unit", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents dealer sending a manual/different trim substitute", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = exactVariantConfirmed,
                    onCheckedChange = { exactVariantConfirmed = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            roadTestChecks.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(
                        1.dp,
                        if (item.checked) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(
                            checked = item.checked,
                            onCheckedChange = { checked ->
                                roadTestChecks = roadTestChecks.map {
                                    if (it.id == item.id) it.copy(checked = checked) else it
                                }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Button(
                onClick = { isSlotBooked = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSlotBooked) Color(0xFF2E7D32) else Gold,
                    contentColor = if (isSlotBooked) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isSlotBooked) "Test Drive Requested ($selectedSlot) ✓" else "Schedule Verified Test Drive",
                    fontWeight = FontWeight.Bold,
                )
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262626), contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}
