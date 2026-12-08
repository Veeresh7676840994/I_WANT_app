package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

private data class VahanMilestone(
    val id: String,
    val stageTitle: String,
    val detail: String,
    val isCompleted: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VahanRegistrationTrackerBottomSheet(
    rtoJurisdiction: String = "KA-01 (Koramangala RTO)",
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT",
    onDismiss: () -> Unit,
) {
    var vahanRefInput by remember { mutableStateOf("KA01-VHN-2026-88412") }
    var milestones by remember {
        mutableStateOf(
            listOf(
                VahanMilestone(
                    id = "m1",
                    stageTitle = "1. Vahan Application & KA Tax Paid",
                    detail = "Motor Vehicles Tax + Cess remitted against chassis VIN and Aadhaar OTP",
                    isCompleted = true,
                ),
                VahanMilestone(
                    id = "m2",
                    stageTitle = "2. Registration Number Allotted",
                    detail = "State KA number or BH-series mark generated in Parivahan / Vahan portal",
                    isCompleted = true,
                ),
                VahanMilestone(
                    id = "m3",
                    stageTitle = "3. HSRP Plate & 3rd Sticker Fitted",
                    detail = "Laser-etched HSRP + color-coded windshield sticker mounted before delivery",
                    isCompleted = false,
                ),
                VahanMilestone(
                    id = "m4",
                    stageTitle = "4. FASTag Active & Smart Card RC Dispatched",
                    detail = "Confirm FASTag tag ID linked to VRN and track speed-post RC delivery",
                    isCompleted = false,
                ),
            ),
        )
    }

    val completedSteps = milestones.count { it.isCompleted }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = Gold)
                    Text(
                        text = "Vahan, FASTag & HSRP Tracker",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$completedSteps / ${milestones.size} Done",
                    color = if (completedSteps == milestones.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $rtoJurisdiction",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vahanRefInput,
                onValueChange = { vahanRefInput = it.uppercase() },
                label = { Text("Vahan / Parivahan Application ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            milestones.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(
                        1.dp,
                        if (step.isCompleted) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(
                            checked = step.isCompleted,
                            onCheckedChange = { checked ->
                                milestones = milestones.map {
                                    if (it.id == step.id) it.copy(isCompleted = checked) else it
                                }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.stageTitle,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = step.detail,
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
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
