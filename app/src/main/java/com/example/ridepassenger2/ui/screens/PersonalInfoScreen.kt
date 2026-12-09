package com.example.ridepassenger2.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.local.SessionManager
import com.example.ridepassenger2.data.remote.RequestOtpRequest
import com.example.ridepassenger2.data.remote.RidaApiClient
import com.example.ridepassenger2.data.remote.RidaApiErrors
import com.example.ridepassenger2.data.remote.VerifyOtpRequest
import com.example.ridepassenger2.data.repository.ProfilePhotoRepository
import com.example.ridepassenger2.data.repository.UserRepository
import com.example.ridepassenger2.ui.common.NameRules
import com.example.ridepassenger2.ui.common.TzPhone
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.components.UserAvatar
import com.example.ridepassenger2.ui.theme.RidaLightTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val InfoMintBright = Color(0xFF00C878)
private val InfoMintSoft = Color(0xFFECF8F2)
private val InfoMintText = Color(0xFF365C4D)
private val InfoLockedBg = Color(0xFFF3F6F5)
private val InfoLockedBorder = Color(0xFFE1E8E5)
private val InfoErrorRed = Color(0xFFD92D20)
private val InfoErrorBg = Color(0xFFFFF1F0)
private val InfoErrorBorder = Color(0xFFFECDD3)

@Composable
fun PersonalInfoScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val session by SessionManager.observe(context).collectAsState(initial = SessionManager.Session())

    var uploadingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var lastPhotoUri by remember { mutableStateOf<Uri?>(null) }

    fun uploadPhoto(uri: Uri) {
        if (uploadingPhoto) return
        lastPhotoUri = uri
        photoError = null
        uploadingPhoto = true
        scope.launch {
            try {
                ProfilePhotoRepository.upload(context, uri)
                    .onSuccess {
                        Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { error ->
                        photoError = error.message ?: "Could not upload photo. Try again."
                    }
            } finally {
                uploadingPhoto = false
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) uploadPhoto(uri)
    }

    var name by remember(session.name) { mutableStateOf(session.name) }
    var editingName by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var nameSaving by remember { mutableStateOf(false) }

    var phoneDraft by remember(session.phone) { mutableStateOf(session.phone) }
    var editingPhone by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var phoneLoading by remember { mutableStateOf(false) }

    fun sendOtp(isResend: Boolean) {
        val normalized = TzPhone.normalize(phoneDraft)
        if (normalized == null) {
            phoneError = "Enter a valid Tanzania phone number"
            return
        }
        phoneLoading = true
        scope.launch {
            phoneError = null
            try {
                RidaApiClient.api.requestOtp(RequestOtpRequest(normalized))
                otpSent = true
                if (isResend) otp = ""
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                phoneError = RidaApiErrors.message(
                    e,
                    if (isResend) "Could not resend the code. Try again."
                    else "Could not send a verification code. Try again."
                )
            } finally {
                phoneLoading = false
            }
        }
    }

    PersonalInfoScreenContent(
        session = session,
        uploadingPhoto = uploadingPhoto,
        photoError = photoError,
        canRetryPhoto = lastPhotoUri != null,
        onBack = onBack,
        onPickPhoto = {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onRetryPhoto = { lastPhotoUri?.let { uploadPhoto(it) } },
        name = name,
        editingName = editingName,
        nameError = nameError,
        nameSaving = nameSaving,
        onStartEditName = {
            name = session.name
            nameError = null
            editingName = true
        },
        onCancelEditName = {
            name = session.name
            nameError = null
            editingName = false
        },
        onNameChange = {
            name = it
            nameError = null
        },
        onSaveName = {
            val trimmed = name.trim()
            nameError = NameRules.error(trimmed)
            if (nameError == null) {
                nameSaving = true
                scope.launch {
                    val result = UserRepository.updateProfileOnServer(context, trimmed)
                    nameSaving = false
                    result.fold(
                        onSuccess = {
                            editingName = false
                            Toast.makeText(context, "Name saved", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = {
                            nameError = RidaApiErrors.message(it, "Could not save your name. Try again.")
                        }
                    )
                }
            }
        },
        phoneDraft = phoneDraft,
        editingPhone = editingPhone,
        phoneError = phoneError,
        otp = otp,
        otpSent = otpSent,
        phoneLoading = phoneLoading,
        onStartEditPhone = {
            phoneDraft = session.phone
            phoneError = null
            otp = ""
            otpSent = false
            editingPhone = true
        },
        onCancelEditPhone = {
            phoneDraft = session.phone
            phoneError = null
            otp = ""
            otpSent = false
            editingPhone = false
        },
        onPhoneChange = {
            phoneDraft = it
            otpSent = false
            otp = ""
            phoneError = null
        },
        onSendOtp = { sendOtp(isResend = false) },
        onResendOtp = { sendOtp(isResend = true) },
        onOtpChange = { value ->
            otp = value.filter(Char::isDigit).take(6)
            phoneError = null
        },
        onVerifyOtp = {
            if (otp.length != 6) {
                phoneError = "Enter the 6-digit verification code"
            } else {
                phoneLoading = true
                val owner = session
                scope.launch {
                    phoneError = null
                    try {
                        val verified = RidaApiClient.api.verifyOtp(VerifyOtpRequest(otp))
                        val serverUser = verified.user
                        val normalized = TzPhone.normalize(phoneDraft).orEmpty()
                        SessionManager.updateProfile(
                            context,
                            serverUser.name.orEmpty().ifBlank { session.name },
                            serverUser.phone ?: normalized,
                            serverUser.email ?: session.email,
                            expectedSessionId = owner.sessionId
                        )
                        Toast.makeText(context, "Phone number verified", Toast.LENGTH_SHORT).show()
                        editingPhone = false
                        otpSent = false
                        otp = ""
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (e: Exception) {
                        phoneError = RidaApiErrors.message(
                            e,
                            "We couldn't verify that code. Check it and try again."
                        )
                    } finally {
                        phoneLoading = false
                    }
                }
            }
        }
    )
}

@Composable
private fun PersonalInfoScreenContent(
    session: SessionManager.Session,
    uploadingPhoto: Boolean = false,
    photoError: String? = null,
    canRetryPhoto: Boolean = false,
    onBack: () -> Unit = {},
    onPickPhoto: () -> Unit = {},
    onRetryPhoto: () -> Unit = {},
    name: String = session.name,
    editingName: Boolean = false,
    nameError: String? = null,
    nameSaving: Boolean = false,
    onStartEditName: () -> Unit = {},
    onCancelEditName: () -> Unit = {},
    onNameChange: (String) -> Unit = {},
    onSaveName: () -> Unit = {},
    phoneDraft: String = session.phone,
    editingPhone: Boolean = false,
    phoneError: String? = null,
    otp: String = "",
    otpSent: Boolean = false,
    phoneLoading: Boolean = false,
    onStartEditPhone: () -> Unit = {},
    onCancelEditPhone: () -> Unit = {},
    onPhoneChange: (String) -> Unit = {},
    onSendOtp: () -> Unit = {},
    onResendOtp: () -> Unit = {},
    onOtpChange: (String) -> Unit = {},
    onVerifyOtp: () -> Unit = {}
) {
    val isComplete = session.name.isNotBlank() && session.phone.isNotBlank() && session.email.isNotBlank()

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
                        text = "Personal info",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = HelpTitleText
                    )
                    Text(
                        text = "Manage your rider photo and contact details.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HelpMutedText
                    )
                }
            }

            item(key = "photo_card") {
                PersonalPhotoHeroCard(
                    session = session,
                    isComplete = isComplete,
                    uploadingPhoto = uploadingPhoto,
                    photoError = photoError,
                    canRetryPhoto = canRetryPhoto,
                    onPickPhoto = onPickPhoto,
                    onRetryPhoto = onRetryPhoto
                )
            }

            item(key = "details_card") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ACCOUNT DETAILS",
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
                        Column {
                            // Full Name
                            NameDetailSection(
                                currentName = session.name,
                                draft = name,
                                editing = editingName,
                                error = nameError,
                                saving = nameSaving,
                                onStartEdit = onStartEditName,
                                onCancel = onCancelEditName,
                                onDraftChange = onNameChange,
                                onSave = onSaveName
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                color = HelpCardBorder.copy(alpha = 0.55f)
                            )

                            // Phone Number + OTP verification
                            PhoneDetailSection(
                                currentPhone = session.phone,
                                draft = phoneDraft,
                                editing = editingPhone,
                                error = phoneError,
                                otp = otp,
                                otpSent = otpSent,
                                loading = phoneLoading,
                                onStartEdit = onStartEditPhone,
                                onCancel = onCancelEditPhone,
                                onDraftChange = onPhoneChange,
                                onSendOtp = onSendOtp,
                                onResendOtp = onResendOtp,
                                onOtpChange = onOtpChange,
                                onVerifyOtp = onVerifyOtp
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                color = HelpCardBorder.copy(alpha = 0.55f)
                            )

                            // Read-only Email
                            EmailDetailRow(email = session.email)
                        }
                    }
                }
            }

            item(key = "privacy_note") {
                val noteShape = RoundedCornerShape(22.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(noteShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White, InfoMintSoft.copy(alpha = 0.72f))
                            )
                        )
                        .border(1.dp, HelpCardBorder, noteShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, HelpGreen.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RidaIcon(
                            icon = RidaIcons.Safety,
                            contentDescription = null,
                            tint = HelpGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Your name and photo help drivers confirm your identity at pickup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InfoMintText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonalPhotoHeroCard(
    session: SessionManager.Session,
    isComplete: Boolean,
    uploadingPhoto: Boolean,
    photoError: String?,
    canRetryPhoto: Boolean,
    onPickPhoto: () -> Unit,
    onRetryPhoto: () -> Unit
) {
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
                        colors = listOf(Color.White, Color(0xFFF6FCF9))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            InfoMintBright.copy(alpha = 0.14f),
                            InfoMintBright.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.90f, size.height * 0.10f),
                        radius = size.width * 0.56f
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.90f, size.height * 0.10f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, HelpCardBorder, Color(0xFFC5E6DA))
                ),
                shape = cardShape
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar with gradient ring + upload badge
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clickable(
                        enabled = !uploadingPhoto,
                        role = Role.Button,
                        onClickLabel = "Change profile photo",
                        onClick = onPickPhoto
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(InfoMintBright, HelpGreen)
                            ),
                            shape = CircleShape
                        )
                        .padding(3.5.dp)
                        .clip(CircleShape)
                        .background(InfoMintSoft),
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
                    if (uploadingPhoto) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.78f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                color = HelpGreen,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }
                }

                if (!uploadingPhoto) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(HelpGreen)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RidaIcon(
                            icon = RidaIcons.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isComplete) {
                        RidaIcon(
                            icon = RidaIcons.Verified,
                            contentDescription = "Profile complete",
                            tint = HelpGreen,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Text(
                    text = session.email.ifBlank { "Email not added" },
                    style = MaterialTheme.typography.bodySmall,
                    color = InfoMintText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    enabled = !uploadingPhoto,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, HelpGreen.copy(alpha = 0.28f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = InfoMintSoft,
                        contentColor = HelpGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 38.dp)
                ) {
                    RidaIcon(
                        icon = RidaIcons.Upload,
                        contentDescription = null,
                        tint = HelpGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            uploadingPhoto -> "Uploading…"
                            session.profilePictureUrl.isNullOrBlank() -> "Upload photo"
                            else -> "Change photo"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "JPG, PNG or WebP · up to 5 MB",
                style = MaterialTheme.typography.labelSmall,
                color = HelpMutedText
            )

            AnimatedVisibility(
                visible = photoError != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                photoError?.let { error ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .clip(RoundedCornerShape(14.dp))
                            .background(InfoErrorBg)
                            .border(1.dp, InfoErrorBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = InfoErrorRed,
                            modifier = Modifier.weight(1f)
                        )
                        if (canRetryPhoto) {
                            TextButton(
                                onClick = onRetryPhoto,
                                enabled = !uploadingPhoto,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Retry",
                                    color = InfoErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NameDetailSection(
    currentName: String,
    draft: String,
    editing: Boolean,
    error: String?,
    saving: Boolean,
    onStartEdit: () -> Unit,
    onCancel: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DetailIconTile(icon = RidaIcons.EditProfile)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Full name",
                    style = MaterialTheme.typography.labelMedium,
                    color = HelpMutedText
                )
                Text(
                    text = currentName.ifBlank { "Not added" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (currentName.isBlank()) HelpMutedText else HelpTitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!editing) {
                ActionPillChip(
                    label = if (currentName.isBlank()) "Add" else "Edit",
                    onClick = onStartEdit
                )
            }
        }

        AnimatedVisibility(
            visible = editing,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PersonalInputField(
                    value = draft,
                    onValueChange = onDraftChange,
                    placeholder = "Enter your full name",
                    enabled = !saving,
                    isError = error != null
                )
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = InfoErrorRed,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !saving,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HelpCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HelpPageBg,
                            contentColor = HelpTitleText
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onSave,
                        enabled = !saving && draft.trim().isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HelpGreen,
                            contentColor = Color.White
                        )
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text("Save name", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneDetailSection(
    currentPhone: String,
    draft: String,
    editing: Boolean,
    error: String?,
    otp: String,
    otpSent: Boolean,
    loading: Boolean,
    onStartEdit: () -> Unit,
    onCancel: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onResendOtp: () -> Unit,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DetailIconTile(icon = RidaIcons.Phone)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Phone number",
                    style = MaterialTheme.typography.labelMedium,
                    color = HelpMutedText
                )
                Text(
                    text = currentPhone.ifBlank { "Not added" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (currentPhone.isBlank()) HelpMutedText else HelpTitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!editing) {
                ActionPillChip(
                    label = if (currentPhone.isBlank()) "Add" else "Edit",
                    onClick = onStartEdit
                )
            }
        }

        AnimatedVisibility(
            visible = editing,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PersonalInputField(
                    value = draft,
                    onValueChange = onDraftChange,
                    placeholder = "+255 712 345 678",
                    keyboardType = KeyboardType.Phone,
                    enabled = !loading,
                    isError = error != null && !otpSent
                )

                if (otpSent) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(HelpPageBg)
                            .border(1.dp, HelpCardBorder, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "6-digit code sent to $draft",
                                style = MaterialTheme.typography.bodySmall,
                                color = InfoMintText,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(
                                enabled = !loading,
                                onClick = onResendOtp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Resend",
                                    color = HelpGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        PersonalInputField(
                            value = otp,
                            onValueChange = onOtpChange,
                            placeholder = "Enter 6-digit code",
                            keyboardType = KeyboardType.Number,
                            enabled = !loading,
                            isError = error != null
                        )
                    }
                }

                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = InfoErrorRed,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !loading,
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HelpCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HelpPageBg,
                            contentColor = HelpTitleText
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = if (otpSent) onVerifyOtp else onSendOtp,
                        enabled = !loading,
                        modifier = Modifier
                            .weight(1.35f)
                            .heightIn(min = 46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HelpGreen,
                            contentColor = Color.White
                        )
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = if (otpSent) "Verify phone" else "Send code",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmailDetailRow(email: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(InfoLockedBg)
                    .border(1.dp, InfoLockedBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                RidaIcon(
                    icon = RidaIcons.Mail,
                    contentDescription = null,
                    tint = HelpMutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Email address",
                    style = MaterialTheme.typography.labelMedium,
                    color = HelpMutedText
                )
                Text(
                    text = email.ifBlank { "Not added" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (email.isBlank()) HelpMutedText else HelpTitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(InfoLockedBg)
                    .border(1.dp, InfoLockedBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RidaIcon(
                    icon = RidaIcons.Lock,
                    contentDescription = null,
                    tint = HelpMutedText,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Sign-in",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = HelpMutedText,
                    maxLines = 1
                )
            }
        }
        Text(
            text = "Your email is used to sign in and can't be changed here.",
            style = MaterialTheme.typography.bodySmall,
            color = HelpMutedText,
            modifier = Modifier.padding(start = 56.dp)
        )
    }
}

@Composable
private fun DetailIconTile(icon: Int) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(InfoMintSoft, HelpGreen.copy(alpha = 0.11f))
                )
            )
            .border(1.dp, HelpGreen.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        RidaIcon(
            icon = icon,
            contentDescription = null,
            tint = HelpGreen,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ActionPillChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(InfoMintSoft)
            .border(1.dp, HelpGreen.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = HelpGreen,
            maxLines = 1
        )
    }
}

@Composable
private fun PersonalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
        isError = isError,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = HelpMutedText.copy(alpha = 0.75f)
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HelpGreen,
            unfocusedBorderColor = HelpCardBorder,
            errorBorderColor = InfoErrorRed,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = HelpPageBg,
            disabledContainerColor = InfoLockedBg,
            focusedTextColor = HelpTitleText,
            unfocusedTextColor = HelpTitleText,
            cursorColor = HelpGreen
        )
    )
}

@Preview(name = "Personal info", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PersonalInfoScreenPreview() {
    RidaLightTheme {
        PersonalInfoScreenContent(
            session = SessionManager.Session(
                name = "Amina Hassan",
                email = "amina@rida.co.tz",
                phone = "+255 712 345 678"
            )
        )
    }
}

@Preview(name = "Small screen, large text", showBackground = true, widthDp = 320, heightDp = 640, fontScale = 1.3f)
@Composable
private fun SmallPersonalInfoPreview() {
    RidaLightTheme {
        PersonalInfoScreenContent(
            session = SessionManager.Session(
                name = "Amina Hassan",
                email = "amina@rida.co.tz",
                phone = ""
            ),
            editingPhone = true
        )
    }
}
