package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class BusinessPurchaseProfile(
    val label: String,
    val annualDepreciationRate: Double,
    val gstItcEligible: Boolean,
    val complianceNote: String,
) {
    PROFESSION_OR_MSME_CAR(
        label = "White-Board Car / Bike for Business or Consulting (15% Dep.)",
        annualDepreciationRate = 0.15,
        gstItcEligible = false,
        complianceNote = "GST ITC blocked under Sec. 17(5) for ≤13-seater personal/exec cars; GST capitalizes into depreciation base.",
    ),
    COMMERCIAL_YELLOW_BOARD(
        label = "Yellow-Board Fleet / Passenger Transport / Logistics (40% Dep.)",
        annualDepreciationRate = 0.40,
        gstItcEligible = true,
        complianceNote = "Eligible for full GST ITC + 40% Section 32 commercial depreciation.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessTaxBenefitBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    onRoadInr: Int = 1250000,
    gstComponentInr: Int = 245000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var profile by remember { mutableStateOf(BusinessPurchaseProfile.PROFESSION_OR_MSME_CAR) }
    var taxBracketPercent by remember { mutableIntStateOf(30) }
    var businessUsagePercent by remember { mutableIntStateOf(80) }
    var boughtBeforeOctober3 by remember { mutableStateOf(true) }
    var annualLoanInterestAndRunningInr by remember { mutableIntStateOf(140000) }

    val effectiveTaxRate = (taxBracketPercent / 100.0) * 1.04
    val usageFactor = businessUsagePercent / 100.0

    val itcReclaimedInr = if (profile.gstItcEligible) gstComponentInr else 0
    val depreciableAssetCostInr = (onRoadInr - itcReclaimedInr).coerceAtLeast(50000)

    val year1DepRate = if (boughtBeforeOctober3) {
        profile.annualDepreciationRate
    } else {
        profile.annualDepreciationRate * 0.5
    }

    val year1DepreciationClaimInr = (depreciableAssetCostInr * year1DepRate * usageFactor).roundToInt()
    val year1OperatingAndInterestClaimInr = (annualLoanInterestAndRunningInr * usageFactor).roundToInt()
    val year1IncomeTaxSavedInr = ((year1DepreciationClaimInr + year1OperatingAndInterestClaimInr) * effectiveTaxRate).roundToInt()

    var remainingWdv = depreciableAssetCostInr.toDouble()
    var cumulativeFiveYrDep = 0.0
    repeat(5) { yrIndex ->
        val rate = if (yrIndex == 0) year1DepRate else profile.annualDepreciationRate
        val dep = remainingWdv * rate * usageFactor
        cumulativeFiveYrDep += dep
        remainingWdv -= (remainingWdv * rate)
    }
    val fiveYearTotalTaxShieldInr = (((cumulativeFiveYrDep + (year1OperatingAndInterestClaimInr * 5)) * effectiveTaxRate) + itcReclaimedInr).roundToInt()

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                Text(
                    text = "Business / MSME Tax & Sec. 32 Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Registering under Firm / Proprietorship / Pvt Ltd GSTIN:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BusinessPurchaseProfile.entries.forEach { option ->
                    FilterChip(
                        selected = profile == option,
                        onClick = { profile = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(22, 25, 30).forEach { bracket ->
                    FilterChip(
                        selected = taxBracketPercent == bracket,
                        onClick = { taxBracketPercent = bracket },
                        label = { Text(if (bracket == 22) "22% Corp" else "$bracket% Slab") },
                    )
                }
                listOf(60, 80, 100).forEach { usePct ->
                    FilterChip(
                        selected = businessUsagePercent == usePct,
                        onClick = { businessUsagePercent = usePct },
                        label = { Text("$usePct% Biz Use") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Put to Use Before Oct 4 (≥180 Days in FY)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Unlocks full Year-1 depreciation instead of 50% half-year cap", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = boughtBeforeOctober3,
                    onCheckedChange = { boughtBeforeOctober3 = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BusinessTaxRow("Year-1 Sec. 32 Depreciation Deduction", "₹${inrFormat.format(year1DepreciationClaimInr)}", Color.White)
                    BusinessTaxRow("Year-1 Income Tax Saved (Incl. Cess)", "₹${inrFormat.format(year1IncomeTaxSavedInr)}", Color(0xFF90CAF9))
                    BusinessTaxRow("GST Input Tax Credit (ITC)", if (itcReclaimedInr > 0) "₹${inrFormat.format(itcReclaimedInr)} Reclaimed" else "₹0 (Blocked u/s 17(5))", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    BusinessTaxRow(
                        label = "5-Year Cumulative Tax + ITC Shield",
                        value = "₹${inrFormat.format(fiveYearTotalTaxShieldInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    Text(
                        text = profile.complianceNote,
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                    )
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
private fun BusinessTaxRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
