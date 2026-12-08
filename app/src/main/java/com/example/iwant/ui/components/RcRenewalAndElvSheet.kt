package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventRepeat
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

private enum class RenewalVehicleCategory(
    val label: String,
    val centralRenewalFeeInr: Int,
    val atsFitnessFeeInr: Int,
    val kaGreenTaxInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER_15_PLUS(
        label = "Private Bike / Scooter (15+ Yrs)",
        centralRenewalFeeInr = 1000,
        atsFitnessFeeInr = 500,
        kaGreenTaxInr = 250,
        monthlyLatePenaltyInr = 300,
    ),
    PRIVATE_CAR_15_PLUS(
        label = "Private Car / SUV (15+ Yrs)",
        centralRenewalFeeInr = 5000,
        atsFitnessFeeInr = 1000,
        kaGreenTaxInr = 500,
        monthlyLatePenaltyInr = 500,
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RcRenewalAndElvBottomSheet(
    vehicleTitle: String = "15+ Year Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(RenewalVehicleCategory.PRIVATE_CAR_15_PLUS) }
    var monthsOverdue by remember { mutableIntStateOf(0) }
    var pucAndInsuranceValid by remember { mutableStateOf(true) }
    var zeroPendingChallansOrLien by remember { mutableStateOf(true) }

    val smartCardFeeInr = 200
    val accruedLateFeeInr = monthsOverdue * category.monthlyLatePenaltyInr
    val totalRenewalOutlayInr = category.centralRenewalFeeInr +
        category.atsFitnessFeeInr +
        category.kaGreenTaxInr +
        smartCardFeeInr +
        accruedLateFeeInr

    val daysOverdueApprox = monthsOverdue * 30
    val daysLeftBeforeElvLock = (180 - daysOverdueApprox).coerceAtLeast(0)
    val isReadyToFileForm25 = pucAndInsuranceValid && zeroPendingChallansOrLien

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
                Icon(Icons.Rounded.EventRepeat, contentDescription = null, tint = Gold)
                Text(
                    text = "15-Yr RC Renewal & 180-Day ELV Clock",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Form 25 renewal (valid 5 yrs), KA Green Tax & Vahan ELV lock check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RenewalVehicleCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 2, 5, 7).forEach { overdue ->
                    FilterChip(
                        selected = monthsOverdue == overdue,
                        onClick = { monthsOverdue = overdue },
                        label = {
                            Text(
                                text = if (overdue == 0) "On Time (≤60d Prior)" else "$overdue Mos Late",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Motor Insurance & Valid PUC Certificate", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Mandatory prerequisites before ATS / RTO physical fitness inspection", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = pucAndInsuranceValid,
                    onCheckedChange = { pucAndInsuranceValid = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Zero Pending e-Challans & Hypothecation Cleared", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Active loan lien or unpaid BTP challans block Form 25 on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroPendingChallansOrLien,
                    onCheckedChange = { zeroPendingChallansOrLien = it },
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
                    RenewalFeeRow("Central Form 25 + ATS Test + Smart Card", "₹${inrFormat.format(category.centralRenewalFeeInr + category.atsFitnessFeeInr + smartCardFeeInr)}", Color.White)
                    RenewalFeeRow("Karnataka 5-Year Green Tax", "₹${inrFormat.format(category.kaGreenTaxInr)}", Color(0xFF90CAF9))
                    if (accruedLateFeeInr > 0) {
                        RenewalFeeRow("Accrued Late Fee (₹${category.monthlyLatePenaltyInr}/mo)", "+₹${inrFormat.format(accruedLateFeeInr)}", Color(0xFFFFB74D))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    RenewalFeeRow("Total Official 5-Yr RC Renewal Fee", "₹${inrFormat.format(totalRenewalOutlayInr)}", Gold)
                    Text(
                        text = when {
                            daysOverdueApprox >= 180 -> "CRITICAL: ≥180 days lapsed/unfit triggers automatic End-of-Life (ELV) flag on Vahan!"
                            !isReadyToFileForm25 -> "Action Needed: Clear challans/hypothecation and renew PUC/insurance before booking ATS slot."
                            monthsOverdue > 0 -> "Warning: $daysLeftBeforeElvLock days left before 180-day Vahan ELV lock; file Form 25 immediately."
                            else -> "Ready: Apply on Parivahan up to 60 days before expiry; take original RC & pencil chassis imprint."
                        },
                        color = if (daysOverdueApprox >= 180 || !isReadyToFileForm25 || monthsOverdue > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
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
private fun RenewalFeeRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
