package com.example.ridepassenger2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.local.AppPrefs
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.theme.RidaLightTheme
import kotlinx.coroutines.launch

private val PayWalletSleeveTop = Color(0xFF222427)
private val PayWalletSleeveBottom = Color(0xFF141618)
private val PayWalletMuted = Color(0xFF8C929A)
private val PayMintGlow = Color(0xFF34D399)
private val PayMintSoft = Color(0xFFECF8F2)
private val PayMintText = Color(0xFF365C4D)
private val PayUnavailableBg = Color(0xFFF3F6F5)
private val PayUnavailableBorder = Color(0xFFE1E8E5)
private val PayUnavailableText = Color(0xFF5A6B64)
private val PayNoticeBg = Color(0xFFFFFBEB)
private val PayNoticeBorder = Color(0xFFFDE68A)
private val PayNoticeAccent = Color(0xFFB45309)

/**
 * Payment methods overview — light-emerald wallet layout persisted via AppPrefs.
 * Cash is the only active rail; digital rails remain honestly marked unavailable.
 */
@Composable
fun PaymentMethodsScreen(
    onBack: () -> Unit = {},
    onAddMethod: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current by AppPrefs.payment(context).collectAsState(initial = "Cash")

    PaymentMethodsScreenContent(
        activeMethod = current,
        onBack = onBack,
        onSelectCash = {
            scope.launch { AppPrefs.setPayment(context, "Cash") }
        }
    )
}

@Composable
private fun PaymentMethodsScreenContent(
    activeMethod: String,
    onBack: () -> Unit = {},
    onSelectCash: () -> Unit = {}
) {
    var unavailableNotice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top navigation row
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, HelpCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClickLabel = "Back", onClick = onBack)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    RidaIcon(
                        icon = RidaIcons.Back,
                        contentDescription = "Back",
                        tint = HelpTitleText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            RidaLogo(green = HelpGreen)
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Payments",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = HelpTitleText
                    )
                    Text(
                        text = "Manage how you pay for rides and shared trips.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HelpMutedText
                    )
                }
            }

            item(key = "hero") {
                ActiveCashPassCard(
                    method = activeMethod,
                    onClick = {
                        unavailableNotice = null
                        onSelectCash()
                    }
                )
            }

            item(key = "available") {
                PaymentSection(title = "AVAILABLE METHOD") {
                    ActivePaymentMethodRow(
                        icon = RidaIcons.Cash,
                        title = "Cash",
                        subtitle = "Pay your driver directly after each ride",
                        selected = activeMethod.equals("Cash", ignoreCase = true),
                        onClick = {
                            unavailableNotice = null
                            onSelectCash()
                        }
                    )
                }
            }

            item(key = "other") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PaymentSection(title = "OTHER METHODS") {
                        UnavailablePaymentMethodRow(
                            icon = RidaIcons.MobileMoney,
                            title = "Mobile money",
                            subtitle = "M-Pesa, Airtel Money, Mixx by Yas",
                            onClick = {
                                unavailableNotice = "Mobile money payments are currently unavailable. Pay your driver in cash."
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                            color = HelpCardBorder.copy(alpha = 0.55f)
                        )
                        UnavailablePaymentMethodRow(
                            icon = RidaIcons.Payment,
                            title = "Debit or credit card",
                            subtitle = "Visa and Mastercard",
                            onClick = {
                                unavailableNotice = "Card payments are currently unavailable. Pay your driver in cash."
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = unavailableNotice != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        unavailableNotice?.let { notice ->
                            PaymentAvailabilityNotice(
                                message = notice,
                                onDismiss = { unavailableNotice = null }
                            )
                        }
                    }
                }
            }

            item(key = "info") {
                PaymentClarityCard()
            }
        }
    }
}

@Composable
private fun PaymentSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = HelpMutedText,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(1.dp, HelpCardBorder.copy(alpha = 0.9f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ActiveCashPassCard(
    method: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "cash_pass_scale"
    )
    val sleeveShape = RoundedCornerShape(30.dp)
    val innerCardShape = RoundedCornerShape(25.dp)

    // Matte obsidian wallet sleeve wrapping a luminous aurora-mesh payment card.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 20.dp,
                shape = sleeveShape,
                ambientColor = Color(0x2E000000),
                spotColor = Color(0x42000000)
            )
            .clip(sleeveShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(PayWalletSleeveTop, PayWalletSleeveBottom)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.03f)
                    )
                ),
                shape = sleeveShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = "Default payment method $method",
                onClick = onClick
            )
    ) {
        // Dark matte wallet pocket header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Wallet",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Default · $method on arrival",
                    fontSize = 12.5.sp,
                    color = PayWalletMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(PayMintGlow)
                )
                Text(
                    text = "Active",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1
                )
            }
        }

        // Luminous iridescent aurora mesh inner card tucked inside the sleeve.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 5.dp, end = 5.dp, bottom = 5.dp)
                .height(186.dp)
                .clip(innerCardShape)
                .drawBehind {
                    // Base warm sunset-to-violet diagonal sweep.
                    drawRect(
                        brush = Brush.linearGradient(
                            0.00f to Color(0xFFD96D56),
                            0.25f to Color(0xFFEF8248),
                            0.54f to Color(0xFFFFD972),
                            0.78f to Color(0xFFDA6962),
                            1.00f to Color(0xFF7B4CE0),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height * 0.65f)
                        )
                    )
                    // Deep electric cobalt anchor in the bottom-left for crisp white text contrast.
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.00f to Color(0xFF0A58FF),
                            0.42f to Color(0xFF235CEB).copy(alpha = 0.90f),
                            0.74f to Color(0xFF6B52DA).copy(alpha = 0.34f),
                            1.00f to Color.Transparent,
                            center = Offset(size.width * 0.06f, size.height * 0.94f),
                            radius = size.width * 0.64f
                        ),
                        radius = size.width * 0.64f,
                        center = Offset(size.width * 0.06f, size.height * 0.94f)
                    )
                    // Atmospheric coral-lavender veil in the top-left behind the frosted discs.
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE7865E).copy(alpha = 0.70f),
                                Color(0xFF9F5ED8).copy(alpha = 0.26f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.14f, size.height * 0.12f),
                            radius = size.width * 0.44f
                        ),
                        radius = size.width * 0.44f,
                        center = Offset(size.width * 0.14f, size.height * 0.12f)
                    )
                    // Sunlit golden diagonal beam down the center of the card.
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFEE9F).copy(alpha = 0.80f),
                                Color(0xFFFFCA62).copy(alpha = 0.36f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.56f, size.height * 0.44f),
                            radius = size.width * 0.48f
                        ),
                        radius = size.width * 0.48f,
                        center = Offset(size.width * 0.56f, size.height * 0.44f)
                    )
                    // Iridescent violet-indigo bloom along the right edge.
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF4B47EC).copy(alpha = 0.92f),
                                Color(0xFF8C49D8).copy(alpha = 0.64f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.97f, size.height * 0.72f),
                            radius = size.width * 0.44f
                        ),
                        radius = size.width * 0.44f,
                        center = Offset(size.width * 0.97f, size.height * 0.72f)
                    )
                    // Delicate top glass sheen.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.30f
                        )
                    )
                }
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.46f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = innerCardShape
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Overlapping frosted glass discs emblem in the top-left.
            FrostedDualDiscEmblem(
                modifier = Modifier.align(Alignment.TopStart)
            )

            // Sculptural display label & caption anchored in the bottom-left.
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = method,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-1).sp,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "TZS",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.5).sp,
                        color = Color.White.copy(alpha = 0.62f),
                        modifier = Modifier.padding(bottom = 3.dp),
                        maxLines = 1
                    )
                }
                Text(
                    text = "Pay driver on arrival · All rides",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FrostedDualDiscEmblem(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .width(48.dp)
            .height(30.dp)
    ) {
        val strokeWidth = 1.dp.toPx()
        val radius = (size.height / 2f) - strokeWidth
        val centerY = size.height / 2f
        val leftCenter = Offset(radius + strokeWidth, centerY)
        val rightCenter = Offset(size.width - radius - strokeWidth, centerY)

        // Left translucent frosted glass disc.
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.16f)
                )
            ),
            radius = radius,
            center = leftCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = radius,
            center = leftCenter,
            style = Stroke(width = strokeWidth)
        )

        // Right pearl-frosted glass disc overlapping the left disc.
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.84f),
                    Color.White.copy(alpha = 0.62f)
                )
            ),
            radius = radius,
            center = rightCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.90f),
            radius = radius,
            center = rightCenter,
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
private fun ActivePaymentMethodRow(
    icon: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 74.dp)
            .clickable(role = Role.Button, onClickLabel = title, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PayMintSoft, HelpGreen.copy(alpha = 0.12f))
                    )
                )
                .border(1.dp, HelpGreen.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = icon,
                contentDescription = null,
                tint = HelpGreen,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HelpTitleText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = HelpMutedText
            )
        }

        if (selected) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(PayMintSoft)
                    .border(1.dp, HelpGreen.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RidaIcon(
                    icon = RidaIcons.Check,
                    contentDescription = "Selected",
                    tint = HelpGreen,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Active",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HelpGreen
                )
            }
        }
    }
}

@Composable
private fun UnavailablePaymentMethodRow(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(role = Role.Button, onClickLabel = "$title unavailable", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(PayUnavailableBg)
                .border(1.dp, PayUnavailableBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = icon,
                contentDescription = null,
                tint = HelpMutedText,
                modifier = Modifier.size(21.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HelpTitleText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = HelpMutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PayUnavailableBg)
                .border(1.dp, PayUnavailableBorder, RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "Unavailable",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = PayUnavailableText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PaymentAvailabilityNotice(
    message: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clip(RoundedCornerShape(18.dp))
            .background(PayNoticeBg)
            .border(1.dp, PayNoticeBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RidaIcon(
            icon = RidaIcons.Info,
            contentDescription = null,
            tint = PayNoticeAccent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF78350F),
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "Dismiss notice", onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = RidaIcons.Close,
                contentDescription = "Dismiss",
                tint = PayNoticeAccent,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun PaymentClarityCard() {
    val cardShape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, PayMintSoft.copy(alpha = 0.72f))
                )
            )
            .border(1.dp, HelpCardBorder, cardShape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, HelpGreen.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                RidaIcon(
                    icon = RidaIcons.Safety,
                    contentDescription = null,
                    tint = HelpGreen,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = "Simple, transparent fares",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HelpTitleText
            )
        }

        PaymentClarityPoint(
            icon = RidaIcons.Check,
            text = "Estimated TZS fares are shown upfront before you request a ride."
        )
        PaymentClarityPoint(
            icon = RidaIcons.Info,
            text = "Pay your driver in cash on arrival. Digital payment methods are not enabled yet."
        )
    }
}

@Composable
private fun PaymentClarityPoint(
    icon: Int,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RidaIcon(
            icon = icon,
            contentDescription = null,
            tint = HelpGreen,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = PayMintText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(name = "Payments", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PaymentMethodsScreenPreview() {
    RidaLightTheme {
        PaymentMethodsScreenContent(activeMethod = "Cash")
    }
}

@Preview(name = "Small screen, large text", showBackground = true, widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun SmallPaymentMethodsPreview() {
    RidaLightTheme {
        PaymentMethodsScreenContent(activeMethod = "Cash")
    }
}
