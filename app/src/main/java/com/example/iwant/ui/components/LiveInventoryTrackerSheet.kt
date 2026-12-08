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
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

data class ShowroomStockItem(
    val id: String,
    val dealershipName: String,
    val area: String,
    val variantAndColor: String,
    val stockStatus: String,
    val estimatedDeliveryWindow: String,
    val vinMonthYear: String,
    val isReadyStock: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveInventoryTrackerBottomSheet(
    onDismiss: () -> Unit,
    onReserveStockSlot: (ShowroomStockItem) -> Unit,
) {
    var onlyReadyStock by remember { mutableStateOf(false) }

    val stockList = remember {
        listOf(
            ShowroomStockItem(
                id = "inv_1",
                dealershipName = "Pratham Motors",
                area = "Koramangala",
                variantAndColor = "Swift ZXi+ AMT • Metallic Black",
                stockStatus = "2 Units Ready in Stockyard",
                estimatedDeliveryWindow = "3–4 Days (Post-RTO)",
                vinMonthYear = "Oct 2026 Mfg VIN",
                isReadyStock = true,
            ),
            ShowroomStockItem(
                id = "inv_2",
                dealershipName = "Surakshaa Motors",
                area = "HSR Layout",
                variantAndColor = "Swift ZXi+ AMT • Pearl Arctic White",
                stockStatus = "1 Unit In-Transit (Arriving Wed)",
                estimatedDeliveryWindow = "6–8 Days",
                vinMonthYear = "Nov 2026 Mfg VIN",
                isReadyStock = true,
            ),
            ShowroomStockItem(
                id = "inv_3",
                dealershipName = "Kalyani Motors",
                area = "Whitefield",
                variantAndColor = "Swift ZXi+ AMT • Magma Grey",
                stockStatus = "Factory Allocation Queue",
                estimatedDeliveryWindow = "3–4 Weeks",
                vinMonthYear = "Fresh Dispatch",
                isReadyStock = false,
            ),
        )
    }

    val displayedStock = remember(stockList, onlyReadyStock) {
        if (onlyReadyStock) stockList.filter { it.isReadyStock } else stockList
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
                Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = Gold)
                Text(
                    text = "Live Bengaluru Stock & VIN Availability",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Show ready-stock / immediate delivery VINs only",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = onlyReadyStock,
                    onCheckedChange = { onlyReadyStock = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(displayedStock, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.isReadyStock) Color(0xFF66BB6A).copy(alpha = 0.7f) else Gold.copy(alpha = 0.4f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${item.dealershipName} (${item.area})",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = item.vinMonthYear,
                                    color = Color(0xFF90CAF9),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Text(item.variantAndColor, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${item.stockStatus} • Delivery: ${item.estimatedDeliveryWindow}",
                                color = if (item.isReadyStock) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )

                            Button(
                                onClick = { onReserveStockSlot(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                            ) {
                                Text("Hold VIN & Request Quote", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
