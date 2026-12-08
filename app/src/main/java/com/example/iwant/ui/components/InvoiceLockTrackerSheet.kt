package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceLockTrackerBottomSheet(
    passCode: String = "IWANT-QUOTE_2-BLR26",
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT",
    dealershipName: String = "Pratham Motors (Koramangala • KA-01)",
    lockedOnRoadInr: Int = 980000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var invoiceNumberInput by remember { mutableStateOf("TAX/BLR/26-27/0418") }
    var vinMatchesPass by remember { mutableStateOf(true) }
    var priceHikeProtected by remember { mutableStateOf(true) }
    var invoiceIssued by remember { mutableStateOf(false) }

    val protectedAmountInr = if (priceHikeProtected) 12500 else 0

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
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Gold)
                Text(
                    text = "Tax Invoice Lock & Price Shield",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$passCode • $vehicleTitle at $dealershipName",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = invoiceNumberInput,
                onValueChange = { invoiceNumberInput = it.uppercase() },
                label = { Text("Proforma / Tax Invoice Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            InvoiceGuardRow(
                title = "Chassis & Engine No. Match Locked VIN",
                subtitle = "Prevents dealer swapping to a different stockyard unit on billing",
                checked = vinMatchesPass,
                onCheckedChange = { vinMatchesPass = it },
            )

            InvoiceGuardRow(
                title = "Ex-Showroom Price Hike Freeze Active",
                subtitle = "Protects locked ₹${inrFormat.format(lockedOnRoadInr)} figure against revisions",
                checked = priceHikeProtected,
                onCheckedChange = { priceHikeProtected = it },
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InvoiceMetricRow("Locked On-Road Benchmark", "₹${inrFormat.format(lockedOnRoadInr)}", Gold)
                    InvoiceMetricRow("Estimated Price-Hike Shield", "₹${inrFormat.format(protectedAmountInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (invoiceIssued) {
                            "Invoice $invoiceNumberInput verified and locked in your enquiry record."
                        } else {
                            "Verify GSTIN, HSN code, and discount lines before releasing full balance."
                        },
                        color = if (invoiceIssued) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Button(
                onClick = { invoiceIssued = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (invoiceIssued) Color(0xFF2E7D32) else Gold,
                    contentColor = if (invoiceIssued) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (invoiceIssued) "Tax Invoice Verified ✓" else "Confirm Invoice & Lock Price",
                    fontWeight = FontWeight.Bold,
                )
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262626), contentColor = Color.White),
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
private fun InvoiceGuardRow(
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
private fun InvoiceMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
