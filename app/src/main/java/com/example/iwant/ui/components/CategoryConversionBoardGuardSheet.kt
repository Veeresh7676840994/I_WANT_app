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
import androidx.compose.material.icons.rounded.Commute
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

private enum class GuardBoardConversionDirection(
    val label: String,
    val directionGuidance: String,
) {
    WHITE_TO_YELLOW_COMMERCIAL(
        label = "Private White-Board → Commercial Yellow-Board (Non-Transport to Transport)",
        directionGuidance = "Apply for Alteration/Conversion of Vehicle Class on Parivahan Vahan, clear BTP challans, obtain Commercial Fitness (Form 38) + Contract Carriage Permit, fit Yellow HSRP & upgrade to Commercial Insurance.",
    ),
    YELLOW_TO_WHITE_PRIVATE(
        label = "Commercial Yellow-Board → Private White-Board (Transport to Non-Transport)",
        directionGuidance = "Surrender the commercial permit & clearance certificate at your KA-01–KA-53 RTO, pay applicable Karnataka private life-tax differential on Vahan, fit White HSRP & endorse private motor insurance.",
    ),
}

private enum class GuardConversionVehicleSegment(
    val label: String,
    val rtoConversionAndFitnessBenchmarkInr: Int,
    val segmentRequirementsNote: String,
) {
    TWO_WHEELER_DELIVERY_TAXI(
        label = "Two-Wheeler (Commercial / Delivery)",
        rtoConversionAndFitnessBenchmarkInr = 1650,
        segmentRequirementsNote = "Requires Commercial HSRP (Yellow plate / Green-Yellow for EV), valid Commercial Insurance & active PUCC before commercial deployment.",
    ),
    FOUR_WHEELER_CAB_LMV(
        label = "Car / SUV (City Cab / Tourist LMV)",
        rtoConversionAndFitnessBenchmarkInr = 4800,
        segmentRequirementsNote = "Requires Fitness Certificate (Form 38), Contract Carriage / Tourist Permit, AIS-140 Vehicle Location Tracking Device (VLTD) with panic button & speed limiter.",
    ),
}

private data class GuardBoardConversionCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryConversionBoardGuardBottomSheet(
    vehicleTitle: String = "White ↔ Yellow Board Conversion Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var conversionDirection by remember { mutableStateOf(GuardBoardConversionDirection.WHITE_TO_YELLOW_COMMERCIAL) }
    var vehicleSegment by remember { mutableStateOf(GuardConversionVehicleSegment.FOUR_WHEELER_CAB_LMV) }
    var commercialInsuranceAndHsrpReady by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardBoardConversionCheckItem(
                    id = "conv_vahan_rc_puc_challan",
                    title = "Submit Class Conversion on Vahan With Original RC, Active PUCC & Zero Challans",
                    detail = "Attach financier NOC if hypothecated and clear any pending BTP e-challans first",
                    ready = true,
                ),
                GuardBoardConversionCheckItem(
                    id = "conv_fitness_permit_vltd",
                    title = "Complete RTO Fitness Inspection (Form 38), Permit / Surrender & AIS-140 VLTD Check",
                    detail = "Commercial LMVs require valid Fitness, Permit & VLTD; Yellow-to-White requires Permit Surrender Cert.",
                    ready = true,
                ),
                GuardBoardConversionCheckItem(
                    id = "conv_hsrp_plate_insurance_sync",
                    title = "Fit Matching HSRP Color Plate & Endorse Commercial / Private Motor Insurance",
                    detail = "Operating commercially under a private policy voids Own-Damage & Third-Party claim protection",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedRtoOutlayInr = vehicleSegment.rtoConversionAndFitnessBenchmarkInr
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
                    Icon(Icons.Rounded.Commute, contentDescription = null, tint = Color(0xFFFFB74D))
                    Text(
                        text = "White ↔ Yellow Board Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (conversionDirection == GuardBoardConversionDirection.WHITE_TO_YELLOW_COMMERCIAL) {
                        "TRANSPORT"
                    } else {
                        "PRIVATE"
                    },
                    color = if (conversionDirection == GuardBoardConversionDirection.WHITE_TO_YELLOW_COMMERCIAL) {
                        Color(0xFFFFB74D)
                    } else {
                        Color(0xFF66BB6A)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 41/66 class conversion, Fitness/Permit, HSRP & insurance sync:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardBoardConversionDirection.entries.forEach { direction ->
                    FilterChip(
                        selected = conversionDirection == direction,
                        onClick = { conversionDirection = direction },
                        label = { Text(direction.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuardConversionVehicleSegment.entries.forEach { segment ->
                    FilterChip(
                        selected = vehicleSegment == segment,
                        onClick = { vehicleSegment = segment },
                        label = { Text(segment.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Matching HSRP Plate & Commercial/Private Policy Endorsed", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents Sec 66 / Sec 192A permit penalties & insurer policy repudiation", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = commercialInsuranceAndHsrpReady,
                    onCheckedChange = { commercialInsuranceAndHsrpReady = it },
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
                    ConversionMetricRow(
                        label = "Est. RTO Conversion + Fitness / Smart Card Benchmark",
                        value = "~₹${inrFormat.format(estimatedRtoOutlayInr)} (+Applicable KA Tax/Permit)",
                        valueColor = Gold,
                    )
                    ConversionMetricRow(
                        label = "Compliance & Policy Gate",
                        value = if (commercialInsuranceAndHsrpReady && readyCount == checklist.size) {
                            "Ready for Deployment ($readyCount/${checklist.size} checks)"
                        } else {
                            "Sync HSRP & Policy ($readyCount/${checklist.size} checks ready)"
                        },
                        valueColor = if (commercialInsuranceAndHsrpReady && readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${conversionDirection.directionGuidance} ${vehicleSegment.segmentRequirementsNote}",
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
                    onClick = { openParivahanConversionPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan Services", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareConversionChecklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = conversionDirection.label,
                            benchmarkFeeFormatted = inrFormat.format(estimatedRtoOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Conversion Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun ConversionMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanConversionPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareConversionChecklist(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    benchmarkFeeFormatted: String,
) {
    val summary = """
        I WANT — Vehicle Category Conversion (White ↔ Yellow Board)
        Vehicle: $vehicleTitle | Direction: $directionLabel
        Est. RTO Conversion + Fitness Benchmark: ~₹$benchmarkFeeFormatted (+Applicable KA Tax/Permit)
        Checklist: Vahan class conversion, Fitness/Permit or Permit Surrender, matching HSRP plate & Commercial/Private insurance sync.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Conversion Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
