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
import androidx.compose.material.icons.rounded.FamilyRestroom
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

private enum class GuardSuccessionProofBasis(
    val label: String,
    val proofGuidance: String,
) {
    LEGAL_HEIR_OR_SURVIVING_FAMILY_CERT(
        label = "Tahsildar Legal Heir / Surviving Family Certificate + Co-Heir NOC",
        proofGuidance = "Attach the Municipal/BBMP Death Certificate, Karnataka Revenue/Tahsildar Legal Heir Certificate (or Surviving Family Member Certificate) & notarized No-Objection affidavits from all other Class-I legal heirs.",
    ),
    PROBATED_WILL_OR_SUCCESSION_CERT(
        label = "Registered Will / Court Succession Certificate",
        proofGuidance = "Submit the Death Certificate alongside the registered Will / civil court Succession Certificate clearly bequeathing the specific vehicle registration/chassis number to the applicant.",
    ),
}

private enum class GuardSuccessionVehicleClass(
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

private data class GuardForm31CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuccessionTransferForm31BottomSheet(
    vehicleTitle: String = "Succession Transfer (Form 31) Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var proofBasis by remember { mutableStateOf(GuardSuccessionProofBasis.LEGAL_HEIR_OR_SURVIVING_FAMILY_CERT) }
    var vehicleClass by remember { mutableStateOf(GuardSuccessionVehicleClass.PRIVATE_CAR_LMV) }
    var daysSinceOwnerDeath by remember { mutableIntStateOf(24) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm31CheckItem(
                    id = "f31_death_intimation_30d",
                    title = "Intimate Registering KA RTO Within 30 Days & Collect BBMP Death Certificate",
                    detail = "MV Act Sec 50(2) requires notifying the RTO within 30 days of the registered owner's demise",
                    ready = true,
                ),
                GuardForm31CheckItem(
                    id = "f31_heir_affidavit_rc_puc",
                    title = "Compile Legal Heir Proof, Co-Heir NOCs, Original Smart Card RC, PUCC & Chassis Print",
                    detail = "Clear any pending BTP e-challans on Vahan before submitting Form 31 & applicant KYC",
                    ready = true,
                ),
                GuardForm31CheckItem(
                    id = "f31_lender_consent_insurer_endorse",
                    title = "Obtain Lender Consent (If Hypothecated) & Endorse Motor Insurance in Heir's Name",
                    detail = "Update policy ownership immediately upon RC transfer so future OD/TP claims stay valid",
                    ready = false,
                ),
            ),
        )
    }

    val withinThirtyDayNotice = daysSinceOwnerDeath <= 30
    val withinNinetyDayTransferWindow = daysSinceOwnerDeath <= 90
    val overdueMonths = if (!withinNinetyDayTransferWindow) {
        ((daysSinceOwnerDeath - 90 - 1) / 30) + 1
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
                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = Color(0xFF90CAF9))
                    Text(
                        text = "Succession Transfer (Form 31)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (withinNinetyDayTransferWindow) "WITHIN 3 MO" else "OVERDUE",
                    color = if (withinNinetyDayTransferWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 50(2) 30-day intimation, 3-month Form 31 window & heir proofs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardSuccessionProofBasis.entries.forEach { basis ->
                    FilterChip(
                        selected = proofBasis == basis,
                        onClick = { proofBasis = basis },
                        label = { Text(basis.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardSuccessionVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(15, 24, 65, 115).forEach { days ->
                    FilterChip(
                        selected = daysSinceOwnerDeath == days,
                        onClick = { daysSinceOwnerDeath = days },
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
                    Text("Active Loan / Hypothecation on Deceased Owner's RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires Form 35 loan closure OR lender NOC for transmission to legal heir", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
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
                    SuccessionMetricRow(
                        label = "Est. Rule 81 Form 31 + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoOutlayInr)}${if (hasActiveHypothecation) " (+Lender NOC)" else ""}",
                        valueColor = Gold,
                    )
                    SuccessionMetricRow(
                        label = "MV Act Sec 50(2) Statutory Timelines",
                        value = when {
                            withinThirtyDayNotice -> "Within 30d Notice & 90d Form 31 Window ($readyCount/${checklist.size})"
                            withinNinetyDayTransferWindow -> "${90 - daysSinceOwnerDeath}d Left in 3-Mo Form 31 Window"
                            else -> "Past 3 Mos (+₹${inrFormat.format(lateFeeInr)} Late Fee)"
                        },
                        valueColor = if (withinNinetyDayTransferWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = proofBasis.proofGuidance,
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
                    onClick = { openParivahanForm31Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 31 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm31Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            daysElapsed = daysSinceOwnerDeath,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Form 31 Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun SuccessionMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm31Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm31Checklist(
    context: Context,
    vehicleTitle: String,
    daysElapsed: Int,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — Succession & Inheritance RC Transfer (Form 31 / CMVR Rule 56)
        Vehicle: $vehicleTitle | Elapsed Since Demise: $daysElapsed Days (30d Notice / 3-Month Transfer Window)
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Death Certificate, Legal Heir / Succession proof + Co-Heir NOCs, Original RC, active PUCC & motor insurance transfer.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 31 Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
