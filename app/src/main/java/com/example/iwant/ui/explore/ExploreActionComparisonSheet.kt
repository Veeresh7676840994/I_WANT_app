package com.example.iwant.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.iwant.ui.components.IWantAppLanguage
import com.example.iwant.ui.theme.LocalIWantPalette

data class VendorRateRow(
    val vendorEn: String,
    val vendorKn: String,
    val detailEn: String,
    val detailKn: String,
    val price: String,
    val isBestOffer: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreActionComparisonSheet(
    item: ExploreListingItem,
    language: IWantAppLanguage,
    onDismiss: () -> Unit,
    onLockOffer: (String) -> Unit,
) {
    val palette = LocalIWantPalette.current
    var lockedVendor by remember { mutableStateOf<String?>(null) }

    val rows = remember(item.id) {
        when (item.actionType) {
            ExploreActionType.BULK_MATERIAL_QUOTE -> listOf(
                VendorRateRow("Peenya Wholesale Yard", "ಪೀಣ್ಯ ಹೋಲ್‌ಸೇಲ್ ಯಾರ್ಡ್", "Free tipper unloading within 15 km", "15 km ಒಳಗೆ ಉಚಿತ ಅನ್‌ಲೋಡಿಂಗ್", item.priceDisplay, true),
                VendorRateRow("Yelahanka Builders Hub", "ಯಲಹಂಕ ಬಿಲ್ಡರ್ಸ್ ಹಬ್", "Same-day GST invoice & weighbridge slip", "ಅದೇ ದಿನ GST ಬಿಲ್ & ವೇಬ್ರಿಡ್ಜ್ ಸ್ಲಿಪ್", "+ ₹15"),
                VendorRateRow("Electronic City Depot", "ಎಲೆಕ್ಟ್ರಾನಿಕ್ ಸಿಟಿ ಡಿಪೋ", "Bulk credit & crane unloading available", "ಬಲ್ಕ್ ಕ್ರೆಡಿಟ್ & ಕ್ರೇನ್ ಸೌಲಭ್ಯ", "+ ₹25"),
            )
            ExploreActionType.FARE_AND_STAY_COMPARE -> listOf(
                VendorRateRow("KSRTC / Budget Train Direct", "KSRTC / ಬಜೆಟ್ ರೈಲು ದರ", "Zero convenience fee • Direct platform fare", "ಶೂನ್ಯ ಹೆಚ್ಚುವರಿ ಶುಲ್ಕ • ನೇರ ಟಿಕೆಟ್ ದರ", item.priceDisplay, true),
                VendorRateRow("AC Sleeper / Express Option", "AC ಸ್ಲೀಪರ್ / ಎಕ್ಸ್‌ಪ್ರೆಸ್", "Confirmed berth + flexible boarding", "ಖಚಿತ ಸೀಟ್ + ಸುಲಭ ಬೋರ್ಡಿಂಗ್", "₹1,190"),
                VendorRateRow("Beach-Near Stay + Bike Combo", "ಬೀಚ್ ಹತ್ತಿರದ ಸ್ಟೇ + ಬೈಕ್", "200m to shore • Morning check-in", "ಬೀಚ್‌ಗೆ 200m ಹತ್ತಿರ • ಬೆಳಿಗ್ಗೆ ಚೆಕ್-ಇನ್", "₹1,850"),
            )
            else -> listOf(
                VendorRateRow("Bengaluru Brand Store Quote", "ಬೆಂಗಳೂರು ಬ್ರಾಂಡ್ ಸ್ಟೋರ್ ದರ", "Instant bank cashback + store pickup", "ತಕ್ಷಣ ಬ್ಯಾಂಕ್ ಕ್ಯಾಶ್‌ಬ್ಯಾಕ್ + ಸ್ಟೋರ್ ಪಿಕಪ್", item.priceDisplay, true),
                VendorRateRow("SP Road Authorized Partner", "SP ರೋಡ್ ಅಧಿಕೃತ ಮಳಿಗೆ", "Extended 1-yr warranty + free accessories", "ಹೆಚ್ಚುವರಿ 1 ವರ್ಷ ವಾರಂಟಿ + ಆಕ್ಸೆಸರಿ", "+ ₹400"),
                VendorRateRow("Online Marketplace Baseline", "ಆನ್‌ಲೈನ್ ಮಾರ್ಕೆಟ್‌ಪ್ಲೇಸ್ ದರ", "2-day delivery • Standard warranty", "2 ದಿನಗಳಲ್ಲಿ ಡೆಲಿವರಿ • ಸಾಮಾನ್ಯ ವಾರಂಟಿ", "+ ₹850"),
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.title(language),
                        color = palette.gold,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.title(language),
                        color = palette.primaryText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.secondaryText)
                }
            }

            rows.forEach { row ->
                val vendorName = if (language == IWantAppLanguage.KANNADA) row.vendorKn else row.vendorEn
                val detailText = if (language == IWantAppLanguage.KANNADA) row.detailKn else row.detailEn
                val isLocked = lockedVendor == vendorName

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.elevatedSurface,
                    border = BorderStroke(
                        width = if (row.isBestOffer || isLocked) 1.5.dp else 1.dp,
                        color = if (row.isBestOffer || isLocked) palette.gold else palette.borderColor,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = vendorName,
                                color = palette.primaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = detailText,
                                color = palette.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }

                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = row.price,
                                color = palette.accentGreen,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Button(
                                onClick = {
                                    lockedVendor = vendorName
                                    onLockOffer(vendorName)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLocked) palette.accentGreen else palette.gold,
                                    contentColor = if (palette.isDark && !isLocked) Color.Black else Color.White,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                if (isLocked) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (isLocked) {
                                        if (language == IWantAppLanguage.KANNADA) "ಲಾಕ್ ಆಗಿದೆ" else "Locked"
                                    } else {
                                        if (language == IWantAppLanguage.KANNADA) "ದರ ಲಾಕ್ ಮಾಡಿ" else "Lock Rate"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
