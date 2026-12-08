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
import androidx.compose.material.icons.rounded.LocalHospital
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

private enum class MactAccidentClaimScenario(
    val label: String,
    val statutoryReliefSummary: String,
    val scenarioGuidance: String,
) {
    OWN_DAMAGE_CASHLESS_REPAIR(
        label = "Own Damage (OD) Cashless Garage Claim",
        statutoryReliefSummary = "Policy IDV & Zero-Dep / Consumables Terms",
        scenarioGuidance = "Notify insurer within 24–48 hrs, tow to a cashless network garage, do NOT start dismantling/repairs before surveyor approval, and obtain a Police GDR/CSR for major damage or third-party contact.",
    ),
    THIRD_PARTY_INJURY_MACT(
        label = "Third-Party Injury / MACT Petition (Sec 166 / 164)",
        statutoryReliefSummary = "PM RAHAT ₹1.5L (7d) • Sec 164: ₹2.5L / ₹5L",
        scenarioGuidance = "Seek immediate stabilization/cashless trauma care (up to ₹1.5 lakh for 7 days at designated hospitals), ensure police FIR + eDAR reporting, preserve all medical/income records & file MACT petition within 6 months.",
    ),
    HIT_AND_RUN_UNTRACED(
        label = "Hit-and-Run / Untraced Vehicle (Sec 161)",
        statutoryReliefSummary = "MVAF Fixed Relief: ₹50,000 Hurt / ₹2,00,000 Death",
        scenarioGuidance = "Register police FIR immediately with partial plate/vehicle details, secure hospital medico-legal report, and submit claim to the local Claims Enquiry Officer (SDM/Tehsildar) under the Hit-and-Run Scheme.",
    ),
}

private data class AccidentActionCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val completed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccidentClaimMactGuardBottomSheet(
    vehicleTitle: String = "Accident Claim, FIR & MACT Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var scenario by remember { mutableStateOf(MactAccidentClaimScenario.OWN_DAMAGE_CASHLESS_REPAIR) }
    var daysSinceIncident by remember { mutableIntStateOf(2) }
    var estimatedRepairOrMedicalInr by remember { mutableStateOf("42000") }
    var surveyorOrFirLogged by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                AccidentActionCheckItem(
                    id = "acc_photos_vrn_witness",
                    title = "Capture Geotagged Scene Photos, Offending Vehicle Number & Witness Contacts",
                    detail = "Photograph impact angles, skid marks, dashcam clips & third-party plate before moving vehicles",
                    completed = true,
                ),
                AccidentActionCheckItem(
                    id = "acc_fir_gdr_insurer",
                    title = "Log Police FIR / GDR & Intimate Motor Insurer Before Repair Work Begins",
                    detail = "Unauthorized repairs prior to surveyor inspection risk partial or full OD claim disallowance",
                    completed = true,
                ),
                AccidentActionCheckItem(
                    id = "acc_rc_dl_puc_bills",
                    title = "Keep Valid Driver Licence, RC, PUCC, Medico-Legal Records & Itemized Bills",
                    detail = "Valid DL & active policy prevent insurer breach defences; preserve every hospital/garage receipt",
                    completed = false,
                ),
            ),
        )
    }

    val amountInr = (estimatedRepairOrMedicalInr.toIntOrNull() ?: 42000).coerceAtLeast(0)
    val withinSixMonthMactWindow = daysSinceIncident <= 180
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
                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = Color(0xFFE57373))
                    Text(
                        text = "Accident Claim, FIR & MACT Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$completedCount / ${checklist.size} Done",
                    color = if (completedCount == checklist.size && surveyorOrFirLogged) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Cashless OD surveyor protocol, police FIR/GDR & MV Act Sec 161/162/164/166:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MactAccidentClaimScenario.entries.forEach { item ->
                    FilterChip(
                        selected = scenario == item,
                        onClick = { scenario = item },
                        label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = estimatedRepairOrMedicalInr,
                    onValueChange = { estimatedRepairOrMedicalInr = it.filter(Char::isDigit).take(8) },
                    label = { Text("Est. Claim / Medical (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.25f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(1, 7, 45, 160).forEach { days ->
                    FilterChip(
                        selected = daysSinceIncident == days,
                        onClick = { daysSinceIncident = days },
                        label = { Text("Day $days", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Insurer Intimated / Police FIR or GDR Registered", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Emergency helpline: 112 (Police/Ambulance) • 1033 (NHAI Highway)", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = surveyorOrFirLogged,
                    onCheckedChange = { surveyorOrFirLogged = it },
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
                    AccidentMetricRow(
                        label = "Statutory Cover / Scheme Benchmark",
                        value = scenario.statutoryReliefSummary,
                        valueColor = Gold,
                    )
                    AccidentMetricRow(
                        label = "Claim Estimate & Sec 166(3) 6-Month Window",
                        value = "₹${inrFormat.format(amountInr)} • ${if (withinSixMonthMactWindow) "${180 - daysSinceIncident}d Left in 6-Mo Window" else "Past 6 Mos — File Immediately"}",
                        valueColor = if (withinSixMonthMactWindow && surveyorOrFirLogged) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = scenario.scenarioGuidance,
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
                    onClick = { openKarnatakaPolicePortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("KSP Citizen Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareAccidentChecklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            scenarioLabel = scenario.label,
                            claimAmountFormatted = inrFormat.format(amountInr),
                            daysElapsed = daysSinceIncident,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Claim Pack", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun AccidentMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openKarnatakaPolicePortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ksp.karnataka.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Karnataka State Police portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareAccidentChecklist(
    context: Context,
    vehicleTitle: String,
    scenarioLabel: String,
    claimAmountFormatted: String,
    daysElapsed: Int,
) {
    val summary = """
        I WANT — Motor Accident Claim, FIR & MACT Checklist
        Vehicle: $vehicleTitle | Track: $scenarioLabel
        Est. Claim / Medical Outlay: ₹$claimAmountFormatted | Day $daysElapsed Since Incident (Sec 166 6-Mo Window)
        Checklist: Capture scene photos & offending VRN, log FIR/GDR, await surveyor before OD repairs & preserve hospital/garage bills.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Accident Claim Pack via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
