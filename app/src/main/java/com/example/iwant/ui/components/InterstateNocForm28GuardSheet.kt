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

private enum class GuardInterstateMoveDirection(
    val label: String,
    val moveGuidance: String,
) {
    OUTBOUND_KA_TO_OTHER_STATE(
        label = "Outbound: Karnataka (KA) → Other State (Form 28 NOC + KA Tax Refund)",
        moveGuidance = "Apply in Form 28 on Parivahan Vahan at your KA-01–KA-53 RTO; once re-registered in the destination state (Form 27), submit proof of new state registration & tax receipt to claim pro-rata Karnataka lifetime road tax refund.",
    ),
    INBOUND_OTHER_STATE_TO_KA(
        label = "Inbound: Other State → Bengaluru KA (Submit Origin Form 28 + Form 27)",
        moveGuidance = "Obtain Form 28 NOC from the origin state RTO first, then apply in Form 27 on Vahan within 12 months of entry into Karnataka, pay depreciated KA lifetime tax & fit new KA HSRP plates.",
    ),
}

private enum class GuardNocVehicleClass(
    val label: String,
    val rule81NocFeeInr: Int,
    val defaultOriginalTaxPaidInr: String,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81NocFeeInr = 0,
        defaultOriginalTaxPaidInr = "16500",
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81NocFeeInr = 0,
        defaultOriginalTaxPaidInr = "185000",
    ),
}

private data class GuardForm28CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateNocForm28GuardBottomSheet(
    vehicleTitle: String = "Interstate NOC (Form 28) & Tax Refund Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var moveDirection by remember { mutableStateOf(GuardInterstateMoveDirection.OUTBOUND_KA_TO_OTHER_STATE) }
    var vehicleClass by remember { mutableStateOf(GuardNocVehicleClass.PRIVATE_CAR_LMV) }
    var vehicleAgeYears by remember { mutableIntStateOf(3) }
    var originalLifetimeTaxInput by remember { mutableStateOf(vehicleClass.defaultOriginalTaxPaidInr) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm28CheckItem(
                    id = "f28_vahan_ncrb_challan",
                    title = "Submit Form 28 on Parivahan Vahan With Original RC, Insurance, PUCC & Pencil Chassis Print",
                    detail = "Clear all BTP e-challans first; RTO verifies NCRB theft clearance & zero tax arrears",
                    ready = true,
                ),
                GuardForm28CheckItem(
                    id = "f28_lender_noc_if_loaned",
                    title = "Attach Financier NOC / Consent (MV Act Sec 51) If Vehicle Is Under Hypothecation",
                    detail = "Interstate NOC cannot be issued while an active bank/NBFC lien lacks written consent",
                    ready = true,
                ),
                GuardForm28CheckItem(
                    id = "f28_form27_rereg_tax_refund",
                    title = "Complete Destination Re-Registration (Form 27) & File Pro-Rata KA Tax Refund Claim",
                    detail = "Unused Form 28 NOCs must be surrendered/cancelled at the issuing RTO if relocation is called off",
                    ready = false,
                ),
            ),
        )
    }

    val originalTaxPaidInr = (originalLifetimeTaxInput.toIntOrNull() ?: 185000).coerceAtLeast(1000)
    val remainingYearsOutOf15 = (15 - vehicleAgeYears).coerceIn(0, 14)
    val estProRataRefundOrDestTaxInr = ((originalTaxPaidInr * (remainingYearsOutOf15 / 15.0)) * 0.93).roundToInt()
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
                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = Color(0xFF90CAF9))
                    Text(
                        text = "Interstate NOC (Form 28) Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "12-MO RULE",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 47/48 Form 28 NOC, Form 27 re-registration & pro-rata tax:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardInterstateMoveDirection.entries.forEach { direction ->
                    FilterChip(
                        selected = moveDirection == direction,
                        onClick = { moveDirection = direction },
                        label = { Text(direction.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardNocVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = {
                            vehicleClass = option
                            originalLifetimeTaxInput = option.defaultOriginalTaxPaidInr
                        },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = originalLifetimeTaxInput,
                    onValueChange = { originalLifetimeTaxInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("15-Yr Tax Paid (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(2, 4, 7, 10).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("${age}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC (Financier NOC Required)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("BH-Series vehicles do not need Form 28 NOC upon interstate job relocation", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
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
                    NocMetricRow(
                        label = if (moveDirection == GuardInterstateMoveDirection.OUTBOUND_KA_TO_OTHER_STATE) {
                            "Est. Pro-Rata KA Road Tax Refund ($remainingYearsOutOf15/15 Yrs Left)"
                        } else {
                            "Est. Depreciated KA Entry Tax ($remainingYearsOutOf15/15 Yrs Left)"
                        },
                        value = "~₹${inrFormat.format(estProRataRefundOrDestTaxInr)}",
                        valueColor = Gold,
                    )
                    NocMetricRow(
                        label = "CMVR Rule 81 NOC Fee & Readiness",
                        value = "₹${inrFormat.format(vehicleClass.rule81NocFeeInr)} Fee${if (hasActiveHypothecation) " (+Lender NOC)" else ""} • $readyCount/${checklist.size} Ready",
                        valueColor = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = moveDirection.moveGuidance,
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
                    onClick = { openParivahanForm28Portal(context) },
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
                        shareForm28Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = moveDirection.label,
                            proRataTaxFormatted = inrFormat.format(estProRataRefundOrDestTaxInr),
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
private fun NocMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm28Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm28Checklist(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    proRataTaxFormatted: String,
) {
    val summary = """
        I WANT — Interstate NOC (Form 28) & Pro-Rata Road Tax Audit
        Vehicle: $vehicleTitle | Direction: $directionLabel
        Est. Pro-Rata KA Road Tax Refund / Depreciated Entry Tax: ~₹$proRataTaxFormatted
        Checklist: File Form 28 on Vahan (NCRB + zero BTP challans), complete Form 27 re-registration within 12 mos & claim KA tax refund.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Interstate NOC Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
