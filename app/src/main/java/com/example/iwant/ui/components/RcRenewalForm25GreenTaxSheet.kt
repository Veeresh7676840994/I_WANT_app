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
import androidx.compose.material.icons.rounded.EventRepeat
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

private enum class GreenTaxVehicleClass(
    val label: String,
    val rule81RenewalFeeInr: Int,
    val smartCardFeeInr: Int,
    val kaGreenTaxInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter)",
        rule81RenewalFeeInr = 1000,
        smartCardFeeInr = 200,
        kaGreenTaxInr = 250,
        monthlyLatePenaltyInr = 300,
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV)",
        rule81RenewalFeeInr = 5000,
        smartCardFeeInr = 200,
        kaGreenTaxInr = 500,
        monthlyLatePenaltyInr = 500,
    ),
}

private enum class GreenTaxTimelineState(
    val label: String,
    val monthsOverdue: Int,
    val stateGuidance: String,
) {
    WITHIN_60_DAY_ADVANCE(
        label = "Within 60 Days Before Expiry (On-Time Window)",
        monthsOverdue = 0,
        stateGuidance = "Apply online on Parivahan Vahan up to 60 days before RC expiry (`Form 25`) to avoid monthly late-renewal penalties and book physical vehicle inspection at your registering KA RTO.",
    ),
    OVERDUE_UNDER_3_MONTHS(
        label = "Expired 1–3 Months Ago (Late Fee Active)",
        monthsOverdue = 2,
        stateGuidance = "Late penalty accrues per month of delay after RC expiry under CMVR Rule 81; clear pending BTP challans, renew insurance & PUCC, and submit Form 25 immediately.",
    ),
    OVERDUE_OVER_6_MONTHS(
        label = "Expired 6+ Months Ago (Compare RVSF Scrappage)",
        monthsOverdue = 7,
        stateGuidance = "High accumulated monthly late fees plus mechanical fitness work may exceed vehicle value; compare Form 25 renewal outlay against authorized RVSF scrappage + 25% KA tax rebate.",
    ),
}

private data class Form25GreenTaxCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RcRenewalForm25GreenTaxBottomSheet(
    vehicleTitle: String = "RC Renewal (Form 25) & Green Tax (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(GreenTaxVehicleClass.PRIVATE_CAR_LMV) }
    var timelineState by remember { mutableStateOf(GreenTaxTimelineState.WITHIN_60_DAY_ADVANCE) }
    var physicalInspectionPassed by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form25GreenTaxCheckItem(
                    id = "f25_form_rc_chassis",
                    title = "Form 25 Application, Original Smart Card RC & Chassis Pencil Print",
                    detail = "Ensure engine/chassis stamps are clean and legible for KA RTO inspector verification",
                    ready = true,
                ),
                Form25GreenTaxCheckItem(
                    id = "f25_ins_puc_challan",
                    title = "Active Motor Insurance, Valid Vahan PUCC & Zero Pending BTP Challans",
                    detail = "Vahan blocks Form 25 renewal & Green Tax payment if insurance, PUCC, or challans lapse",
                    ready = true,
                ),
                Form25GreenTaxCheckItem(
                    id = "f25_brakes_lights_hsrp",
                    title = "Verify Brakes, Headlamps/Indicators, Wipers, Tyres & HSRP Before Inspection",
                    detail = "Vehicles failing physical roadworthiness check at KA-01–KA-53 require re-inspection",
                    ready = false,
                ),
            ),
        )
    }

    val lateFeeInr = timelineState.monthsOverdue * vehicleClass.monthlyLatePenaltyInr
    val estimatedTotalOutlayInr = vehicleClass.rule81RenewalFeeInr +
        vehicleClass.smartCardFeeInr +
        vehicleClass.kaGreenTaxInr +
        lateFeeInr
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
                    Icon(Icons.Rounded.EventRepeat, contentDescription = null, tint = Gold)
                    Text(
                        text = "RC Renewal (Form 25) & Green Tax",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (timelineState.monthsOverdue == 0) "ON-TIME" else "+${timelineState.monthsOverdue}m LATE",
                    color = if (timelineState.monthsOverdue == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 15-year CMVR Rule 52 renewal, KA Green Tax & late-fee audit ($readyCount/${checklist.size}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GreenTaxVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GreenTaxTimelineState.entries.forEach { state ->
                    FilterChip(
                        selected = timelineState == state,
                        onClick = { timelineState = state },
                        label = { Text(state.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Physical Vehicle Inspection Slot / Fitness Ready", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Mandatory physical inspection at registering KA RTO for 5-year RC extension", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = physicalInspectionPassed,
                    onCheckedChange = { physicalInspectionPassed = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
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
                    RcRenewalMetricRow(
                        label = "Est. Form 25 + Smart Card + KA Green Tax",
                        value = "₹${inrFormat.format(estimatedTotalOutlayInr)}",
                        valueColor = Gold,
                    )
                    RcRenewalMetricRow(
                        label = "Late Fee & RTO Inspection Status",
                        value = if (lateFeeInr == 0) {
                            "₹0 Late Fee • ${if (physicalInspectionPassed) "Inspection Ready" else "Book RTO Slot"}"
                        } else {
                            "Includes ₹${inrFormat.format(lateFeeInr)} Late Fee (${timelineState.monthsOverdue}m)"
                        },
                        valueColor = if (lateFeeInr == 0 && physicalInspectionPassed) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = timelineState.stateGuidance,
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
                    onClick = { openParivahanForm25Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 25 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm25Summary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            classLabel = vehicleClass.label,
                            outlayFormatted = inrFormat.format(estimatedTotalOutlayInr),
                            lateFeeFormatted = inrFormat.format(lateFeeInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Renewal Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun RcRenewalMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm25Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm25Summary(
    context: Context,
    vehicleTitle: String,
    classLabel: String,
    outlayFormatted: String,
    lateFeeFormatted: String,
) {
    val summary = """
        I WANT — RC Renewal (Form 25) & Karnataka Green Tax Plan
        Vehicle: $vehicleTitle ($classLabel)
        Estimated Form 25 + Smart Card + Green Tax Outlay: ₹$outlayFormatted (Late Fee: ₹$lateFeeFormatted)
        Checklist: File Form 25 within 60 days before 15-yr expiry, verify insurance/PUCC/zero challans & book KA RTO physical inspection.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 25 Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
