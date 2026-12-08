package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.FlightTakeoff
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

private enum class InterstateMoveDirection(
    val label: String,
    val directionGuidance: String,
) {
    INBOUND_TO_KARNATAKA(
        label = "Bringing Non-KA Vehicle Into Bengaluru (KA)",
        directionGuidance = "Obtain Form 28 NOC & NCRB/police clearance from the home state RTO, pay Karnataka road tax based on age/depreciation slab, and complete re-registration & HSRP alignment.",
    ),
    OUTBOUND_FROM_KARNATAKA(
        label = "Moving KA Vehicle Out of Karnataka",
        directionGuidance = "Apply for Form 28 NOC on Parivahan Vahan from the registering KA RTO, clear all BTP challans & hypothecation, and retain NOC + tax receipt to claim pro-rata refund.",
    ),
}

private enum class RelocationVehicleType(
    val label: String,
    val kaRoadTaxRate: Double,
    val proRataRefundBenchmarkInr: Int,
) {
    TWO_WHEELER("Two-Wheeler", 0.125, 4200),
    CAR_SUV("Car / SUV", 0.173, 28500),
}

private data class InterstateNocChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateRelocationNocBottomSheet(
    vehicleTitle: String = "Interstate Relocation & Form 28 NOC",
    defaultOriginalInvoiceInr: Int = 1050000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var direction by remember { mutableStateOf(InterstateMoveDirection.INBOUND_TO_KARNATAKA) }
    var vehicleType by remember { mutableStateOf(RelocationVehicleType.CAR_SUV) }
    var invoiceValueInput by remember { mutableStateOf(defaultOriginalInvoiceInr.toString()) }
    var vehicleAgeYears by remember { mutableIntStateOf(3) }
    var zeroChallansAndLoanClear by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InterstateNocChecklistItem(
                    id = "noc_form28_ncrb",
                    title = "Form 28 NOC, Original RC, NCRB / Police Report & Chassis Print",
                    detail = "Ensure NOC engine/chassis numbers match Vahan & verify validity window",
                    ready = true,
                ),
                InterstateNocChecklistItem(
                    id = "noc_ins_puc_challan",
                    title = "Active Motor Insurance, Valid PUCC & Zero Pending Challans / Hypothecation",
                    detail = "Pending challans or active loan without lender consent will stall NOC/re-registration",
                    ready = true,
                ),
                InterstateNocChecklistItem(
                    id = "noc_tax_refund_hsrp",
                    title = "Pay KA Road Tax (Inbound) or Claim Pro-Rata Tax Refund (Outbound)",
                    detail = "Archive tax payment challan, re-registration proof & refund application acknowledgment",
                    ready = false,
                ),
            ),
        )
    }

    val invoiceInr = (invoiceValueInput.toIntOrNull() ?: defaultOriginalInvoiceInr).coerceAtLeast(30000)
    val ageDepreciationFactor = when {
        vehicleAgeYears <= 1 -> 0.90
        vehicleAgeYears <= 3 -> 0.78
        vehicleAgeYears <= 5 -> 0.65
        vehicleAgeYears <= 8 -> 0.48
        else -> 0.32
    }
    val estKaRelocationTaxInr = (invoiceInr * vehicleType.kaRoadTaxRate * ageDepreciationFactor).roundToInt()
    val estRefundBenchmarkInr = (vehicleType.proRataRefundBenchmarkInr * ageDepreciationFactor).roundToInt()
    val readyCount = checklist.count { it.ready }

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
                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = Gold)
                    Text(
                        text = "Interstate & Form 28 NOC",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Form 28 NOC, KA road tax / refund & interstate readiness:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InterstateMoveDirection.entries.forEach { option ->
                    FilterChip(
                        selected = direction == option,
                        onClick = { direction = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RelocationVehicleType.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleType == option,
                        onClick = { vehicleType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(1, 3, 5, 8).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("${age}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = invoiceValueInput,
                onValueChange = { invoiceValueInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Original Vehicle Invoice / Ex-Showroom (₹)") },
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
                    Text("Zero Pending Challans & Loan / HPT Cleared", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required before RTO issues Form 28 NOC or processes re-registration", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroChallansAndLoanClear,
                    onCheckedChange = { zeroChallansAndLoanClear = it },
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
                            if (item.ready) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.ready,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(ready = checked) else it }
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
                    InterstateMetricRow(
                        label = if (direction == InterstateMoveDirection.INBOUND_TO_KARNATAKA) {
                            "Est. Age-Adjusted KA Road Tax ($vehicleAgeYears Yr)"
                        } else {
                            "Indicative Pro-Rata Tax Refund Benchmark"
                        },
                        value = if (direction == InterstateMoveDirection.INBOUND_TO_KARNATAKA) {
                            "~₹${inrFormat.format(estKaRelocationTaxInr)}"
                        } else {
                            "~₹${inrFormat.format(estRefundBenchmarkInr)}"
                        },
                        valueColor = Gold,
                    )
                    InterstateMetricRow(
                        label = "NOC & Re-Registration Gate",
                        value = if (zeroChallansAndLoanClear) "Clear for Form 28 / Tax Filing" else "Resolve Challans / Lien First",
                        valueColor = if (zeroChallansAndLoanClear) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = direction.directionGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openParivahanNocPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 28 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareInterstateSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = direction.label,
                            ageYears = vehicleAgeYears,
                            amountFormatted = inrFormat.format(
                                if (direction == InterstateMoveDirection.INBOUND_TO_KARNATAKA) {
                                    estKaRelocationTaxInr
                                } else {
                                    estRefundBenchmarkInr
                                },
                            ),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share NOC Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

@Composable
private fun InterstateMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanNocPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareInterstateSummary(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    ageYears: Int,
    amountFormatted: String,
) {
    val summary = """
        I WANT — Interstate Relocation & Form 28 NOC Plan
        Vehicle: $vehicleTitle | Route: $directionLabel | Age: $ageYears Yr(s)
        Indicative Tax / Refund Benchmark: ~₹$amountFormatted
        Checklist: Form 28 NOC on Parivahan Vahan, clear challans & hypothecation, valid insurance/PUCC & archive tax/NOC receipts.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Interstate Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
