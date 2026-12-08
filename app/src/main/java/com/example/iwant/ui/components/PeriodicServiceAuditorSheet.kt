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

private enum class ServiceVehicleCategory(
    val label: String,
    val defaultOemBaseInr: Int,
    val intervalSummary: String,
) {
    TWO_WHEELER("Two-Wheeler (110–160cc Commuter)", 1350, "Standard OEM oil & filter service every ~4,000–6,000 km or 6 months; avoid unrequested additive flushes."),
    PETROL_CAR("Petrol / CNG Passenger Car", 5800, "Follow OEM manual every 10,000 km or 12 months; verify brake fluid, coolant & air filter intervals."),
    DIESEL_CAR("Diesel Car / SUV", 7600, "Check OEM diesel filter, oil grade & DPF/regeneration health at scheduled intervals without extra chemical flushes."),
}

private data class ServiceJobCardLineItem(
    val id: String,
    val title: String,
    val detail: String,
    val dealerQuoteInr: Int,
    val keepOnJobCard: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicServiceAuditorBottomSheet(
    vehicleTitle: String = "Periodic Service & Job Card Audit (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(ServiceVehicleCategory.PETROL_CAR) }
    var odometerReadingInput by remember { mutableStateOf("28500") }
    var withinWarrantyPeriod by remember { mutableStateOf(true) }

    var jobCardItems by remember {
        mutableStateOf(
            listOf(
                ServiceJobCardLineItem(
                    id = "svc_oem_pack",
                    title = "Scheduled OEM Oil, Oil Filter, Drain Washer & Inspection",
                    detail = "Matches manufacturer owner's manual & protects warranty",
                    dealerQuoteInr = 5800,
                    keepOnJobCard = true,
                ),
                ServiceJobCardLineItem(
                    id = "svc_engine_flush",
                    title = "Engine Interior Flush / Oil Additive Treatment",
                    detail = "Often unnecessary when regular oil changes are done on time",
                    dealerQuoteInr = 2400,
                    keepOnJobCard = false,
                ),
                ServiceJobCardLineItem(
                    id = "svc_ac_sanitise",
                    title = "AC Vent Foam Spray / Anti-Bacterial Cabin Mist",
                    detail = "Optional comfort add-on; cabin filter check/clean is usually sufficient",
                    dealerQuoteInr = 1850,
                    keepOnJobCard = false,
                ),
                ServiceJobCardLineItem(
                    id = "svc_align_balance",
                    title = "Wheel Alignment, Balancing & Rotation (Every 10k km)",
                    detail = "Keep if steering pulls, tyres wear unevenly, or due after 10,000 km",
                    dealerQuoteInr = 1950,
                    keepOnJobCard = true,
                ),
            ),
        )
    }

    val odometerKm = (odometerReadingInput.toIntOrNull() ?: 28500).coerceAtLeast(0)
    val totalDealerEstimateInr = jobCardItems.sumOf { it.dealerQuoteInr }
    val approvedJobCardTotalInr = jobCardItems.filter { it.keepOnJobCard }.sumOf { it.dealerQuoteInr }
    val trimmedUpsellSavingsInr = (totalDealerEstimateInr - approvedJobCardTotalInr).coerceAtLeast(0)
    val nextDueOdometerKm = ((odometerKm / 10000) + 1) * 10000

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
                        text = "Service Schedule & Job Card Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(trimmedUpsellSavingsInr)}",
                    color = if (trimmedUpsellSavingsInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Filter dealer job-card upsells & track OEM service intervals:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ServiceVehicleCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = {
                            category = option
                            jobCardItems = jobCardItems.mapIndexed { index, item ->
                                if (index == 0) item.copy(dealerQuoteInr = option.defaultOemBaseInr) else item
                            }
                        },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = odometerReadingInput,
                onValueChange = { odometerReadingInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Current Odometer Reading (km)") },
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
                    Text("Vehicle Under Factory / Extended Warranty", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Stick to OEM scheduled service intervals & approved consumables to protect warranty claims", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = withinWarrantyPeriod,
                    onCheckedChange = { withinWarrantyPeriod = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 185.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(jobCardItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.keepOnJobCard) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.keepOnJobCard,
                                onCheckedChange = { checked ->
                                    jobCardItems = jobCardItems.map {
                                        if (it.id == item.id) it.copy(keepOnJobCard = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(item.dealerQuoteInr)}",
                                color = if (item.keepOnJobCard) Gold else Color.Gray,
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
                    ServiceMetricRow("Approved Job-Card Total", "₹${inrFormat.format(approvedJobCardTotalInr)} (vs. ₹${inrFormat.format(totalDealerEstimateInr)} Quoted)", Gold)
                    ServiceMetricRow(
                        label = "Next Major Benchmark (~$nextDueOdometerKm km)",
                        value = if (withinWarrantyPeriod) "Warranty-Safe Mode Active" else "Out-of-Warranty Mode",
                        valueColor = if (withinWarrantyPeriod) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = category.intervalSummary,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareApprovedJobCard(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        odoKm = odometerKm,
                        approvedFormatted = inrFormat.format(approvedJobCardTotalInr),
                        trimmedFormatted = inrFormat.format(trimmedUpsellSavingsInr),
                        approvedLines = jobCardItems.filter { it.keepOnJobCard }.joinToString(", ") { it.title.substringBefore(" (") },
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Approved Job-Card Instructions", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareApprovedJobCard(
    context: Context,
    vehicleTitle: String,
    odoKm: Int,
    approvedFormatted: String,
    trimmedFormatted: String,
    approvedLines: String,
) {
    val note = """
        I WANT — Approved Service Job-Card Summary
        Vehicle: $vehicleTitle | Odometer: $odoKm km
        Approved Estimate: ₹$approvedFormatted (Removed optional/upsell items worth ₹$trimmedFormatted)
        Authorized Work: ${approvedLines.ifBlank { "Scheduled OEM inspection only" }}
        Instruction: Call for prior approval before performing any extra repair or replaced part beyond the approved job card.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, note)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Job-Card Summary via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
