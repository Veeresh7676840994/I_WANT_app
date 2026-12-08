package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.rounded.Recycling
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
import kotlin.math.roundToInt

private enum class ScrapVehicleTier(
    val label: String,
    val baseScrapEstimateInr: Int,
    val rvsfGuidance: String,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 4500, "Verify engine & chassis number match on Vahan before handing over for RVSF dismantling and RC cancellation."),
    HATCHBACK_SEDAN("Hatchback / Sedan (LMV)", 28000, "Estimate metal/battery/alloy scrap payout alongside RVSF Certificate of Deposit (CoD) & deregistration proof."),
    SUV_MUV("SUV / MUV / Larger Passenger Vehicle", 48000, "Confirm heavier kerb weight scrap valuation and verify zero pending challans or hypothecation holds prior to surrender."),
}

private data class RvsfScrappageChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleScrappageRvsfBottomSheet(
    vehicleTitle: String = "RVSF Scrappage & Deregistration (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleTier by remember { mutableStateOf(ScrapVehicleTier.HATCHBACK_SEDAN) }
    var scrapMultiplierPct by remember { mutableIntStateOf(100) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RvsfScrappageChecklistItem(
                    id = "scr_rc_id",
                    title = "Original Smart Card RC, Owner ID/Address Proof & Authorization (If Representative)",
                    detail = "Ensure chassis & engine numbers are legible for physical RVSF verification",
                    ready = true,
                ),
                RvsfScrappageChecklistItem(
                    id = "scr_noc_challan",
                    title = "Financier NOC / Form 35 (If Financed) + Zero Pending BTP E-Challans",
                    detail = "Clear pending challans and hypothecation entries so Vahan deregistration is not stalled",
                    ready = true,
                ),
                RvsfScrappageChecklistItem(
                    id = "scr_cod_archive",
                    title = "Collect Certificate of Deposit (CoD) & Vahan Deregistration / Scrap Receipt",
                    detail = "Archive official RVSF & Vahan cancellation records as permanent proof of ownership exit",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedScrapValueInr = (vehicleTier.baseScrapEstimateInr * (scrapMultiplierPct / 100.0)).roundToInt()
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
                    Icon(Icons.Rounded.Recycling, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "RVSF Scrappage & RC Deregistration",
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
                text = "$vehicleTitle • Authorized RVSF checklist, scrap value range & deregistration proof:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ScrapVehicleTier.entries.forEach { tier ->
                    FilterChip(
                        selected = vehicleTier == tier,
                        onClick = { vehicleTier = tier },
                        label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Condition / Weight Tier:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(85, 100, 120).forEach { pct ->
                    FilterChip(
                        selected = scrapMultiplierPct == pct,
                        onClick = { scrapMultiplierPct = pct },
                        label = { Text("$pct%", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Obtain financier NOC / Form 35 termination before RVSF surrender", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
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
                    ScrappageMetricRow(
                        label = "Indicative RVSF Scrap Value ($scrapMultiplierPct% Tier)",
                        value = "~₹${inrFormat.format(estimatedScrapValueInr)}",
                        valueColor = Gold,
                    )
                    ScrappageMetricRow(
                        label = "Hypothecation / Lien Status",
                        value = if (hasActiveHypothecation) "Clear Lender NOC / Form 35 First" else "Ready for RC Deregistration Check",
                        valueColor = if (hasActiveHypothecation) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = vehicleTier.rvsfGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareScrappageSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        tierLabel = vehicleTier.label,
                        scrapFormatted = inrFormat.format(estimatedScrapValueInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share RVSF Scrappage Checklist", color = Gold, fontWeight = FontWeight.Bold)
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
private fun ScrappageMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareScrappageSummary(
    context: Context,
    vehicleTitle: String,
    tierLabel: String,
    scrapFormatted: String,
) {
    val summary = """
        I WANT — RVSF Scrappage & RC Deregistration Plan
        Vehicle: $vehicleTitle | Class: $tierLabel
        Indicative Scrap Estimate: ~₹$scrapFormatted
        Steps: Verify zero challans & hypothecation clearance, use an authorized RVSF, and archive the Certificate of Deposit (CoD) & Vahan deregistration proof.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share RVSF Plan via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
