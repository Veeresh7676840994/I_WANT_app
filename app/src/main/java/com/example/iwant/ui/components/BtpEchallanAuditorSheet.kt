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
import androidx.compose.material.icons.rounded.Gavel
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import kotlin.math.roundToInt

private enum class BtpViolationCategory(
    val label: String,
    val statutoryFineInr: Int,
    val repeatEscalationNote: String,
) {
    NO_HELMET_RIDER_PILLION(
        label = "Helmetless Rider / Pillion (MV Act Sec 129 / 194D)",
        statutoryFineInr = 500,
        repeatEscalationNote = "Repeat offences trigger 3-month Driving Licence disqualification under Sec 194D.",
    ),
    SIGNAL_JUMP_STOP_LINE(
        label = "Red Light Jump / Zebra Stop-Line Violation (Sec 184)",
        statutoryFineInr = 1000,
        repeatEscalationNote = "AI junction camera capture; repeat dangerous driving escalates up to ₹5,000 + DL suspension.",
    ),
    OVERSPEEDING_CORRIDOR(
        label = "Overspeeding — Airport Road / NICE / ORR (Sec 183)",
        statutoryFineInr = 1000,
        repeatEscalationNote = "LMV statutory compoundable fine ₹1,000 (₹2,000 for medium/heavy vehicles).",
    ),
    NO_PARKING_TOW_ZONE(
        label = "No-Parking / Footpath / Bus-Lane Obstruction (Sec 177A)",
        statutoryFineInr = 500,
        repeatEscalationNote = "Towing recovery charges (₹650–₹1,000) apply separately if vehicle is lifted.",
    ),
    MOBILE_USAGE_DRIVING(
        label = "Handheld Mobile Phone While Driving (Sec 184(c))",
        statutoryFineInr = 1500,
        repeatEscalationNote = "Compulsory digital evidence review; subsequent offence jumps to ₹10,000.",
    ),
}

private data class ChallanActionItem(
    val id: String,
    val title: String,
    val detail: String,
    val completed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BtpEchallanAuditorBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vrnInput by remember { mutableStateOf("KA01AB1234") }
    var selectedViolation by remember { mutableStateOf(BtpViolationCategory.SIGNAL_JUMP_STOP_LINE) }
    var pendingChallanCount by remember { mutableIntStateOf(2) }
    var oldestChallanAgeDays by remember { mutableIntStateOf(45) }
    var falsePositiveCapture by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ChallanActionItem(
                    id = "btp_evidence",
                    title = "Inspect Timestamped AI Camera Photo & GPS Location Proof",
                    detail = "Verify vehicle make, colour & HSRP number plate match before paying",
                    completed = true,
                ),
                ChallanActionItem(
                    id = "btp_60d_window",
                    title = "Settle Compoundable Challans Before 60-Day Virtual Court Escalation",
                    detail = "Unpaid notices >60 days transfer to Karnataka Virtual Court & block Vahan RC services",
                    completed = false,
                ),
                ChallanActionItem(
                    id = "btp_receipt_sync",
                    title = "Download Official Digital Receipt & Verify Zero Dues on mParivahan",
                    detail = "Ensure payment status updates from 'Pending' to 'Disposed' within 48 hours",
                    completed = false,
                ),
            ),
        )
    }

    val totalPendingFineInr = selectedViolation.statutoryFineInr * pendingChallanCount
    val escalatedToVirtualCourt = oldestChallanAgeDays > 60
    val lokAdalatEstimatedPayableInr = (totalPendingFineInr * 0.50).roundToInt()
    val completedCount = checklist.count { it.completed }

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
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Gold)
                    Text(
                        text = "BTP E-Challan & Virtual Court Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$completedCount / ${checklist.size} Done",
                    color = if (completedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Bengaluru AI camera fine audit, 60-day court clock & dispute rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vrnInput,
                onValueChange = { vrnInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(11) },
                label = { Text("Karnataka VRN (e.g., KA01AB1234)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BtpViolationCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedViolation == category,
                        onClick = { selectedViolation = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 5).forEach { count ->
                    FilterChip(
                        selected = pendingChallanCount == count,
                        onClick = { pendingChallanCount = count },
                        label = { Text("$count Notice${if (count > 1) "s" else ""}") },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 45, 70, 120).forEach { days ->
                    FilterChip(
                        selected = oldestChallanAgeDays == days,
                        onClick = { oldestChallanAgeDays = days },
                        label = { Text("$days Days Old") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Wrong Plate / Emergency Yield / False AI Capture", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Raise online BTP grievance with RC & photo proof instead of paying", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = falsePositiveCapture,
                    onCheckedChange = { falsePositiveCapture = it },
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
                            if (item.completed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(completed = checked) else it }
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
                    ChallanMetricRow("Total Statutory Compounding Exposure", "₹${inrFormat.format(totalPendingFineInr)}", Gold)
                    ChallanMetricRow(
                        label = "60-Day Virtual Court Escalation Status",
                        value = if (escalatedToVirtualCourt) "Escalated (Check vcourts.gov.in)" else "${60 - oldestChallanAgeDays} Days Left Before Court",
                        valueColor = if (escalatedToVirtualCourt) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    ChallanMetricRow("National Lok Adalat Rebate Benchmark (50%)", "~₹${inrFormat.format(lokAdalatEstimatedPayableInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (falsePositiveCapture) {
                            "Dispute Mode: Do not pay false challans—submit RC copy & mismatch proof on Karnataka One / BTP Grievance portal."
                        } else {
                            selectedViolation.repeatEscalationNote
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
                    onClick = { openParivahanEchallanPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check / Dispute Challan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { openVirtualCourtsPortal(context) },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Virtual Court Status", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun ChallanMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanEchallanPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://echallan.parivahan.gov.in/index/accused-challan"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan e-Challan", Toast.LENGTH_SHORT).show()
    }
}

private fun openVirtualCourtsPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vcourts.gov.in/virtualcourt/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Virtual Courts portal", Toast.LENGTH_SHORT).show()
    }
}
