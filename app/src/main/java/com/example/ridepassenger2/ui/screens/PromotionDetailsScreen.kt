package com.example.ridepassenger2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.remote.PromoOfferDto
import com.example.ridepassenger2.data.remote.PromoValidationResponse
import com.example.ridepassenger2.data.remote.RidaApi
import com.example.ridepassenger2.data.remote.RidaApiClient
import com.example.ridepassenger2.data.remote.ValidatePromoRequest
import com.example.ridepassenger2.data.repository.RideRepository
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.theme.RidaLightTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

private val PromoHeroStart = Color(0xFF0E2B22)
private val PromoHeroMid = Color(0xFF065F46)
private val PromoHeroEnd = Color(0xFF008F64)
private val PromoMintGlow = Color(0xFF34D399)
private val PromoMintSoft = Color(0xFFECF8F2)
private val PromoMintText = Color(0xFF365C4D)
private val PromoErrorRed = Color(0xFFD92D20)
private val PromoErrorBg = Color(0xFFFFF1F0)
private val PromoErrorBorder = Color(0xFFFECDD3)

@Composable
fun PromotionDetailsScreen(
    onBack: () -> Unit = {},
    onApply: (String) -> Unit = {},
    initialCode: String? = null,
    fare: Long? = null,
    api: RidaApi = RidaApiClient.api
) {
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val liveFareQuote by RideRepository.quoteTzs.collectAsState()
    val effectiveFare = (fare ?: liveFareQuote ?: 1000L).coerceAtLeast(1000L)

    val currentFare by rememberUpdatedState(effectiveFare)
    var isLoading by remember { mutableStateOf(true) }
    var availablePromos by remember { mutableStateOf<List<PromoOfferDto>>(emptyList()) }
    var selectedPromo by remember { mutableStateOf<PromoOfferDto?>(null) }
    var promoCodeInput by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }
    var isApplying by remember { mutableStateOf(false) }

    // Fetch live promotions from backend API
    LaunchedEffect(initialCode, effectiveFare) {
        try {
            isLoading = true
            isSuccess = false
            selectedPromo = null
            validationMessage = null
            val response = api.getAvailablePromos(fare = effectiveFare)
            availablePromos = response.promos

            if (!initialCode.isNullOrBlank()) {
                val matched = availablePromos.firstOrNull { it.code.equals(initialCode, ignoreCase = true) }
                if (matched != null) {
                    selectedPromo = matched
                } else {
                    try {
                        val valResp = api.validatePromo(
                            ValidatePromoRequest(code = initialCode, fare = effectiveFare)
                        )
                        if (valResp.valid) {
                            selectedPromo = valResp.promo ?: PromoOfferDto(
                                code = initialCode,
                                description = valResp.message.orEmpty(),
                                discountTzs = valResp.discountAmount,
                                finalFare = valResp.finalFare
                            )
                            isSuccess = true
                            validationMessage = "Code is eligible for this estimate. Discounts are not applied to bookings in this app yet."
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                    }
                }
            } else if (availablePromos.isNotEmpty()) {
                selectedPromo = availablePromos.first()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            validationMessage = "Could not fetch promotions. Check your network."
        } finally {
            isLoading = false
        }
    }

    fun submitPromoValidation() {
        if (isApplying || isLoading) return
        val requestedFare = effectiveFare
        val code = promoCodeInput.trim().uppercase()
        if (code.isBlank()) {
            validationMessage = "Please enter a promo code"
            isSuccess = false
            return
        }
        keyboardController?.hide()
        isApplying = true
        isSuccess = false
        scope.launch {
            try {
                isApplying = true
                validationMessage = null
                val response = api.validatePromo(
                    ValidatePromoRequest(code = code, fare = requestedFare)
                )
                if (requestedFare != currentFare || code != promoCodeInput.trim().uppercase()) {
                    isSuccess = false
                    validationMessage = "The code or fare changed. Check eligibility again."
                    return@launch
                }
                if (response.valid) {
                    isSuccess = true
                    selectedPromo = response.promo ?: PromoOfferDto(
                        code = code,
                        description = response.message ?: "Valid promo code",
                        discountTzs = response.discountAmount,
                        finalFare = response.finalFare
                    )
                    validationMessage = "Code is eligible for this estimate. Discounts are not applied to bookings in this app yet."
                } else {
                    isSuccess = false
                    validationMessage = response.message ?: "Invalid or expired promo code"
                }
            } catch (e: HttpException) {
                isSuccess = false
                val rawJson = e.response()?.errorBody()?.string()
                val parsedMsg = parsePromoErrorJson(rawJson)
                validationMessage = parsedMsg ?: "Validation error (${e.code()})"
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                isSuccess = false
                validationMessage = "Failed to validate promo code. Please check your connection."
            } finally {
                isApplying = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top navigation bar
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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

        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Promotions",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText
                )
                Text(
                    text = "Browse live offers or check whether a promo code is eligible.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpMutedText
                )
            }

            if (isLoading) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, HelpCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                    ) {
                        CircularProgressIndicator(
                            color = HelpGreen,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "Checking available promotions…",
                            style = MaterialTheme.typography.bodySmall,
                            color = HelpMutedText
                        )
                    }
                }
            } else {
                val promo = selectedPromo
                if (promo != null) {
                    PromoTicketHeroCard(promo = promo)

                    PromoSection(title = "OFFER DETAILS") {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                            OfferDetailRow("Promo code", promo.code.uppercase())
                            if (promo.maxDiscount != null) {
                                HorizontalDivider(color = HelpCardBorder.copy(alpha = 0.55f))
                                OfferDetailRow("Maximum discount", "TZS ${"%,d".format(promo.maxDiscount)}")
                            }
                            if (promo.minFare != null) {
                                HorizontalDivider(color = HelpCardBorder.copy(alpha = 0.55f))
                                OfferDetailRow("Minimum fare", "TZS ${"%,d".format(promo.minFare)}")
                            }
                            if (promo.finalFare != null) {
                                HorizontalDivider(color = HelpCardBorder.copy(alpha = 0.55f))
                                OfferDetailRow("Estimated final fare", "TZS ${"%,d".format(promo.finalFare)}")
                            }
                            if (!promo.expiresAt.isNullOrBlank()) {
                                HorizontalDivider(color = HelpCardBorder.copy(alpha = 0.55f))
                                OfferDetailRow("Valid until", promo.expiresAt.take(10))
                            }
                        }
                    }
                } else {
                    PromoEmptyHeroCard()
                }

                if (availablePromos.size > 1) {
                    PromoSection(title = "AVAILABLE OFFERS (${availablePromos.size})") {
                        availablePromos.forEachIndexed { index, item ->
                            val isSelected = item.code.equals(selectedPromo?.code, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) PromoMintSoft.copy(alpha = 0.7f) else Color.White)
                                    .clickable(role = Role.Button) {
                                        selectedPromo = item
                                        isSuccess = false
                                        validationMessage = null
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) HelpGreen else PromoMintSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RidaIcon(
                                        icon = RidaIcons.Promotions,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else HelpGreen,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = item.code.uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HelpTitleText
                                    )
                                    if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = HelpMutedText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(HelpGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RidaIcon(
                                            icon = RidaIcons.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            if (index < availablePromos.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                                    color = HelpCardBorder.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }

                // Promo code check card (single text input inside scroll container)
                PromoSection(title = "CHECK A PROMO CODE") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = promoCodeInput,
                            onValueChange = {
                                promoCodeInput = it
                                isSuccess = false
                                validationMessage = null
                            },
                            placeholder = {
                                Text(
                                    text = "Enter promo code (e.g. RIDA20)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = HelpMutedText.copy(alpha = 0.75f)
                                )
                            },
                            leadingIcon = {
                                RidaIcon(
                                    icon = RidaIcons.Promotions,
                                    contentDescription = null,
                                    tint = HelpGreen,
                                    modifier = Modifier.size(19.dp)
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = LocalTextStyle.current.copy(
                                color = HelpTitleText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitPromoValidation() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = HelpTitleText,
                                unfocusedTextColor = HelpTitleText,
                                focusedBorderColor = HelpGreen,
                                unfocusedBorderColor = HelpCardBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = HelpPageBg,
                                cursorColor = HelpGreen
                            )
                        )

                        AnimatedVisibility(
                            visible = !validationMessage.isNullOrBlank(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            validationMessage?.let { msg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { liveRegion = LiveRegionMode.Polite }
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSuccess) PromoMintSoft else PromoErrorBg)
                                        .border(
                                            1.dp,
                                            if (isSuccess) HelpGreen.copy(alpha = 0.24f) else PromoErrorBorder,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RidaIcon(
                                        icon = if (isSuccess) RidaIcons.Check else RidaIcons.Info,
                                        contentDescription = null,
                                        tint = if (isSuccess) HelpGreen else PromoErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSuccess) PromoMintText else PromoErrorRed,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { submitPromoValidation() },
                            enabled = !isApplying && !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HelpGreen,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 0.dp
                            )
                        ) {
                            if (isApplying) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (isSuccess) "Code eligible (preview)" else "Check promo eligibility",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PromoSection(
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
private fun PromoTicketHeroCard(promo: PromoOfferDto) {
    val discountDisplay = when {
        promo.discountPercent != null -> "${promo.discountPercent}% off"
        promo.discountTzs != null -> "TZS ${"%,d".format(promo.discountTzs)} off"
        promo.discountAmount != null -> "TZS ${"%,d".format(promo.discountAmount)} off"
        else -> promo.title ?: "Discount Offer"
    }
    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = Color(0x28064E3B),
                spotColor = Color(0x36064E3B)
            )
            .clip(cardShape)
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(PromoHeroStart, PromoHeroMid, PromoHeroEnd),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PromoMintGlow.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.width * 0.56f
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.88f, size.height * 0.14f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = cardShape
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    RidaIcon(
                        icon = RidaIcons.Promotions,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = promo.code.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PromoHeroStart,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = discountDisplay,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = promo.description.ifBlank { promo.title ?: "Active ride promotion" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }

            // Perforated ticket divider
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            ) {
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = promo.expiresAt?.take(10)?.let { "Expires $it" } ?: "Rida ride offer",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f)
                )
                promo.finalFare?.let { finalAmount ->
                    Text(
                        text = "Est. TZS ${"%,d".format(finalAmount)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = PromoMintGlow
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoEmptyHeroCard() {
    val cardShape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White, PromoMintSoft.copy(alpha = 0.82f))
                )
            )
            .border(1.dp, HelpCardBorder, cardShape)
            .padding(horizontal = 24.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, HelpGreen.copy(alpha = 0.20f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = RidaIcons.Promotions,
                contentDescription = null,
                tint = HelpGreen,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = "No automatic offers active",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = HelpTitleText,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Have a promo code? Enter it below to check eligibility against your fare estimate.",
            style = MaterialTheme.typography.bodySmall,
            color = PromoMintText,
            textAlign = TextAlign.Center
        )
    }
}

private fun parsePromoErrorJson(json: String?): String? {
    if (json.isNullOrBlank()) return null
    return try {
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(PromoValidationResponse::class.java)
        val resp = adapter.fromJson(json)
        resp?.fields?.get("fare")
            ?: resp?.fields?.get("code")
            ?: resp?.error
            ?: resp?.message
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun OfferDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = HelpMutedText
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = HelpTitleText
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PromotionDetailsScreenPreview() {
    RidaLightTheme {
        PromotionDetailsScreen()
    }
}
