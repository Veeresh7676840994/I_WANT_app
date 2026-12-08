package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.data.DealershipQuoteItem
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealerPartnerPortalSheet(
    onDismiss: () -> Unit,
    onPublishQuote: (DealershipQuoteItem) -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var dealershipName by remember { mutableStateOf("Elite Bengaluru Motors") }
    var area by remember { mutableStateOf("HSR Layout") }
    var variantAndColor by remember { mutableStateOf("ZXi+ AMT • Metallic Black") }
    var exShowroom by remember { mutableStateOf("849000") }
    var rto by remember { mutableStateOf("128500") }
    var insurance by remember { mutableStateOf("42000") }
    var insuranceDiscount by remember { mutableStateOf("12500") }
    var accessories by remember { mutableStateOf("10000") }
    var cashDiscount by remember { mutableStateOf("16000") }
    var deliveryDays by remember { mutableStateOf("4") }
    var publishedSuccess by remember { mutableStateOf(false) }
    var showPassVerifier by remember { mutableStateOf(false) }

    val draftQuote = remember(
        dealershipName, area, variantAndColor, exShowroom, rto,
        insurance, insuranceDiscount, accessories, cashDiscount, deliveryDays,
    ) {
        DealershipQuoteItem(
            id = "partner_${System.currentTimeMillis()}",
            dealershipName = dealershipName.ifBlank { "Partner Dealership" },
            area = area.ifBlank { "Bengaluru" },
            variantAndColor = variantAndColor.ifBlank { "Standard Variant" },
            exShowroomInr = exShowroom.toIntOrNull() ?: 0,
            rtoAndRegistrationInr = rto.toIntOrNull() ?: 0,
            insuranceInr = insurance.toIntOrNull() ?: 0,
            insuranceDiscountInr = insuranceDiscount.toIntOrNull() ?: 0,
            accessoriesBundleInr = accessories.toIntOrNull() ?: 0,
            cashDiscountInr = cashDiscount.toIntOrNull() ?: 0,
            deliveryDays = (deliveryDays.toIntOrNull() ?: 5).coerceAtLeast(1),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Dealership Partner Portal",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(
                    onClick = { showPassVerifier = true },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Verify Buyer Pass", color = Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                text = "Incoming Buyer Request: $variantAndColor • Bengaluru",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            PartnerField("Dealership Name", dealershipName) { dealershipName = it }
            PartnerField("Bengaluru Area", area) { area = it }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PartnerField("Ex-Showroom (₹)", exShowroom, Modifier.weight(1f), digitsOnly = true) { exShowroom = it }
                PartnerField("RTO & Tax (₹)", rto, Modifier.weight(1f), digitsOnly = true) { rto = it }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PartnerField("Insurance (₹)", insurance, Modifier.weight(1f), digitsOnly = true) { insurance = it }
                PartnerField("Ins. Discount (₹)", insuranceDiscount, Modifier.weight(1f), digitsOnly = true) { insuranceDiscount = it }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PartnerField("Accessories (₹)", accessories, Modifier.weight(1f), digitsOnly = true) { accessories = it }
                PartnerField("Cash Discount (₹)", cashDiscount, Modifier.weight(1f), digitsOnly = true) { cashDiscount = it }
            }

            PartnerField("Ready-Stock Delivery (Days)", deliveryDays, digitsOnly = true) { deliveryDays = it }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1C1C1C),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Live Buyer On-Road Price:", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("₹${inrFormat.format(draftQuote.finalOnRoadInr)}", color = Gold, fontWeight = FontWeight.ExtraBold)
                }
            }

            if (publishedSuccess) {
                Text(
                    text = "Quote sent to buyer! It now appears in Enquiries > View Quotes.",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Button(
                onClick = {
                    onPublishQuote(draftQuote)
                    publishedSuccess = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Send Itemized Quote to Buyer", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showPassVerifier) {
        QrPassVerificationBottomSheet(
            onDismiss = { showPassVerifier = false },
        )
    }
}

@Composable
private fun PartnerField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    digitsOnly: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onValueChange(if (digitsOnly) input.filter(Char::isDigit) else input)
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        modifier = if (modifier == Modifier) Modifier.fillMaxWidth() else modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold,
            unfocusedBorderColor = Color.DarkGray,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
        ),
    )
}
