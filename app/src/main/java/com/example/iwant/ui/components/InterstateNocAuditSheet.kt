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
import androidx.compose.material.icons.rounded.AltRoute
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

private enum class InterstateVehicleType(
    val label: String,
    val kaBaseTaxRate: Double,
    val baseReRegFeeInr: Int,
) {
    FOUR_WHEELER_PRIVATE("Four-Wheeler Private Car", 0.14, 600),
    TWO_WHEELER_PRIVATE("Two-Wheeler Private Bike/Scooter", 0.12, 300),
}

private data class InterstateCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateNocAuditBottomSheet(
    vehicleTitle: String = "Interstate Vehicle -> Bengaluru (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var originalInvoiceInput by remember { mutableStateOf("1100000") }
    var vehicleType by remember { mutableStateOf(InterstateVehicleType.FOUR_WHEELER_PRIVATE) }
    var vehicleAgeYears by remember { mutableIntStateOf(3) }
    var claimOldStateRefund by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InterstateCheckItem(
                    id = "noc_f28",
                    title = "Form 28 (Application for NOC) & NCRB / Police Clearance",
                    detail = "Obtain from home-state RTO; verify zero pending challans or hypothecation lock",
                    ready = true,
                ),
                InterstateCheckItem(
                    id = "noc_f27",
                    title = "Form 27 (Re-Registration) + Pencil Chassis Imprint",
                    detail = "Submit at destination Karnataka RTO with original RC, PUC & active insurance",
                    ready = true,
                ),
                InterstateCheckItem(
                    id = "noc_tax_proof",
                    title = "Original State Tax Paid Receipt & Invoice Copy",
                    detail = "Needed to calculate age-depreciated KA tax & claim pro-rata old-state refund",
                    ready = false,
                ),
                InterstateCheckItem(
                    id = "noc_hsrp",
                    title = "Karnataka Re-Assigned VRN & HSRP / Sticker Compliance",
                    detail = "Update FASTag VRN mapping & install compliant KA HSRP plate once allotted",
                    ready = false,
                ),
            ),
        )
    }

    val invoiceInr = (originalInvoiceInput.toIntOrNull() ?: 1100000).coerceAtLeast(50000)

    val remainingLifeFraction = ((15 - vehicleAgeYears).coerceIn(1, 15)) / 15.0
    val kaFullLumpSumInr = (invoiceInr * vehicleType.kaBaseTaxRate * 1.11).roundToInt() + 1000
    val kaDepreciatedTaxPayableInr = (kaFullLumpSumInr * remainingLifeFraction).roundToInt() + vehicleType.baseReRegFeeInr

    val estimatedOldStateRefundInr = if (claimOldStateRefund) {
        (kaFullLumpSumInr * remainingLifeFraction * 0.65).roundToInt()
    } else {
        0
    }
    val netEffectiveTaxCostInr = (kaDepreciatedTaxPayableInr - estimatedOldStateRefundInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.AltRoute, contentDescription = null, tint = Gold)
                    Text(
                        text = "Interstate NOC & KA Re-Reg Audit",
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
                text = "$vehicleTitle • Form 28 NOC, age-depreciated KA tax & old-state refund planner:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = originalInvoiceInput,
                onValueChange = { originalInvoiceInput = it.filter(Char::isDigit) },
                label = { Text("Original Vehicle Invoice / Ex-Showroom Value (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InterstateVehicleType.entries.forEach { type ->
                    FilterChip(
                        selected = vehicleType == type,
                        onClick = { vehicleType = type },
                        label = { Text(type.label.substringBefore(" Private"), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 5, 8).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("$age Yr Old") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("File Pro-Rata Road Tax Refund in Previous State", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires Form 16 / refund application + proof of KA re-registration", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = claimOldStateRefund,
                    onCheckedChange = { claimOldStateRefund = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 195.dp),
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
                    InterstateTaxRow("Est. KA Re-Registration + Depreciated Tax", "₹${inrFormat.format(kaDepreciatedTaxPayableInr)}", Gold)
                    if (claimOldStateRefund) {
                        InterstateTaxRow("Est. Prior-State Pro-Rata Refund Recovery", "-₹${inrFormat.format(estimatedOldStateRefundInr)}", Color(0xFF66BB6A))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    InterstateTaxRow("Net Relocation Tax Impact ($vehicleAgeYears-Yr Vehicle)", "₹${inrFormat.format(netEffectiveTaxCostInr)}", Color(0xFF90CAF9))
                    Text(
                        text = "Tip: Keep NOC validity dates tracked and complete KA re-registration promptly so old-state refund paperwork stays clean.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanNocPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Parivahan Vahan NOC & Transfer Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun InterstateTaxRow(label: String, value: String, valueColor: Color) {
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
        Toast.makeText(context, "No browser found to open Parivahan portal", Toast.LENGTH_SHORT).show()
    }
}
