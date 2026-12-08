package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
fun FourLayerInsuranceBottomSheet(
    vehicleTitle: String,
    exShowroomInr: Int,
    quotedInsuranceInr: Int,
    isTwoWheeler: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val section1ThirdPartyInr = if (isTwoWheeler) 3850 else 10850
    val section3OwnerPaInr = 750

    var includeSection2OccupantCover by remember { mutableStateOf(true) }
    var includeSection4OwnDamage by remember { mutableStateOf(true) }
    var includeZeroDepAddOn by remember { mutableStateOf(true) }

    val section2PremiumInr = if (includeSection2OccupantCover) {
        if (isTwoWheeler) 350 else 1200
    } else {
        0
    }

    val idvInr = (exShowroomInr * 0.95).roundToInt()
    val section4OdPremiumInr = if (includeSection4OwnDamage) {
        val baseOd = (idvInr * if (isTwoWheeler) 0.017 else 0.022).roundToInt()
        val zeroDep = if (includeZeroDepAddOn) (idvInr * 0.0045).roundToInt() else 0
        baseOd + zeroDep
    } else {
        0
    }

    val netBeforeGst = section1ThirdPartyInr + section2PremiumInr + section3OwnerPaInr + section4OdPremiumInr
    val fairTotalWithGstInr = (netBeforeGst * 1.18).roundToInt()
    val dealerMarkupGapInr = (quotedInsuranceInr - fairTotalWithGstInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Gold)
                Text(
                    text = "IRDAI 4-Layer Insurance Configurator",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Unbundled Sections (IRDAI Dec 2026 Framework):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            InsuranceLayerRow(
                title = "Section I: Third-Party Liability (Mandatory)",
                subtitle = "Statutory Motor Vehicles Act cover • ₹${inrFormat.format(section1ThirdPartyInr)}",
                checked = true,
                enabled = false,
                onCheckedChange = {},
            )

            InsuranceLayerRow(
                title = "Section III: Owner-Driver PA Cover (Mandatory)",
                subtitle = "₹15 Lakh personal accident cover • ₹${inrFormat.format(section3OwnerPaInr)}",
                checked = true,
                enabled = false,
                onCheckedChange = {},
            )

            InsuranceLayerRow(
                title = if (isTwoWheeler) "Section II: Pillion Rider Legal Liability (Optional)"
                else "Section II: Passenger / Occupant Liability (Optional)",
                subtitle = "Covers co-passengers/pillion • ₹${inrFormat.format(section2PremiumInr)}",
                checked = includeSection2OccupantCover,
                enabled = true,
                onCheckedChange = { includeSection2OccupantCover = it },
            )

            InsuranceLayerRow(
                title = "Section IV: Own-Damage (OD) Cover (Optional)",
                subtitle = "95% IDV (₹${inrFormat.format(idvInr)}) • ₹${inrFormat.format(section4OdPremiumInr)}",
                checked = includeSection4OwnDamage,
                enabled = true,
                onCheckedChange = { includeSection4OwnDamage = it },
            )

            if (includeSection4OwnDamage) {
                InsuranceLayerRow(
                    title = "Zero-Depreciation & Return-to-Invoice Add-On",
                    subtitle = "100% fiber/metal claim settlement without depreciation cut",
                    checked = includeZeroDepAddOn,
                    enabled = true,
                    onCheckedChange = { includeZeroDepAddOn = it },
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LayerSummaryRow("Fair 4-Layer Total (Incl. 18% GST)", "₹${inrFormat.format(fairTotalWithGstInr)}", Gold)
                    LayerSummaryRow("Showroom Quoted Insurance", "₹${inrFormat.format(quotedInsuranceInr)}", Color.White)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    LayerSummaryRow(
                        label = "Negotiable Insurance Margin",
                        value = if (dealerMarkupGapInr > 0) "₹${inrFormat.format(dealerMarkupGapInr)} Potential Cut" else "Fairly Priced",
                        valueColor = if (dealerMarkupGapInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    Text(
                        text = "Tip: Insist on the signed Customer Option Form & CIS before policy issuance.",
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
private fun InsuranceLayerRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
        )
    }
}

@Composable
private fun LayerSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
