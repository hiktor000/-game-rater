package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// --- GLASSMORPHISM MODIFIER & CUSTOM CARD ---
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderStroke: BorderStroke? = BorderStroke(1.dp, GlassBorder),
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .shadow(12.dp, shape = shape, clip = false)
            .graphicsLayer {
                // visual depth
                shadowElevation = 8f
            },
        colors = CardDefaults.cardColors(
            containerColor = GlassBg
        ),
        shape = shape,
        border = borderStroke
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

// --- NEON GLOWING GRADIENT BUTTON ---
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "neon_button",
    isEnabled: Boolean = true,
    glowColor: Color = NeonPurple,
    containerColor: Color = NeonPurple
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon_glow")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .testTag(testTag)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(enabled = isEnabled, onClick = onClick)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(containerColor, NeonPink)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.Transparent)),
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Blur Glow behind the button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(8.dp)
                .background(glowColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        )

        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

// --- DYNAMIC RATING GAUGE ---
@Composable
fun RatingGauge(
    score: Double, // out of 10
    modifier: Modifier = Modifier,
    size: Dp = 60.dp
) {
    val progress = score.toFloat() / 10f
    val color = when {
        score >= 9.0 -> NeonCyan
        score >= 7.5 -> NeonPurple
        score >= 5.0 -> NeonPink
        else -> AlertRed
    }

    Box(
        modifier = modifier
            .size(size)
            .background(DarkBg.copy(alpha = 0.8f), CircleShape)
            .border(2.dp, Brush.radialGradient(listOf(color, Color.Transparent)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = color,
            strokeWidth = 4.dp,
            trackColor = color.copy(alpha = 0.15f),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1f", score),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontSize = (size.value * 0.28).sp
                )
            )
            Text(
                text = "10",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = (size.value * 0.16).sp,
                    color = TextMuted
                )
            )
        }
    }
}

// --- CUSTOM STAR RATING DISPLAY ---
@Composable
fun StarRatingBar(
    rating: Double, // out of 5
    modifier: Modifier = Modifier,
    starsColor: Color = StarGold,
    size: Dp = 16.dp
) {
    val filledStars = rating.toInt()
    val hasHalfStar = (rating - filledStars) >= 0.5
    val emptyStars = 5 - filledStars - (if (hasHalfStar) 1 else 0)

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(filledStars) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = starsColor,
                modifier = Modifier.size(size)
            )
        }
        if (hasHalfStar) {
            Icon(
                imageVector = Icons.Outlined.StarHalf,
                contentDescription = null,
                tint = starsColor,
                modifier = Modifier.size(size)
            )
        }
        repeat(emptyStars) {
            Icon(
                imageVector = Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(size)
            )
        }
    }
}

// --- INTERACTIVE STAR RATING PICKER ---
@Composable
fun InteractiveStarRating(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    starSize: Dp = 32.dp
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "Star $i",
                tint = if (i <= rating) StarGold else TextMuted,
                modifier = Modifier
                    .size(starSize)
                    .clickable { onRatingChanged(i) }
                    .padding(4.dp)
            )
        }
    }
}

// --- DEVELOPER SIGNATURE (BY AHMED GRAIRI) ---
@Composable
fun DeveloperSignature(
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sig_glow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "By Ahmed Grairi",
            style = if (isLarge) {
                MaterialTheme.typography.titleLarge.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = NeonPink,
                    letterSpacing = 2.sp
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan.copy(alpha = alpha),
                    letterSpacing = 1.5.sp
                )
            },
            textAlign = TextAlign.Center,
            modifier = Modifier
                .graphicsLayer {
                    shadowElevation = 4f
                }
                .drawBehind {
                    // Underline glow effect
                }
        )
    }
}

// --- SHIMMER SKELETON LOADER ---
@Composable
fun ShimmerPlaceholder(
    modifier: Modifier = Modifier,
    height: Dp,
    width: Dp = Dp.Unspecified,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    val shimmerColors = listOf(
        DarkSurface,
        GlassBorder.copy(alpha = 0.3f),
        DarkSurface
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "translate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = androidx.compose.ui.geometry.Offset(10f, 10f),
        end = androidx.compose.ui.geometry.Offset(translateAnim, translateAnim)
    )

    Box(
        modifier = modifier
            .then(if (width != Dp.Unspecified) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height)
            .clip(shape)
            .background(brush)
    )
}
