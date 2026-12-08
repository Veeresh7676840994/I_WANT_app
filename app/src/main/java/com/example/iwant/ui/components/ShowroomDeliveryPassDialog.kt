package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.iwant.data.DealershipQuoteItem
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ShowroomDeliveryPassDialog(
    quote: DealershipQuoteItem,
    onDismiss: () -> Unit,
) {
    var showPdiSheet by remember { mutableStateOf(false) }
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }
    val passCode = remember(quote.id) { "IWANT-${quote.id.uppercase()}-BLR26" }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161616),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF66BB6A))
                Text("Showroom Price-Lock Pass", color = Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF222222),
                border = BorderStroke(1.dp, Color(0xFF66BB6A)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pass ID: $passCode", color = Color(0xFF66BB6A), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text(quote.dealershipName, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${quote.area} • ${quote.variantAndColor}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Text(
                        text = "Locked On-Road Price: ₹${inrFormat.format(quote.finalOnRoadInr)}",
                        color = Gold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Present this pass at the showroom for PDI & delivery within ${quote.deliveryDays} days. Zero hidden charges.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { showPdiSheet = true }) {
                Text("PDI & Exchange", color = Color(0xFF66BB6A), fontWeight = FontWeight.SemiBold)
            }
        },
    )

    if (showPdiSheet) {
        DeliveryPdiAndExchangeSheet(
            dealershipName = quote.dealershipName,
            lockedOnRoadInr = quote.finalOnRoadInr,
            onDismiss = { showPdiSheet = false },
        )
    }
}
