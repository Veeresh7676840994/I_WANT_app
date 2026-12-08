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

private enum class ServiceWorkshopSegment(
    val label: String,
    val oemBenchmarkInr: Int,
    val serviceGuidance: String,
) {
    TWO_WHEELER_PERIODIC(
        label = "Two-Wheeler Periodic Service",
        oemBenchmarkInr = 1650,
        serviceGuidance = "Verify OEM-grade engine oil, oil/air filter, spark plug gap, chain slack (20–30 mm) & brake free-play; decline unapproved carb/injector additives.",
    ),
    CAR_MINOR_PERIODIC(
        label = "Car / SUV Standard Periodic (10k km)",
        oemBenchmarkInr = 6800,
        serviceGuidance = "Stick to OEM manual items (synthetic oil, oil/cabin/air filters & brake inspection); strike off engine decarbonizing, AC disinfection & interior enrichment.",
    ),
    CAR_MAJOR_INTERVAL(
        label = "Car / SUV Major Interval (30k–40k km)",
        oemBenchmarkInr = 13500,
        serviceGuidance = "Confirm brake fluid, coolant, spark plugs/fuel filter & wheel alignment/balancing against OEM interval chart and inspect old replaced parts.",
    ),
}

private data class JobCardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceJobCardAuditBottomSheet(
    vehicleTitle: String = "Periodic Service & Job Card Auditor (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var segment by remember { mutableStateOf(ServiceWorkshopSegment.CAR_MINOR_PERIODIC) }
    var advisorEstimateInput by remember { mutableStateOf("9800") }
    var optionalAddonsInput by remember { mutableStateOf("2400") }
    var requireApprovalBeforeExtraWork by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                JobCardCheckItem(
                    id = "srv_oem_manual_match",
                    title = "Cross-Check Job Card Against OEM Owner's Manual km/Month Schedule",
                    detail = "Remove non-OEM engine flush, fuel/oil additives & cosmetic treatments unless symptoms exist",
                    verified = true,
                ),
                JobCardCheckItem(
                    id = "srv_old_parts_oil_check",
                    title = "Inspect Fresh Dipstick Oil Level/Color & Collect Replaced Old Parts",
                    detail = "Verify old filters, brake pads & wiper blades in boot/bag before final payment",
                    verified = true,
                ),
                JobCardCheckItem(
                    id = "srv_gst_invoice_warranty",
                    title = "Archive Itemized GST Tax Invoice & Digital Service History for Warranty/Resale",
                    detail = "Clean timestamped service invoices boost Bengaluru resale valuation by 5–8%",
                    verified = false,
                ),
            ),
        )
    }

    val advisorEstimateInr = (advisorEstimateInput.toIntOrNull() ?: 9800).coerceAtLeast(300)
    val optionalAddonsInr = (optionalAddonsInput.toIntOrNull() ?: 2400).coerceAtLeast(0)
    val trimmedCoreEstimateInr = (advisorEstimateInr - optionalAddonsInr).coerceAtLeast(300)
    val varianceVsOemInr = trimmedCoreEstimateInr - segment.oemBenchmarkInr
    val verifiedCount = checklist.count { it.verified }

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
                    text = "$verifiedCount / ${checklist.size} Audited",
                    color = if (verifiedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Strip unapproved job-card add-ons & benchmark OEM service costs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ServiceWorkshopSegment.entries.forEach { option ->
                    FilterChip(
                        selected = segment == option,
                        onClick = { segment = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = advisorEstimateInput,
                    onValueChange = { advisorEstimateInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Advisor Estimate (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = optionalAddonsInput,
                    onValueChange = { optionalAddonsInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Optional Add-Ons (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Written / App Approval Gate for Any Extra Repair", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Note on job card: 'No additional part/labour without prior owner consent'", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = requireApprovalBeforeExtraWork,
                    onCheckedChange = { requireApprovalBeforeExtraWork = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(verified = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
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
                        label = "Audited Core Bill (After Stripping Add-Ons)",
                        value = "₹${inrFormat.format(trimmedCoreEstimateInr)} (Saved: ₹${inrFormat.format(optionalAddonsInr)})",
                        valueColor = Gold,
                    )
                    ServiceAuditRow(
                        label = "Vs. OEM Interval Benchmark (~₹${inrFormat.format(segment.oemBenchmarkInr)})",
                        value = if (varianceVsOemInr <= 500) {
                            "Aligned With Benchmark"
                        } else {
                            "+₹${inrFormat.format(varianceVsOemInr)} Above Benchmark — Review Parts"
                        },
                        valueColor = if (varianceVsOemInr <= 500) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = segment.serviceGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareServiceAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        segmentLabel = segment.label,
                        trimmedBillFormatted = inrFormat.format(trimmedCoreEstimateInr),
                        savedAddonsFormatted = inrFormat.format(optionalAddonsInr),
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

private fun shareServiceAuditSummary(
    context: Context,
    vehicleTitle: String,
    segmentLabel: String,
    trimmedBillFormatted: String,
    savedAddonsFormatted: String,
) {
    val summary = """
        I WANT — Periodic Service & Job Card Audit
        Vehicle: $vehicleTitle | Service Tier: $segmentLabel
        Audited Core Bill: ₹$trimmedBillFormatted | Optional Add-Ons Stripped: ₹$savedAddonsFormatted
        Checklist: Match OEM manual schedule, require prior approval for extras, verify dipstick oil & retain replaced parts + GST invoice.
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
