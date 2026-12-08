package com.example.iwant.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.components.IWantAppLanguage
import com.example.iwant.ui.theme.LocalIWantPalette

enum class ExploreMainCategory(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val icon: ImageVector,
) {
    CONSTRUCTION_MATERIALS(
        id = "construction_materials",
        titleEn = "Construction Materials",
        titleKn = "ನಿರ್ಮಾಣ ಸಾಮಗ್ರಿಗಳು",
        icon = Icons.Rounded.Construction,
    ),
    TRAVELS_AND_STAYS(
        id = "travels_stays",
        titleEn = "Travels & Stays",
        titleKn = "ಟ್ರಾವೆಲ್ಸ್ & ಸ್ಟೇಗಳು",
        icon = Icons.Rounded.FlightTakeoff,
    ),
    WATER(
        id = "water",
        titleEn = "Water",
        titleKn = "ನೀರು (ವಾಟರ್)",
        icon = Icons.Rounded.WaterDrop,
    ),
    HOME_SERVICES(
        id = "home_services",
        titleEn = "Home Services",
        titleKn = "ಹೋಮ್ ಸರ್ವಿಸ್",
        icon = Icons.Rounded.HomeRepairService,
    ),
    BIKES_CARS_VEHICLES(
        id = "bikes_cars_vehicles",
        titleEn = "Bikes, Cars & Vehicles",
        titleKn = "ಬೈಕ್, ಕಾರ್ & ವಾಹನಗಳು",
        icon = Icons.Rounded.DirectionsCar,
    ),
    ELECTRONICS_ALL(
        id = "electronics_all",
        titleEn = "Smartphones, Laptops, Headphones & Electronics",
        titleKn = "ಸ್ಮಾರ್ಟ್‌ಫೋನ್, ಲ್ಯಾಪ್‌ಟಾಪ್, ಹೆಡ್‌ಫೋನ್ & ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್",
        icon = Icons.Rounded.Devices,
    ),
    ;

    fun label(language: IWantAppLanguage): String =
        if (language == IWantAppLanguage.KANNADA) titleKn else titleEn
}

@Composable
fun HomeExploreCategoriesGrid(
    language: IWantAppLanguage = IWantAppLanguage.ENGLISH,
    onCategoryClick: (ExploreMainCategory) -> Unit,
) {
    val palette = LocalIWantPalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = if (language == IWantAppLanguage.KANNADA) "ವಿಭಾಗಗಳನ್ನು ಅನ್ವೇಷಿಸಿ" else "Explore Categories",
            color = palette.primaryText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        ExploreMainCategory.entries.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowItems.forEach { category ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(76.dp)
                            .clickable { onCategoryClick(category) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = category.label(language),
                                color = palette.primaryText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
