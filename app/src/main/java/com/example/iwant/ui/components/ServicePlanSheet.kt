package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicePlanAndWarrantySheet(
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT (KA-01)",
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var includeExtendedWarranty by remember { mutableStateOf(true) }
    var includePrepaidAmc by remember { mutableStateOf(false) }
    var annualKm by remember { mutableIntStateOf(12000) }

    val extendedWarrantyInr = if (includeExtendedWarranty) 14500 else 0
    val fiveYearPayAsYouGoServiceInr = if (annualKm <= 10000) 28500 else 36000
    val prepaidAmcPackInr = 29500

    val projectedFiveYearSpendInr = extendedWarrantyInr +
        if (includePrepaidAmc) prepaidAmcPackInr else fiveYearPayAsYouGoServiceInr

    val amcSavingsInr = if (includePrepaidAmc) {
        (fiveYearPayAsYouGoServiceInr - prepaidAmcPackInr).coerceAtLeast(0)
    } else {
        0
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = Gold)
                Text(
                    text = "5-Year Warranty & Service Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Compare showroom AMC packs vs. pay-per-service intervals:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(8000, 12000, 18000).forEach { km ->
                    FilterChip(
                        selected = annualKm == km,
                        onClick = { annualKm = km },
                        label = { Text("${km / 1000}k km/yr") },
                    )
                }
            }

            ServiceToggleRow(
                title = "5-Year / 1,00,000 km Extended Warranty (₹14,500)",
                subtitle = "Covers AMT actuator, ECU, AC compressor & sensors beyond 2-yr standard cover",
                checked = includeExtendedWarranty,
                onCheckedChange = { includeExtendedWarranty = it },
            )

            ServiceToggleRow(
                title = "Pre-Paid Maintenance Pack / AMC (₹29,500)",
                subtitle = "Locks oil, filters & periodic labour prices against 5-yr inflation",
                checked = includePrepaidAmc,
                onCheckedChange = { includePrepaidAmc = it },
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ServiceSummaryRow("Est. 5-Yr Pay-As-You-Go Service", "₹${inrFormat.format(fiveYearPayAsYouGoServiceInr)}", Color.LightGray)
                    ServiceSummaryRow(
                        label = "Selected Plan Total (5 Years)",
                        value = "₹${inrFormat.format(projectedFiveYearSpendInr)}",
                        valueColor = Gold,
                    )
                    if (amcSavingsInr > 0) {
                        Text(
                            text = "AMC Inflation Shield: Saves ~₹${inrFormat.format(amcSavingsInr)} + locks spare part rates.",
                            color = Color(0xFF66BB6A),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else {
                        Text(
                            text = "Tip: First 3 labour-free services occur at 1k, 5k & 10k km — keep OEM bills in your Garage Vault.",
                            color = Color(0xFF90CAF9),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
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
                Text("Save to Ownership Vault", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ServiceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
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
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
        )
    }
}

@Composable
private fun ServiceSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
