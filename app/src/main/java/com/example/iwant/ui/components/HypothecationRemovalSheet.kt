package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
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

private enum class HpRemovalChannel(
    val label: String,
    val estimatedDays: String,
    val rtoFeeNote: String,
) {
    AUTO_ULI_VAHAN(
        label = "Digital e-NOC via ULI / Vahan (Auto-Removal)",
        estimatedDays = "3–7 Working Days",
        rtoFeeNote = "Zero RTO visit • Bank pushes e-NOC directly to Vahan",
    ),
    MANUAL_FORM_35(
        label = "Physical Bank NOC + Form 35 (Non-ULI Lender)",
        estimatedDays = "10–25 Working Days",
        rtoFeeNote = "Submit Form 35 (2 copies) + NOC within 90 days (~₹300–₹500 fee)",
    ),
}

private data class HpRemovalStep(
    val id: String,
    val title: String,
    val detail: String,
    val completed: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HypothecationRemovalBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    lenderName: String = "HDFC Bank Auto Loan",
    onDismiss: () -> Unit,
) {
    var channel by remember { mutableStateOf(HpRemovalChannel.AUTO_ULI_VAHAN) }
    var nocReferenceInput by remember { mutableStateOf("NOC-BLR-2026-77319") }
    var steps by remember {
        mutableStateOf(
            listOf(
                HpRemovalStep(
                    id = "hp_1",
                    title = "1. Final EMI & Loan Closure Statement Verified",
                    detail = "Confirm zero overdue foreclosures or bounce charges on lender portal",
                    completed = true,
                ),
                HpRemovalStep(
                    id = "hp_2",
                    title = "2. Bank NOC / e-NOC Issued (Valid 90 Days)",
                    detail = "Download No Dues Certificate & verify chassis/engine numbers match RC",
                    completed = true,
                ),
                HpRemovalStep(
                    id = "hp_3",
                    title = "3. Vahan Hypothecation Termination Endorsed",
                    detail = "Verify 'Hypothecation: NA' on mParivahan / DigiLocker virtual RC",
                    completed = false,
                ),
                HpRemovalStep(
                    id = "hp_4",
                    title = "4. Motor Insurance Policy Endorsed (Lien Removed)",
                    detail = "Share clean RC with insurer so future claim payouts go directly to you",
                    completed = false,
                ),
            ),
        )
    }

    val doneCount = steps.count { it.completed }
    val isFullyCleared = doneCount == steps.size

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
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Loan Closure & RC Lien Removal",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$doneCount / ${steps.size} Done",
                    color = if (isFullyCleared) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $lenderName",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HpRemovalChannel.entries.forEach { option ->
                    FilterChip(
                        selected = channel == option,
                        onClick = { channel = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = nocReferenceInput,
                onValueChange = { nocReferenceInput = it.uppercase() },
                label = { Text("Bank NOC / Form 35 Application Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            steps.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(
                        1.dp,
                        if (step.completed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(
                            checked = step.completed,
                            onCheckedChange = { checked ->
                                steps = steps.map { if (it.id == step.id) it.copy(completed = checked) else it }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(step.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Expected Processing: ${channel.estimatedDays}",
                        color = Gold,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = channel.rtoFeeNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFullyCleared) Color(0xFF2E7D32) else Gold,
                    contentColor = if (isFullyCleared) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = if (isFullyCleared) "RC Lien-Free & Verified ✓" else "Save Lien Removal Progress",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
