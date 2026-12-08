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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Share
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

private enum class HsrpFuelStickerType(
    val label: String,
    val stickerColorLabel: String,
    val twoWheelerEstInr: Int,
    val carEstInr: Int,
    val stickerGuidance: String,
) {
    PETROL_OR_CNG(
        label = "Petrol / CNG Vehicle",
        stickerColorLabel = "Light Blue Windshield Sticker",
        twoWheelerEstInr = 450,
        carEstInr = 1150,
        stickerGuidance = "Requires HSRP plates + light blue third registration sticker (with CNG/LPG marking where applicable) synced to Vahan.",
    ),
    DIESEL(
        label = "Diesel Vehicle",
        stickerColorLabel = "Orange Windshield Sticker",
        twoWheelerEstInr = 450,
        carEstInr = 1200,
        stickerGuidance = "Requires HSRP plates + orange third registration sticker with clear laser-etched PIN, hologram & snap-lock fasteners.",
    ),
    ELECTRIC_EV(
        label = "Electric Vehicle (EV)",
        stickerColorLabel = "Green Windshield Sticker",
        twoWheelerEstInr = 450,
        carEstInr = 1150,
        stickerGuidance = "Requires HSRP plates + green third registration sticker so EV classification & registration details remain legible on Vahan.",
    ),
}

private enum class HsrpVehicleBody(
    val label: String,
) {
    TWO_WHEELER("Two-Wheeler"),
    CAR_SUV("Car / SUV"),
}

private data class HsrpStickerCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HsrpStickerComplianceBottomSheet(
    vehicleTitle: String = "HSRP & Color-Coded Sticker Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var fuelStickerType by remember { mutableStateOf(HsrpFuelStickerType.PETROL_OR_CNG) }
    var vehicleBody by remember { mutableStateOf(HsrpVehicleBody.CAR_SUV) }
    var frontAndRearPlatesIntact by remember { mutableStateOf(true) }
    var thirdStickerAffixed by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                HsrpStickerCheckItem(
                    id = "hsrp_laser_pin_lock",
                    title = "Verify IND Hot-Stamped Mark, Laser PIN & Snap-Lock Fitment",
                    detail = "Non-reusable snap locks prevent unauthorized plate swap or loose rattling",
                    ready = true,
                ),
                HsrpStickerCheckItem(
                    id = "hsrp_sticker_color_match",
                    title = "Confirm Third Windshield Sticker Color Matches Fuel Type & VRN",
                    detail = "Light blue (Petrol/CNG), orange (Diesel), or green (EV) with legible registration number",
                    ready = true,
                ),
                HsrpStickerCheckItem(
                    id = "hsrp_vahan_receipt",
                    title = "Save HSRP Fitment Receipt & Verify Vahan / mParivahan Record",
                    detail = "Keeps compliance proof handy during traffic checks, service visits & RTO filings",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedFitmentInr = if (vehicleBody == HsrpVehicleBody.TWO_WHEELER) {
        fuelStickerType.twoWheelerEstInr
    } else {
        fuelStickerType.carEstInr
    }
    val hasGap = !frontAndRearPlatesIntact || !thirdStickerAffixed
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
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = Gold)
                    Text(
                        text = "HSRP & Fuel Sticker Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (hasGap) "CHECK GAP" else "$readyCount / ${checklist.size} Ready",
                    color = if (hasGap) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • HSRP plates, color-coded windshield sticker & fitment readiness:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HsrpVehicleBody.entries.forEach { body ->
                    FilterChip(
                        selected = vehicleBody == body,
                        onClick = { vehicleBody = body },
                        label = { Text(body.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpFuelStickerType.entries.forEach { type ->
                    FilterChip(
                        selected = fuelStickerType == type,
                        onClick = { fuelStickerType = type },
                        label = { Text("${type.label} (${type.stickerColorLabel})", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("HSRP Plates Intact & Snap-Locked", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Front & rear plates legible with intact security marks and snap locks", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = frontAndRearPlatesIntact,
                    onCheckedChange = { frontAndRearPlatesIntact = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Color-Coded Windshield Sticker Affixed", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Matches ${fuelStickerType.stickerColorLabel} without peeling or windshield tint obstruction", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = thirdStickerAffixed,
                    onCheckedChange = { thirdStickerAffixed = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 160.dp),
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
                    HsrpMetricRow(
                        label = "Required Sticker & Fitment Benchmark",
                        value = "${fuelStickerType.stickerColorLabel} • ~₹${inrFormat.format(estimatedFitmentInr)}",
                        valueColor = Gold,
                    )
                    HsrpMetricRow(
                        label = "Plate & Sticker Compliance Status",
                        value = if (hasGap) "Action Needed — Replace Missing/Damaged Item" else "HSRP & Sticker Aligned",
                        valueColor = if (hasGap) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = fuelStickerType.stickerGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openHsrpBookingPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Book HSRP / Sticker", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareHsrpSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            bodyLabel = vehicleBody.label,
                            stickerLabel = fuelStickerType.stickerColorLabel,
                            estimatedFeeFormatted = inrFormat.format(estimatedFitmentInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share HSRP Check", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun HsrpMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openHsrpBookingPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bookmyhsrp.com/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open HSRP portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareHsrpSummary(
    context: Context,
    vehicleTitle: String,
    bodyLabel: String,
    stickerLabel: String,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — HSRP & Color-Coded Sticker Guard
        Vehicle: $vehicleTitle ($bodyLabel) | Required Sticker: $stickerLabel
        Indicative Fitment Benchmark: ~₹$estimatedFeeFormatted
        Checklist: Verify laser PIN, snap-lock fitment, windshield sticker color & Vahan / mParivahan sync.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share HSRP Check via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
