package com.example.iwant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.White

data class SupportTicketItem(
    val ticketId: String,
    val subject: String,
    val message: String,
    val status: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpAndSupportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var subject by remember { mutableStateOf("Listing price check") }
    var message by remember { mutableStateOf("") }
    var tickets by remember {
        mutableStateOf(
            listOf(
                SupportTicketItem(
                    ticketId = "IWT-1042",
                    subject = "Price & Availability Verification",
                    message = "Confirmed INR pricing display on Bengaluru listings.",
                    status = "Open",
                ),
            ),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.helpAndSupport, color = White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0B0B)),
            )
        },
        containerColor = Color(0xFF0B0B0B),
        modifier = modifier,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text(strings.supportTopicLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text(strings.supportIssuePlaceholder) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    val cleanMsg = message.trim()
                    if (cleanMsg.isNotEmpty()) {
                        val nextId = "IWT-${1043 + tickets.size}"
                        tickets = listOf(
                            SupportTicketItem(
                                ticketId = nextId,
                                subject = subject.trim().ifEmpty { "General Support" },
                                message = cleanMsg,
                                status = "Submitted",
                            ),
                        ) + tickets
                        message = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(strings.submitTicketLabel, fontWeight = FontWeight.Bold)
            }

            Text(strings.yourTicketsLabel, color = White, fontWeight = FontWeight.Bold)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tickets, key = { it.ticketId }) { ticket ->
                    Surface(shape = RoundedCornerShape(14.dp), color = DarkGrey, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(ticket.ticketId, color = Gold, fontWeight = FontWeight.Bold)
                                Text(ticket.status, color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(ticket.subject, color = White, fontWeight = FontWeight.SemiBold)
                            Text(ticket.message, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
