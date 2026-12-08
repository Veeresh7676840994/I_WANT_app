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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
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

private enum class GuardTransferJurisdictionScope(
    val label: String,
    val statutoryReportingDays: Int,
    val scopeGuidance: String,
) {
    WITHIN_KARNATAKA_FACELESS(
        label = "Within Karnataka (KA → KA • 14-Day MV Act Sec 50(1)(a) Window)",
        statutoryReportingDays = 14,
        scopeGuidance = "File Form 29 & Form 30 on Parivahan Vahan within 14 days of sale using Aadhaar OTP e-KYC for both seller and buyer; Vahan routes cross-RTO KA transfers digitally without an interstate Form 28 NOC.",
    ),
    INTERSTATE_WITH_FORM28_NOC(
        label = "Interstate Sale (KA → Other State • 45-Day Window + Form 28 NOC)",
        statutoryReportingDays = 45,
        scopeGuidance = "Obtain Form 28 NOC from the registering KA RTO first; buyer must submit Form 29, Form 30, Form 28 NOC & NCRB clearance at the destination RTO within 45 days.",
    ),
}

private enum class GuardTransferVehicleClass(
    val label: String,
    val rule81TransferFeeInr: Int,
    val smartCardFeeInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81TransferFeeInr = 150,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 300,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81TransferFeeInr = 300,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 500,
    ),
}

private data class GuardForm2930CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnershipTransferForm2930BottomSheet(
    vehicleTitle: String = "Ownership Transfer (Form 29/30) Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var jurisdictionScope by remember { mutableStateOf(GuardTransferJurisdictionScope.WITHIN_KARNATAKA_FACELESS) }
    var vehicleClass by remember { mutableStateOf(GuardTransferVehicleClass.PRIVATE_CAR_LMV) }
    var daysSinceSaleAgreement by remember { mutableIntStateOf(6) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm2930CheckItem(
                    id = "f2930_vahan_aadhaar_ekyc",
                    title = "Submit Form 29 & Form 30 on Vahan With Seller & Buyer Aadhaar OTP e-KYC",
                    detail = "Never hand over keys on a blank signed Form 29/30 without Vahan application acknowledgment",
                    ready = true,
                ),
                GuardForm2930CheckItem(
                    id = "f2930_rc_puc_challan_delivery_note",
                    title = "Verify Original RC, Active PUCC, Zero BTP Challans & Timestamped Delivery Note",
                    detail = "Record exact handover date/time, odometer reading & buyer ID proof on signed delivery receipt",
                    ready = true,
                ),
                GuardForm2930CheckItem(
                    id = "f2930_ncb_cert_and_fastag_close",
                    title = "Request Insurer NCB Retention Certificate (Valid 3 Yrs) & Close Seller FASTag",
                    detail = "Buyer must endorse motor insurance within 14 days of RC transfer; seller retains NCB for next vehicle",
                    ready = false,
                ),
            ),
        )
    }

    val insideStatutoryWindow = daysSinceSaleAgreement <= jurisdictionScope.statutoryReportingDays
    val overdueMonths = if (!insideStatutoryWindow) {
        ((daysSinceSaleAgreement - jurisdictionScope.statutoryReportingDays - 1) / 30) + 1
    } else {
        0
    }
    val lateFeeInr = overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val estimatedRtoOutlayInr = vehicleClass.rule81TransferFeeInr +
        vehicleClass.smartCardFeeInr +
        lateFeeInr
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
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Ownership Transfer (Form 29/30)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (insideStatutoryWindow) {
                        "WITHIN ${jurisdictionScope.statutoryReportingDays}d"
                    } else {
                        "OVERDUE"
                    },
                    color = if (insideStatutoryWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 50 Form 29/30 filing, open-delivery shield & NCB retention:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardTransferJurisdictionScope.entries.forEach { scope ->
                    FilterChip(
                        selected = jurisdictionScope == scope,
                        onClick = { jurisdictionScope = scope },
                        label = { Text(scope.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardTransferVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(6, 14, 38, 65).forEach { days ->
                    FilterChip(
                        selected = daysSinceSaleAgreement == days,
                        onClick = { daysSinceSaleAgreement = days },
                        label = { Text("Day $days", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on Seller's RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Must close loan & file Form 35 + Bank NOC before or alongside Form 29/30", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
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
                    TransferMetricRow(
                        label = "Est. Rule 81 Transfer Fee + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoOutlayInr)}${if (hasActiveHypothecation) " (+Form 35 NOC)" else ""}",
                        valueColor = Gold,
                    )
                    TransferMetricRow(
                        label = "MV Act Sec 50 (${jurisdictionScope.statutoryReportingDays}-Day Window) & Readiness",
                        value = if (insideStatutoryWindow) {
                            "${jurisdictionScope.statutoryReportingDays - daysSinceSaleAgreement}d Left • $readyCount/${checklist.size} Checks Ready"
                        } else {
                            "Past Window (+₹${inrFormat.format(lateFeeInr)} Late Fee)"
                        },
                        valueColor = if (insideStatutoryWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = jurisdictionScope.scopeGuidance,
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
                    onClick = { openParivahanTransferPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 29/30 Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareTransferChecklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            daysElapsed = daysSinceSaleAgreement,
                            windowDays = jurisdictionScope.statutoryReportingDays,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Transfer Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun TransferMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanTransferPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareTransferChecklist(
    context: Context,
    vehicleTitle: String,
    daysElapsed: Int,
    windowDays: Int,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — Ownership Transfer (Form 29 & Form 30 / CMVR Rule 55)
        Vehicle: $vehicleTitle | Elapsed Since Sale: $daysElapsed / $windowDays Days (MV Act Sec 50)
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: File Form 29/30 on Vahan with Aadhaar OTP e-KYC, retain NCB certificate (valid 3 yrs) & close FASTag before handover.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Transfer Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
