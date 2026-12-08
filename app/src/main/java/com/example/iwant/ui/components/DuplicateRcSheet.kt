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
import androidx.compose.material.icons.rounded.CreditCard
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

private enum class DuplicateRcReason(
    val label: String,
    val policeFirRequired: Boolean,
    val guidanceNote: String,
) {
    LOST_OR_STOLEN(
        label = "Lost / Misplaced / Stolen Smart Card RC",
        policeFirRequired = true,
        guidanceNote = "File a Police Lost Report / FIR immediately—RTO cross-checks the report date against Form 26.",
    ),
    DAMAGED_OR_CHIP_FAULT(
        label = "Damaged / Torn / Broken Chip RC Card",
        policeFirRequired = false,
        guidanceNote = "No Police FIR required—surrender the physical damaged RC card at your Bengaluru RTO counter.",
    ),
}

private enum class DuplicateRcVehicleClass(
    val label: String,
    val statutoryDupFeeInr: Int,
    val smartCardChargeInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Motorcycle / Scooter)", 150, 200),
    PRIVATE_CAR_LMV("Private Car / SUV (Non-Transport LMV)", 300, 200),
}

private data class DuplicateRcDocItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateRcBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var reason by remember { mutableStateOf(DuplicateRcReason.LOST_OR_STOLEN) }
    var vehicleClass by remember { mutableStateOf(DuplicateRcVehicleClass.PRIVATE_CAR_LMV) }
    var hasActiveLoanHypothecation by remember { mutableStateOf(false) }

    var docs by remember {
        mutableStateOf(
            listOf(
                DuplicateRcDocItem(
                    id = "dup_f26",
                    title = "Form 26 (Signed in Duplicate) + Pencil Chassis Imprint",
                    detail = "Auto-generated on Parivahan Vahan; print 2 copies if vehicle is financed",
                    ready = true,
                ),
                DuplicateRcDocItem(
                    id = "dup_fir",
                    title = "Police e-Lost / FIR Copy OR Mutilated Original RC",
                    detail = "FIR/e-Lost mandatory for lost/stolen RC; physical card surrender for damaged RC",
                    ready = true,
                ),
                DuplicateRcDocItem(
                    id = "dup_ins_puc",
                    title = "Self-Attested Valid Insurance, PUC & PAN / Address Proof",
                    detail = "Clear pending BTP e-challans first so Vahan does not block dispatch",
                    ready = false,
                ),
                DuplicateRcDocItem(
                    id = "dup_affidavit",
                    title = "Loss Affidavit (Confirming RC Is Not Impounded by Police/Court)",
                    detail = "Required on non-judicial stamp paper along with financier NOC if hypothecated",
                    ready = false,
                ),
            ),
        )
    }

    val officialFeeTotalInr = vehicleClass.statutoryDupFeeInr + vehicleClass.smartCardChargeInr + 50
    val readyCount = docs.count { it.ready }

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
                    Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = Gold)
                    Text(
                        text = "Duplicate Smart Card RC (Form 26)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${docs.size} Ready",
                    color = if (readyCount == docs.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 53 & Rule 81 replacement guide (15–30 days dispatch):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DuplicateRcReason.entries.forEach { option ->
                    FilterChip(
                        selected = reason == option,
                        onClick = { reason = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuplicateRcVehicleClass.entries.forEach { vClass ->
                    FilterChip(
                        selected = vehicleClass == vClass,
                        onClick = { vehicleClass = vClass },
                        label = { Text(vClass.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vehicle Under Active Bank Loan (Hypothecated)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires Financier NOC & bank endorsement on duplicate Form 26", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveLoanHypothecation,
                    onCheckedChange = { hasActiveLoanHypothecation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 210.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(docs, key = { it.id }) { item ->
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
                                    docs = docs.map { if (it.id == item.id) it.copy(ready = checked) else it }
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
                    DuplicateRcRow("Rule 81 Fee + Smart Card + Speed Post", "₹${inrFormat.format(officialFeeTotalInr)}", Gold)
                    DuplicateRcRow(
                        label = "Police FIR / e-Lost Requirement",
                        value = if (reason.policeFirRequired) "Mandatory (File Same Day)" else "Not Required (Surrender Card)",
                        valueColor = if (reason.policeFirRequired) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (hasActiveLoanHypothecation) {
                            "Note: Financier name carries over to the duplicate RC; request bank NOC early to avoid RTO hold."
                        } else {
                            reason.guidanceNote
                        },
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanDuplicateRcPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply for Duplicate RC on Official Parivahan Vahan", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun DuplicateRcRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanDuplicateRcPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan portal", Toast.LENGTH_SHORT).show()
    }
}
