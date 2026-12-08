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

private enum class ServiceMilestoneInterval(
    val label: String,
    val baseOemPartsAndLaborInr: Int,
    val manualChecklistSummary: String,
) {
    TEN_K_MINOR(
        label = "10,000 km / 1-Yr Routine Service",
        baseOemPartsAndLaborInr = 4800,
        manualChecklistSummary = "Synthetic/semi-synthetic engine oil, oil filter, drain washer, air/cabin filter cleaning & brake inspection.",
    ),
    TWENTY_K_FLUIDS(
        label = "20,000 km / 2-Yr Brake Fluid & Filters",
        baseOemPartsAndLaborInr = 6900,
        manualChecklistSummary = "Engine oil + filter, air filter, cabin AC filter, DOT-4 brake fluid bleed & spark plug check.",
    ),
    FORTY_K_MAJOR(
        label = "40,000 km / 4-Yr Major Service",
        baseOemPartsAndLaborInr = 11200,
        manualChecklistSummary = "All filters, spark plugs/fuel filter, coolant flush, brake pads check & suspension bush inspection.",
    ),
    SIXTY_K_TRANSMISSION(
        label = "60,000+ km Belt / Transmission / Clutch Audit",
        baseOemPartsAndLaborInr = 16500,
        manualChecklistSummary = "Drive belt/timing kit inspection, transmission oil (per OEM spec), coolant & brake rotor thickness check.",
    ),
}

private data class ServiceUpsellLine(
    val id: String,
    val title: String,
    val detail: String,
    val estimatedCostInr: Int,
    val nonManualUpsell: Boolean,
    val approveOnJobCard: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceEstimateAuditBottomSheet(
    vehicleTitle: String = "Owned Vehicle Service (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var interval by remember { mutableStateOf(ServiceMilestoneInterval.TWENTY_K_FLUIDS) }
    var vehicleUnderOemWarranty by remember { mutableStateOf(true) }

    var jobCardLines by remember {
        mutableStateOf(
            listOf(
                ServiceUpsellLine(
                    id = "srv_engine_flush",
                    title = "Engine Oil Flush & Fuel Injector Additive",
                    detail = "Not required by modern BS-VI OEM manuals when oil is changed on schedule",
                    estimatedCostInr = 2200,
                    nonManualUpsell = true,
                    approveOnJobCard = false,
                ),
                ServiceUpsellLine(
                    id = "srv_ac_disinfect",
                    title = "AC Vent Foam / Interior Anti-Bacterial Fumigation",
                    detail = "Optional dealer comfort add-on; replacing cabin HEPA/pollen filter suffices",
                    estimatedCostInr = 1850,
                    nonManualUpsell = true,
                    approveOnJobCard = false,
                ),
                ServiceUpsellLine(
                    id = "srv_throttle_decarb",
                    title = "Throttle Body Cleaning & Engine Decarbonization",
                    detail = "Only needed if rough idling or diagnostic DTC fault occurs—skip as preventive upsell",
                    estimatedCostInr = 2600,
                    nonManualUpsell = true,
                    approveOnJobCard = false,
                ),
                ServiceUpsellLine(
                    id = "srv_alignment_bal",
                    title = "3D Wheel Alignment, Balancing & Tyre Rotation",
                    detail = "Recommended every 10,000 km on Bengaluru pothole roads—verify printout before/after",
                    estimatedCostInr = 1400,
                    nonManualUpsell = false,
                    approveOnJobCard = true,
                ),
            ),
        )
    }

    val quotedAdvisorTotalInr = interval.baseOemPartsAndLaborInr + jobCardLines.sumOf { it.estimatedCostInr }
    val approvedCleanJobCardInr = interval.baseOemPartsAndLaborInr + jobCardLines.filter { it.approveOnJobCard }.sumOf { it.estimatedCostInr }
    val upsellMarkupSavedInr = (quotedAdvisorTotalInr - approvedCleanJobCardInr).coerceAtLeast(0)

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
                        text = "Service Job-Card & Warranty Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(upsellMarkupSavedInr)}",
                    color = if (upsellMarkupSavedInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Strip non-manual workshop upsells & protect OEM warranty:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ServiceMilestoneInterval.entries.forEach { option ->
                    FilterChip(
                        selected = interval == option,
                        onClick = { interval = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vehicle Within OEM / Extended Warranty Period", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Keep itemized GST invoices & OEM-grade part numbers (CCI Right-to-Repair protection)", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vehicleUnderOemWarranty,
                    onCheckedChange = { vehicleUnderOemWarranty = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(jobCardLines, key = { it.id }) { line ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            when {
                                line.approveOnJobCard -> Color(0xFF66BB6A).copy(alpha = 0.55f)
                                line.nonManualUpsell -> Color(0xFFFFB74D).copy(alpha = 0.45f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = line.approveOnJobCard,
                                onCheckedChange = { checked ->
                                    jobCardLines = jobCardLines.map {
                                        if (it.id == line.id) it.copy(approveOnJobCard = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(line.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(line.estimatedCostInr)}",
                                color = if (line.approveOnJobCard) Gold else Color.LightGray,
                                style = MaterialTheme.typography.labelMedium,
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
                    ServiceMetricRow("Advisor Initial Estimate", "₹${inrFormat.format(quotedAdvisorTotalInr)}", Color.LightGray)
                    ServiceMetricRow("Clean OEM-Schedule Job Card Target", "₹${inrFormat.format(approvedCleanJobCardInr)}", Gold)
                    ServiceMetricRow("Unnecessary Upsell Markup Saved", "₹${inrFormat.format(upsellMarkupSavedInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Manual Scope: ${interval.manualChecklistSummary}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareCleanJobCardInstruction(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        intervalLabel = interval.label,
                        cleanBudgetFormatted = inrFormat.format(approvedCleanJobCardInr),
                        savedFormatted = inrFormat.format(upsellMarkupSavedInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Approved Job-Card Scope with Advisor", color = Gold, fontWeight = FontWeight.Bold)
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
private fun ServiceMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareCleanJobCardInstruction(
    context: Context,
    vehicleTitle: String,
    intervalLabel: String,
    cleanBudgetFormatted: String,
    savedFormatted: String,
) {
    val instruction = """
        I WANT — Approved Service Job-Card Scope
        Vehicle: $vehicleTitle
        Service Interval: $intervalLabel
        Target Approved Estimate: ₹$cleanBudgetFormatted (Trimmed ₹$savedFormatted in optional add-ons)
        Instruction: Perform strictly OEM Owner's Manual scheduled replacements. Do not add engine flush, fuel additives, or interior fumigation without prior written approval, and return all replaced old parts.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, instruction)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Job-Card Scope via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
