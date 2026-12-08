package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

private enum class FeedbackTopic(val label: String) {
    QUOTE_ACCURACY("Quote / RTO Accuracy"),
    TRANSLATION("Kannada / Hindi / Telugu UI"),
    DEALER_DEMO("Dealership Partner Mode"),
    BUG_CRASH("UI Bug / Performance"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BetaFeedbackBottomSheet(
    appVersion: String = "1.0.0-closed-beta",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var selectedTopic by remember { mutableStateOf(FeedbackTopic.QUOTE_ACCURACY) }
    var testerArea by remember { mutableStateOf("HSR Layout, Bengaluru") }
    var feedbackNotes by remember { mutableStateOf("") }

    val deviceDiagnostics = remember(appVersion) {
        "App: I WANT v$appVersion | Device: ${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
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
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = Gold)
                Text(
                    text = "Closed Beta Tester Feedback",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Help improve Bengaluru on-road quotes, translations, and showroom tools before public launch.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FeedbackTopic.entries.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = { selectedTopic = topic },
                        label = { Text(topic.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = testerArea,
                onValueChange = { testerArea = it },
                label = { Text("Testing Location / Showroom Area") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = feedbackNotes,
                onValueChange = { feedbackNotes = it },
                label = { Text("Describe what worked well or what needs fixing") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = deviceDiagnostics,
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(10.dp),
                )
            }

            Button(
                onClick = {
                    sendBetaFeedback(
                        context = context,
                        topic = selectedTopic.label,
                        area = testerArea,
                        notes = feedbackNotes,
                        diagnostics = deviceDiagnostics,
                    )
                    onDismiss()
                },
                enabled = feedbackNotes.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Send Tester Report", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun sendBetaFeedback(
    context: Context,
    topic: String,
    area: String,
    notes: String,
    diagnostics: String,
) {
    val body = buildString {
        appendLine("I WANT — Closed Testing Feedback")
        appendLine("Category: $topic")
        appendLine("Area: $area")
        appendLine("----------------------------------------")
        appendLine(notes.trim())
        appendLine("----------------------------------------")
        appendLine(diagnostics)
    }.trim()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "I WANT Beta Feedback — $topic")
        putExtra(Intent.EXTRA_TEXT, body)
    }

    val chooser = Intent.createChooser(intent, "Send Tester Feedback via")
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No sharing or email app available", Toast.LENGTH_SHORT).show()
    }
}
