package com.example.iwant.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.ui.theme.Black
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    onBackClick: () -> Unit = {},
    onCompareClick: () -> Unit = {},
    onEnquiryClick: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details", color = White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = White,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share */ }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = White,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Black),
            )
        },
        bottomBar = {
            DetailsBottomActionRow(
                onCompareClick = onCompareClick,
                onEnquiryClick = onEnquiryClick,
            )
        },
        containerColor = Black,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
        ) {
            // 1. Hero Image Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(DarkGrey),
                contentAlignment = Alignment.Center,
            ) {
                Text("Product Image Gallery", color = White.copy(alpha = 0.5f))
            }

            // 2. Title & Pricing
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Yamaha FZ-S V4", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("₹1,29,500", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("On-Road Price", color = White.copy(alpha = 0.6f), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Verification & Seller
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = Gold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verified Dealership: Yamaha Motors Bengaluru", color = White, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = DarkGrey)
                Spacer(modifier = Modifier.height(24.dp))

                // 4. Specifications
                Text("Key Specifications", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                SpecRow("Engine Capacity", "149 cc")
                SpecRow("Mileage", "46 kmpl")
                SpecRow("Availability", "In Stock - Delivery in 2 days")

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = DarkGrey)
                Spacer(modifier = Modifier.height(24.dp))

                // 5. Price Intelligence Widget
                PriceIntelligenceWidget()
            }
        }
    }
}

@Composable
fun SpecRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, color = White.copy(alpha = 0.6f))
        Text(text = value, color = White, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PriceIntelligenceWidget(
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DarkGrey,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("✦ Price Intelligence", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("This price is 3% lower than the 30-day average.", color = White, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { /* Setup Price Alert */ },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold),
            ) {
                Text("Set Price Drop Alert")
            }
        }
    }
}

@Composable
fun DetailsBottomActionRow(
    modifier: Modifier = Modifier,
    onCompareClick: () -> Unit = {},
    onEnquiryClick: () -> Unit = {},
) {
    Surface(
        color = DarkGrey,
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedButton(
                onClick = onCompareClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                border = androidx.compose.foundation.BorderStroke(1.dp, White.copy(alpha = 0.3f)),
            ) {
                Text("Compare")
            }
            Button(
                onClick = onEnquiryClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
            ) {
                Text("Send Enquiry", color = Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview
@Composable
fun ProductDetailsScreenPreview() {
    IWANTTheme {
        ProductDetailsScreen()
    }
}
