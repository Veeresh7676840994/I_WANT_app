package com.example.iwant.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.ui.theme.Black
import com.example.iwant.ui.theme.DarkGrey
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme
import com.example.iwant.ui.theme.Red
import com.example.iwant.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
) {
    var aiPersonalizationPaused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Black),
    ) {
        TopAppBar(
            title = { Text("Profile", color = White, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Black),
            actions = {
                IconButton(onClick = { /* Settings */ }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = White,
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item { UserHeaderInfo() }
            item { MembershipCard() }
            item {
                AiMemoryControls(
                    isPaused = aiPersonalizationPaused,
                    onPauseToggle = { aiPersonalizationPaused = it },
                )
            }
            item { AccountActionsList() }
        }
    }
}

@Composable
fun UserHeaderInfo(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(DarkGrey, RoundedCornerShape(36.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Avatar",
                tint = White,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text("Veeresh M", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Bengaluru, Karnataka", color = White.copy(alpha = 0.6f), fontSize = 14.sp)
        }
    }
}

@Composable
fun MembershipCard(
    modifier: Modifier = Modifier,
) {
    Surface(
        color = DarkGrey,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Free Membership", color = Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Upgrade to Premium for advanced AI", color = White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            Button(
                onClick = { /* Upgrade */ },
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
            ) {
                Text("Upgrade", color = Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AiMemoryControls(
    isPaused: Boolean,
    onPauseToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text("AI Personalization & Memory", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = DarkGrey,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pause AI Personalization", color = White, fontSize = 16.sp)
                        Text(
                            text = "AI will stop learning from your new searches.",
                            color = White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                        )
                    }
                    Switch(
                        checked = isPaused,
                        onCheckedChange = onPauseToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Gold,
                            checkedTrackColor = Gold.copy(alpha = 0.5f),
                        ),
                    )
                }
                HorizontalDivider(color = Black)
                TextButton(
                    onClick = { /* Trigger Delete */ },
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Delete",
                        tint = Red,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Stored AI Preferences", color = Red, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun AccountActionsList(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProfileMenuItem(Icons.Default.Language, "Language & Region")
        ProfileMenuItem(Icons.Default.Payments, "Currency Preferences")
        ProfileMenuItem(Icons.AutoMirrored.Filled.Help, "Help & Support")
        ProfileMenuItem(Icons.AutoMirrored.Filled.ExitToApp, "Log Out", tint = Gold)
    }
    Spacer(modifier = Modifier.height(32.dp))
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    tint: Color = White,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { /* Handle action */ }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = tint, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Go",
            tint = White.copy(alpha = 0.3f),
        )
    }
}

@Preview
@Composable
fun ProfileScreenPreview() {
    IWANTTheme {
        ProfileScreen()
    }
}
