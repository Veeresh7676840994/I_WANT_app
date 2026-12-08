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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.components.rememberMultimodalSearchController
import com.example.iwant.ui.home.HomeExploreCategoriesGrid
import com.example.iwant.ui.localization.AppStrings
import com.example.iwant.ui.localization.LocalizedUiStrings
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold

@Composable
fun HomeScreen(
    onExecuteSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    strings: LocalizedUiStrings = AppStrings.forCode("en"),
) {
    var queryInput by remember { mutableStateOf("") }

    val multimodal = rememberMultimodalSearchController(
        onVoiceResult = { spoken ->
            queryInput = spoken
            onExecuteSearch(spoken)
        },
        onCameraCaptured = {
            val visualQuery = queryInput.trim().ifEmpty { "camera item match" }
            onExecuteSearch(visualQuery)
        },
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = strings.appName,
            color = Gold,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = strings.tagline,
            color = Color.LightGray,
            style = MaterialTheme.typography.labelMedium,
        )

        OutlinedTextField(
            value = queryInput,
            onValueChange = { queryInput = it },
            placeholder = { Text(strings.searchPlaceholder) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = multimodal.launchMic) {
                        Icon(Icons.Rounded.Mic, contentDescription = "Voice Search", tint = Gold)
                    }
                    IconButton(onClick = multimodal.launchCamera) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = "Camera Search", tint = Gold)
                    }
                    IconButton(onClick = {
                        val q = queryInput.trim().ifEmpty { "Explore Trending Options" }
                        onExecuteSearch(q)
                    }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Gold)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                val q = queryInput.trim().ifEmpty { "Explore Trending Options" }
                onExecuteSearch(q)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(strings.searchNow, fontWeight = FontWeight.Bold)
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = {
                    val aiQuery = if (queryInput.isBlank()) "AI best commuter bike Bengaluru" else "AI $queryInput"
                    onExecuteSearch(aiQuery)
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ask AI", color = Gold, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { onExecuteSearch("AI budget deals Bengaluru") },
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(strings.chipAiDeals, color = Color.White)
            }
        }

        HomeExploreCategoriesGrid(
            onCategoryClick = { category ->
                onExecuteSearch(category.titleEn)
            }
        )
    }
}
