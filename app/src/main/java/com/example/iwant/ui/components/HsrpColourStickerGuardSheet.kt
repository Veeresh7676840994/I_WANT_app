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

private enum class GuardHsrpVehicleFitmentClass(
    val label: String,
    val benchmarkFeeRangeInr: String,
    val fitmentGuidance: String,
) {
    TWO_WHEELER_HSRP_ONLY(
        label = "Two-Wheeler (Front + Rear HSRP Plates • No Windscreen Sticker)",
        benchmarkFeeRangeInr = "₹400 – ₹550",
        fitmentGuidance = "Two-wheelers require front and rear HSRP plates riveted with non-removable snap-locks and unique laser-etched PINs uploaded to Vahan by the authorized dealer/OEM vendor.",
    ),
    FOUR_WHEELER_HSRP_PLUS_STICKER(
        label = "Private Car / SUV (Front + Rear HSRP + 3rd Windscreen Fuel Sticker)",
        benchmarkFeeRangeInr = "₹650 – ₹1,100",
        fitmentGuidance = "Four-wheelers require front & rear snap-locked HSRP plates PLUS the self-destructive colour-coded 3rd registration sticker affixed inside the top-left front windscreen.",
    ),
}

private enum class GuardThirdStickerFuelColour(
    val label: String,
    val stickerSpecNote: String,
) {
    PETROL_CNG_HYBRID_BLUE(
        label = "Petrol / CNG / Hybrid → Light Blue Sticker (+ Green Strip if BS-VI)",
        stickerSpecNote = "Light Blue background displays registering authority, VRN, front/rear laser-etched HSRP PINs & registration date; BS-VI vehicles carry a 1 cm green strip at the top.",
    ),
    DIESEL_ORANGE(
        label = "Diesel → Orange Sticker (+ Green Strip if BS-VI)",
        stickerSpecNote = "Orange background identifies diesel fuel class under CMVR Rule 50; damaged or peeled stickers must be re-ordered via SIAM HSRP portal—never use unapproved prints.",
    ),
    ELECTRIC_BEV_GREEN(
        label = "Pure Electric (BEV) → Green Plate & Green 3rd Sticker",
        stickerSpecNote = "Pure battery electric private vehicles carry green background plates with white lettering and a green windscreen sticker.",
    ),
}

private data class GuardHsrpCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HsrpColourStickerGuardBottomSheet(
    vehicleTitle: String = "HSRP & Colour Sticker Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var fitmentClass by remember { mutableStateOf(GuardHsrpVehicleFitmentClass.FOUR_WHEELER_HSRP_PLUS_STICKER) }
    var fuelSticker by remember { mutableStateOf(GuardThirdStickerFuelColour.PETROL_CNG_HYBRID_BLUE) }
    var vahanLaserPinSynced by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardHsrpCheckItem(
                    id = "hsrp_siam_authorized_portal",
                    title = "Book Strictly via SIAM-Authorized HSRP Portal (Never Roadside Plate Makers)",
                    detail = "Roadside 'HSRP-lookalike' plates lack Vahan laser-PIN records & fail RTO/police checks",
                    ready = true,
                ),
                GuardHsrpCheckItem(
                    id = "hsrp_snap_locks_and_ind_hologram",
                    title = "Verify Non-Removable Snap-Locks, Chromium Ashoka Chakra & 'IND' Marking",
                    detail = "Plates bolted with ordinary screws or fancy fonts violate CMVR Rule 50/51",
                    ready = true,
                ),
                GuardHsrpCheckItem(
                    id = "hsrp_third_sticker_and_vahan_upload",
                    title = "Affix Colour-Coded 3rd Windscreen Sticker (LMV) & Confirm Vahan Laser-PIN Upload",
                    detail = "Vahan PIN upload unlocks online Form 25, Form 28, Form 29/30 & Form 35 RTO services",
                    ready = false,
                ),
            ),
        )
    }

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
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "HSRP & Colour Sticker Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (vahanLaserPinSynced) "PIN SYNCED" else "SYNC PIN",
                    color = if (vahanLaserPinSynced) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 50/51 HSRP snap-locks, 3rd fuel sticker & Vahan laser-PIN audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardHsrpVehicleFitmentClass.entries.forEach { option ->
                    FilterChip(
                        selected = fitmentClass == option,
                        onClick = { fitmentClass = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (fitmentClass == GuardHsrpVehicleFitmentClass.FOUR_WHEELER_HSRP_PLUS_STICKER) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GuardThirdStickerFuelColour.entries.forEach { sticker ->
                        FilterChip(
                            selected = fuelSticker == sticker,
                            onClick = { fuelSticker = sticker },
                            label = { Text(sticker.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Front & Rear 10-Digit Laser PINs Uploaded to Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents KA RTO holds on RC renewal, transfer, NOC & hypothecation removal", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanLaserPinSynced,
                    onCheckedChange = { vahanLaserPinSynced = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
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
                        label = "Authorized SIAM HSRP Fitment Benchmark",
                        value = "${fitmentClass.benchmarkFeeRangeInr} (Incl. Snap-Locks & GST)",
                        valueColor = Gold,
                    )
                    HsrpMetricRow(
                        label = "Vahan Laser-PIN & Compliance Gate",
                        value = "${if (vahanLaserPinSynced) "Vahan Synced" else "Pending Dealer Upload"} • $readyCount/${checklist.size} checks ready",
                        valueColor = if (vahanLaserPinSynced && readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (fitmentClass == GuardHsrpVehicleFitmentClass.FOUR_WHEELER_HSRP_PLUS_STICKER) {
                            "${fitmentClass.fitmentGuidance} ${fuelSticker.stickerSpecNote}"
                        } else {
                            fitmentClass.fitmentGuidance
                        },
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
                    onClick = { openSiamHsrpPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SIAM HSRP Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareHsrpChecklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            fitmentLabel = fitmentClass.label,
                            vahanSynced = vahanLaserPinSynced,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share HSRP Audit", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

private fun openSiamHsrpPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.siam.in/hrspsubmit.aspx"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open SIAM HSRP portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareHsrpChecklist(
    context: Context,
    vehicleTitle: String,
    fitmentLabel: String,
    vahanSynced: Boolean,
) {
    val summary = """
        I WANT — HSRP & Colour-Coded 3rd Sticker Audit (CMVR Rule 50/51)
        Vehicle: $vehicleTitle | Fitment: $fitmentLabel | Vahan Laser-PIN Synced: ${if (vahanSynced) "Yes" else "Pending"}
        Checklist: Fit via SIAM-authorized HSRP portal with snap-locks, affix colour-coded 3rd fuel sticker (LMV) & verify Vahan PIN upload.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share HSRP Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
