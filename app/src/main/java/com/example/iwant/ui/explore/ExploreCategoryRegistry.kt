package com.example.iwant.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.components.IWantAppLanguage
import com.example.iwant.ui.theme.LocalIWantPalette

enum class ExploreGroupCategory(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val icon: ImageVector,
    val subItemsEn: List<String>,
    val subItemsKn: List<String>,
) {
    CONSTRUCTION_MATERIALS(
        id = "construction_materials",
        titleEn = "Construction Materials",
        titleKn = "ನಿರ್ಮಾಣ ಸಾಮಗ್ರಿಗಳು",
        icon = Icons.Rounded.Construction,
        subItemsEn = listOf("Cement & Steel (TMT)", "M-Sand & P-Sand", "Bricks & Concrete Blocks", "Tiles, Paint & Plumbing"),
        subItemsKn = listOf("ಸಿಮೆಂಟ್ ಮತ್ತು ಸ್ಟೀಲ್", "ಎಂ-ಸ್ಯಾಂಡ್ & ಪಿ-ಸ್ಯಾಂಡ್", "ಇಟ್ಟಿಗೆ ಮತ್ತು ಬ್ಲಾಕ್‌ಗಳು", "ಟೈಲ್ಸ್, ಪೇಂಟ್ & ಪ್ಲಂಬಿಂಗ್"),
    ),
    TRAVELS_AND_STAYS(
        id = "travels_stays",
        titleEn = "Travels & Stays",
        titleKn = "ಟ್ರಾವೆಲ್ಸ್ ಮತ್ತು ಸ್ಟೇಗಳು",
        icon = Icons.Rounded.FlightTakeoff,
        subItemsEn = listOf("Car, Bike & Bus Rentals", "Budget & AC Train / Flights", "Hotels & Homestays", "Beach-Near Stays"),
        subItemsKn = listOf("ಕಾರ್, ಬೈಕ್ & ಬಸ್", "ರೈಲು ಮತ್ತು ವಿಮಾನ ಟಿಕೆಟ್", "ಹೋಟೆಲ್ ಮತ್ತು ಹೋಂಸ್ಟೇ", "ಬೀಚ್ ಹತ್ತಿರದ ಸ್ಟೇಗಳು"),
    ),
    WATER(
        id = "water",
        titleEn = "Water",
        titleKn = "ನೀರು (ವಾಟರ್)",
        icon = Icons.Rounded.WaterDrop,
        subItemsEn = listOf("20L Mineral Cans", "Water Tanker Delivery", "RO Purifier Service", "Borewell Drilling & Testing"),
        subItemsKn = listOf("20L ಕ್ಯಾನಿಸ್ಟರ್", "ವಾಟರ್ ಟ್ಯಾಂಕರ್ ಸರಬರಾಜು", "RO ಪ್ಯೂರಿಫೈಯರ್ ಸೇವೆ", "ಬೋರ್‌ವೆಲ್ ಕೊರೆಯುವಿಕೆ"),
    ),
    HOME_SERVICES(
        id = "home_services",
        titleEn = "Home Services",
        titleKn = "ಹೋಮ್ ಸರ್ವಿಸ್",
        icon = Icons.Rounded.HomeRepairService,
        subItemsEn = listOf("Electrician & Plumber", "AC, RO & Appliance Repair", "Deep Home Cleaning", "Painting & Pest Control"),
        subItemsKn = listOf("ಎಲೆಕ್ಟ್ರಿಷಿಯನ್ & ಪ್ಲಂಬರ್", "AC, RO & ಉಪಕರಣ ರಿಪೇರಿ", "ಮನೆ ಡೀಪ್ ಕ್ಲೀನಿಂಗ್", "ಪೇಂಟಿಂಗ್ & ಪೆಸ್ಟ್ ಕಂಟ್ರೋಲ್"),
    ),
    VEHICLES_ALL(
        id = "bikes_cars_vehicles",
        titleEn = "Bikes, Cars & Vehicles",
        titleKn = "ಬೈಕ್, ಕಾರ್ ಮತ್ತು ವಾಹನಗಳು",
        icon = Icons.Rounded.DirectionsCar,
        subItemsEn = listOf("Bikes & Scooters (On-Road)", "Cars & SUVs (Dealer Quotes)", "Commercial & EV Vehicles", "Insurance, Accessories & EMI"),
        subItemsKn = listOf("ಬೈಕ್ ಮತ್ತು ಸ್ಕೂಟರ್", "ಕಾರ್ ಮತ್ತು SUV ದರಗಳು", "ಕಮರ್ಷಿಯಲ್ & EV ವಾಹನಗಳು", "ಇನ್ಶೂರೆನ್ಸ್, ಆಕ್ಸೆಸರಿ & EMI"),
    ),
    ELECTRONICS_ALL(
        id = "electronics_gadgets",
        titleEn = "Smartphones, Laptops & Electronics",
        titleKn = "ಸ್ಮಾರ್ಟ್‌ಫೋನ್, ಲ್ಯಾಪ್‌ಟಾಪ್ & ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್",
        icon = Icons.Rounded.Devices,
        subItemsEn = listOf("Smartphones & Tablets", "Laptops & Accessories", "Headphones, Earbuds & Audio", "TVs & Home Appliances"),
        subItemsKn = listOf("ಸ್ಮಾರ್ಟ್‌ಫೋನ್ & ಟ್ಯಾಬ್ಲೆಟ್", "ಲ್ಯಾಪ್‌ಟಾಪ್ & ಆಕ್ಸೆಸರಿಗಳು", "ಹೆಡ್‌ಫೋನ್ & ಇಯರ್‌ಬಡ್ಸ್", "ಟಿವಿ & ಗೃಹೋಪಯೋಗಿ ವಸ್ತುಗಳು"),
    ),
    ;

    fun title(language: IWantAppLanguage): String =
        if (language == IWantAppLanguage.KANNADA) titleKn else titleEn

    fun subItems(language: IWantAppLanguage): List<String> =
        if (language == IWantAppLanguage.KANNADA) subItemsKn else subItemsEn
}

@Composable
fun ExploreCategoryStripAndDrawer(
    selectedCategory: ExploreGroupCategory,
    onCategorySelected: (ExploreGroupCategory) -> Unit,
    selectedSubItem: String?,
    onSubItemSelected: (String?) -> Unit,
    language: IWantAppLanguage = IWantAppLanguage.ENGLISH,
) {
    val palette = LocalIWantPalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Horizontal 6-Category Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExploreGroupCategory.entries.forEach { category ->
                val isSelected = category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onCategorySelected(category)
                        onSubItemSelected(null)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = {
                        Text(
                            text = category.title(language),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.gold,
                        selectedLabelColor = if (palette.isDark) Color.Black else Color.White,
                        selectedLeadingIconColor = if (palette.isDark) Color.Black else Color.White,
                        containerColor = palette.surface,
                        labelColor = palette.primaryText,
                        iconColor = palette.gold,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = palette.borderColor,
                    ),
                )
            }
        }

        // Active Category Sub-Filter Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.borderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = selectedCategory.icon,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = selectedCategory.title(language),
                        color = palette.gold,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    selectedCategory.subItems(language).forEach { subLabel ->
                        val active = selectedSubItem == subLabel
                        SuggestionChip(
                            onClick = {
                                onSubItemSelected(if (active) null else subLabel)
                            },
                            label = {
                                Text(
                                    text = subLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) {
                                        if (palette.isDark) Color.Black else Color.White
                                    } else {
                                        palette.primaryText
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (active) palette.gold else palette.elevatedSurface,
                            ),
                            border = BorderStroke(1.dp, palette.borderColor),
                        )
                    }
                }
            }
        }
    }
}
