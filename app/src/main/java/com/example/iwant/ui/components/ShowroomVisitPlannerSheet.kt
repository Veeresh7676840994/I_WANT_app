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
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

data class ShowroomVisitStop(
    val id: String,
    val title: String,
    val dealershipAndArea: String,
    val scheduleLabel: String,
    val stageBadge: String,
    val isConfirmed: Boolean = true,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowroomVisitPlannerBottomSheet(
    onDismiss: () -> Unit,
) {
    val stops by remember {
        mutableStateOf(
            listOf(
                ShowroomVisitStop(
                    id = "v1",
                    title = "Test Drive Slot • Maruti Suzuki Swift ZXi+ AMT",
                    dealershipAndArea = "Pratham Motors • Koramangala",
                    scheduleLabel = "Saturday • 10:30 AM",
                    stageBadge = "Test Drive Confirmed",
                    isConfirmed = true,
                ),
                ShowroomVisitStop(
                    id = "v2",
                    title = "Price-Lock Pass • IWANT-QUOTE_2-BLR26",
                    dealershipAndArea = "Pratham Motors • Koramangala",
                    scheduleLabel = "Valid for 3 Days • ₹9,80,000 Locked",
                    stageBadge = "Final Quote Locked",
                    isConfirmed = true,
                ),
                ShowroomVisitStop(
                    id = "v3",
                    title = "Showroom Delivery & PDI Handover",
                    dealershipAndArea = "Pratham Motors • Koramangala",
                    scheduleLabel = "Bring Aadhaar, PAN, Pass ID & PDI Checklist",
                    stageBadge = "Delivery Ready",
                    isConfirmed = true,
                ),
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
                Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = Gold)
                Text(
                    text = "Showroom Visit & Delivery Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Everything lined up before you head to the showroom—no extra quote-hunting visits.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(stops, key = { it.id }) { stop ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (stop.id == "v2") Icons.Rounded.Verified else Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = if (stop.id == "v2") Color(0xFF66BB6A) else Gold,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stop.stageBadge.uppercase(),
                                    color = Gold,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stop.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stop.dealershipAndArea,
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = stop.scheduleLabel,
                                    color = Color(0xFF90CAF9),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
