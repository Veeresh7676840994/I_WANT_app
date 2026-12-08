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

private enum class VehicleAgeDepreciationSlab(
    val label: String,
    val remainingTaxFactor: Double,
    val priorStateRefundFactor: Double,
) {
    UNDER_2_YRS("0–2 Yrs Old (~88% Remaining Slab)", 0.88, 0.78),
    TWO_TO_5_YRS("2–5 Yrs Old (~72% Remaining Slab)", 0.72, 0.62),
    FIVE_TO_8_YRS("5–8 Yrs Old (~54% Remaining Slab)", 0.54, 0.44),
    EIGHT_TO_12_YRS("8–12 Yrs Old (~35% Remaining Slab)", 0.35, 0.25),
}

private data class NocReregCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateNocReregBottomSheet(
    vehicleTitle: String = "Non-KA / Interstate Vehicle ( -> KA)",
    defaultExShowroomInr: Int = 1150000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var originStateCode by remember { mutableStateOf("MH12") }
    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var ageSlab by remember { mutableStateOf(VehicleAgeDepreciationSlab.TWO_TO_5_YRS) }
    var monthsInKarnataka by remember { mutableIntStateOf(6) }
    var hasActiveLoanNoc by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                NocReregCheckItem(
                    id = "noc_f28",
                    title = "Form 28 NOC (In Quadruplicate) + NCRB / Police Theft Clearance",
                    detail = "Obtain from home state RTO; verify zero pending e-challans in both states",
                    ready = true,
                ),
                NocReregCheckItem(
                    id = "noc_chassis_docs",
                    title = "Pencil Chassis Imprint, Original RC, PUC, Insurance & Form 20",
                    detail = "Required for fresh KA registration mark assignment & Vahan record update",
                    ready = true,
                ),
                NocReregCheckItem(
                    id = "noc_financier",
                    title = "Financier NOC & Form 28 Consent (If Under Active Hypothecation)",
                    detail = "Home state lender must approve interstate NOC before Vahan releases NOC",
                    ready = false,
                ),
                NocReregCheckItem(
                    id = "noc_refund",
                    title = "File Prior-State Road Tax Refund Claim After KA RC Issuance",
                    detail = "Submit new KA Smart Card RC copy, tax paid receipt & bank details to home RTO",
                    ready = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(60000)
    val fullKaLifetimeTaxEstInr = (exShowroomInr * 0.175).roundToInt()
    val kaProRataTaxPayableInr = (fullKaLifetimeTaxEstInr * ageSlab.remainingTaxFactor).roundToInt()
    val estimatedPriorRefundInr = ((fullKaLifetimeTaxEstInr * 0.65) * ageSlab.priorStateRefundFactor).roundToInt()
    val netEffectiveTaxCostInr = (kaProRataTaxPayableInr - estimatedPriorRefundInr).coerceAtLeast(0)
    val exceededTwelveMonthRule = monthsInKarnataka > 12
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
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Gold)
                    Text(
                        text = "Interstate NOC & KA Re-Registration",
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
                text = "$vehicleTitle • Form 28 NOC, MV Act Sec 47 12-mo rule & KA pro-rata tax:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = originStateCode,
                    onValueChange = { originStateCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(6) },
                    label = { Text("Home RTO") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit) },
                    label = { Text("Original Ex-Showroom (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                VehicleAgeDepreciationSlab.entries.forEach { slab ->
                    FilterChip(
                        selected = ageSlab == slab,
                        onClick = { ageSlab = slab },
                        label = { Text(slab.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 6, 11, 14).forEach { mos ->
                    FilterChip(
                        selected = monthsInKarnataka == mos,
                        onClick = { monthsInKarnataka = mos },
                        label = { Text("$mos Mos in KA") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vehicle Currently Under Active Loan / Hypothecation", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires lender NOC endorsement on Form 28 before NOC issuance", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveLoanNoc,
                    onCheckedChange = { hasActiveLoanNoc = it },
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
                    NocMetricRow("Est. Karnataka Pro-Rata Tax Payable", "₹${inrFormat.format(kaProRataTaxPayableInr)}", Color.White)
                    NocMetricRow("Est. $originStateCode Prior-State Refund Recovery", "-₹${inrFormat.format(estimatedPriorRefundInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    NocMetricRow("Net Effective Re-Registration Tax Cost", "₹${inrFormat.format(netEffectiveTaxCostInr)}", Gold)
                    Text(
                        text = if (exceededTwelveMonthRule) {
                            "Sec 47 Alert: Stay in Karnataka exceeds 12 months ($monthsInKarnataka mos)—initiate Form 28 NOC & KA re-registration immediately."
                        } else {
                            "Compliance Window: ${12 - monthsInKarnataka} month(s) remaining before 12-month interstate re-registration deadline."
                        },
                        color = if (exceededTwelveMonthRule) Color(0xFFFFB74D) else Color.LightGray,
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
                Text("Open Parivahan Vahan NOC & Re-Registration", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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

private fun openParivahanNocPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}
