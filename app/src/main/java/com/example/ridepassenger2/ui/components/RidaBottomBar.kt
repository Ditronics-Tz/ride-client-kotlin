package com.example.ridepassenger2.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Vertical clearance to reserve above system navigation insets so content clears the floating pill. */
val RidaBottomBarClearance = 96.dp

private val BarGreen = Color(0xFF008F64)
private val BarMintGlow = Color(0xFF00C878)
private val BarInactive = Color(0xFF54636D)
private val BarShape = RoundedCornerShape(36.dp)
private val IndicatorShape = RoundedCornerShape(28.dp)

private data class BottomTabSpec(
    val key: String,
    val label: String,
    val icon: Int,
    val onClick: () -> Unit
)

/**
 * Floating frosted-glass bottom navigation pill.
 * Floats directly over live content (map or scrolling lists) with translucent frost,
 * specular glass rim highlights, and a spring-animated sliding active glass lens.
 * Tabs: Home | Activity | Profile
 */
@Composable
fun RidaBottomBar(
    selected: String,
    onHome: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val norm = when (selected) {
        "History" -> "Activity"
        else -> selected
    }

    val tabs = listOf(
        BottomTabSpec("Home", "Home", RidaIcons.Home, onHome),
        BottomTabSpec("Activity", "Activity", RidaIcons.History, onActivity),
        BottomTabSpec("Profile", "Profile", RidaIcons.Account, onProfile)
    )

    val selectedIndex = tabs.indexOfFirst { it.key == norm }.coerceAtLeast(0)
    val indicatorPositionState = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_pill_indicator"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, top = 6.dp, end = 20.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = BarShape,
                    ambientColor = Color(0x280B2B22),
                    spotColor = Color(0x360B2B22)
                )
                .clip(BarShape)
                .drawBehind {
                    // Translucent frosted glass base so the map and cards show softly through.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.72f),
                                0.48f to Color(0xFFF1FBF7).copy(alpha = 0.56f),
                                1.0f to Color(0xFFEAF7F2).copy(alpha = 0.66f)
                            )
                        )
                    )
                    // Overhead specular sheen catching light along the upper curved glass edge.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.56f),
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.52f
                        )
                    )
                    // Soft refractive mint glow inside the glass tracking the active tab.
                    val glowCenterX = (indicatorPositionState.value + 0.5f) * (size.width / tabs.size)
                    val glowRadius = size.height * 1.15f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BarMintGlow.copy(alpha = 0.18f),
                                BarMintGlow.copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            center = Offset(glowCenterX, size.height * 0.55f),
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = Offset(glowCenterX, size.height * 0.55f)
                    )
                    // Subtle lower internal light bounce to give physical glass depth.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.24f)
                            ),
                            startY = size.height * 0.76f,
                            endY = size.height
                        )
                    )
                }
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color(0xFFC5E6DA).copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.82f)
                        )
                    ),
                    shape = BarShape
                )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            ) {
                val slotWidth = maxWidth / tabs.size
                val slotWidthPx = constraints.maxWidth.toFloat() / tabs.size

                // Sliding raised glass lens behind the active tab.
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((indicatorPositionState.value * slotWidthPx).roundToInt(), 0)
                        }
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(IndicatorShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.80f),
                                    BarMintGlow.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.95f),
                                    BarGreen.copy(alpha = 0.24f)
                                )
                            ),
                            shape = IndicatorShape
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        GlassTab(
                            label = tab.label,
                            icon = tab.icon,
                            selected = norm == tab.key,
                            onClick = tab.onClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTab(
    label: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) BarGreen else BarInactive,
        animationSpec = tween(durationMillis = 220),
        label = "glass_tab_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_tab_scale"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(IndicatorShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics {
                this.role = Role.Tab
                this.selected = selected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        RidaIcon(
            icon = icon,
            contentDescription = label,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            tint = tint
        )
        Text(
            text = label,
            color = tint,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
