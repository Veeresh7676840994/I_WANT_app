package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BusinessCenter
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

private enum class LeaseVehicleCategory(
    val label: String,
    val leaseGstRate: Double,
    val monthlyPerquisiteInr: Int,
) {
    EV_ALL("Electric Vehicle (5% GST • ₹5k/mo Perk)", 0.05, 5000),
    SMALL_ICE("Compact Petrol ≤1.2L / Diesel ≤1.5L (18% GST • ₹5k/mo Perk)", 0.18, 5000),
    LARGE_SUV("SUV / Sedan >4m or >1.5L (40% GST • ₹7k/mo Perk)", 0.40, 7000),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CorporateCarLeaseBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    onRoadInr: Int = 1450000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(LeaseVehicleCategory.EV_ALL) }
    var taxSlabPercent by remember { mutableIntStateOf(30) }
    var tenureYears by remember { mutableIntStateOf(4) }
    var includeFuelAndMaintInFbp by remember { mutableStateOf(true) }
    var stayingWithEmployerFullTerm by remember { mutableStateOf(true) }

    val effectiveMarginalRate = (taxSlabPercent / 100.0) * 1.04
    val totalMonths = tenureYears * 12

    val baseMonthlyLeasePreGst = (onRoadInr * 0.82) / totalMonths * 1.16
    val monthlyLeaseWithGstInr = (baseMonthlyLeasePreGst * (1.0 + category.leaseGstRate)).roundToInt()
    val monthlyFuelMaintFbpInr = if (includeFuelAndMaintInFbp) 12500 else 0

    val annualPreTaxDeductionInr = (monthlyLeaseWithGstInr + monthlyFuelMaintFbpInr) * 12
    val annualTaxablePerquisiteInr = category.monthlyPerquisiteInr * 12
    val netAnnualTaxableReductionInr = (annualPreTaxDeductionInr - annualTaxablePerquisiteInr).coerceAtLeast(0)

    val annualIncomeTaxSavedInr = (netAnnualTaxableReductionInr * effectiveMarginalRate).roundToInt()
    val totalTenureTaxSavedInr = annualIncomeTaxSavedInr * tenureYears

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
                Icon(Icons.Rounded.BusinessCenter, contentDescription = null, tint = Gold)
                Text(
                    text = "Corporate Car Lease (2026 Tax Audit)",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Rule 15 Perquisite & CBIC Circular 266 GST check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LeaseVehicleCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 20, 30).forEach { slab ->
                    FilterChip(
                        selected = taxSlabPercent == slab,
                        onClick = { taxSlabPercent = slab },
                        label = { Text(if (slab == 0) "≤₹12L (0% Tax)" else "$slab% Slab") },
                    )
                }
                listOf(3, 4, 5).forEach { yrs ->
                    FilterChip(
                        selected = tenureYears == yrs,
                        onClick = { tenureYears = yrs },
                        label = { Text("$yrs Yrs") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bundle Fuel & Maintenance in Salary FBP", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Deducts ₹1.5L/yr running expenses pre-tax under Rule 15", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = includeFuelAndMaintInFbp,
                    onCheckedChange = { includeFuelAndMaintInFbp = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Plan to Stay at Current Employer for $tenureYears Years", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Early job switch triggers steep foreclosure / lease transfer fees", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = stayingWithEmployerFullTerm,
                    onCheckedChange = { stayingWithEmployerFullTerm = it },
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
                    LeaseMetricRow("Est. Monthly Lease (Incl. GST)", "₹${inrFormat.format(monthlyLeaseWithGstInr)} / mo", Color.White)
                    LeaseMetricRow("Annual Rule 15 Taxable Perquisite", "₹${inrFormat.format(annualTaxablePerquisiteInr)} / yr", Color(0xFF90CAF9))
                    LeaseMetricRow("Annual Income Tax Saved (Incl. Cess)", "₹${inrFormat.format(annualIncomeTaxSavedInr)} / yr", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    LeaseMetricRow(
                        label = "$tenureYears-Year Total Tax Savings",
                        value = "₹${inrFormat.format(totalTenureTaxSavedInr)}",
                        valueColor = if (totalTenureTaxSavedInr > 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    Text(
                        text = when {
                            taxSlabPercent == 0 -> "Zero tax benefit below ₹12L taxable income—direct bank loan wins."
                            !stayingWithEmployerFullTerm -> "Warning: Job change mid-lease erases tax savings via lessor exit penalties."
                            category == LeaseVehicleCategory.EV_ALL -> "Best fit: EVs retain 5% GST & ₹5,000/mo perk cap under 2026 rules."
                            else -> "Note: Remember 20%/yr reducing-balance valuation if buying out at lease end."
                        },
                        color = if (!stayingWithEmployerFullTerm || taxSlabPercent == 0) Color(0xFFFFB74D) else Color.Gray,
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
private fun LeaseMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
