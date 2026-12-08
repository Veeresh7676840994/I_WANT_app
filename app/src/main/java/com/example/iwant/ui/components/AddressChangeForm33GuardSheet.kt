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
import androidx.compose.material.icons.rounded.HomeWork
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

private enum class AddressMoveJurisdiction(
    val label: String,
    val scopeGuidance: String,
) {
    SAME_BENGALURU_RTO_FACELESS(
        label = "Same Bengaluru RTO Jurisdiction (Faceless Aadhaar-OTP Form 33)",
        scopeGuidance = "File Form 33 online on Parivahan Vahan with Aadhaar-linked mobile OTP, upload new address proof, active insurance & PUCC; your KA registration number remains unchanged.",
    ),
    DIFFERENT_KARNATAKA_RTO(
        label = "Different Karnataka RTO (e.g., KA-01 → KA-53 / Belagavi → BLR)",
        scopeGuidance = "Submit Form 33 on Parivahan Vahan selecting the new Karnataka RTO jurisdiction; no interstate Form 28 NOC is required within Karnataka, and your existing KA number continues.",
    ),
}

private enum class AddressChangeVehicleClass(
    val label: String,
    val rule81AddressFeeInr: Int,
    val smartCardFeeInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81AddressFeeInr = 150,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 300,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81AddressFeeInr = 300,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 500,
    ),
}

private data class GuardForm33CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressChangeForm33GuardBottomSheet(
    vehicleTitle: String = "RC Address Change (Form 33) Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var moveJurisdiction by remember { mutableStateOf(AddressMoveJurisdiction.SAME_BENGALURU_RTO_FACELESS) }
    var vehicleClass by remember { mutableStateOf(AddressChangeVehicleClass.PRIVATE_CAR_LMV) }
    var daysSinceAddressMove by remember { mutableIntStateOf(18) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm33CheckItem(
                    id = "f33_proof_rc_ins_puc",
                    title = "Compile New Address Proof (Aadhaar/Passport/Reg. Rent Agreement), RC, Insurance & PUCC",
                    detail = "Exact PIN code & house/flat number on proof must match Vahan Form 33 entry; clear BTP challans first",
                    ready = true,
                ),
                GuardForm33CheckItem(
                    id = "f33_lender_consent_triplicate",
                    title = "Obtain Financier Consent on Form 33 (In Triplicate) If Vehicle Is Under Loan",
                    detail = "CMVR Rule 59 requires lender endorsement when hire-purchase/hypothecation is active on RC",
                    ready = true,
                ),
                GuardForm33CheckItem(
                    id = "f33_sync_dl_and_insurer_address",
                    title = "Update Driving Licence Address Separately on Sarathi & Endorse Motor Insurance",
                    detail = "RC Form 33 does not auto-update your Driving Licence; update policy address for claim notices",
                    ready = false,
                ),
            ),
        )
    }

    val withinThirtyDayWindow = daysSinceAddressMove <= 30
    val overdueMonths = if (!withinThirtyDayWindow) {
        ((daysSinceAddressMove - 30 - 1) / 30) + 1
    } else {
        0
    }
    val lateFeeInr = overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val estimatedRtoOutlayInr = vehicleClass.rule81AddressFeeInr +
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
                    Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = Color(0xFF90CAF9))
                    Text(
                        text = "RC Address Change (Form 33)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (withinThirtyDayWindow) "${30 - daysSinceAddressMove}d LEFT" else "PAST 30d",
                    color = if (withinThirtyDayWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 49 / CMVR Rule 59 30-day window, lender consent & DL sync:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AddressMoveJurisdiction.entries.forEach { scope ->
                    FilterChip(
                        selected = moveJurisdiction == scope,
                        onClick = { moveJurisdiction = scope },
                        label = { Text(scope.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AddressChangeVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(10, 18, 45, 75).forEach { days ->
                    FilterChip(
                        selected = daysSinceAddressMove == days,
                        onClick = { daysSinceAddressMove = days },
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
                    Text("Active Loan / Hypothecation on RC (Lender Consent)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Financier signature/NOC on Form 33 is required before RTO records new address", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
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
                    Form33MetricRow(
                        label = "Est. Rule 81 Form 33 + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoOutlayInr)}${if (hasActiveHypothecation) " (+Lender Consent)" else ""}",
                        valueColor = Gold,
                    )
                    Form33MetricRow(
                        label = "MV Act Sec 49 (30-Day Statutory Window) & Readiness",
                        value = if (withinThirtyDayWindow) {
                            "${30 - daysSinceAddressMove}d Left • $readyCount/${checklist.size} Checks Ready"
                        } else {
                            "Past 30d (+₹${inrFormat.format(lateFeeInr)} Late Fee)"
                        },
                        valueColor = if (withinThirtyDayWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = moveJurisdiction.scopeGuidance,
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
                    onClick = { openParivahanForm33Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 33 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm33Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            daysElapsed = daysSinceAddressMove,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Form 33 Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun Form33MetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm33Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm33Checklist(
    context: Context,
    vehicleTitle: String,
    daysElapsed: Int,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — RC Address Change Audit (Form 33 / CMVR Rule 59)
        Vehicle: $vehicleTitle | Days Since Address Move: $daysElapsed / 30 Days (MV Act Sec 49)
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: File Form 33 on Vahan with valid address proof, active PUCC/insurance, financier consent (if loaned) & update DL/insurer separately.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 33 Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
