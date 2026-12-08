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
import androidx.compose.material.icons.rounded.AccountBalance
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

private enum class BhPriceAndFuelSlab(
    val label: String,
    val kaLifetimeTaxPct: Double,
    val bhBaseTwoYrCycleMultiplier: Double,
    val gstDivisor: Double,
) {
    ICE_UNDER_10L(
        label = "Petrol / CNG < ₹10L Ex-Showroom",
        kaLifetimeTaxPct = 0.145,
        bhBaseTwoYrCycleMultiplier = 0.08 * (2.0 / 15.0),
        gstDivisor = 1.29,
    ),
    ICE_10L_TO_20L(
        label = "Petrol / Diesel ₹10L–₹20L Ex-Showroom",
        kaLifetimeTaxPct = 0.175,
        bhBaseTwoYrCycleMultiplier = 0.10 * (2.0 / 15.0),
        gstDivisor = 1.43,
    ),
    ICE_ABOVE_20L(
        label = "SUV / Luxury > ₹20L Ex-Showroom",
        kaLifetimeTaxPct = 0.20,
        bhBaseTwoYrCycleMultiplier = 0.12 * (2.0 / 15.0),
        gstDivisor = 1.48,
    ),
    ELECTRIC_EV_KA_2026(
        label = "Electric Vehicle (EV — Tiered 2026 KA Slab)",
        kaLifetimeTaxPct = 0.10,
        bhBaseTwoYrCycleMultiplier = 0.08 * (2.0 / 15.0),
        gstDivisor = 1.05,
    ),
}

private data class BhTaxCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaVsBhTaxAuditorBottomSheet(
    vehicleTitle: String = "New Vehicle Registration (KA vs BH)",
    defaultExShowroomInr: Int = 1450000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var slab by remember { mutableStateOf(BhPriceAndFuelSlab.ICE_10L_TO_20L) }
    var isDieselEngine by remember { mutableStateOf(false) }
    var eligibleForBhForm60 by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                BhTaxCheckItem(
                    id = "bh_form60",
                    title = "Employer Form 60 Working Certificate + Official ID Card",
                    detail = "Private sector employees need employer GSTIN proof across 4 or more States/UTs",
                    ready = true,
                ),
                BhTaxCheckItem(
                    id = "bh_inv_excl_gst",
                    title = "Verify BH Tax Is Computed on Invoice Price EXCLUDING GST",
                    detail = "Prevents dealers from overcharging BH tax on the gross ex-showroom figure",
                    ready = true,
                ),
                BhTaxCheckItem(
                    id = "bh_resale_rule",
                    title = "Understand Used BH-Plate Resale Rule (CMVR Rule 51B)",
                    detail = "Selling to a non-BH buyer requires converting BH mark to regular KA series + paying balance tax",
                    ready = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(60000)
    val kaUpfrontLifetimeTaxInr = (exShowroomInr * slab.kaLifetimeTaxPct).roundToInt()

    val invoiceExclGstInr = (exShowroomInr / slab.gstDivisor).roundToInt()
    val effectiveBhMultiplier = if (isDieselEngine && slab != BhPriceAndFuelSlab.ELECTRIC_EV_KA_2026) {
        slab.bhBaseTwoYrCycleMultiplier + (0.02 * (2.0 / 15.0))
    } else {
        slab.bhBaseTwoYrCycleMultiplier
    }
    val bhTwoYearInstallmentInr = (invoiceExclGstInr * effectiveBhMultiplier).roundToInt()
    val upfrontCashSavedInr = (kaUpfrontLifetimeTaxInr - bhTwoYearInstallmentInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                    Text(
                        text = "KA Lifetime Tax vs. BH-Series Audit",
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
                text = "$vehicleTitle • Upfront cash-flow delta, Form 60 eligibility & resale rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Ex-Showroom Price Incl. GST (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BhPriceAndFuelSlab.entries.forEach { option ->
                    FilterChip(
                        selected = slab == option,
                        onClick = { slab = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Diesel Engine (+2% BH Surcharge)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Diesel vehicles attract +2% over standard BH slab (EVs receive -2% discount)", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = isDieselEngine,
                    onCheckedChange = { isDieselEngine = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Eligible for BH-Series (Govt / PSU / 4+ State Private Firm)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires Form 60 certificate from employer HR/authorized signatory", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = eligibleForBhForm60,
                    onCheckedChange = { eligibleForBhForm60 = it },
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
                    TaxAuditMetricRow("Est. Karnataka 15-Yr Lifetime Tax + Cess", "₹${inrFormat.format(kaUpfrontLifetimeTaxInr)}", Color.White)
                    TaxAuditMetricRow("BH-Series 2-Year Tax Installment (Excl. GST)", "₹${inrFormat.format(bhTwoYearInstallmentInr)} / 2 yrs", Color(0xFF90CAF9))
                    TaxAuditMetricRow(
                        label = "Day-1 Upfront Cash Outflow Saved",
                        value = if (eligibleForBhForm60) "+₹${inrFormat.format(upfrontCashSavedInr)}" else "Ineligible (KA Series Only)",
                        valueColor = if (eligibleForBhForm60) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Note: BH tax is renewed every 2 years online on Vahan (and shifts to annual payment after year 14). Confirm exact KA RTO cess on Vahan.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openVahanBhTaxPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pay / Check BH-Series Tax on Parivahan Vahan", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun TaxAuditMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openVahanBhTaxPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}
