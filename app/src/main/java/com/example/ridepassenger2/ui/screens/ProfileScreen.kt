package com.example.ridepassenger2.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ridepassenger2.data.local.SessionManager
import com.example.ridepassenger2.data.repository.RideRepository
import com.example.ridepassenger2.data.repository.UserRepository
import com.example.ridepassenger2.ui.components.RidaBottomBarClearance
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.components.UserAvatar
import com.example.ridepassenger2.ui.theme.RidaLightTheme

private val ProfileMintBright = Color(0xFF00C878)
private val ProfileMintSoft = Color(0xFFECF8F2)
private val ProfileMintText = Color(0xFF365C4D)
private val ProfileDangerPrimary = Color(0xFFD92D20)
private val ProfileDangerDark = Color(0xFF9F1239)
private val ProfileDangerSubtle = Color(0xFF8C3B36)
private val ProfileDangerSurface = Color(0xFFFFF5F5)
private val ProfileDangerBadge = Color(0xFFFEE4E2)
private val ProfileDangerBorder = Color(0xFFFECDD3)

@Composable
fun ProfileScreen(
    onSettings: () -> Unit = {},
    onMenuClick: (String) -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    val context = LocalContext.current
    val session by SessionManager.observe(context).collectAsState(initial = SessionManager.Session())
    val trips by RideRepository.history.collectAsState()

    LaunchedEffect(Unit) {
        UserRepository.refreshSessionFromApi(context)
        RideRepository.refreshHistory()
    }

    ProfileScreenContent(
        session = session,
        rideCount = trips.size,
        sharedRideCount = trips.count { it.isShared },
        onSettings = onSettings,
        onMenuClick = onMenuClick,
        onLogOut = onLogOut
    )
}

@Composable
private fun ProfileScreenContent(
    session: SessionManager.Session,
    rideCount: Int,
    sharedRideCount: Int,
    onSettings: () -> Unit = {},
    onMenuClick: (String) -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var showLogOutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText
                )
                Text(
                    text = "Account, trips and preferences",
                    style = MaterialTheme.typography.bodySmall,
                    color = HelpMutedText
                )
            }
            RidaLogo(green = HelpGreen)
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = navBarBottom + RidaBottomBarClearance + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "overview") {
                ProfileOverview(
                    session = session,
                    rideCount = rideCount,
                    sharedRideCount = sharedRideCount,
                    onOpenPersonalInfo = { onMenuClick("personal") }
                )
            }

            item(key = "preferences") {
                ProfileMenuSection(title = "ACCOUNT & PREFERENCES") {
                    ProfileOptionRow(
                        icon = RidaIcons.EditProfile,
                        title = "Personal information",
                        subtitle = "Name, phone and email",
                        onClick = { onMenuClick("personal") }
                    )
                    ProfileOptionDivider()
                    ProfileOptionRow(
                        icon = RidaIcons.Payment,
                        title = "Payment methods",
                        subtitle = "Cards and mobile money",
                        onClick = { onMenuClick("payment") }
                    )
                    ProfileOptionDivider()
                    ProfileOptionRow(
                        icon = RidaIcons.Promotions,
                        title = "Promotions & discounts",
                        subtitle = "Offers, promo codes and rewards",
                        onClick = { onMenuClick("promotions") }
                    )
                    ProfileOptionDivider()
                    ProfileOptionRow(
                        icon = RidaIcons.SavedPlace,
                        title = "Saved addresses",
                        subtitle = "Home, work and favourite places",
                        onClick = { onMenuClick("addresses") }
                    )
                    ProfileOptionDivider()
                    ProfileOptionRow(
                        icon = RidaIcons.Settings,
                        title = "Preferences",
                        subtitle = "Language, notifications and privacy",
                        onClick = onSettings
                    )
                }
            }

            item(key = "help") {
                ProfileMenuSection(title = "HELP & SAFETY") {
                    ProfileOptionRow(
                        icon = RidaIcons.Support,
                        title = "Support",
                        subtitle = "Get help with your rides",
                        onClick = { onMenuClick("support") }
                    )
                    ProfileOptionDivider()
                    ProfileOptionRow(
                        icon = RidaIcons.Safety,
                        title = "Safety",
                        subtitle = "Safety tools and assistance",
                        onClick = { onMenuClick("safety") }
                    )
                }
            }

            item(key = "logout") {
                ProfileLogOutCard(
                    onClick = { showLogOutConfirm = true }
                )
            }
        }
    }

    if (showLogOutConfirm) {
        LogOutConfirmationDialog(
            onDismiss = { showLogOutConfirm = false },
            onConfirm = {
                showLogOutConfirm = false
                onLogOut()
            }
        )
    }
}

@Composable
private fun ProfileMenuSection(title: String, content: @Composable () -> Unit) {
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
private fun ProfileOverview(
    session: SessionManager.Session,
    rideCount: Int,
    sharedRideCount: Int,
    onOpenPersonalInfo: () -> Unit = {}
) {
    val isProfileIncomplete = session.name.isBlank() || session.email.isBlank() || session.phone.isBlank()
    val cardShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = cardShape,
                ambientColor = Color(0x160B3326),
                spotColor = Color(0x1F0B3326)
            )
            .clip(cardShape)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFF6FCF9)
                        )
                    )
                )
                // Soft emerald aura accent in the upper-right corner.
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ProfileMintBright.copy(alpha = 0.14f),
                            ProfileMintBright.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.08f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.92f, size.height * 0.08f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        HelpCardBorder,
                        Color(0xFFC5E6DA)
                    )
                ),
                shape = cardShape
            )
            .clickable(
                role = Role.Button,
                onClickLabel = "Edit personal information",
                onClick = onOpenPersonalInfo
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mint-ringed avatar with clean crop framing.
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(ProfileMintBright, HelpGreen)
                            ),
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(ProfileMintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatar(
                        name = session.name,
                        photoUrl = session.profilePictureUrl,
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = "Profile photo",
                        photoVersion = session.profilePictureVersion,
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = session.name.ifBlank { "Name not added" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = HelpTitleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!isProfileIncomplete) {
                            RidaIcon(
                                icon = RidaIcons.Verified,
                                contentDescription = "Profile complete",
                                tint = HelpGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    ProfileContactDetail(RidaIcons.Mail, session.email.ifBlank { "Email not added" })
                    ProfileContactDetail(RidaIcons.Phone, session.phone.ifBlank { "Phone not added" })
                }

                // Compact glass edit badge.
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.88f))
                        .border(1.dp, HelpGreen.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    RidaIcon(
                        icon = RidaIcons.Edit,
                        contentDescription = null,
                        tint = HelpGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (isProfileIncomplete) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ProfileMintSoft)
                        .border(1.dp, HelpGreen.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RidaIcon(
                        icon = RidaIcons.Info,
                        contentDescription = null,
                        tint = HelpGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Complete your profile details",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = HelpGreen,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RidaIcon(
                        icon = RidaIcons.ChevronRight,
                        contentDescription = null,
                        tint = HelpGreen,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatTile(
                    icon = RidaIcons.Rides,
                    value = rideCount.toString(),
                    label = "Rides taken",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatTile(
                    icon = RidaIcons.Share,
                    value = sharedRideCount.toString(),
                    label = "Rides shared",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileContactDetail(icon: Int, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RidaIcon(icon, contentDescription = null, tint = HelpGreen, modifier = Modifier.size(13.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ProfileMintText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileStatTile(
    icon: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(tileShape)
            .background(HelpPageBg)
            .border(1.dp, HelpCardBorder.copy(alpha = 0.85f), tileShape)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color.White)
                .border(1.dp, HelpGreen.copy(alpha = 0.16f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            RidaIcon(
                icon = icon,
                contentDescription = null,
                tint = HelpGreen,
                modifier = Modifier.size(17.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = HelpTitleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ProfileMintText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileLogOutCard(
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "logout_press_scale"
    )
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = Color(0x1AD92D20),
                spotColor = Color(0x24D92D20)
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        ProfileDangerSurface
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ProfileDangerBorder,
                        Color(0xFFFDA4AF).copy(alpha = 0.65f)
                    )
                ),
                shape = cardShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = "Log out",
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ProfileDangerBadge,
                                ProfileDangerBorder.copy(alpha = 0.75f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                RidaIcon(
                    icon = RidaIcons.Logout,
                    contentDescription = null,
                    tint = ProfileDangerPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Log out",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ProfileDangerDark
                )
                Text(
                    text = "Sign out of your account on this device",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProfileDangerSubtle.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ProfileDangerPrimary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                RidaIcon(
                    icon = RidaIcons.ChevronRight,
                    contentDescription = null,
                    tint = ProfileDangerPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun LogOutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(1.dp, HelpCardBorder),
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ProfileDangerBadge)
                        .border(1.dp, ProfileDangerBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    RidaIcon(
                        icon = RidaIcons.Logout,
                        contentDescription = null,
                        tint = ProfileDangerPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Log out of Rida?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "You'll need to sign in again to book rides or access your trip history.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpMutedText,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HelpCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HelpPageBg,
                            contentColor = HelpTitleText
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileDangerPrimary,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 2.dp,
                            pressedElevation = 0.dp
                        )
                    ) {
                        Text(
                            text = "Log out",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileOptionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
        color = HelpCardBorder.copy(alpha = 0.55f)
    )
}

@Composable
private fun ProfileOptionRow(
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
                        colors = listOf(
                            ProfileMintSoft,
                            HelpGreen.copy(alpha = 0.11f)
                        )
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

@Preview(name = "Populated profile", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
fun ProfileScreenPreview() {
    RidaLightTheme {
        ProfileScreenContent(
            session = SessionManager.Session(
                name = "Amina Hassan",
                email = "amina@rida.co.tz",
                phone = "+255 712 345 678"
            ),
            rideCount = 18,
            sharedRideCount = 5
        )
    }
}

@Preview(name = "Incomplete profile", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun IncompleteProfilePreview() {
    RidaLightTheme {
        ProfileScreenContent(SessionManager.Session(), 0, 0)
    }
}

@Preview(name = "Small screen, large text", showBackground = true, widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun SmallProfilePreview() {
    RidaLightTheme {
        ProfileScreenContent(
            session = SessionManager.Session(),
            rideCount = 0,
            sharedRideCount = 0
        )
    }
}
