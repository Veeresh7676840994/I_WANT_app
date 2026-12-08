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
import androidx.compose.material.icons.rounded.EditLocationAlt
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


private enum class AddressChangeVehicleCategory(
    val label: String,
    val rule81AddressFeeInr: Int,
    val smartCardFeeInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 150, 200, 300),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", 300, 200, 500),
}

private enum class AddressMoveScope(
    val label: String,
    val ruleGuidance: String,
) {
    WITHIN_KARNATAKA_RTO(
        label = "Within Karnataka (Same or Another KA RTO)",
        ruleGuidance = "File Form 33 on Parivahan Vahan with valid new address proof; if moving RTO zones, verify local RTO dispatch/endorsement steps.",
    ),
    ACROSS_STATE_BORDER(
        label = "Moved to Another State (Pair with Form 28 NOC)",
        ruleGuidance = "Coordinate Form 28 NOC from original RTO & re-registration/address update in the new state within statutory timelines.",
    ),
}

private data class Form33ChecklistEntry(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressChangeForm33BottomSheet(
    vehicleTitle: String = "RC Address Change (Form 33)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var shiftScope by remember { mutableStateOf(AddressMoveScope.WITHIN_KARNATAKA_RTO) }
    var vehicleClass by remember { mutableStateOf(AddressChangeVehicleCategory.PRIVATE_CAR_LMV) }
    var daysSinceMove by remember { mutableIntStateOf(18) }
    var hasActiveLoanOnRc by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form33ChecklistEntry(
                    id = "f33_addr_proof",
                    title = "Valid New Address Proof Matching Applicant Name (Aadhaar / Utility / Lease)",
                    detail = "Ensure address proof is current and matches the registered owner's name on Vahan",
                    ready = true,
                ),
                Form33ChecklistEntry(
                    id = "f33_rc_ins_puc",
                    title = "Form 33 + Original Smart Card RC, Valid Insurance, Active PUC & Zero Challans",
                    detail = "Clear pending BTP e-challans first so Vahan processes the address modification cleanly",
                    ready = true,
                ),
                Form33ChecklistEntry(
                    id = "f33_lender_ins_sync",
                    title = "Financier Consent (If Financed) + Update Motor Insurance Address Post-RC",
                    detail = "Keeps RC, hypothecation & policy address aligned for seamless renewals and claims",
                    ready = false,
                ),
            ),
        )
    }

    val insideThirtyDayWindow = daysSinceMove <= 30
    val overdueMonths = if (!insideThirtyDayWindow) {
        ((daysSinceMove - 30) / 30) + 1
    } else {
        0
    }
    val lateFeeInr = overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val estimatedRtoFeeInr = vehicleClass.rule81AddressFeeInr + vehicleClass.smartCardFeeInr + lateFeeInr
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
                    Icon(Icons.Rounded.EditLocationAlt, contentDescription = null, tint = Gold)
                    Text(
                        text = "RC Address Change (Form 33)",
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
                text = "$vehicleTitle • MV Act Sec 49 30-day window, Rule 81 fees & RTO filing guide:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AddressMoveScope.entries.forEach { scope ->
                    FilterChip(
                        selected = shiftScope == scope,
                        onClick = { shiftScope = scope },
                        label = { Text(scope.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AddressChangeVehicleCategory.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 24, 42, 75).forEach { days ->
                    FilterChip(
                        selected = daysSinceMove == days,
                        onClick = { daysSinceMove = days },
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
                    Text("Active Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Check whether your lender requires NOC / consent for address endorsement", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveLoanOnRc,
                    onCheckedChange = { hasActiveLoanOnRc = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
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
                    AddressMetricRow("Est. Rule 81 Address + Smart Card Fee", "₹${inrFormat.format(estimatedRtoFeeInr)}", Gold)
                    AddressMetricRow(
                        label = "MV Act Sec 49 (30-Day Intimation Window)",
                        value = if (insideThirtyDayWindow) {
                            "${30 - daysSinceMove} Day(s) Left in 30-Day Window"
                        } else {
                            "Past 30 Days (+₹${inrFormat.format(lateFeeInr)} Late Fee)"
                        },
                        valueColor = if (insideThirtyDayWindow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = shiftScope.ruleGuidance,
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
                    onClick = { openParivahanAddressPortal(context) },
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
                        shareAddressChangeNote(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            daysElapsed = daysSinceMove,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoFeeInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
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
private fun AddressMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanAddressPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareAddressChangeNote(
    context: Context,
    vehicleTitle: String,
    daysElapsed: Int,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — RC Address Change (Form 33) Checklist
        Vehicle: $vehicleTitle | Days Since Move: $daysElapsed Days
        Estimated Vahan Fee Outlay: ₹$estimatedFeeFormatted
        Steps: File Form 33 on Parivahan Vahan with new address proof, original RC, insurance, PUC & zero pending challans, then sync motor insurance address.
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
