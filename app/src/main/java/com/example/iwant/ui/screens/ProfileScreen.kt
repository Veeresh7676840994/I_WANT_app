package com.example.iwant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.iwant.ui.components.BetaFeedbackBottomSheet
import com.example.iwant.ui.components.DealerPartnerPortalSheet
import com.example.iwant.ui.components.DeliveryHandoverBottomSheet
import com.example.iwant.ui.components.ServicePlanAndWarrantySheet
import com.example.iwant.ui.components.VehicleOwnershipVaultSheet
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    selectedLanguage: String = "en",
    onLanguageChange: (String) -> Unit = {},
    selectedCurrency: String = "INR (₹)",
    onCurrencyChange: (String) -> Unit = {},
    onOpenHelpAndSupport: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onLogOut: () -> Unit = {},
    strings: LocalizedUiStrings = AppStrings.forCode(selectedLanguage),
) {
    var aiPersonalizationPaused by remember { mutableStateOf(false) }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPartnerPortal by remember { mutableStateOf(false) }
    var showGarageVault by remember { mutableStateOf(false) }
    var showServicePlanner by remember { mutableStateOf(false) }
    var showBetaFeedback by remember { mutableStateOf(false) }
    var showHandoverSignOff by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.profileTitle, color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B0B0B)),
            )
        },
        containerColor = Color(0xFF0B0B0B),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            statusBanner?.let { msg ->
                Surface(color = Color(0xFF252525), shape = RoundedCornerShape(10.dp)) {
                    Text(msg, color = Gold, modifier = Modifier.padding(12.dp))
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = DarkGrey, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.membershipFreeTitle, color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            strings.membershipFreeSubtitle,
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = { showUpgradeDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    ) {
                        Text(strings.upgradeLabel, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            Text(strings.aiMemorySectionTitle, color = Color.White, fontWeight = FontWeight.Bold)

            Surface(shape = RoundedCornerShape(16.dp), color = DarkGrey, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.pauseAiPersonalizationTitle, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(
                                strings.pauseAiPersonalizationSubtitle,
                                color = Color.LightGray,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Switch(
                            checked = aiPersonalizationPaused,
                            onCheckedChange = {
                                aiPersonalizationPaused = it
                                statusBanner = if (it) "AI personalization paused." else "AI personalization active."
                            },
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.DarkGray)
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text(strings.deleteAiPreferencesButton, color = Color(0xFFFF5252), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            OutlinedButton(
                onClick = { showServicePlanner = true },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("5-Year Warranty & Service Planner", color = Gold, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showHandoverSignOff = true },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Delivery & Release Sign-Off", color = Gold, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showBetaFeedback = true },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Send Closed Beta Feedback", color = Gold, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showGarageVault = true },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("My Garage, Service & Insurance Vault", color = Gold, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showPartnerPortal = true },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Dealership Partner Mode (Send Quote)", color = Gold, fontWeight = FontWeight.Bold)
            }

            ProfileActionRow("${strings.languageAndRegion} ($selectedLanguage)") { showLanguageDialog = true }
            ProfileActionRow("${strings.currencyPreferences} ($selectedCurrency)") { showCurrencyDialog = true }
            ProfileActionRow(strings.helpAndSupport) { onOpenHelpAndSupport() }
            ProfileActionRow(strings.logOut, textColor = Gold) { onLogOut() }
        }
    }

    if (showServicePlanner) {
        ServicePlanAndWarrantySheet(
            onDismiss = { showServicePlanner = false },
        )
    }

    if (showHandoverSignOff) {
        DeliveryHandoverBottomSheet(
            onDismiss = { showHandoverSignOff = false },
        )
    }

    if (showBetaFeedback) {
        BetaFeedbackBottomSheet(
            onDismiss = { showBetaFeedback = false },
        )
    }

    if (showGarageVault) {
        VehicleOwnershipVaultSheet(
            onDismiss = { showGarageVault = false },
        )
    }

    if (showPartnerPortal) {
        DealerPartnerPortalSheet(
            onDismiss = { showPartnerPortal = false },
            onPublishQuote = { newQuote ->
                statusBanner = "Live quote published for ${newQuote.dealershipName}"
            },
        )
    }

    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            title = { Text("Membership Plans") },
            text = { Text("Free: ₹0/mo\nPremium: ₹99–₹199/mo\nVIP: ₹299–₹499/mo\n\nPaid tiers never alter organic search rankings.") },
            confirmButton = {
                TextButton(onClick = {
                    showUpgradeDialog = false
                    statusBanner = "Premium plan request noted."
                }) { Text("Got It") }
            },
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.selectLanguageTitle) },
            text = {
                Column {
                    listOf("en" to "English", "kn" to "ಕನ್ನಡ (Kannada)", "hi" to "हिन्दी (Hindi)", "te" to "తెలుగు (Telugu)").forEach { (code, label) ->
                        TextButton(onClick = {
                            onLanguageChange(code)
                            showLanguageDialog = false
                            statusBanner = "Language updated to $label"
                        }) { Text(label) }
                    }
                }
            },
            confirmButton = {},
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text(strings.selectCurrencyTitle) },
            text = {
                Column {
                    listOf("INR (₹)", "USD ($)", "EUR (€)").forEach { curr ->
                        TextButton(onClick = {
                            onCurrencyChange(curr)
                            showCurrencyDialog = false
                            statusBanner = "Currency set to $curr"
                        }) { Text(curr) }
                    }
                }
            },
            confirmButton = {},
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteAiMemoryTitle) },
            text = { Text(strings.deleteAiMemoryBody) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    statusBanner = "Stored AI preferences deleted."
                }) { Text(strings.deleteLabel, color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancelLabel) }
            },
        )
    }
}

@Composable
private fun ProfileActionRow(
    title: String,
    textColor: Color = Color.White,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, color = textColor, fontWeight = FontWeight.Medium)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray)
    }
}
