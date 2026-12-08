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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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

private enum class HsrpFuelStickerSpec(
    val label: String,
    val stickerColorSpec: String,
) {
    PETROL_CNG_BS6("Petrol / CNG (BS-VI)", "Light Blue Background + 1 cm Green BS-VI Top Strip"),
    DIESEL_BS6("Diesel (BS-VI)", "Orange Background + 1 cm Green BS-VI Top Strip"),
    ELECTRIC_EV("Electric Vehicle (EV)", "Green Plate + Green Windshield Sticker"),
    HYBRID_FLEX("Strong Hybrid / Flex-Fuel", "Light Blue + Green Strip (Non-EV) / Green (PHEV)"),
}

private enum class HsrpOrderType(
    val label: String,
    val twoWheelerFeeInr: Int,
    val fourWheelerFeeInr: Int,
) {
    FULL_SET_WITH_STICKER("Full Front + Rear HSRP + 3rd Sticker", 420, 750),
    ONLY_REPLACEMENT_PLATE("Single Damaged Plate / 3rd Windshield Sticker Only", 240, 380),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HsrpComplianceBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var fuelSpec by remember { mutableStateOf(HsrpFuelStickerSpec.PETROL_CNG_BS6) }
    var orderType by remember { mutableStateOf(HsrpOrderType.FULL_SET_WITH_STICKER) }
    var isTwoWheeler by remember { mutableStateOf(false) }
    var snapLocksAndLaserCodeIntact by remember { mutableStateOf(true) }
    var vrnUpdatedInVahan by remember { mutableStateOf(true) }

    val officialFeeEstimateInr = if (isTwoWheeler) {
        orderType.twoWheelerFeeInr
    } else {
        orderType.fourWheelerFeeInr
    }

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
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Gold)
                Text(
                    text = "Karnataka HSRP & Fuel Sticker Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 50 laser-etched plate & 3rd windshield sticker check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isTwoWheeler,
                    onClick = { isTwoWheeler = false },
                    label = { Text("4-Wheeler (Plates + Sticker)") },
                )
                FilterChip(
                    selected = isTwoWheeler,
                    onClick = { isTwoWheeler = true },
                    label = { Text("2-Wheeler (Front + Rear)") },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpFuelStickerSpec.entries.forEach { spec ->
                    FilterChip(
                        selected = fuelSpec == spec,
                        onClick = { fuelSpec = spec },
                        label = { Text(spec.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpOrderType.entries.forEach { type ->
                    FilterChip(
                        selected = orderType == type,
                        onClick = { orderType = type },
                        label = { Text(type.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Non-Reusable Snap Locks & 10-Digit Laser ID Intact", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Plates fixed with regular screws or fancy fonts attract ₹5,000+ BTP fine", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = snapLocksAndLaserCodeIntact,
                    onCheckedChange = { snapLocksAndLaserCodeIntact = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chassis, Engine & Mobile Updated on Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required for OTP verification on authorized SIAM HSRP booking", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vrnUpdatedInVahan,
                    onCheckedChange = { vrnUpdatedInVahan = it },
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
                    HsrpMetricRow("Mandatory Windshield Sticker", if (isTwoWheeler) "Exempt on 2-Wheelers" else fuelSpec.stickerColorSpec, Color(0xFF90CAF9))
                    HsrpMetricRow("Authorized Vendor Fee Benchmark", "₹${inrFormat.format(officialFeeEstimateInr)} (Incl. Fitment & GST)", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (snapLocksAndLaserCodeIntact && vrnUpdatedInVahan) {
                            "Compliant: Always book strictly via SIAM (siam.in) to avoid cloned/non-Vahan plates."
                        } else {
                            "Action Required: Update Vahan mobile/chassis details and book authorized snap-lock HSRP."
                        },
                        color = if (snapLocksAndLaserCodeIntact && vrnUpdatedInVahan) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openAuthorizedSiamHsrpPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Book Only via Official SIAM HSRP Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun HsrpMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openAuthorizedSiamHsrpPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.siam.in/hrspsubmit.aspx"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open SIAM HSRP portal", Toast.LENGTH_SHORT).show()
    }
}
