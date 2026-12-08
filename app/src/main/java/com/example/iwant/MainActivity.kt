package com.example.iwant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iwant.ui.navigation.IWantNavGraph
import com.example.iwant.ui.theme.Gold
import com.example.iwant.ui.theme.IWANTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IWANTTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    IWantNavGraph()
                }
            }
        }
    }
}

@Composable
fun SearchLogo(
    modifier: Modifier = Modifier,
    color: Color = Gold,
) {
    Canvas(modifier = modifier) {
        val centerOffset = Offset(size.width * 0.42f, size.height * 0.42f)
        val radius = size.width * 0.30f
        val strokeWidth = 4.dp.toPx()

        drawCircle(
            color = color,
            radius = radius,
            center = centerOffset,
            style = Stroke(width = strokeWidth),
        )

        val handleStart = Offset(
            centerOffset.x + (radius * 0.7071f),
            centerOffset.y + (radius * 0.7071f),
        )
        val handleEnd = Offset(
            size.width * 0.85f,
            size.height * 0.85f,
        )
        drawLine(
            color = color,
            start = handleStart,
            end = handleEnd,
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onSplashFinished: () -> Unit = {},
) {
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2000),
        )
        kotlinx.coroutines.delay(1000)
        onSplashFinished()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable { onSplashFinished() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SearchLogo(
            color = Gold,
            modifier = Modifier
                .size(80.dp)
                .alpha(alphaAnim.value),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "I WANT",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = Gold,
            modifier = Modifier.alpha(alphaAnim.value),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "One Search. Every Option. The Best Choice.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.alpha(alphaAnim.value),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    IWANTTheme {
        SplashScreen()
    }
}
