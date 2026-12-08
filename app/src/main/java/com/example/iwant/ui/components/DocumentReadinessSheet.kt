package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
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

private data class DeliveryDocumentItem(
    val id: String,
    val title: String,
    val detail: String,
    val isReady: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentReadinessBottomSheet(
    onDismiss: () -> Unit,
) {
    var isBhPlate by remember { mutableStateOf(false) }
    var hasExchangeVehicle by remember { mutableStateOf(false) }
    var isBankLoan by remember { mutableStateOf(true) }

    var docs by remember {
        mutableStateOf(
            listOf(
                DeliveryDocumentItem(
                    id = "doc_id",
                    title = "Aadhaar Card & PAN Card (Self-Attested)",
                    detail = "Mobile number must be linked to Aadhaar for Vahan OTP verification",
                ),
                DeliveryDocumentItem(
                    id = "doc_addr",
                    title = "Bengaluru Local Address Proof (KA RTO)",
                    detail = "Passport, Voter ID, registered rental agreement + BESCOM bill, or HR letter",
                ),
                DeliveryDocumentItem(
                    id = "doc_pass",
                    title = "I WANT Price-Lock Pass & Proforma Quote",
                    detail = "Ensures showroom honors locked ex-showroom, insurance, and discount figures",
                ),
            ),
        )
    }

    val conditionalDocs = remember(isBhPlate, hasExchangeVehicle, isBankLoan) {
        buildList {
            if (isBhPlate) {
                add(
                    DeliveryDocumentItem(
                        id = "doc_bh",
                        title = "Signed Form 60 + Official Employee ID",
                        detail = "Must list employer GSTINs across 4+ Indian states/UTs",
                    ),
                )
            }
            if (isBankLoan) {
                add(
                    DeliveryDocumentItem(
                        id = "doc_loan",
                        title = "Bank Sanction Letter & Delivery Order (DO)",
                        detail = "Confirm disbursal amount matches net quote minus down payment",
                    ),
                )
            }
            if (hasExchangeVehicle) {
                add(
                    DeliveryDocumentItem(
                        id = "doc_exch",
                        title = "Old Vehicle Original RC, Insurance & Form 29/30",
                        detail = "Required to release exchange bonus and sign handover receipt",
                    ),
                )
            }
        }
    }

    var conditionalCheckedIds by remember { mutableStateOf(setOf<String>()) }

    val totalItems = docs.size + conditionalDocs.size
    val readyCount = docs.count { it.isReady } + conditionalDocs.count { it.id in conditionalCheckedIds }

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
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom & RTO Document Kit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / $totalItems Ready",
                    color = if (readyCount == totalItems) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isBankLoan,
                    onClick = { isBankLoan = !isBankLoan },
                    label = { Text("Bank Loan", style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = isBhPlate,
                    onClick = { isBhPlate = !isBhPlate },
                    label = { Text("BH Plate", style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = hasExchangeVehicle,
                    onClick = { hasExchangeVehicle = !hasExchangeVehicle },
                    label = { Text("Exchange", style = MaterialTheme.typography.labelSmall) },
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(docs, key = { it.id }) { doc ->
                    DocumentCheckCard(
                        title = doc.title,
                        detail = doc.detail,
                        checked = doc.isReady,
                        onCheckedChange = { checked ->
                            docs = docs.map { if (it.id == doc.id) it.copy(isReady = checked) else it }
                        },
                    )
                }

                items(conditionalDocs, key = { it.id }) { doc ->
                    val isChecked = doc.id in conditionalCheckedIds
                    DocumentCheckCard(
                        title = doc.title,
                        detail = doc.detail,
                        checked = isChecked,
                        onCheckedChange = { checked ->
                            conditionalCheckedIds = if (checked) {
                                conditionalCheckedIds + doc.id
                            } else {
                                conditionalCheckedIds - doc.id
                            }
                        },
                    )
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
private fun DocumentCheckCard(
    title: String,
    detail: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1B1B1B),
        border = BorderStroke(
            1.dp,
            if (checked) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text(detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
