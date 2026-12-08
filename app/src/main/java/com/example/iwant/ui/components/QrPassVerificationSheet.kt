package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import java.text.NumberFormat
import java.util.Locale

private data class VerifiedPassRecord(
    val passCode: String,
    val buyerName: String,
    val vehicleAndTrim: String,
    val lockedOnRoadInr: Int,
    val includedBenefits: String,
    val expiryLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrPassVerificationBottomSheet(
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var passCodeInput by remember { mutableStateOf("IWANT-QUOTE_2-BLR26") }
    var isCheckedIn by remember { mutableStateOf(false) }

    val verifiedRecord = remember(passCodeInput) {
        val cleaned = passCodeInput.trim().uppercase()
        if ((cleaned.startsWith("IWANT-")) && (cleaned.length >= 10)) {
            VerifiedPassRecord(
                passCode = cleaned,
                buyerName = "Veeresh M (Verified App User)",
                vehicleAndTrim = "Maruti Suzuki Swift ZXi+ AMT • Metallic Black",
                lockedOnRoadInr = 980000,
                includedBenefits = "₹15,000 Cash Discount + Zero-Dep Insurance + 7D Mats",
                expiryLabel = "Valid for 48 Hours • KA-01 Koramangala",
            )
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Gold)
                Text(
                    text = "Dealer Price-Lock Pass Verifier",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Enter or scan a buyer's I WANT Pass ID to validate locked on-road pricing at the showroom desk.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = passCodeInput,
                onValueChange = {
                    passCodeInput = it.uppercase()
                    isCheckedIn = false
                },
                label = { Text("Price-Lock Pass ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            if (verifiedRecord != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1B1B1B),
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color(0xFF66BB6A),
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "PASS VERIFIED • ${verifiedRecord.passCode}",
                                color = Color(0xFF66BB6A),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        Text(
                            text = verifiedRecord.vehicleAndTrim,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Buyer: ${verifiedRecord.buyerName}",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "Locked On-Road: ₹${inrFormat.format(verifiedRecord.lockedOnRoadInr)}",
                            color = Gold,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = verifiedRecord.includedBenefits,
                            color = Color(0xFF90CAF9),
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = verifiedRecord.expiryLabel,
                            color = Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                        )

                        Button(
                            onClick = { isCheckedIn = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCheckedIn) Color(0xFF2E7D32) else Gold,
                                contentColor = if (isCheckedIn) Color.White else Color.Black,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                        ) {
                            Text(
                                text = if (isCheckedIn) "Buyer Checked In & Quote Honored ✓" else "Confirm Showroom Check-In",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Enter a valid pass starting with IWANT- (e.g., IWANT-QUOTE_2-BLR26).",
                    color = Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Close Verifier", fontWeight = FontWeight.Bold)
            }
        }
    }
}
