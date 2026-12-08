package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

data class TrimOptionGuide(
    val id: String,
    val trimName: String,
    val approxOnRoadInr: Int,
    val verdictTag: String,
    val keyHighlights: String,
    val bestForBuyer: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VariantAdvisorBottomSheet(
    modelTitle: String = "Bengaluru Vehicle Trim Comparison",
    onDismiss: () -> Unit,
    onSelectTrimToQuote: (String) -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val trimOptions = remember {
        listOf(
            TrimOptionGuide(
                id = "trim_mid",
                trimName = "Mid Variant (Value Sweet Spot)",
                approxOnRoadInr = 915000,
                verdictTag = "Best Value",
                keyHighlights = "Core safety pack, infotainment touch screen, rear camera, lower EMI jump",
                bestForBuyer = "Budget-conscious buyers & daily Bengaluru office commuters",
            ),
            TrimOptionGuide(
                id = "trim_top",
                trimName = "Top / AMT Variant (Feature & Comfort Pick)",
                approxOnRoadInr = 995000,
                verdictTag = "Most Popular",
                keyHighlights = "Smooth automatic/AMT in bumper-to-bumper traffic, LED lamps, cruise/alloy upgrades",
                bestForBuyer = "Heavy Silk Board / ORR / Whitefield stop-and-go traffic riders",
            ),
            TrimOptionGuide(
                id = "trim_base",
                trimName = "Base Variant (Lowest On-Road Entry)",
                approxOnRoadInr = 835000,
                verdictTag = "Lowest Outlay",
                keyHighlights = "Lowest RTO & insurance outflow, easy budget fit, minimal electronics to maintain",
                bestForBuyer = "Strict budget or second-vehicle buyers",
            ),
        )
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
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Gold)
                Text(
                    text = "Variant & Trim Advisor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$modelTitle • Pick the trim that fits your commute before requesting quotes.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(trimOptions, key = { it.id }) { option ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (option.verdictTag == "Best Value") Gold else Color.White.copy(alpha = 0.12f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = option.trimName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Gold.copy(alpha = 0.18f),
                                ) {
                                    Text(
                                        text = option.verdictTag,
                                        color = Gold,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }

                            Text(
                                text = "Est. On-Road: ₹${inrFormat.format(option.approxOnRoadInr)}",
                                color = Gold,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = option.keyHighlights,
                                color = Color.LightGray,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "Ideal for: ${option.bestForBuyer}",
                                color = Color(0xFF90CAF9),
                                style = MaterialTheme.typography.labelSmall,
                            )

                            Button(
                                onClick = { onSelectTrimToQuote(option.trimName) },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                            ) {
                                Text("Compare Quotes for This Trim", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
