package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.iwant.data.DeliveryCalendarAndLogSync
import com.example.iwant.ui.theme.Gold

private data class HandoverCheckStep(
    val id: String,
    val title: String,
    val detail: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowroomDeliveryHandoverBottomSheet(
    dealershipName: String = "Kalyani Nexa / Arena Hub • Indiranagar",
    vehicleLabel: String = "Maruti Suzuki Swift ZXi • Pearl Arctic White",
    lockedOnRoadPrice: String = "₹10,03,300",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var deliverySlot by remember { mutableStateOf("Saturday, 11:30 AM • Showroom Delivery Bay") }
    var cakeAndRibbonNote by remember { mutableStateOf("Red ribbon reveal + complimentary delivery cake + family photo backdrop") }
    var checkedIds by remember {
        mutableStateOf(setOf("step_quote_lock", "step_vin_pdi"))
    }

    val steps = remember {
        listOf(
            HandoverCheckStep(
                id = "step_quote_lock",
                title = "1. Locked On-Road Quote & Invoice Match",
                detail = "Verify Ex-Showroom, KA RTO tax, zero-dep insurance, accessories, and agreed discount match the locked quote.",
            ),
            HandoverCheckStep(
                id = "step_vin_pdi",
                title = "2. Physical PDI & Chassis/VIN Verification",
                detail = "Inspect paint, tyres, battery, odometer (< 50 km), and match chassis/engine number before signing Form 20.",
            ),
            HandoverCheckStep(
                id = "step_rto_fastag",
                title = "3. HSRP Plates, FASTag & Temporary/RC Slip",
                detail = "Confirm HSRP rivets, active FASTag barcode, insurance policy PDF, and Vahan receipt saved in Ownership Vault.",
            ),
            HandoverCheckStep(
                id = "step_celebration",
                title = "4. Showroom Delivery & Cake-Cutting Handover",
                detail = "Arrive directly for key handover, red-ribbon unveiling, cake cutting, and photos—zero extra showroom visits.",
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Celebration, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom Delivery Day",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Text(
                    text = lockedOnRoadPrice,
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Text(
                text = "$dealershipName • $vehicleLabel",
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            OutlinedTextField(
                value = deliverySlot,
                onValueChange = { deliverySlot = it.take(80) },
                label = { Text("Confirmed Showroom Handover Slot") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = cakeAndRibbonNote,
                onValueChange = { cakeAndRibbonNote = it.take(120) },
                label = { Text("Delivery Experience Setup") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 210.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(steps, key = { it.id }) { step ->
                    val isChecked = checkedIds.contains(step.id)
                    Surface(
                        onClick = {
                            checkedIds = if (isChecked) checkedIds - step.id else checkedIds + step.id
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (isChecked) Color(0xFF66BB6A) else Gold.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isChecked) Color(0xFF66BB6A) else Color.DarkGray,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = step.title,
                                    color = if (isChecked) Color.White else Gold,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = step.detail,
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    DeliveryCalendarAndLogSync.openCalendarForDelivery(
                        context = context,
                        dealershipName = dealershipName,
                        vehicleLabel = vehicleLabel,
                        lockedPriceText = lockedOnRoadPrice,
                        slotLabel = deliverySlot.trim(),
                    )
                    DeliveryCalendarAndLogSync.recordClosedTestDayNote(
                        context = context,
                        dayNumber = 2,
                        dateLabel = "2026-12-04",
                        note = "Verified quote matrix & delivery handover pass for $vehicleLabel ($lockedOnRoadPrice).",
                    )
                },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Add Delivery to Calendar & Log Day 2",
                    color = Color(0xFF90CAF9),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            OutlinedButton(
                onClick = {
                    val passSummary = buildString {
                        appendLine("I WANT — Showroom Delivery Pass")
                        appendLine("Dealership: $dealershipName")
                        appendLine("Vehicle: $vehicleLabel ($lockedOnRoadPrice)")
                        appendLine("Slot: ${deliverySlot.trim()}")
                        appendLine("Celebration Setup: ${cakeAndRibbonNote.trim()}")
                        appendLine("Checklist Ready: ${checkedIds.size}/${steps.size} items verified")
                    }
                    shareDeliveryPass(context, passSummary)
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Showroom Delivery Pass", color = Gold, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

private fun shareDeliveryPass(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "I WANT — Showroom Delivery Pass")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Delivery Pass via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
