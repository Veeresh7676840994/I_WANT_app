package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.Gold

data class NegotiationMessage(
    val id: String,
    val senderLabel: String,
    val text: String,
    val isBuyer: Boolean,
    val timestamp: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegotiationChatBottomSheet(
    enquiryTitle: String,
    dealershipName: String,
    onDismiss: () -> Unit,
    strings: LocalizedUiStrings,
) {
    var draftMessage by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                NegotiationMessage(
                    id = "m1",
                    senderLabel = dealershipName,
                    text = "Namaskara! Your exact variant & color is in stock. We have shared our best on-road quote including zero-dep insurance discount.",
                    isBuyer = false,
                    timestamp = "10:15 AM",
                ),
            ),
        )
    }

    val quickCounterOffers = listOf(
        "Match lowest insurance quote",
        "Waive handling / accessories charge",
        "Confirm ready-stock delivery in 3 days",
        "Share corporate / exchange bonus",
    )

    fun sendBuyerMessage(content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        val nextId = "m${messages.size + 1}"
        messages = messages + NegotiationMessage(
            id = nextId,
            senderLabel = "You",
            text = trimmed,
            isBuyer = true,
            timestamp = "Just now",
        )
        draftMessage = ""
    }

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
            Text(
                text = "$dealershipName • $enquiryTitle",
                color = Gold,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickCounterOffers.forEach { offer ->
                    AssistChip(
                        onClick = { sendBuyerMessage(offer) },
                        label = { Text(offer, color = Color.White, style = MaterialTheme.typography.labelSmall) },
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                        colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF1E1E1E)),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isBuyer) Alignment.End else Alignment.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (msg.isBuyer) Gold.copy(alpha = 0.2f) else Color(0xFF1E1E1E),
                            border = BorderStroke(1.dp, if (msg.isBuyer) Gold else Color.White.copy(alpha = 0.1f)),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${msg.senderLabel} • ${msg.timestamp}",
                                    color = if (msg.isBuyer) Gold else Color.Gray,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(text = msg.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = { Text("Send counter-offer or question...", color = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                IconButton(onClick = { sendBuyerMessage(draftMessage) }) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.chatAction, tint = Gold)
                }
            }
        }
    }
}
