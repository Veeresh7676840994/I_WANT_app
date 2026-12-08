package com.example.iwant.ui.enquiries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.data.DealershipQuoteItem
import com.example.iwant.data.SampleDealershipQuotes
import com.example.iwant.ui.components.AccessoryAndResaleBottomSheet
import com.example.iwant.ui.components.AccessoryUnbundlerBottomSheet
import com.example.iwant.ui.components.BengaluruCommuteCalculatorSheet
import com.example.iwant.ui.components.BhSeriesEligibilityAndSavingsSheet
import com.example.iwant.ui.components.BonusStackerBottomSheet
import com.example.iwant.ui.components.BookingCancellationAuditBottomSheet
import com.example.iwant.ui.components.BookingTokenProtectionSheet
import com.example.iwant.ui.components.BusinessTaxBenefitBottomSheet
import com.example.iwant.ui.components.ConsumerEscalationBottomSheet
import com.example.iwant.ui.components.CorporateCarLeaseBottomSheet
import com.example.iwant.ui.components.DealershipScorecardBottomSheet
import com.example.iwant.ui.components.DocumentReadinessBottomSheet
import com.example.iwant.ui.components.EChallanAuditBottomSheet
import com.example.iwant.ui.components.EmiCalculatorBottomSheet
import com.example.iwant.ui.components.EvChargingReadinessBottomSheet
import com.example.iwant.ui.components.FancyNumberAndHsrpSheet
import com.example.iwant.ui.components.FancyNumberAuctionBottomSheet
import com.example.iwant.ui.components.FastagAnnualPassBottomSheet
import com.example.iwant.ui.components.FourLayerInsuranceBottomSheet
import com.example.iwant.ui.components.HypothecationRemovalBottomSheet
import com.example.iwant.ui.components.InsuranceAddOnCustomizerSheet
import com.example.iwant.ui.components.InsuranceRenewalAuditorBottomSheet
import com.example.iwant.ui.components.InterstateRtoTransferBottomSheet
import com.example.iwant.ui.components.InvoiceLockTrackerBottomSheet
import com.example.iwant.ui.components.KaRtoTaxAuditorBottomSheet
import com.example.iwant.ui.components.KarnatakaRtoVerifierBottomSheet
import com.example.iwant.ui.components.LiveInventoryTrackerBottomSheet
import com.example.iwant.ui.components.LoanVsCashComparisonBottomSheet
import com.example.iwant.ui.components.NegotiationChatBottomSheet
import com.example.iwant.ui.components.OwnershipVaultHubBottomSheet
import com.example.iwant.ui.components.PdiInspectionBottomSheet
import com.example.iwant.ui.components.PreOwnedVehicleAuditBottomSheet
import com.example.iwant.ui.components.PucAndComplianceGuardBottomSheet
import com.example.iwant.ui.components.QuoteComparisonMatrixBottomSheet
import com.example.iwant.ui.components.QuoteShareHelper
import com.example.iwant.ui.components.RcOwnershipTransferBottomSheet
import com.example.iwant.ui.components.ReverseAuctionBottomSheet
import com.example.iwant.ui.components.ScrappageBonusCalculatorSheet
import com.example.iwant.ui.components.ScrappageCodBottomSheet
import com.example.iwant.ui.components.SeasonalDealTimingBottomSheet
import com.example.iwant.ui.components.ShowroomDeliveryPassDialog
import com.example.iwant.ui.components.ShowroomVisitPlannerBottomSheet
import com.example.iwant.ui.components.TcsAndLeaseTaxBottomSheet
import com.example.iwant.ui.components.TestDriveBookingDialog
import com.example.iwant.ui.components.TestDriveSchedulerBottomSheet
import com.example.iwant.ui.components.TotalCostOfOwnershipBottomSheet
import com.example.iwant.ui.components.TradeInValuationBottomSheet
import com.example.iwant.ui.components.VahanRegistrationTrackerBottomSheet
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.Black
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White
import java.text.NumberFormat
import java.util.Locale

data class EnquiryItem(
    val id: String,
    val title: String,
    val category: String,
    val status: String,
    val quotesReceived: Int,
    val timeAgo: String,
    val bestQuotePrice: String,
)

private data class TestDriveSlotInfo(
    val day: String,
    val slot: String,
    val mode: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnquiriesScreen(
    modifier: Modifier = Modifier,
    onEnquiryClick: (EnquiryItem) -> Unit = {},
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showQuotesSheet by remember { mutableStateOf(false) }
    var showOwnershipVault by remember { mutableStateOf(false) }
    var activeChatDealership by remember { mutableStateOf<Pair<String, String>?>(null) }

    val tabs = remember(strings) {
        listOf(strings.tabActive, strings.tabReceivedQuotes, strings.tabClosed)
    }

    val mockEnquiries = remember {
        listOf(
            EnquiryItem(
                id = "1",
                title = "Yamaha FZ-S V4 (Metallic Black)",
                category = "Motorcycles",
                status = "Sent to 5 Dealerships",
                quotesReceived = 3,
                timeAgo = "2 hours ago",
                bestQuotePrice = "₹1,27,000",
            ),
            EnquiryItem(
                id = "2",
                title = "Bulk Order: 10x Noise-Cancelling Headphones",
                category = "Electronics",
                status = "Sent to 8 Suppliers",
                quotesReceived = 5,
                timeAgo = "1 day ago",
                bestQuotePrice = "₹2,10,000",
            ),
            EnquiryItem(
                id = "3",
                title = "Kyoto 5-Day Customized Tour Package",
                category = "Travel",
                status = "Awaiting Response",
                quotesReceived = 1,
                timeAgo = "3 days ago",
                bestQuotePrice = "₹1,15,000",
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Black),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = strings.enquiriesTitle,
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                )
            },
            actions = {
                Button(
                    onClick = { showOwnershipVault = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(end = 12.dp),
                ) {
                    Text("Ownership Vault (26 Tools)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Black),
        )

        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Black,
            contentColor = Gold,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = false),
                    color = Gold,
                )
            },
            divider = { HorizontalDivider(color = DarkGrey) },
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTabIndex == index) Gold else White.copy(alpha = 0.6f),
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                        )
                    },
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(mockEnquiries) { enquiry ->
                EnquiryCard(
                    enquiry = enquiry,
                    strings = strings,
                    onToggleExpand = { showQuotesSheet = true },
                    onChatClick = { activeChatDealership = Pair("Surakshaa Motors", enquiry.title) },
                )
            }
        }
    }

    if (showOwnershipVault) {
        OwnershipVaultHubBottomSheet(
            onDismiss = { showOwnershipVault = false },
        )
    }

    if (showQuotesSheet) {
        DealershipQuotesBottomSheet(
            onDismiss = { showQuotesSheet = false },
            onOpenChatForDealership = { dealerName, variantColor ->
                showQuotesSheet = false
                activeChatDealership = Pair(dealerName, variantColor)
            },
            strings = strings,
        )
    }

    activeChatDealership?.let { (dealerName, variantColor) ->
        NegotiationChatBottomSheet(
            enquiryTitle = variantColor,
            dealershipName = dealerName,
            onDismiss = { activeChatDealership = null },
            strings = strings,
        )
    }
}

@Composable
fun EnquiryCard(
    enquiry: EnquiryItem,
    modifier: Modifier = Modifier,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
    onToggleExpand: () -> Unit = {},
    onChatClick: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkGrey),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = enquiry.category.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = enquiry.timeAgo,
                    fontSize = 12.sp,
                    color = White.copy(alpha = 0.5f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = enquiry.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = White,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Status",
                        tint = Gold,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    Text(
                        text = enquiry.status,
                        fontSize = 13.sp,
                        color = White.copy(alpha = 0.8f),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Gold.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = "${enquiry.quotesReceived} Quotes Received",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.lowestQuoteOffered,
                        fontSize = 11.sp,
                        color = White.copy(alpha = 0.5f),
                    )
                    Text(
                        text = enquiry.bestQuotePrice,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onChatClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                        border = BorderStroke(1.dp, White.copy(alpha = 0.3f)),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Message,
                            contentDescription = "Chat",
                            tint = White,
                            modifier = Modifier.padding(end = 4.dp),
                        )
                        Text(strings.chatAction, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onToggleExpand,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = strings.viewQuotesAction,
                            color = Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealershipQuotesBottomSheet(
    onDismiss: () -> Unit,
    onOpenChatForDealership: (dealershipName: String, variantAndColor: String) -> Unit,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var quotes by remember { mutableStateOf(SampleDealershipQuotes.defaultBengaluruQuotes()) }
    var testDriveSlots by remember { mutableStateOf<Map<String, TestDriveSlotInfo>>(emptyMap()) }
    var bookingQuoteForDialog by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var emiTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var financeCompareQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var tcoTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var rtoTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var rtoAuditorTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var bhTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var scrappageTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var insuranceTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var fourLayerInsuranceTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var fancyNumberTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var accessoryTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var accessoryUnbundleTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var timingTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var bonusTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var commuteTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var taxLeaseTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var bookingProtectionTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var pdiTargetQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var passDialogQuote by remember { mutableStateOf<DealershipQuoteItem?>(null) }
    var showComparisonMatrix by remember { mutableStateOf(false) }
    var showDealerScorecard by remember { mutableStateOf(false) }

    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.quoteBreakdownTitle,
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(
                    onClick = { showComparisonMatrix = true },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text("Compare Matrix", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(quotes, key = { it.id }) { quote ->
                    DealershipQuoteBreakdownCard(
                        quote = quote,
                        bookedSlot = testDriveSlots[quote.id],
                        inrFormat = inrFormat,
                        onBookTestDrive = { targetQuote ->
                            bookingQuoteForDialog = targetQuote
                        },
                        onOpenEmi = { targetQuote ->
                            emiTargetQuote = targetQuote
                        },
                        onOpenFinanceCompare = { targetQuote ->
                            financeCompareQuote = targetQuote
                        },
                        onOpenTco = { targetQuote ->
                            tcoTargetQuote = targetQuote
                        },
                        onOpenRtoVerify = { targetQuote ->
                            rtoTargetQuote = targetQuote
                        },
                        onOpenRtoAuditor = { targetQuote ->
                            rtoAuditorTargetQuote = targetQuote
                        },
                        onOpenBhCheck = { targetQuote ->
                            bhTargetQuote = targetQuote
                        },
                        onOpenFancyNumber = { targetQuote ->
                            fancyNumberTargetQuote = targetQuote
                        },
                        onOpenScrappage = { targetQuote ->
                            scrappageTargetQuote = targetQuote
                        },
                        onOpenInsuranceAudit = { targetQuote ->
                            insuranceTargetQuote = targetQuote
                        },
                        onOpenFourLayerInsurance = { targetQuote ->
                            fourLayerInsuranceTargetQuote = targetQuote
                        },
                        onOpenAccessoryUnbundle = { targetQuote ->
                            accessoryTargetQuote = targetQuote
                        },
                        onOpenAccessoryAudit = { targetQuote ->
                            accessoryUnbundleTargetQuote = targetQuote
                        },
                        onOpenTimingAdvisor = { targetQuote ->
                            timingTargetQuote = targetQuote
                        },
                        onOpenBonusStacker = { targetQuote ->
                            bonusTargetQuote = targetQuote
                        },
                        onOpenCommuteCalc = { targetQuote ->
                            commuteTargetQuote = targetQuote
                        },
                        onOpenTaxLease = { targetQuote ->
                            taxLeaseTargetQuote = targetQuote
                        },
                        onOpenBookingProtection = { targetQuote ->
                            bookingProtectionTargetQuote = targetQuote
                        },
                        onOpenPdiInspection = { targetQuote ->
                            pdiTargetQuote = targetQuote
                        },
                        onOpenScorecard = {
                            showDealerScorecard = true
                        },
                        onOpenChat = { targetQuote ->
                            onOpenChatForDealership(targetQuote.dealershipName, targetQuote.variantAndColor)
                        },
                        onLockQuote = { targetId ->
                            var newlyLocked: DealershipQuoteItem? = null
                            quotes = quotes.map { item ->
                                if (item.id == targetId) {
                                    val nextLocked = !item.isLockedForShowroomDelivery
                                    val updated = item.copy(isLockedForShowroomDelivery = nextLocked)
                                    if (nextLocked) newlyLocked = updated
                                    updated
                                } else {
                                    item.copy(isLockedForShowroomDelivery = false)
                                }
                            }
                            if (newlyLocked != null) {
                                passDialogQuote = newlyLocked
                            }
                        },
                        strings = strings,
                    )
                }
            }
        }
    }

    if (showComparisonMatrix) {
        QuoteComparisonMatrixBottomSheet(
            quotes = quotes,
            onDismiss = { showComparisonMatrix = false },
            onSelectBestQuote = { chosen ->
                quotes = quotes.map { item ->
                    item.copy(isLockedForShowroomDelivery = item.id == chosen.id)
                }
                showComparisonMatrix = false
                passDialogQuote = chosen.copy(isLockedForShowroomDelivery = true)
            },
        )
    }

    if (showDealerScorecard) {
        DealershipScorecardBottomSheet(
            onDismiss = { showDealerScorecard = false },
        )
    }

    pdiTargetQuote?.let { targetQuote ->
        PdiInspectionBottomSheet(
            vehicleTitle = targetQuote.variantAndColor,
            onDismiss = { pdiTargetQuote = null },
        )
    }

    bookingProtectionTargetQuote?.let { targetQuote ->
        BookingTokenProtectionSheet(
            vehicleTitle = targetQuote.variantAndColor,
            dealershipName = targetQuote.dealershipName,
            onDismiss = { bookingProtectionTargetQuote = null },
        )
    }

    accessoryUnbundleTargetQuote?.let { targetQuote ->
        AccessoryUnbundlerBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            quotedAccessoriesTotalInr = targetQuote.accessoriesBundleInr,
            onDismiss = { accessoryUnbundleTargetQuote = null },
        )
    }

    rtoAuditorTargetQuote?.let { targetQuote ->
        KaRtoTaxAuditorBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            exShowroomInr = targetQuote.exShowroomInr,
            quotedRtoTotalInr = targetQuote.rtoAndRegistrationInr,
            onDismiss = { rtoAuditorTargetQuote = null },
        )
    }

    fourLayerInsuranceTargetQuote?.let { targetQuote ->
        FourLayerInsuranceBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            exShowroomInr = targetQuote.exShowroomInr,
            quotedInsuranceInr = targetQuote.insuranceInr,
            onDismiss = { fourLayerInsuranceTargetQuote = null },
        )
    }

    fancyNumberTargetQuote?.let { targetQuote ->
        FancyNumberAndHsrpSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            onDismiss = { fancyNumberTargetQuote = null },
        )
    }

    taxLeaseTargetQuote?.let { targetQuote ->
        TcsAndLeaseTaxBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            exShowroomInr = targetQuote.exShowroomInr,
            onRoadInr = targetQuote.finalOnRoadInr,
            onDismiss = { taxLeaseTargetQuote = null },
        )
    }

    scrappageTargetQuote?.let { targetQuote ->
        ScrappageBonusCalculatorSheet(
            newVehicleExShowroomInr = targetQuote.exShowroomInr,
            newVehicleKaRtoInr = targetQuote.rtoAndRegistrationInr,
            onDismiss = { scrappageTargetQuote = null },
        )
    }

    bonusTargetQuote?.let { targetQuote ->
        BonusStackerBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            currentOnRoadInr = targetQuote.finalOnRoadInr,
            onDismiss = { bonusTargetQuote = null },
        )
    }

    commuteTargetQuote?.let { targetQuote ->
        BengaluruCommuteCalculatorSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            onDismiss = { commuteTargetQuote = null },
        )
    }

    timingTargetQuote?.let { targetQuote ->
        SeasonalDealTimingBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            currentOnRoadInr = targetQuote.finalOnRoadInr,
            currentDiscountInr = targetQuote.cashDiscountInr,
            onDismiss = { timingTargetQuote = null },
            onLockCurrentDeal = {
                quotes = quotes.map { item ->
                    item.copy(isLockedForShowroomDelivery = item.id == targetQuote.id)
                }
                timingTargetQuote = null
                passDialogQuote = targetQuote.copy(isLockedForShowroomDelivery = true)
            },
        )
    }

    bookingQuoteForDialog?.let { targetQuote ->
        TestDriveBookingDialog(
            dealershipName = targetQuote.dealershipName,
            onDismiss = { bookingQuoteForDialog = null },
            onConfirmBooking = { day, slot, mode ->
                testDriveSlots = testDriveSlots + (targetQuote.id to TestDriveSlotInfo(day, slot, mode))
                quotes = quotes.map { item ->
                    if (item.id == targetQuote.id) item.copy(testDriveRequested = true) else item
                }
                bookingQuoteForDialog = null
            },
        )
    }

    emiTargetQuote?.let { targetQuote ->
        EmiCalculatorBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            onRoadPriceInr = targetQuote.finalOnRoadInr,
            onDismiss = { emiTargetQuote = null },
        )
    }

    financeCompareQuote?.let { targetQuote ->
        LoanVsCashComparisonBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            onRoadPriceInr = targetQuote.finalOnRoadInr,
            onDismiss = { financeCompareQuote = null },
        )
    }

    tcoTargetQuote?.let { targetQuote ->
        TotalCostOfOwnershipBottomSheet(
            vehicleTitle = "${targetQuote.dealershipName} (${targetQuote.variantAndColor})",
            onRoadPriceInr = targetQuote.finalOnRoadInr,
            onDismiss = { tcoTargetQuote = null },
        )
    }

    rtoTargetQuote?.let { targetQuote ->
        KarnatakaRtoVerifierBottomSheet(
            exShowroomInr = targetQuote.exShowroomInr,
            quotedRtoInr = targetQuote.rtoAndRegistrationInr,
            onDismiss = { rtoTargetQuote = null },
        )
    }

    bhTargetQuote?.let { targetQuote ->
        BhSeriesEligibilityAndSavingsSheet(
            exShowroomInr = targetQuote.exShowroomInr,
            kaUpfrontRtoInr = targetQuote.rtoAndRegistrationInr,
            onDismiss = { bhTargetQuote = null },
        )
    }

    insuranceTargetQuote?.let { targetQuote ->
        InsuranceAddOnCustomizerSheet(
            exShowroomInr = targetQuote.exShowroomInr,
            dealerQuotedNetInsuranceInr = targetQuote.insuranceInr - targetQuote.insuranceDiscountInr,
            onDismiss = { insuranceTargetQuote = null },
        )
    }

    accessoryTargetQuote?.let { targetQuote ->
        AccessoryAndResaleBottomSheet(
            exShowroomInr = targetQuote.exShowroomInr,
            quotedAccessoriesInr = targetQuote.accessoriesBundleInr,
            onDismiss = { accessoryTargetQuote = null },
        )
    }

    passDialogQuote?.let { lockedQuote ->
        ShowroomDeliveryPassDialog(
            quote = lockedQuote,
            onDismiss = { passDialogQuote = null },
        )
    }
}

@Composable
private fun DealershipQuoteBreakdownCard(
    quote: DealershipQuoteItem,
    bookedSlot: TestDriveSlotInfo?,
    inrFormat: NumberFormat,
    onBookTestDrive: (DealershipQuoteItem) -> Unit,
    onOpenEmi: (DealershipQuoteItem) -> Unit,
    onOpenFinanceCompare: (DealershipQuoteItem) -> Unit,
    onOpenTco: (DealershipQuoteItem) -> Unit,
    onOpenRtoVerify: (DealershipQuoteItem) -> Unit,
    onOpenRtoAuditor: (DealershipQuoteItem) -> Unit,
    onOpenBhCheck: (DealershipQuoteItem) -> Unit,
    onOpenFancyNumber: (DealershipQuoteItem) -> Unit,
    onOpenScrappage: (DealershipQuoteItem) -> Unit,
    onOpenInsuranceAudit: (DealershipQuoteItem) -> Unit,
    onOpenFourLayerInsurance: (DealershipQuoteItem) -> Unit,
    onOpenAccessoryUnbundle: (DealershipQuoteItem) -> Unit,
    onOpenAccessoryAudit: (DealershipQuoteItem) -> Unit,
    onOpenTimingAdvisor: (DealershipQuoteItem) -> Unit,
    onOpenBonusStacker: (DealershipQuoteItem) -> Unit,
    onOpenCommuteCalc: (DealershipQuoteItem) -> Unit,
    onOpenTaxLease: (DealershipQuoteItem) -> Unit,
    onOpenBookingProtection: (DealershipQuoteItem) -> Unit,
    onOpenPdiInspection: (DealershipQuoteItem) -> Unit,
    onOpenScorecard: () -> Unit,
    onOpenChat: (DealershipQuoteItem) -> Unit,
    onLockQuote: (String) -> Unit,
    strings: LocalizedUiStrings,
) {
    val context = LocalContext.current
    val lockedGreen = Color(0xFF2E7D32)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1B1B1B),
        border = BorderStroke(
            width = 1.dp,
            color = if (quote.isLockedForShowroomDelivery) Color(0xFF66BB6A) else Gold.copy(alpha = 0.5f),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = quote.dealershipName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        TextButton(
                            onClick = onOpenScorecard,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        ) {
                            Text("4.8 ★ Scorecard", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "${quote.area} • ${quote.variantAndColor}",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    text = "${strings.deliveryTimelineLabel}: ${quote.deliveryDays}d",
                    color = Gold,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            QuoteLineRow(strings.exShowroomLabel, "₹${inrFormat.format(quote.exShowroomInr)}")
            QuoteLineRow(
                strings.rtoTaxLabel,
                "₹${inrFormat.format(quote.rtoAndRegistrationInr)}",
                onActionClick = { onOpenRtoAuditor(quote) },
                actionLabel = "Verify RTO",
                onSecondaryActionClick = { onOpenBhCheck(quote) },
                secondaryActionLabel = "BH vs KA",
                onTertiaryActionClick = { onOpenFancyNumber(quote) },
                tertiaryActionLabel = "HSRP",
            )
            QuoteLineRow(
                strings.insuranceLabel,
                "₹${inrFormat.format(quote.insuranceInr - quote.insuranceDiscountInr)} (-₹${inrFormat.format(quote.insuranceDiscountInr)})",
                onActionClick = { onOpenInsuranceAudit(quote) },
                actionLabel = "Audit Cover",
                onSecondaryActionClick = { onOpenFourLayerInsurance(quote) },
                secondaryActionLabel = "4-Layer",
            )
            QuoteLineRow(
                strings.accessoriesLabel,
                "₹${inrFormat.format(quote.accessoriesBundleInr)}",
                onActionClick = { onOpenAccessoryAudit(quote) },
                actionLabel = "Unbundle",
            )
            QuoteLineRow(
                strings.dealerDiscountLabel,
                "-₹${inrFormat.format(quote.cashDiscountInr)}",
                valueColor = Color(0xFF66BB6A),
                onActionClick = { onOpenBonusStacker(quote) },
                actionLabel = "Bonuses",
                onSecondaryActionClick = { onOpenScrappage(quote) },
                secondaryActionLabel = "Scrap CoD",
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.finalOnRoadLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    TextButton(
                        onClick = { QuoteShareHelper.shareQuoteSummary(context, quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Share", color = Color.LightGray, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenTaxLease(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Tax/TCS", color = Color(0xFFE1BEE7), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenCommuteCalc(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Commute", color = Color(0xFF81C784), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenTimingAdvisor(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Timing", color = Color(0xFFFFB74D), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenTco(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("5-Yr Cost", color = Color(0xFF90CAF9), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenFinanceCompare(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("Loan/Cash", color = Color(0xFFA5D6A7), fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
                    }
                    TextButton(
                        onClick = { onOpenEmi(quote) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    ) {
                        Text("EMI", color = Gold, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                    Text(
                        text = "₹${inrFormat.format(quote.finalOnRoadInr)}",
                        color = Gold,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            bookedSlot?.let { slotInfo ->
                Text(
                    text = "Test Drive: ${slotInfo.day}, ${slotInfo.slot} (${slotInfo.mode})",
                    color = Color(0xFF90CAF9),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = { onOpenBookingProtection(quote) },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Text("Booking Shield", color = Gold, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { onOpenPdiInspection(quote) },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.9f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Text("PDI & VIN", color = Gold, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = { onLockQuote(quote.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (quote.isLockedForShowroomDelivery) lockedGreen else Gold,
                        contentColor = if (quote.isLockedForShowroomDelivery) White else Black,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (quote.isLockedForShowroomDelivery) strings.quoteLockedBadge else strings.lockQuoteLabel,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteLineRow(
    label: String,
    value: String,
    valueColor: Color = Color.LightGray,
    onActionClick: (() -> Unit)? = null,
    actionLabel: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onTertiaryActionClick: (() -> Unit)? = null,
    tertiaryActionLabel: String? = null,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            if (onActionClick != null && actionLabel != null) {
                TextButton(
                    onClick = onActionClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Text(actionLabel, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (onSecondaryActionClick != null && secondaryActionLabel != null) {
                TextButton(
                    onClick = onSecondaryActionClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Text(secondaryActionLabel, color = Color(0xFF90CAF9), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (onTertiaryActionClick != null && tertiaryActionLabel != null) {
                TextButton(
                    onClick = onTertiaryActionClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Text(tertiaryActionLabel, color = Color(0xFFA5D6A7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Preview
@Composable
fun EnquiriesScreenPreview() {
    IWANTTheme {
        EnquiriesScreen()
    }
}
