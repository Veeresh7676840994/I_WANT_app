package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

private data class VinPdiGateItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdiInspectionBottomSheet(
    vehicleTitle: String,
    onDismiss: () -> Unit,
) {
    var vinInput by remember { mutableStateOf("MA3EJKD1S008492K6") }

    val decodedVinSummary = remember(vinInput) {
        val cleaned = vinInput.trim().uppercase()
        if (cleaned.length == 17) {
            val yearCode = cleaned[9]
            val monthCode = cleaned[16]
            val yearLabel = when (yearCode) {
                'R' -> "2024"
                'S' -> "2025"
                'T' -> "2026"
                else -> "Code '$yearCode'"
            }
            val monthLabel = when (monthCode) {
                'A' -> "January"
                'B' -> "February"
                'C' -> "March"
                'D' -> "April"
                'E' -> "May"
                'F' -> "June"
                'G' -> "July"
                'H' -> "August"
                'J' -> "September"
                'K' -> "October"
                'L' -> "November"
                'M' -> "December"
                else -> "Code '$monthCode'"
            }
            "VIN Valid (17 Chars) • Decoded Mfg: $monthLabel $yearLabel"
        } else {
            "Enter full 17-character chassis VIN (found under driver seat / windshield)"
        }
    }

    var checklist by remember {
        mutableStateOf(
            listOf(
                VinPdiGateItem(
                    id = "pdi_odo",
                    title = "Odometer Reading Under 50 km",
                    detail = "Ensure speedo cable is intact and unit was not used as a test-drive demo",
                ),
                VinPdiGateItem(
                    id = "pdi_paint",
                    title = "Uniform Panel Gaps & Daylight Paint Check",
                    detail = "Inspect bumpers, doors, and roof in open sunlight for transit repaints",
                ),
                VinPdiGateItem(
                    id = "pdi_tyre",
                    title = "Tyre & Battery Mfg Date Match (WWYY)",
                    detail = "All 5 tyres (including spare) and battery must match VIN quarter",
                ),
                VinPdiGateItem(
                    id = "pdi_elec",
                    title = "AC Cooling, Infotainment, Cameras & Lights",
                    detail = "Verify keyless fobs (2 keys), USB ports, wipers, and warning lights",
                ),
                VinPdiGateItem(
                    id = "pdi_fluids",
                    title = "Engine Bay, Coolant, Brake Fluid & Underbody",
                    detail = "Check zero oil seepage, clean suspension mounts, and intact jack/toolkit",
                ),
            ),
        )
    }

    val passedCount = checklist.count { it.passed }
    val allPassed = passedCount == checklist.size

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
                    Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom PDI & VIN Gate",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$passedCount / ${checklist.size} Passed",
                    color = if (allPassed) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Complete before releasing final payment or RTO registration:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = vinInput,
                onValueChange = { if (it.length <= 17) vinInput = it.uppercase() },
                label = { Text("17-Character Chassis / VIN Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (vinInput.trim().length == 17) Color(0xFF1B2E1E) else Color(0xFF1B1B1B),
                border = BorderStroke(
                    1.dp,
                    if (vinInput.trim().length == 17) Color(0xFF66BB6A) else Color.White.copy(alpha = 0.12f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = decodedVinSummary,
                    color = if (vinInput.trim().length == 17) Color(0xFFA5D6A7) else Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.passed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.passed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(passed = checked) else it }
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

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (allPassed) Color(0xFF66BB6A) else Gold,
                    contentColor = if (allPassed) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = if (allPassed) "Approve VIN for KA RTO Registration" else "Save PDI Progress",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
