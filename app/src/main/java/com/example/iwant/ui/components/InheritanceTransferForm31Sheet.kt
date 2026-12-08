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
import androidx.compose.material.icons.rounded.FamilyRestroom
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

private enum class InheritanceCategory(
    val label: String,
    val rule81BaseFeeInr: Int,
    val smartCardFeeInr: Int,
    val monthlyLatePenaltyInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 150, 200, 300),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", 300, 200, 500),
}

private data class InheritanceForm31GuardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InheritanceTransferForm31BottomSheet(
    vehicleTitle: String = "Succession / Inheritance Vehicle (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(InheritanceCategory.PRIVATE_CAR_LMV) }
    var daysSinceOwnerDemise by remember { mutableIntStateOf(24) }
    var hasMultipleLegalHeirs by remember { mutableStateOf(true) }
    var hasActiveLoanOnVehicle by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InheritanceForm31GuardCheckItem(
                    id = "f31_death_heir",
                    title = "Municipal Death Certificate + Karnataka Legal Heir / Family Tree Certificate",
                    detail = "Obtain Nadakacheri / Tahsildar Surviving Family Member Certificate or Registered Will / Succession Order",
                    ready = true,
                ),
                InheritanceForm31GuardCheckItem(
                    id = "f31_coheir_noc",
                    title = "Notarized Relinquishment / NOC Affidavit from Other Legal Heirs",
                    detail = "Required when multiple Class-I legal heirs exist and RC is transferring to one heir",
                    ready = false,
                ),
                InheritanceForm31GuardCheckItem(
                    id = "f31_rc_ins_puc",
                    title = "Form 31 + Original Smart Card RC, Valid Insurance, Active PUC & Applicant ID/Address",
                    detail = "Include pencil chassis imprint & clear any pending BTP e-challans before RTO scrutiny",
                    ready = true,
                ),
                InheritanceForm31GuardCheckItem(
                    id = "f31_ins_endorse",
                    title = "Endorse Motor Insurance Policy into Legal Heir's Name Immediately After RC Update",
                    detail = "Prevents insurer repudiation under insurable-interest rules in case of an accident",
                    ready = false,
                ),
            ),
        )
    }

    val withinThirtyDayNotice = daysSinceOwnerDemise <= 30
    val withinNinetyDayTransferLimit = daysSinceOwnerDemise <= 90
    val overdueMonths = if (daysSinceOwnerDemise > 90) {
        ((daysSinceOwnerDemise - 90) / 30) + 1
    } else {
        0
    }
    val latePenaltyInr = overdueMonths * vehicleClass.monthlyLatePenaltyInr
    val totalVahanPayableInr = vehicleClass.rule81BaseFeeInr + vehicleClass.smartCardFeeInr + latePenaltyInr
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
                    Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = Gold)
                    Text(
                        text = "Inheritance RC Transfer (Form 31)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • MV Act Sec 50(2) 30-day intimation, 3-month limit & KA succession rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InheritanceCategory.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(24, 55, 82, 120).forEach { days ->
                    FilterChip(
                        selected = daysSinceOwnerDemise == days,
                        onClick = { daysSinceOwnerDemise = days },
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
                    Text("Multiple Surviving Legal Heirs (Spouse / Children / Parents)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires notarized NOC / relinquishment affidavit from non-applicant heirs", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasMultipleLegalHeirs,
                    onCheckedChange = { hasMultipleLegalHeirs = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on Deceased Owner's RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Obtain bank NOC (Form 35) after loan closure/credit-shield settlement or lender consent for transfer", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveLoanOnVehicle,
                    onCheckedChange = { hasActiveLoanOnVehicle = it },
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
                    Form31MetricRow("Rule 81 Form 31 + Smart Card Fee", "₹${inrFormat.format(totalVahanPayableInr)}", Gold)
                    Form31MetricRow(
                        label = "MV Act Sec 50(2) Statutory Timeline",
                        value = when {
                            withinThirtyDayNotice -> "Within 30-Day RTO Intimation Window"
                            withinNinetyDayTransferLimit -> "${90 - daysSinceOwnerDemise} Days Left in 3-Mo Filing Window"
                            else -> "Past 3 Months (+₹${inrFormat.format(latePenaltyInr)} Late Fee)"
                        },
                        valueColor = if (withinNinetyDayTransferLimit) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Tip: Physical verification at the registering Karnataka RTO is mandatory for Form 31 succession cases—carry original Death & Family Tree certificates.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanForm31Portal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Initiate Form 31 Transfer on Parivahan Vahan", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun Form31MetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm31Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}
