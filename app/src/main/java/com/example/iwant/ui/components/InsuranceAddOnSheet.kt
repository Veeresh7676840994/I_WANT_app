package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceAddOnCustomizerSheet(
    exShowroomInr: Int,
    dealerQuotedNetInsuranceInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val standardIdv = (exShowroomInr * 0.95).roundToInt()
    var zeroDep by remember { mutableStateOf(true) }
    var engineProtect by remember { mutableStateOf(true) }
    var returnToInvoice by remember { mutableStateOf(true) }
    var consumables by remember { mutableStateOf(false) }
    var roadsideAssist by remember { mutableStateOf(true) }

    val baseComprehensive = (exShowroomInr * 0.024).roundToInt()
    val addOnTotal = (if (zeroDep) (exShowroomInr * 0.0045).roundToInt() else 0) +
        (if (engineProtect) (exShowroomInr * 0.0022).roundToInt() else 0) +
        (if (returnToInvoice) (exShowroomInr * 0.0030).roundToInt() else 0) +
        (if (consumables) (exShowroomInr * 0.0012).roundToInt() else 0) +
        (if (roadsideAssist) 750 else 0)

    val fairBenchmarkPremium = baseComprehensive + addOnTotal
    val potentialSavings = (dealerQuotedNetInsuranceInr - fairBenchmarkPremium).coerceAtLeast(0)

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Gold)
                Text(
                    text = "Insurance IDV & Add-On Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Standard 1st-Year IDV (95% Ex-Showroom): ₹${inrFormat.format(standardIdv)}",
                color = Color(0xFF90CAF9),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )

            AddOnToggleRow("Zero Depreciation (Bumper-to-Bumper)", zeroDep) { zeroDep = it }
            AddOnToggleRow("Engine & Gearbox Protect (Monsoon Floods)", engineProtect) { engineProtect = it }
            AddOnToggleRow("Return to Invoice (Full On-Road Payout)", returnToInvoice) { returnToInvoice = it }
            AddOnToggleRow("Consumables Cover (Oil, Nuts, Coolants)", consumables) { consumables = it }
            AddOnToggleRow("24x7 Roadside Assistance (RSA)", roadsideAssist) { roadsideAssist = it }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Fair Market Benchmark", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Text("₹${inrFormat.format(fairBenchmarkPremium)}", color = Gold, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Dealer Quoted Insurance", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Text("₹${inrFormat.format(dealerQuotedNetInsuranceInr)}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = if (potentialSavings > 1500) {
                            "Negotiation Tip: Ask the dealer to match ₹${inrFormat.format(fairBenchmarkPremium)} (save ₹${inrFormat.format(potentialSavings)}) with all selected add-ons included."
                        } else {
                            "Dealer insurance quote is competitive for your selected add-ons."
                        },
                        color = if (potentialSavings > 1500) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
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
                Text("Apply to Quote Comparison", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AddOnToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
        )
    }
}
