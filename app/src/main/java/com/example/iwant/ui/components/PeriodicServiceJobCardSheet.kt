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
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private enum class ServiceVisitStage(
    val label: String,
    val stageGuidance: String,
) {
    DROP_OFF_JOB_CARD(
        label = "Drop-Off & Job Card Approval",
        stageGuidance = "Record odometer, fuel bar & walk-around photos before handover; require prior approval before any extra repair cost is added.",
    ),
    PICKUP_INVOICE_AUDIT(
        label = "Pickup & Final Bill Audit",
        stageGuidance = "Match final bill against approved work, inspect replaced parts/measurements, check warning lamps & walk around in daylight.",
    ),
}

private data class JobCardLineItem(
    val id: String,
    val title: String,
    val detail: String,
    val amountInr: Int,
    val approvedForWork: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicServiceJobCardBottomSheet(
    vehicleTitle: String = "Periodic Service & Job Card Audit (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var visitStage by remember { mutableStateOf(ServiceVisitStage.DROP_OFF_JOB_CARD) }
    var odometerKmInput by remember { mutableStateOf("24500") }
    var demandOldPartsBack by remember { mutableStateOf(true) }

    var lineItems by remember {
        mutableStateOf(
            listOf(
                JobCardLineItem(
                    id = "svc_oem_oil_filter",
                    title = "Scheduled Oil, Oil Filter & Filter Inspection (OEM Manual)",
                    detail = "Core periodic maintenance item aligned to service interval",
                    amountInr = 4600,
                    approvedForWork = true,
                ),
                JobCardLineItem(
                    id = "svc_brake_fluid_check",
                    title = "Brake Pad / Disc Check, Fluids & Safety Inspection",
                    detail = "Verify pad thickness, coolant/brake/washer fluids & warning lights",
                    amountInr = 2200,
                    approvedForWork = true,
                ),
                JobCardLineItem(
                    id = "svc_engine_flush_extra",
                    title = "Optional Engine Flush / Fuel Additive / AC Treatment",
                    detail = "Verify against owner manual & actual symptom before approving extra spend",
                    amountInr = 2950,
                    approvedForWork = false,
                ),
                JobCardLineItem(
                    id = "svc_detail_coating_extra",
                    title = "Optional Anti-Rust / Ceramic / Detailing Pack",
                    detail = "Optional add-on—confirm necessity & pricing separately from service bill",
                    amountInr = 3500,
                    approvedForWork = false,
                ),
            ),
        )
    }

    val currentOdoKm = (odometerKmInput.toIntOrNull() ?: 24500).coerceAtLeast(0)
    val workshopQuoteTotalInr = lineItems.sumOf { it.amountInr }
    val approvedServiceTotalInr = lineItems.filter { it.approvedForWork }.sumOf { it.amountInr }
    val trimmedExtrasInr = (workshopQuoteTotalInr - approvedServiceTotalInr).coerceAtLeast(0)
    val approvedCount = lineItems.count { it.approvedForWork }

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
                    Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = Gold)
                    Text(
                        text = "Service & Job Card Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(trimmedExtrasInr)}",
                    color = if (trimmedExtrasInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Separate OEM service from extras & audit job card ($approvedCount/${lineItems.size} approved):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ServiceVisitStage.entries.forEach { stage ->
                    FilterChip(
                        selected = visitStage == stage,
                        onClick = { visitStage = stage },
                        label = { Text(stage.label.substringBefore(" &"), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = odometerKmInput,
                onValueChange = { odometerKmInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Logged Odometer Reading (km)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Request Replaced Parts & Service Stamp", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Helps verify worn parts & preserves warranty/resale service log", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = demandOldPartsBack,
                    onCheckedChange = { demandOldPartsBack = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lineItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.approvedForWork) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.approvedForWork,
                                onCheckedChange = { checked ->
                                    lineItems = lineItems.map {
                                        if (it.id == item.id) it.copy(approvedForWork = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(item.amountInr)}",
                                color = if (item.approvedForWork) Gold else Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceAuditRow(
                        label = "Approved Estimate (Odo: ${inrFormat.format(currentOdoKm)} km)",
                        value = "₹${inrFormat.format(approvedServiceTotalInr)}",
                        valueColor = Gold,
                    )
                    ServiceAuditRow(
                        label = "Full Estimate vs. Unapproved Extras",
                        value = "₹${inrFormat.format(workshopQuoteTotalInr)} (-₹${inrFormat.format(trimmedExtrasInr)})",
                        valueColor = if (trimmedExtrasInr > 0) Color(0xFF66BB6A) else Color.White,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = visitStage.stageGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareServiceJobCardSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        odoKmFormatted = inrFormat.format(currentOdoKm),
                        approvedFormatted = inrFormat.format(approvedServiceTotalInr),
                        trimmedFormatted = inrFormat.format(trimmedExtrasInr),
                        oldPartsRequested = demandOldPartsBack,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Job Card Audit", color = Gold, fontWeight = FontWeight.Bold)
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

@Composable
private fun ServiceAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareServiceJobCardSummary(
    context: Context,
    vehicleTitle: String,
    odoKmFormatted: String,
    approvedFormatted: String,
    trimmedFormatted: String,
    oldPartsRequested: Boolean,
) {
    val summary = """
        I WANT — Periodic Service & Job Card Audit
        Vehicle: $vehicleTitle | Odometer: $odoKmFormatted km
        Approved Work Total: ₹$approvedFormatted | Unapproved Extras Filtered: ₹$trimmedFormatted
        Replaced Parts & Service Stamp Check: ${if (oldPartsRequested) "Requested" else "Standard"}
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Job Card Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
