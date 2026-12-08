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

private enum class InheritanceForm31VehicleClass(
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

private enum class SuccessionProofRoute(
    val label: String,
    val proofGuidance: String,
) {
    LEGAL_HEIR_WITH_FAMILY_NOC(
        label = "Legal Heir Certificate + Co-Heir NOC Affidavits",
        proofGuidance = "Submit Form 31 on Parivahan Vahan with official Death Certificate, Revenue/Tahsildar Legal Heir Certificate & notarized No-Objection Affidavits from other legal heirs.",
    ),
    REGISTERED_WILL_OR_SUCCESSION_COURT(
        label = "Probated Will / Court Succession Certificate",
        proofGuidance = "Attach certified copy of Will / Court Succession Decree alongside Death Certificate, Original Smart Card RC, chassis pencil print & transferee KYC.",
    ),
}

private data class InheritanceForm31CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InheritanceForm31GuardBottomSheet(
    vehicleTitle: String = "Inheritance Transfer (Form 31)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(InheritanceForm31VehicleClass.PRIVATE_CAR_LMV) }
    var proofRoute by remember { mutableStateOf(SuccessionProofRoute.LEGAL_HEIR_WITH_FAMILY_NOC) }
    var daysSinceOwnerDemise by remember { mutableIntStateOf(42) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InheritanceForm31CheckItem(
                    id = "f31_death_heir_docs",
                    title = "Form 31 + Death Certificate, Legal Heir / Succession Proof & Co-Heir NOCs",
                    detail = "Intimate registering KA RTO within 30 days & file Form 31 within 3 months of demise",
                    ready = true,
                ),
                InheritanceForm31CheckItem(
                    id = "f31_rc_ins_puc_challan",
                    title = "Original Smart Card RC, Active Insurance, Valid PUCC & Zero Challans",
                    detail = "Update motor insurance policy into the legal heir's name promptly to keep cover valid",
                    ready = true,
                ),
                InheritanceForm31CheckItem(
                    id = "f31_hpt_lender_consent",
                    title = "Financier Consent / Loan Closure NOC (If Hypothecation Is Active)",
                    detail = "Required before Vahan processes inheritance transfer on a financed vehicle",
                    ready = false,
                ),
            ),
        )
    }

    val insideThreeMonthWindow = daysSinceOwnerDemise <= 90
    val overdueMonths = if (!insideThreeMonthWindow) {
        ((daysSinceOwnerDemise - 90 - 1) / 30) + 1
    } else {
        0
    }
    val lateFeeInr = overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val estimatedRtoFeeInr = vehicleClass.rule81TransferFeeInr + vehicleClass.smartCardFeeInr + lateFeeInr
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
                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = Gold)
                    Text(
                        text = "Inheritance Transfer (Form 31)",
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
                text = "$vehicleTitle • MV Act Sec 50(2) 3-month succession window, Rule 81 fee & heir docs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SuccessionProofRoute.entries.forEach { route ->
                    FilterChip(
                        selected = proofRoute == route,
                        onClick = { proofRoute = route },
                        label = { Text(route.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InheritanceForm31VehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 42, 80, 125).forEach { days ->
                    FilterChip(
                        selected = daysSinceOwnerDemise == days,
                        onClick = { daysSinceOwnerDemise = days },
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
                    Text("Obtain lender consent or Form 35 loan closure NOC before filing Form 31", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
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
                    InheritanceMetricRow(
                        label = "Est. Rule 81 Inheritance + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoFeeInr)}",
                        valueColor = Gold,
                    )
                    InheritanceMetricRow(
                        label = "CMVR Rule 56 (3-Month Succession Window)",
                        value = if (insideThreeMonthWindow) {
                            "${90 - daysSinceOwnerDemise} Day(s) Left in 3-Month Window"
                        } else {
                            "Past 90d (+₹${inrFormat.format(lateFeeInr)} Late Fee)"
                        },
                        valueColor = if (insideThreeMonthWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = proofRoute.proofGuidance,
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
                            daysElapsed = daysSinceOwnerDemise,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoFeeInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Checklist", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun InheritanceMetricRow(label: String, value: String, valueColor: Color) {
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
        I WANT — Inheritance Ownership Transfer (Form 31 / CMVR Rule 56)
        Vehicle: $vehicleTitle | Days Elapsed: $daysElapsed Days (90-Day Succession Window)
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Form 31 on Parivahan Vahan, Death Certificate, Legal Heir / Succession proof, co-heir NOCs, original RC, valid insurance, active PUC & lender consent (if financed).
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
