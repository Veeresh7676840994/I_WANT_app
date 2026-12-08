package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import kotlin.math.pow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiCalculatorBottomSheet(
    vehicleTitle: String,
    onRoadPriceInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    val minDownPayment = (onRoadPriceInr * 0.10f).roundToInt()
    val maxDownPayment = (onRoadPriceInr * 0.80f).roundToInt()
    var downPayment by remember { mutableFloatStateOf((onRoadPriceInr * 0.20f)) }
    var tenureMonths by remember { mutableIntStateOf(36) }
    val annualRate = 9.25

    val principal = (onRoadPriceInr - downPayment.roundToInt()).coerceAtLeast(0)
    val monthlyRate = annualRate / 12.0 / 100.0
    val monthlyEmi = remember(principal, tenureMonths) {
        if (principal <= 0) 0
        else {
            val factor = (1.0 + monthlyRate).pow(tenureMonths)
            ((principal * monthlyRate * factor) / (factor - 1.0)).roundToInt()
        }
    }
    val totalPayable = monthlyEmi * tenureMonths
    val totalInterest = (totalPayable - principal).coerceAtLeast(0)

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
            Text(
                text = "EMI Calculator • $vehicleTitle",
                color = Gold,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1C1C1C),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Estimated Monthly EMI", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "₹${inrFormat.format(monthlyEmi)} / mo",
                            color = Gold,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("On-Road: ₹${inrFormat.format(onRoadPriceInr)}", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Text("Interest ($annualRate%): ₹${inrFormat.format(totalInterest)}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Down Payment", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("₹${inrFormat.format(downPayment.roundToInt())}", color = Gold, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = downPayment,
                    onValueChange = { downPayment = it },
                    valueRange = minDownPayment.toFloat()..maxDownPayment.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                )
            }

            Text("Loan Tenure (Months)", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(12, 24, 36, 48, 60).forEach { months ->
                    FilterChip(
                        selected = tenureMonths == months,
                        onClick = { tenureMonths = months },
                        label = { Text("${months}m") },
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
