package com.example.ridepassenger2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ridepassenger2.ui.theme.RidaLightTheme

private val PrefMintSoft = Color(0xFFECF8F2)

@Composable
fun PreferencesScreen(
    onBack: () -> Unit = {},
    onCommunication: () -> Unit = {},
    onLanguage: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    onLegal: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top navigation bar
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Preferences",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = HelpTitleText
                    )
                    Text(
                        text = "Manage notifications, language, safety and legal info.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HelpMutedText
                    )
                }
            }

            item(key = "general") {
                PreferencesSection(title = "GENERAL") {
                    PreferencesOptionRow(
                        icon = RidaIcons.Notifications,
                        title = "Communication",
                        subtitle = "Ride alerts and account updates",
                        onClick = onCommunication
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                        color = HelpCardBorder.copy(alpha = 0.55f)
                    )
                    PreferencesOptionRow(
                        icon = RidaIcons.Language,
                        title = "Language",
                        subtitle = "App display language",
                        badge = "English",
                        onClick = onLanguage
                    )
                }
            }

            item(key = "privacy_legal") {
                PreferencesSection(title = "PRIVACY & LEGAL") {
                    PreferencesOptionRow(
                        icon = RidaIcons.Safety,
                        title = "Safety & privacy",
                        subtitle = "Location sharing and safety tools",
                        onClick = onPrivacy
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                        color = HelpCardBorder.copy(alpha = 0.55f)
                    )
                    PreferencesOptionRow(
                        icon = RidaIcons.Document,
                        title = "Legal & policies",
                        subtitle = "Terms, privacy policy and guidelines",
                        onClick = onLegal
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
                        .padding(top = 8.dp)
                )
            }
        }
    }
}

// Deprecated overload for backward compatibility with existing call sites
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    onCommunication: () -> Unit = {},
    onLanguage: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    onLegal: () -> Unit = {}
) {
    PreferencesScreen(
        onBack = onBack,
        onCommunication = onCommunication,
        onLanguage = onLanguage,
        onPrivacy = onPrivacy,
        onLegal = onLegal
    )
}

@Composable
private fun PreferencesSection(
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
private fun PreferencesOptionRow(
    icon: Int,
    title: String,
    subtitle: String?,
    badge: String? = null,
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
                        colors = listOf(PrefMintSoft, HelpGreen.copy(alpha = 0.11f))
                    )
                )
                .border(1.dp, HelpGreen.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = icon,
                contentDescription = null,
                tint = HelpGreen,
                modifier = Modifier.size(21.dp)
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HelpTitleText
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = HelpMutedText
                )
            }
        }

        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(PrefMintSoft)
                    .border(1.dp, HelpGreen.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = HelpGreen
                )
            }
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
fun PreferencesScreenPreview() {
    RidaLightTheme {
        PreferencesScreen()
    }
}
