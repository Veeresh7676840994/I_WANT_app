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
import androidx.compose.material.icons.rounded.PublishedWithChanges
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
import kotlin.math.roundToInt

private enum class BoardConversionDirection(
    val label: String,
    val directionGuidance: String,
) {
    YELLOW_TO_WHITE_PRIVATE(
        label = "Yellow Board (Transport) → White Board (Private)",
        directionGuidance = "Surrender active commercial permit & fitness certificate at the registering KA RTO, clear all transport tax arrears, pay age-adjusted Karnataka lifetime private road tax, and replace yellow HSRP plates with white HSRP plates.",
    ),
    WHITE_TO_YELLOW_COMMERCIAL(
        label = "White Board (Private) → Yellow Board (Transport)",
        directionGuidance = "Apply for transport category alteration on Parivahan Vahan, pass commercial fitness inspection (`Form 38`), obtain valid permit/badge & commercial motor insurance, and fit yellow HSRP plates.",
    ),
}

private enum class ConversionVehicleSegment(
    val label: String,
    val kaPrivateTaxRate: Double,
    val rtoAndPlateFeeBenchmarkInr: Int,
) {
    TWO_WHEELER("Two-Wheeler", 0.125, 1250),
    CAR_SUV_LMV("Car / SUV (LMV)", 0.173, 2450),
}

private data class ConversionCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleCategoryConversionBottomSheet(
    vehicleTitle: String = "White ↔ Yellow Board Conversion (BLR)",
    defaultOriginalInvoiceInr: Int = 880000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var direction by remember { mutableStateOf(BoardConversionDirection.YELLOW_TO_WHITE_PRIVATE) }
    var vehicleSegment by remember { mutableStateOf(ConversionVehicleSegment.CAR_SUV_LMV) }
    var invoiceValueInput by remember { mutableStateOf(defaultOriginalInvoiceInr.toString()) }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var permitAndTaxArrearsCleared by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ConversionCheckItem(
                    id = "cnv_permit_tax_clearance",
                    title = "Permit Surrender Certificate & Zero Transport / BTP Challan Dues",
                    detail = "Clear pending quarterly transport tax, permit dues & e-challans before Vahan alteration",
                    ready = true,
                ),
                ConversionCheckItem(
                    id = "cnv_rto_inspection_rc",
                    title = "RTO Physical Inspection, Original RC, Chassis Print & Lender NOC",
                    detail = "Financier consent is mandatory if the vehicle carries active hypothecation",
                    ready = true,
                ),
                ConversionCheckItem(
                    id = "cnv_hsrp_insurance_endorse",
                    title = "Fit New Color HSRP Plates & Endorse Insurance Policy Class Immediately",
                    detail = "Private vs. Commercial policy mismatch invalidates own-damage & third-party claims",
                    ready = false,
                ),
            ),
        )
    }

    val invoiceInr = (invoiceValueInput.toIntOrNull() ?: defaultOriginalInvoiceInr).coerceAtLeast(30000)
    val ageDepreciationFactor = when {
        vehicleAgeYears <= 1 -> 0.90
        vehicleAgeYears <= 3 -> 0.78
        vehicleAgeYears <= 5 -> 0.65
        vehicleAgeYears <= 8 -> 0.48
        else -> 0.32
    }
    val estTotalOutlayInr = if (direction == BoardConversionDirection.YELLOW_TO_WHITE_PRIVATE) {
        (invoiceInr * vehicleSegment.kaPrivateTaxRate * ageDepreciationFactor).roundToInt() +
            vehicleSegment.rtoAndPlateFeeBenchmarkInr
    } else {
        vehicleSegment.rtoAndPlateFeeBenchmarkInr + 1800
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
                    Icon(Icons.Rounded.PublishedWithChanges, contentDescription = null, tint = Gold)
                    Text(
                        text = "White ↔ Yellow Board Guard",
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
                text = "$vehicleTitle • Permit surrender, KA road tax recalculation & HSRP/insurance sync:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BoardConversionDirection.entries.forEach { option ->
                    FilterChip(
                        selected = direction == option,
                        onClick = { direction = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ConversionVehicleSegment.entries.forEach { segment ->
                    FilterChip(
                        selected = vehicleSegment == segment,
                        onClick = { vehicleSegment = segment },
                        label = { Text(segment.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
                listOf(2, 4, 6, 9).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("${age}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = invoiceValueInput,
                onValueChange = { invoiceValueInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Original Vehicle Invoice / Ex-Showroom (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Permit / Tax Arrears & Challans Cleared", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("RTO blocks category alteration until all prior tax/permit dues are settled", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = permitAndTaxArrearsCleared,
                    onCheckedChange = { permitAndTaxArrearsCleared = it },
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
                        label = if (direction == BoardConversionDirection.YELLOW_TO_WHITE_PRIVATE) {
                            "Est. Age-Adjusted KA Lifetime Tax + RTO/HSRP ($vehicleAgeYears Yr)"
                        } else {
                            "Est. RTO Alteration + Fitness + Yellow HSRP Benchmark"
                        },
                        value = "~₹${inrFormat.format(estTotalOutlayInr)}",
                        valueColor = Gold,
                    )
                    ConversionMetricRow(
                        label = "Vahan Category Alteration Gate",
                        value = if (permitAndTaxArrearsCleared) "Ready for KA RTO Filing" else "Clear Permit / Tax Arrears First",
                        valueColor = if (permitAndTaxArrearsCleared) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = direction.directionGuidance,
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
                        shareConversionPlan(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            directionLabel = direction.label,
                            outlayFormatted = inrFormat.format(estTotalOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Plan", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

private fun shareConversionPlan(
    context: Context,
    vehicleTitle: String,
    directionLabel: String,
    outlayFormatted: String,
) {
    val summary = """
        I WANT — White ↔ Yellow Board Vehicle Category Conversion
        Vehicle: $vehicleTitle | Mode: $directionLabel
        Indicative Tax / RTO / HSRP Outlay: ~₹$outlayFormatted
        Checklist: Permit surrender/issuance, clear tax arrears & challans, RTO inspection, new color HSRP plates & insurance class endorsement.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Conversion Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
