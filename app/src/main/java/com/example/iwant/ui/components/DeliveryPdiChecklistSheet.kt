package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

data class PdiCheckItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val checked: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryPdiAndExchangeSheet(
    dealershipName: String,
    lockedOnRoadInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var hasExchangeVehicle by remember { mutableStateOf(false) }
    var estimatedTradeInInput by remember { mutableStateOf("45000") }
    val exchangeBonusInr = if (hasExchangeVehicle) 10000 else 0
    val tradeInValueInr = if (hasExchangeVehicle) (estimatedTradeInInput.toIntOrNull() ?: 0) else 0
    val netPayableInr = (lockedOnRoadInr - tradeInValueInr - exchangeBonusInr).coerceAtLeast(0)

    var checklist by remember {
        mutableStateOf(
            listOf(
                PdiCheckItem("vin", "Verify VIN / Chassis & Mfg Month", "Confirm exact manufacturing month & zero paint/panel scratches in daylight"),
                PdiCheckItem("odo", "Odometer Reading Under 50 km", "Ensure vehicle is brand-new factory stock, not a demo unit"),
                PdiCheckItem("docs", "Invoice, RTO Receipt & Zero-Dep Policy", "Match engine/chassis number on Form 20, insurance & tax receipt"),
                PdiCheckItem("plates", "HSRP Number Plates, FASTag & Toolkit", "Confirm spare key, owner manual, first-aid kit & locked accessories"),
            ),
        )
    }

    val completedCount = checklist.count { it.checked }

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
            Text(
                text = "Showroom Delivery & PDI • $dealershipName",
                color = Gold,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Exchange Old Bike / Car (+₹10,000 Bonus)", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = hasExchangeVehicle,
                            onCheckedChange = { hasExchangeVehicle = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                        )
                    }

                    if (hasExchangeVehicle) {
                        OutlinedTextField(
                            value = estimatedTradeInInput,
                            onValueChange = { estimatedTradeInInput = it.filter(Char::isDigit) },
                            label = { Text("Estimated Old Vehicle Value (₹)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Gold,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                            ),
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Showroom Payable", color = Color.LightGray, fontWeight = FontWeight.SemiBold)
                        Text("₹${inrFormat.format(netPayableInr)}", color = Gold, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Text(
                text = "Pre-Delivery Inspection Checklist ($completedCount/${checklist.size} Verified)",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (item.checked) Color(0xFF1B2E1E) else Color(0xFF1E1E1E),
                        border = BorderStroke(1.dp, if (item.checked) Color(0xFF66BB6A) else Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                checklist = checklist.map {
                                    if (it.id == item.id) it.copy(checked = !it.checked) else it
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (item.checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (item.checked) Color(0xFF66BB6A) else Color.Gray,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.subtitle, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                        }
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
                Text("Save Delivery Checklist", fontWeight = FontWeight.Bold)
            }
        }
    }
}
