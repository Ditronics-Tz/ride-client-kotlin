package com.example.ridepassenger2.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.navigation.SmoothNavEasing
import com.example.ridepassenger2.ui.theme.RidaLightTheme

private val LegalMintSoft = Color(0xFFECF8F2)
private val LegalMintText = Color(0xFF365C4D)

private data class LegalSectionContent(
    val heading: String,
    val body: String
)

private enum class LegalDocument(
    val title: String,
    val subtitle: String,
    val icon: Int,
    val badge: String,
    val sections: List<LegalSectionContent>
) {
    TERMS(
        title = "Terms of service",
        subtitle = "Booking rules, fares and rider responsibilities",
        icon = RidaIcons.Document,
        badge = "Terms",
        sections = listOf(
            LegalSectionContent(
                heading = "Using Rida",
                body = "Rida connects passengers with independent drivers for private and shared rides. Keep your account details accurate and do not share your sign-in credentials."
            ),
            LegalSectionContent(
                heading = "Fares and payments",
                body = "Estimated fares in Tanzanian Shillings (TZS) are shown before you confirm a ride. Payments are settled directly with your driver in cash upon arrival."
            ),
            LegalSectionContent(
                heading = "Cancellations and shared seats",
                body = "Please cancel early if your plans change. For shared rides, held seats expire automatically if not confirmed within the countdown window."
            )
        )
    ),
    PRIVACY(
        title = "Privacy policy",
        subtitle = "How your profile, location and trip data are used",
        icon = RidaIcons.Verified,
        badge = "Privacy",
        sections = listOf(
            LegalSectionContent(
                heading = "Information we collect",
                body = "We store the profile details you provide (name, email, phone number, and optional photo), saved places, and ride history so you can book and review trips."
            ),
            LegalSectionContent(
                heading = "Location usage",
                body = "Your location is used while using the app to show nearby pickups, calculate routes and fare estimates, and help drivers reach you accurately."
            ),
            LegalSectionContent(
                heading = "Keeping data safe",
                body = "Your account session uses encrypted HTTPS communication and token-based authentication. You can sign out at any time from your Profile page."
            )
        )
    ),
    COMMUNITY(
        title = "Community guidelines",
        subtitle = "Respectful and safe behaviour for everyone",
        icon = RidaIcons.Heart,
        badge = "Guidelines",
        sections = listOf(
            LegalSectionContent(
                heading = "Treat everyone with respect",
                body = "Be courteous to drivers and fellow shared-ride passengers. Harassment, discrimination, or abusive language is never tolerated on Rida."
            ),
            LegalSectionContent(
                heading = "Safety first",
                body = "Always verify the driver's name, vehicle, and number plate before entering a car, and wear your seatbelt throughout the trip."
            ),
            LegalSectionContent(
                heading = "Care for vehicles",
                body = "Keep vehicles clean and be ready at your pickup point on time so trips stay smooth for everyone."
            )
        )
    ),
    LICENCES(
        title = "Open-source licences",
        subtitle = "Third-party libraries included in this app",
        icon = RidaIcons.Info,
        badge = "Notices",
        sections = listOf(
            LegalSectionContent(
                heading = "Android & Jetpack Compose",
                body = "Built with AndroidX, Jetpack Compose, Material 3, Navigation Compose, and Kotlin Coroutines (Apache License 2.0)."
            ),
            LegalSectionContent(
                heading = "Networking & Maps",
                body = "Uses OkHttp, Retrofit, Moshi, osmdroid, Lucide Icons, and OpenStreetMap / OSRM / Nominatim services under their respective open-source and open-data licences."
            )
        )
    ),
    ACCOUNT_DELETION(
        title = "Account deletion",
        subtitle = "How to request closing your Rida account",
        icon = RidaIcons.Account,
        badge = "Account",
        sections = listOf(
            LegalSectionContent(
                heading = "Before you close your account",
                body = "Make sure you have no active rides or pending shared-trip commitments. Once your account is deleted, your saved places and profile details are removed."
            ),
            LegalSectionContent(
                heading = "How to request deletion",
                body = "Reach out to Rida Support from the button below with your registered email or phone number. Our team will verify ownership and process your request."
            )
        )
    )
}

@Composable
fun LegalPoliciesScreen(
    onBack: () -> Unit = {},
    onTerms: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    onCommunity: () -> Unit = {},
    onLicences: () -> Unit = {},
    onAccountDeletion: () -> Unit = {},
    onContactSupport: () -> Unit = {}
) {
    var activeDocument by remember { mutableStateOf<LegalDocument?>(null) }

    BackHandler(enabled = activeDocument != null) {
        activeDocument = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Shared top navigation bar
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
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Back",
                        onClick = {
                            if (activeDocument != null) activeDocument = null else onBack()
                        }
                    )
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

        AnimatedContent(
            targetState = activeDocument,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
            transitionSpec = {
                val openingDocument = targetState != null
                if (openingDocument) {
                    (slideInHorizontally(tween(260, easing = SmoothNavEasing)) { it / 4 } +
                        fadeIn(tween(200, easing = LinearOutSlowInEasing)))
                        .togetherWith(
                            slideOutHorizontally(tween(220, easing = SmoothNavEasing)) { -it / 10 } +
                                fadeOut(tween(150, easing = FastOutLinearInEasing))
                        )
                } else {
                    (slideInHorizontally(tween(240, easing = SmoothNavEasing)) { -it / 10 } +
                        fadeIn(tween(200, easing = LinearOutSlowInEasing)))
                        .togetherWith(
                            slideOutHorizontally(tween(220, easing = SmoothNavEasing)) { it / 4 } +
                                fadeOut(tween(150, easing = FastOutLinearInEasing))
                        )
                }
            },
            label = "legal_document_flow"
        ) { document ->
            if (document == null) {
                LegalOverviewList(
                    onSelect = { selected ->
                        activeDocument = selected
                        when (selected) {
                            LegalDocument.TERMS -> onTerms()
                            LegalDocument.PRIVACY -> onPrivacy()
                            LegalDocument.COMMUNITY -> onCommunity()
                            LegalDocument.LICENCES -> onLicences()
                            LegalDocument.ACCOUNT_DELETION -> onAccountDeletion()
                        }
                    }
                )
            } else {
                LegalDocumentReader(
                    document = document,
                    onContactSupport = if (document == LegalDocument.ACCOUNT_DELETION) onContactSupport else null
                )
            }
        }
    }
}

@Composable
private fun LegalOverviewList(
    onSelect: (LegalDocument) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Legal & policies",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText
                )
                Text(
                    text = "Simple summaries of our terms, privacy and rider guidelines.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpMutedText
                )
            }
        }

        item(key = "policies") {
            LegalSection(title = "POLICIES & GUIDELINES") {
                val docs = listOf(
                    LegalDocument.TERMS,
                    LegalDocument.PRIVACY,
                    LegalDocument.COMMUNITY,
                    LegalDocument.LICENCES
                )
                docs.forEachIndexed { idx, doc ->
                    LegalOptionRow(
                        icon = doc.icon,
                        title = doc.title,
                        subtitle = doc.subtitle,
                        onClick = { onSelect(doc) }
                    )
                    if (idx < docs.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = HelpCardBorder.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }

        item(key = "account") {
            LegalSection(title = "ACCOUNT") {
                LegalOptionRow(
                    icon = LegalDocument.ACCOUNT_DELETION.icon,
                    title = LegalDocument.ACCOUNT_DELETION.title,
                    subtitle = LegalDocument.ACCOUNT_DELETION.subtitle,
                    onClick = { onSelect(LegalDocument.ACCOUNT_DELETION) }
                )
            }
        }

        item(key = "version") {
            Text(
                text = "Rida Passenger · Version 1.0",
                style = MaterialTheme.typography.labelSmall,
                color = HelpMutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun LegalDocumentReader(
    document: LegalDocument,
    onContactSupport: (() -> Unit)?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(key = "doc_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(LegalMintSoft, HelpGreen.copy(alpha = 0.12f))
                                )
                            )
                            .border(1.dp, HelpGreen.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        RidaIcon(
                            icon = document.icon,
                            contentDescription = null,
                            tint = HelpGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(LegalMintSoft)
                            .border(1.dp, HelpGreen.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = document.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HelpGreen
                        )
                    }
                }
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText
                )
                Text(
                    text = document.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpMutedText
                )
            }
        }

        item(key = "doc_body") {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                border = BorderStroke(1.dp, HelpCardBorder.copy(alpha = 0.9f)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    document.sections.forEachIndexed { idx, section ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = HelpTitleText
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LegalMintText
                            )
                        }
                        if (idx < document.sections.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 16.dp),
                                color = HelpCardBorder.copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }
        }

        if (onContactSupport != null) {
            item(key = "doc_support_cta") {
                Button(
                    onClick = onContactSupport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HelpGreen,
                        contentColor = Color.White
                    )
                ) {
                    RidaIcon(
                        icon = RidaIcons.Support,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Contact Rida support",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalSection(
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
private fun LegalOptionRow(
    icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClickLabel = title, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(LegalMintSoft, HelpGreen.copy(alpha = 0.11f))
                    )
                )
                .border(1.dp, HelpGreen.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = icon,
                contentDescription = null,
                tint = HelpGreen,
                modifier = Modifier.size(20.dp)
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
                color = HelpMutedText
            )
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(Color(0xFFF3F7F5), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = RidaIcons.ChevronRight,
                contentDescription = null,
                tint = HelpMutedText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun LegalPoliciesScreenPreview() {
    RidaLightTheme {
        LegalPoliciesScreen()
    }
}
