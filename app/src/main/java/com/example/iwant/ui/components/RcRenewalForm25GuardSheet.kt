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

private enum class GuardRcRenewalVehicleClass(
    val label: String,
    val rule81RenewalFeeInr: Int,
    val kaFiveYearGreenTaxInr: Int,
    val smartCardFeeInr: Int,
    val monthlyLatePenaltyInr: Int,
    val classGuidance: String,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (Bike / Scooter • 5-Yr Block)",
        rule81RenewalFeeInr = 1000,
        kaFiveYearGreenTaxInr = 250,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 300,
        classGuidance = "Apply in Form 25 on Parivahan Vahan within 60 days prior to expiry; clear BTP e-challans, bring Original RC + active insurance + PUCC for physical chassis/brake/horn/light inspection at your KA RTO.",
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (LMV • 5-Yr Block)",
        rule81RenewalFeeInr = 5000,
        kaFiveYearGreenTaxInr = 500,
        smartCardFeeInr = 200,
        monthlyLatePenaltyInr = 500,
        classGuidance = "Non-transport LMVs pay ₹5,000 Rule 81 renewal fee + ₹500 Karnataka 5-year Green Tax + ₹200 Smart Card fee; late applications incur ₹500 per month (or part thereof) after RC expiry.",
    ),
}

private enum class GuardRcExpiryTimingWindow(
    val label: String,
    val overdueMonths: Int,
    val timingGuidance: String,
) {
    ADVANCE_60_DAY_WINDOW(
        label = "Within 60-Day Advance Window (Before Expiry)",
        overdueMonths = 0,
        timingGuidance = "Ideal filing window under CMVR Rule 52—zero late fee, uninterrupted legal road validity & continuous motor insurance coverage.",
    ),
    EXPIRED_1_MONTH(
        label = "Expired ≤ 30 Days (1 Month Late Slab)",
        overdueMonths = 1,
        timingGuidance = "Vehicle cannot be legally driven on public roads until renewed; pay 1-month Rule 81 late penalty immediately and transport/present vehicle for RTO inspection.",
    ),
    EXPIRED_4_MONTHS(
        label = "Expired ~4 Months (4-Month Compounding Penalty)",
        overdueMonths = 4,
        timingGuidance = "Compounding monthly late fee applies for every month (or part of a month) elapsed past RC expiry under CMVR Rule 81.",
    ),
}

private data class GuardForm25CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RcRenewalForm25GuardBottomSheet(
    vehicleTitle: String = "15-Yr RC Renewal (Form 25) Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(GuardRcRenewalVehicleClass.PRIVATE_CAR_LMV) }
    var timingWindow by remember { mutableStateOf(GuardRcExpiryTimingWindow.ADVANCE_60_DAY_WINDOW) }
    var physicalConditionChecked by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardForm25CheckItem(
                    id = "f25_vahan_application_slot",
                    title = "Submit Form 25 Online on Vahan & Book KA-01–KA-53 RTO Inspection Slot",
                    detail = "Upload Original RC, active motor insurance & Vahan-synced PUCC; clear all BTP challans first",
                    ready = true,
                ),
                GuardForm25CheckItem(
                    id = "f25_hsrp_chassis_lights_brakes",
                    title = "Verify Legible Chassis Stamp, Compliant HSRP, Headlamps, Indicators, Wipers & Brakes",
                    detail = "RTO Motor Vehicle Inspector verifies physical roadworthiness & records pencil chassis imprint",
                    ready = true,
                ),
                GuardForm25CheckItem(
                    id = "f25_insurer_idv_sync",
                    title = "Share Renewed 5-Year RC Expiry Date With Motor Insurer & Sync DigiLocker",
                    detail = "Prevents insurer claim objections over expired registration validity post-15th year",
                    ready = false,
                ),
            ),
        )
    }

    val baseStatutoryOutlayInr = vehicleClass.rule81RenewalFeeInr +
        vehicleClass.kaFiveYearGreenTaxInr +
        vehicleClass.smartCardFeeInr
    val latePenaltyInr = timingWindow.overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val totalEstimatedOutlayInr = baseStatutoryOutlayInr + latePenaltyInr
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
                        text = "15-Yr RC Renewal (Form 25)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (latePenaltyInr == 0) "ZERO PENALTY" else "+₹${inrFormat.format(latePenaltyInr)} LATE",
                    color = if (latePenaltyInr == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 52/81 renewal fees, KA 5-yr Green Tax & RTO fitness check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardRcRenewalVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GuardRcExpiryTimingWindow.entries.forEach { window ->
                    FilterChip(
                        selected = timingWindow == window,
                        onClick = { timingWindow = window },
                        label = { Text(window.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("HSRP Fitted, Chassis Stamp Clean & Roadworthiness Checked", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Rusted chassis plates or non-HSRP plates cause immediate RTO inspection rejection", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = physicalConditionChecked,
                    onCheckedChange = { physicalConditionChecked = it },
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
                    Form25MetricRow(
                        label = "Rule 81 Fee + KA Green Tax + Smart Card",
                        value = "₹${inrFormat.format(baseStatutoryOutlayInr)} (Incl. ₹${inrFormat.format(vehicleClass.kaFiveYearGreenTaxInr)} Green Tax)",
                        valueColor = Gold,
                    )
                    Form25MetricRow(
                        label = "Total Est. Outlay & Inspection Readiness",
                        value = "₹${inrFormat.format(totalEstimatedOutlayInr)} ($readyCount/${checklist.size} checks ready)",
                        valueColor = if (latePenaltyInr == 0 && physicalConditionChecked) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${vehicleClass.classGuidance} ${timingWindow.timingGuidance}",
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
                        shareForm25Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            classLabel = vehicleClass.label,
                            totalOutlayFormatted = inrFormat.format(totalEstimatedOutlayInr),
                            latePenaltyFormatted = inrFormat.format(latePenaltyInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Form 25 Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun Form25MetricRow(label: String, value: String, valueColor: Color) {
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

private fun shareForm25Checklist(
    context: Context,
    vehicleTitle: String,
    classLabel: String,
    totalOutlayFormatted: String,
    latePenaltyFormatted: String,
) {
    val summary = """
        I WANT — 15-Year RC Renewal & Green Tax Audit (Form 25 / CMVR Rule 52)
        Vehicle: $vehicleTitle | Class: $classLabel
        Total Est. Outlay: ₹$totalOutlayFormatted (Late Penalty Component: ₹$latePenaltyFormatted)
        Checklist: File Form 25 ≤60 days before expiry, clear BTP challans, verify HSRP/chassis stamp & sync renewed RC with insurer.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 25 Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
