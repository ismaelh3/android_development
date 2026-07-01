package hu.ait.weatherapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val MidnightGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF050D1A),
        Color(0xFF0A1628),
        Color(0xFF0D2137),
        Color(0xFF0E3554)
    )
)

val GlassBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.07f),
        Color.White.copy(alpha = 0.02f)
    )
)

@Composable
fun PurpleGradientBackground(
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightGradient)
    ) {
        // Bottom-right teal glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(120.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00FFD1).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(Float.MAX_VALUE, Float.MAX_VALUE),
                        radius = 900f
                    )
                )
        )

        // Top-left blue glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(100.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0066FF).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(0f, 0f),
                        radius = 700f
                    )
                )
        )

        // Subtle center shimmer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(160.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00B4D8).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 600f
                    )
                )
        )

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF00FFD1).copy(alpha = 0.25f),
                        Color(0xFF0066FF).copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.04f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0A1628).copy(alpha = 0.75f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Box(
            modifier = Modifier.background(GlassBrush)
        ) {
            content()
        }
    }
}