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
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

private data class HandoverCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryHandoverBottomSheet(
    vehicleTitle: String = "Maruti Suzuki Swift ZXi+ AMT (KA-01)",
    dealershipName: String = "Pratham Motors • Koramangala",
    onDismiss: () -> Unit,
    onMoveToOwnershipVault: () -> Unit = onDismiss,
) {
    var items by remember {
        mutableStateOf(
            listOf(
                HandoverCheckItem(
                    id = "hd_invoice",
                    title = "Original GST Tax Invoice + Form 21 & Form 22",
                    detail = "Verify chassis/engine numbers, buyer name, and zero hypothecation errors",
                    verified = true,
                ),
                HandoverCheckItem(
                    id = "hd_ins",
                    title = "4-Layer Insurance Policy & Customer Info Sheet (CIS)",
                    detail = "Confirm Zero-Dep add-on, NCB status, and Engine/Chassis match on policy",
                    verified = true,
                ),
                HandoverCheckItem(
                    id = "hd_rto",
                    title = "KA RTO Tax Receipt, HSRP Plates & 3rd Windshield Sticker",
                    detail = "Check front/rear laser-etched HSRP rivets and fuel-type color sticker",
                    verified = false,
                ),
                HandoverCheckItem(
                    id = "hd_keys",
                    title = "2 Original Key Fobs + Key Tag Number + Owner's Manual",
                    detail = "Test lock/unlock and push-start on both remote keys before gate-out",
                    verified = false,
                ),
                HandoverCheckItem(
                    id = "hd_tools",
                    title = "Spare Wheel / Mobility Kit, Jack, Warning Triangle & First-Aid",
                    detail = "Verify boot floor toolkit, tow hook, and active FASTag wallet balance",
                    verified = false,
                ),
            ),
        )
    }

    val verifiedCount = items.count { it.verified }
    val allVerified = verifiedCount == items.size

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
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = Gold)
                    Text(
                        text = "Showroom Gate-Out & Handover Kit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$verifiedCount / ${items.size} Checked",
                    color = if (allVerified) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $dealershipName",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 290.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    items = items.map { if (it.id == item.id) it.copy(verified = checked) else it }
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
                onClick = onMoveToOwnershipVault,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (allVerified) Color(0xFF2E7D32) else Gold,
                    contentColor = if (allVerified) Color.White else Color.Black,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = if (allVerified) "Complete Delivery & Save to Garage Vault ✓" else "Save Handover Checklist",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
