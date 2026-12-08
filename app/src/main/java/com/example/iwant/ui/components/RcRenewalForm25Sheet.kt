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
import androidx.compose.material.icons.rounded.Autorenew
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
import androidx.compose.runtime.mutableIntStateOf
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

private enum class Form25RenewalVehicleClass(
    val label: String,
    val rule81RenewalFeeInr: Int,
    val smartCardFeeInr: Int,
    val inspectionGuidance: String,
) {
    TWO_WHEELER(
        label = "Two-Wheeler (15-Yr RC Renewal)",
        rule81RenewalFeeInr = 1000,
        smartCardFeeInr = 200,
        inspectionGuidance = "Verify chassis/engine embossing, horn, lights, tyres, brakes & HSRP/snap-lock fitment before RTO inspection.",
    ),
    PRIVATE_CAR_LMV(
        label = "Private Car / SUV (15-Yr RC Renewal)",
        rule81RenewalFeeInr = 5000,
        smartCardFeeInr = 200,
        inspectionGuidance = "Ensure VIN/chassis legibility, working lamps/wipers/horn, compliant HSRP & 3rd sticker, and zero pending challans for inspection.",
    ),
}

private data class Form25RenewalChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RcRenewalForm25BottomSheet(
    vehicleTitle: String = "RC Renewal & Validity (Form 25)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(Form25RenewalVehicleClass.PRIVATE_CAR_LMV) }
    var daysUntilRcExpiry by remember { mutableIntStateOf(38) }
    var hsrpAndChallansClear by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form25RenewalChecklistItem(
                    id = "f25_form25_rc",
                    title = "Form 25 Application + Original Smart Card RC & Owner ID/Address",
                    detail = "Apply on Parivahan Vahan ideally within 60 days before RC expiry date",
                    ready = true,
                ),
                Form25RenewalChecklistItem(
                    id = "f25_ins_puc",
                    title = "Active Motor Insurance Policy + Valid Vahan-Synced PUCC",
                    detail = "Expired insurance or un-synced emission status can stall renewal processing",
                    ready = true,
                ),
                Form25RenewalChecklistItem(
                    id = "f25_hpt_inspection",
                    title = "Zero BTP E-Challans, HSRP/Sticker Ready & Lender NOC (If Financed)",
                    detail = "Complete RTO vehicle inspection/fitness check and archive renewal receipt",
                    ready = false,
                ),
            ),
        )
    }

    val insideSixtyDayWindow = daysUntilRcExpiry in 0..60
    val isExpired = daysUntilRcExpiry < 0
    val estimatedRtoFeeInr = vehicleClass.rule81RenewalFeeInr + vehicleClass.smartCardFeeInr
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
                    Icon(Icons.Rounded.Autorenew, contentDescription = null, tint = Gold)
                    Text(
                        text = "RC Renewal & Validity (Form 25)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (isExpired) "EXPIRED" else "${daysUntilRcExpiry}d Left",
                    color = when {
                        isExpired -> Color(0xFFEF5350)
                        insideSixtyDayWindow -> Color(0xFFFFB74D)
                        else -> Color(0xFF66BB6A)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 52 renewal window, Rule 81 fee & inspection check ($readyCount/${checklist.size} ready):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Form25RenewalVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(120, 45, 15, -10).forEach { days ->
                    FilterChip(
                        selected = daysUntilRcExpiry == days,
                        onClick = { daysUntilRcExpiry = days },
                        label = {
                            Text(
                                text = if (days >= 0) "${days}d Left" else "Overdue ${-days}d",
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
                    Text("Zero Pending BTP Challans & HSRP Compliant", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Clear open challans & confirm HSRP fitment before RTO submission", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hsrpAndChallansClear,
                    onCheckedChange = { hsrpAndChallansClear = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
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
                    RenewalMetricRow(
                        label = "Est. Rule 81 Renewal + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoFeeInr)}",
                        valueColor = Gold,
                    )
                    RenewalMetricRow(
                        label = "CMVR Rule 52 Filing Window Status",
                        value = when {
                            isExpired -> "RC Expired — File Form 25 & Check Late/Inspection Rules"
                            insideSixtyDayWindow -> "Inside 60-Day Renewal Window (${daysUntilRcExpiry}d Left)"
                            else -> "Upcoming (${daysUntilRcExpiry}d Left — Plan Within 60d Window)"
                        },
                        valueColor = when {
                            isExpired -> Color(0xFFEF5350)
                            insideSixtyDayWindow -> Color(0xFFFFB74D)
                            else -> Color(0xFF66BB6A)
                        },
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = vehicleClass.inspectionGuidance,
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
                            daysUntilExpiry = daysUntilRcExpiry,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoFeeInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Form 25 Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun RenewalMetricRow(label: String, value: String, valueColor: Color) {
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
    daysUntilExpiry: Int,
    estimatedFeeFormatted: String,
) {
    val expirySummary = if (daysUntilExpiry >= 0) "$daysUntilExpiry days until RC expiry" else "RC expired ${-daysUntilExpiry} days ago"
    val summary = """
        I WANT — RC Renewal (Form 25 / CMVR Rule 52)
        Vehicle: $vehicleTitle | Status: $expirySummary
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Form 25 on Parivahan Vahan, original RC, active motor insurance, valid PUCC, zero challans & RTO vehicle inspection.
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
