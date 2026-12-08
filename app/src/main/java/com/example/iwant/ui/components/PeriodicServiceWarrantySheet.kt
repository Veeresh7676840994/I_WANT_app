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
import androidx.compose.runtime.mutableIntStateOf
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
import kotlin.math.roundToInt

private enum class GuardServiceVehicleCategory(
    val label: String,
    val standardIntervalKm: Int,
    val standardIntervalMonths: Int,
    val benchmarkAnnualServiceInr: Int,
    val extendedWarrantyBenchmarkInr: Int,
    val categoryGuidance: String,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        standardIntervalKm = 5000,
        standardIntervalMonths = 6,
        benchmarkAnnualServiceInr = 3200,
        extendedWarrantyBenchmarkInr = 1850,
        categoryGuidance = "Log every 5,000 km / 6-month oil & filter service in the OEM app/service book; clean and lube drive chains every 500–700 km during Bengaluru monsoon rides.",
    ),
    PRIVATE_CAR_ICE_CNG(
        label = "Car / SUV (Petrol / Diesel / CNG)",
        standardIntervalKm = 10000,
        standardIntervalMonths = 12,
        benchmarkAnnualServiceInr = 8500,
        extendedWarrantyBenchmarkInr = 14500,
        categoryGuidance = "Follow the 10,000 km / 12-month OEM schedule (whichever comes first), replace DOT 4 brake fluid every 2 years & decline non-OEM engine-flush/AC-disinfectant add-ons.",
    ),
    ELECTRIC_VEHICLE_EV(
        label = "Electric Vehicle (2W / 4W EV)",
        standardIntervalKm = 15000,
        standardIntervalMonths = 12,
        benchmarkAnnualServiceInr = 3800,
        extendedWarrantyBenchmarkInr = 18000,
        categoryGuidance = "Keep scheduled BMS diagnostics, reduction-gear oil & HV battery coolant checks on time so 8-year / 1,60,000 km traction-battery warranties stay fully intact.",
    ),
}

private enum class WarrantyAndRsaStatus(
    val label: String,
    val statusGuidance: String,
) {
    STANDARD_OEM_WARRANTY(
        label = "Active Standard OEM Warranty + RSA",
        statusGuidance = "All scheduled services must occur within OEM km/day grace tolerances at authorized workshops; store stamped invoices to protect major powertrain/electronics claims.",
    ),
    EXTENDED_WARRANTY_ACTIVE(
        label = "Extended Warranty (Years 4–5/7) + 24x7 RSA",
        statusGuidance = "Verify Extended Warranty terms before fitting aftermarket electrical accessories (dashcams/horns/LEDs must use non-splicing fuse taps to avoid electrical warranty voiding).",
    ),
    OUT_OF_WARRANTY_FNG(
        label = "Post-Warranty (Authorized + Trusted FNG)",
        statusGuidance = "Continue logging digital service bills with odometer readings—documented maintenance adds ₹15,000–₹45,000 in resale confidence for Bengaluru buyers.",
    ),
}

private data class GuardServiceAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicServiceWarrantyBottomSheet(
    vehicleTitle: String = "Service, Warranty & RSA Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleCategory by remember { mutableStateOf(GuardServiceVehicleCategory.PRIVATE_CAR_ICE_CNG) }
    var warrantyStatus by remember { mutableStateOf(WarrantyAndRsaStatus.EXTENDED_WARRANTY_ACTIVE) }
    var kmSinceLastServiceInput by remember { mutableStateOf("7800") }
    var monthsSinceLastService by remember { mutableIntStateOf(9) }
    var rsaActiveAndSaved by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardServiceAuditCheckItem(
                    id = "srv_oem_schedule_grace",
                    title = "Book Periodic Service Before Whichever Comes First: Interval Km or Months",
                    detail = "Exceeding OEM km/day grace limits can void engine, transmission or HV battery warranty claims",
                    verified = true,
                ),
                GuardServiceAuditCheckItem(
                    id = "srv_estimate_strip_flushes",
                    title = "Audit Workshop Job Card Against Owner's Manual & Remove Unneeded Additives",
                    detail = "Approve OEM oil, filters, brake fluid & alignment; decline non-mandatory engine/AC flushes",
                    verified = true,
                ),
                GuardServiceAuditCheckItem(
                    id = "srv_no_wire_splicing_invoice",
                    title = "Use Plug-and-Play Fuse Taps for Accessories & Archive GST Service Invoices",
                    detail = "Wire cutting voids electrical warranty; timestamped GST bills prove odometer genuineness at resale",
                    verified = false,
                ),
            ),
        )
    }

    val kmSinceLastService = (kmSinceLastServiceInput.toIntOrNull() ?: 7800).coerceAtLeast(0)
    val kmRemaining = (vehicleCategory.standardIntervalKm - kmSinceLastService).coerceAtLeast(0)
    val monthsRemaining = (vehicleCategory.standardIntervalMonths - monthsSinceLastService).coerceAtLeast(0)
    val serviceDueSoon = kmRemaining <= 1500 || monthsRemaining <= 2

    val estAnnualMaintenanceBudgetInr = if (warrantyStatus == WarrantyAndRsaStatus.EXTENDED_WARRANTY_ACTIVE) {
        vehicleCategory.benchmarkAnnualServiceInr + (vehicleCategory.extendedWarrantyBenchmarkInr / 2.0).roundToInt()
    } else {
        vehicleCategory.benchmarkAnnualServiceInr
    }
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
                    Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Service, Warranty & RSA Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (serviceDueSoon) "BOOK SLOT" else "ON TRACK",
                    color = if (serviceDueSoon) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • OEM service interval, warranty protection & 24x7 RSA audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardServiceVehicleCategory.entries.forEach { category ->
                    FilterChip(
                        selected = vehicleCategory == category,
                        onClick = { vehicleCategory = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                WarrantyAndRsaStatus.entries.forEach { status ->
                    FilterChip(
                        selected = warrantyStatus == status,
                        onClick = { warrantyStatus = status },
                        label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = kmSinceLastServiceInput,
                    onValueChange = { kmSinceLastServiceInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Km Since Service") },
                    singleLine = true,
                    modifier = Modifier.weight(1.05f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(3, 6, 9, 12).forEach { mos ->
                    FilterChip(
                        selected = monthsSinceLastService == mos,
                        onClick = { monthsSinceLastService = mos },
                        label = { Text("${mos}m", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("24x7 Roadside Assistance (RSA) & Flatbed Towing Active", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Essential for EV flatbed recovery & automatic/AWD vehicles in Bengaluru", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = rsaActiveAndSaved,
                    onCheckedChange = { rsaActiveAndSaved = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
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
                    ServiceMetricRow(
                        label = "Next Service Cushion (${vehicleCategory.standardIntervalKm} km / ${vehicleCategory.standardIntervalMonths}m)",
                        value = "${inrFormat.format(kmRemaining)} km or $monthsRemaining mo(s) left",
                        valueColor = if (serviceDueSoon) Color(0xFFFFB74D) else Gold,
                    )
                    ServiceMetricRow(
                        label = "Est. Annual Maintenance & RSA Status",
                        value = "~₹${inrFormat.format(estAnnualMaintenanceBudgetInr)}/yr • ${if (rsaActiveAndSaved) "RSA Active" else "Add RSA"} ($verifiedCount/${checklist.size})",
                        valueColor = if (rsaActiveAndSaved) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${vehicleCategory.categoryGuidance} ${warrantyStatus.statusGuidance}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareServiceWarrantyAudit(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        kmRemainingFormatted = inrFormat.format(kmRemaining),
                        monthsRemaining = monthsRemaining,
                        annualBudgetFormatted = inrFormat.format(estAnnualMaintenanceBudgetInr),
                        rsaActive = rsaActiveAndSaved,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Service & Warranty Log", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareServiceWarrantyAudit(
    context: Context,
    vehicleTitle: String,
    kmRemainingFormatted: String,
    monthsRemaining: Int,
    annualBudgetFormatted: String,
    rsaActive: Boolean,
) {
    val summary = """
        I WANT — Periodic Service, Warranty & RSA Audit
        Vehicle: $vehicleTitle | Next Service Cushion: $kmRemainingFormatted km or $monthsRemaining Month(s)
        Est. Annual Service Budget: ~₹$annualBudgetFormatted | 24x7 RSA Active: ${if (rsaActive) "Yes" else "Pending"}
        Checklist: Service within OEM km/time tolerance, audit job card against Owner's Manual & archive GST bills.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Service & Warranty Log via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
