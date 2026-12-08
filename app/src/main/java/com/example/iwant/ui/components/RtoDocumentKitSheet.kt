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
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

private data class RtoDocRequirement(
    val id: String,
    val docTitle: String,
    val sourceNote: String,
    val isReady: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RtoDocumentKitBottomSheet(
    onDismiss: () -> Unit,
) {
    var isBhSeries by remember { mutableStateOf(false) }
    var isBankLoan by remember { mutableStateOf(true) }
    var hasLocalBengaluruAadhaar by remember { mutableStateOf(true) }

    val requiredDocs = remember(isBhSeries, isBankLoan, hasLocalBengaluruAadhaar) {
        buildList {
            add(
                RtoDocRequirement(
                    id = "doc_pan",
                    docTitle = "PAN Card Copy (Mandatory for Vehicles > ₹4L & TCS Credit)",
                    sourceNote = "Buyer KYC • Needed for Form 133 ITR 1% TCS reclaim",
                    isReady = true,
                ),
            )
            add(
                RtoDocRequirement(
                    id = "doc_addr",
                    docTitle = if (hasLocalBengaluruAadhaar) {
                        "Bengaluru Aadhaar Card (OTP-Linked Mobile)"
                    } else {
                        "Registered Rental Agreement + BESCOM / Gas Bill + Employer HR Letter"
                    },
                    sourceNote = "Local KA RTO Jurisdiction Proof (KA-01 to KA-53)",
                    isReady = hasLocalBengaluruAadhaar,
                ),
            )
            add(
                RtoDocRequirement(
                    id = "doc_dealer_forms",
                    docTitle = "Form 20 (Registration), Form 21 (Sale) & Form 22 (Roadworthiness)",
                    sourceNote = "Issued & stamped by Authorized Dealership at invoicing",
                ),
            )
            if (isBhSeries) {
                add(
                    RtoDocRequirement(
                        id = "doc_form60",
                        docTitle = "Form 60 Working Certificate + Official Employee ID Card",
                        sourceNote = "Signed by HR confirming employer offices in 4+ States/UTs",
                    ),
                )
            }
            if (isBankLoan) {
                add(
                    RtoDocRequirement(
                        id = "doc_form34",
                        docTitle = "Form 34 (Hypothecation Entry) + Bank Sanction Letter",
                        sourceNote = "Signed by both Buyer and Financing Bank / NBFC",
                    ),
                )
            }
        }
    }

    var checkedIds by remember { mutableStateOf(setOf("doc_pan")) }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = Gold)
                Text(
                    text = "Bengaluru RTO Document Readiness Kit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isBhSeries,
                    onClick = { isBhSeries = false },
                    label = { Text("KA Plate") },
                )
                FilterChip(
                    selected = isBhSeries,
                    onClick = { isBhSeries = true },
                    label = { Text("BH-Series") },
                )
                FilterChip(
                    selected = isBankLoan,
                    onClick = { isBankLoan = !isBankLoan },
                    label = { Text(if (isBankLoan) "Bank Loan (Form 34)" else "Full Cash") },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Aadhaar Has Bengaluru Address",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodySmall,
                )
                Switch(
                    checked = hasLocalBengaluruAadhaar,
                    onCheckedChange = { hasLocalBengaluruAadhaar = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 270.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(requiredDocs, key = { it.id }) { doc ->
                    val isChecked = doc.id in checkedIds
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (isChecked) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    checkedIds = if (checked) checkedIds + doc.id else checkedIds - doc.id
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.docTitle, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(doc.sourceNote, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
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
