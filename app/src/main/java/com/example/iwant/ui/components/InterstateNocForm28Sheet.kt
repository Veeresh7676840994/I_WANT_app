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

private enum class Form28RelocationDirection(
    val label: String,
    val directionGuidance: String,
) {
    INBOUND_TO_BENGALURU_KA(
        label = "Other State → Bengaluru / Karnataka (Form 27 + KA Road Tax)",
        directionGuidance = "Bring Form 28 NOC from origin RTO, apply on Parivahan Vahan within 12 months of arrival (Form 27 + Form 20 + Form 33), pass KA RTO physical inspection & pay age-adjusted KA lifetime tax.",
    ),
    OUTBOUND_FROM_KARNATAKA_NOC(
        label = "Bengaluru / Karnataka → Other State (Form 28 NOC + Tax Refund)",
        directionGuidance = "Apply for Form 28 NOC on Parivahan Vahan with chassis pencil print, lender NOC (if financed), active insurance, PUCC & zero BTP challans; preserve destination-state RC/tax receipt to claim pro-rata KA tax refund.",
    ),
}

private enum class RelocationForm28VehicleClass(
    val label: String,
    val kaLifetimeTaxRate: Double,
    val rtoAndSmartCardFeeBenchmarkInr: Int,
) {
    TWO_WHEELER("Two-Wheeler", 0.125, 650),
    CAR_SUV_LMV("Car / SUV (LMV)", 0.175, 1100),
}

private data class Form28CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateNocForm28BottomSheet(
    vehicleTitle: String = "Interstate NOC (Form 28) & Re-Registration",
    defaultOriginalInvoiceInr: Int = 920000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var direction by remember { mutableStateOf(Form28RelocationDirection.INBOUND_TO_BENGALURU_KA) }
    var vehicleClass by remember { mutableStateOf(RelocationForm28VehicleClass.CAR_SUV_LMV) }
    var originalInvoiceInput by remember { mutableStateOf(defaultOriginalInvoiceInr.toString()) }
    var vehicleAgeYears by remember { mutableIntStateOf(3) }
    var monthsInDestinationState by remember { mutableIntStateOf(4) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form28CheckItem(
                    id = "f28_noc_chassis_ncrb",
                    title = "Form 28 NOC (In Triplicate), Chassis Pencil Print & NCRB Clearance",
                    detail = "Origin RTO verifies zero theft/crime record & zero tax arrears before issuing Form 28",
                    ready = true,
                ),
                Form28CheckItem(
                    id = "f28_rc_ins_puc_challan",
                    title = "Original Smart Card RC, Active Insurance, Valid PUCC & Zero BTP Challans",
                    detail = "Pending traffic fines or expired PUCC immediately hold up Vahan NOC / Form 27",
                    ready = true,
                ),
                Form28CheckItem(
                    id = "f28_tax_refund_lender_noc",
                    title = "Financier NOC (If Loan Active) & Origin-State Pro-Rata Tax Refund Packet",
                    detail = "Keep original KA tax receipt, invoice & destination-state RC copy to claim refund",
                    ready = false,
                ),
            ),
        )
    }

    val invoiceInr = (originalInvoiceInput.toIntOrNull() ?: defaultOriginalInvoiceInr).coerceAtLeast(30000)
    val kaAgeDepreciationFactor = when {
        vehicleAgeYears <= 1 -> 0.93
        vehicleAgeYears == 2 -> 0.87
        vehicleAgeYears == 3 -> 0.81
        vehicleAgeYears == 4 -> 0.75
        vehicleAgeYears == 5 -> 0.69
        vehicleAgeYears <= 8 -> 0.56
        else -> 0.40
    }
    val estKaReRegTaxInr = (invoiceInr * vehicleClass.kaLifetimeTaxRate * kaAgeDepreciationFactor).roundToInt()
    val estProRataRefundRecoveryInr = (estKaReRegTaxInr * 0.72).roundToInt()
    val insideTwelveMonthGrace = monthsInDestinationState <= 12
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
                        text = "Interstate NOC (Form 28) & Re-Reg",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (insideTwelveMonthGrace) "WITHIN 12m" else "OVER 12m",
                    color = if (insideTwelveMonthGrace) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 47/48 12-month rule, Form 28 NOC & KA tax/refund audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Form28RelocationDirection.entries.forEach { option ->
                    FilterChip(
                        selected = direction == option,
                        onClick = { direction = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RelocationForm28VehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = originalInvoiceInput,
                    onValueChange = { originalInvoiceInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Original Invoice (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.25f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(2, 6, 11, 15).forEach { months ->
                    FilterChip(
                        selected = monthsInDestinationState == months,
                        onClick = { monthsInDestinationState = months },
                        label = { Text("${months}m", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Origin RTO requires lender NOC before issuing interstate Form 28 NOC", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 160.dp),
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
                    RelocationMetricRow(
                        label = if (direction == Form28RelocationDirection.INBOUND_TO_BENGALURU_KA) {
                            "Est. Age-Adjusted KA Road Tax + Form 27 Fee ($vehicleAgeYears Yr)"
                        } else {
                            "Est. Pro-Rata KA Tax Refund Benchmark ($vehicleAgeYears Yr)"
                        },
                        value = if (direction == Form28RelocationDirection.INBOUND_TO_BENGALURU_KA) {
                            "~₹${inrFormat.format(estKaReRegTaxInr + vehicleClass.rtoAndSmartCardFeeBenchmarkInr)}"
                        } else {
                            "~₹${inrFormat.format(estProRataRefundRecoveryInr)} (Fee: ₹${inrFormat.format(vehicleClass.rtoAndSmartCardFeeBenchmarkInr)})"
                        },
                        valueColor = Gold,
                    )
                    RelocationMetricRow(
                        label = "MV Act Sec 47 (12-Month Interstate Stay Gate)",
                        value = if (insideTwelveMonthGrace) {
                            "${12 - monthsInDestinationState} Mo(s) Left • $readyCount/${checklist.size} Docs Ready"
                        } else {
                            "Exceeded 12 Mos — File Re-Registration Immediately"
                        },
                        valueColor = if (insideTwelveMonthGrace) Color(0xFF66BB6A) else Color(0xFFFFB74D),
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
                        shareRelocationSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = direction.label,
                            estimatedTaxFormatted = inrFormat.format(estKaReRegTaxInr),
                            monthsStayed = monthsInDestinationState,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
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
private fun RelocationMetricRow(label: String, value: String, valueColor: Color) {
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

private fun shareRelocationSummary(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    estimatedTaxFormatted: String,
    monthsStayed: Int,
) {
    val summary = """
        I WANT — Interstate NOC (Form 28) & Re-Registration Plan
        Vehicle: $vehicleTitle | Route: $directionLabel
        Stay Elapsed: $monthsStayed Month(s) (12-Month MV Act Sec 47 Limit) | Est. KA Road Tax Benchmark: ~₹$estimatedTaxFormatted
        Checklist: Form 28 NOC, chassis print, active insurance, PUCC, zero challans & origin-state tax refund packet.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Relocation Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
