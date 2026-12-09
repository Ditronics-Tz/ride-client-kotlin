package com.example.ridepassenger2.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.local.AppPrefs
import com.example.ridepassenger2.data.remote.MapServiceFactory
import com.example.ridepassenger2.data.remote.PointDto
import com.example.ridepassenger2.data.remote.RidaApiClient
import com.example.ridepassenger2.data.repository.SavedPlaceWriter
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.navigation.SmoothNavEasing
import com.example.ridepassenger2.ui.theme.RidaLightTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val PlaceMintSoft = Color(0xFFECF8F2)
private val PlaceMintText = Color(0xFF365C4D)

data class SavedPlaceItem(
    val id: String,
    val title: String,
    val address: String
)

private suspend fun geocodeLatLng(address: String): PointDto? {
    val q = if (address.contains(",")) address else "$address, Dar es Salaam, Tanzania"
    val hit = MapServiceFactory.nominatim.search(query = q, limit = 1).firstOrNull()
    return hit?.let { PointDto(it.lat.toDouble(), it.lon.toDouble(), address) }
}

@Composable
fun SavedPlacesScreen(
    onBack: () -> Unit = {},
    onUsePlace: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val homeAddress by AppPrefs.homeQuery(context).collectAsState(initial = null)
    val workAddress by AppPrefs.workQuery(context).collectAsState(initial = null)

    var editingType by remember { mutableStateOf<String?>(null) } // "home", "work", "new", or custom place ID
    var editTitleDraft by remember { mutableStateOf("") }
    var editAddressDraft by remember { mutableStateOf("") }
    var saveError by remember { mutableStateOf<String?>(null) }

    var customPlaces by remember { mutableStateOf<List<SavedPlaceItem>>(emptyList()) }
    var placesLoading by remember { mutableStateOf(true) }
    var homePlaceId by remember { mutableStateOf<String?>(null) }
    var workPlaceId by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val writer = remember {
        SavedPlaceWriter(
            RidaApiClient.api,
            ::geocodeLatLng
        ) { kind, address ->
            if (kind == "home") AppPrefs.setHome(context, address) else AppPrefs.setWork(context, address)
        }
    }

    suspend fun refreshPlacesFromServer() {
        val resp = RidaApiClient.api.getSavedPlaces()
        val home = resp.places.firstOrNull { it.kind == "home" }
        homePlaceId = home?.id
        if (home != null) AppPrefs.setHome(context, home.address)

        val work = resp.places.firstOrNull { it.kind == "work" }
        workPlaceId = work?.id
        if (work != null) AppPrefs.setWork(context, work.address)

        customPlaces = resp.places
            .filter { it.kind == "custom" && !it.id.isNullOrBlank() }
            .map { SavedPlaceItem(it.id!!, it.label, it.address) }
    }

    LaunchedEffect(Unit) {
        placesLoading = true
        try {
            refreshPlacesFromServer()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            customPlaces = emptyList()
        } finally {
            placesLoading = false
        }
    }

    fun openEditShortcut(type: String, currentAddress: String?) {
        editingType = type
        editTitleDraft = if (type == "home") "Home" else "Work"
        editAddressDraft = currentAddress.orEmpty()
        saveError = null
    }

    fun openEditCustom(item: SavedPlaceItem) {
        editingType = item.id
        editTitleDraft = item.title
        editAddressDraft = item.address
        saveError = null
    }

    fun openAddNew() {
        editingType = "new"
        editTitleDraft = ""
        editAddressDraft = ""
        saveError = null
    }

    BackHandler(enabled = editingType != null) {
        if (!saving) {
            editingType = null
            saveError = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpPageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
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

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item(key = "header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Saved places",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = HelpTitleText
                        )
                        Text(
                            text = "Tap any saved spot to set it as your destination.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HelpMutedText
                        )
                    }
                }

                item(key = "shortcuts") {
                    SavedPlacesSection(title = "QUICK SHORTCUTS") {
                        SavedPlaceRow(
                            icon = RidaIcons.Home,
                            title = "Home",
                            address = homeAddress,
                            emptyHint = "Add your home address",
                            onPrimaryClick = {
                                if (!homeAddress.isNullOrBlank()) onUsePlace(homeAddress!!)
                                else openEditShortcut("home", homeAddress)
                            },
                            onEditClick = { openEditShortcut("home", homeAddress) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = HelpCardBorder.copy(alpha = 0.55f)
                        )
                        SavedPlaceRow(
                            icon = RidaIcons.Work,
                            title = "Work",
                            address = workAddress,
                            emptyHint = "Add your workplace",
                            onPrimaryClick = {
                                if (!workAddress.isNullOrBlank()) onUsePlace(workAddress!!)
                                else openEditShortcut("work", workAddress)
                            },
                            onEditClick = { openEditShortcut("work", workAddress) }
                        )
                    }
                }

                item(key = "custom") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "YOUR PLACES",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = HelpMutedText,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        when {
                            placesLoading && customPlaces.isEmpty() -> {
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, HelpCardBorder),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = HelpGreen,
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = "Loading your saved places…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = HelpMutedText
                                        )
                                    }
                                }
                            }
                            customPlaces.isEmpty() -> {
                                val emptyShape = RoundedCornerShape(26.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(emptyShape)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.White, PlaceMintSoft.copy(alpha = 0.72f))
                                            )
                                        )
                                        .border(1.dp, HelpCardBorder, emptyShape)
                                        .padding(horizontal = 22.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(1.dp, HelpGreen.copy(alpha = 0.20f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RidaIcon(
                                            icon = RidaIcons.SavedPlace,
                                            contentDescription = null,
                                            tint = HelpGreen,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Text(
                                        text = "No custom places yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = HelpTitleText,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Save airports, malls, gyms or regular stops so you can book faster without retyping.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PlaceMintText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, HelpCardBorder.copy(alpha = 0.9f)),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        customPlaces.forEachIndexed { index, place ->
                                            SavedPlaceRow(
                                                icon = RidaIcons.SavedPlace,
                                                title = place.title,
                                                address = place.address,
                                                emptyHint = "",
                                                onPrimaryClick = { onUsePlace("${place.title}, ${place.address}") },
                                                onEditClick = { openEditCustom(place) }
                                            )
                                            if (index < customPlaces.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                                    color = HelpCardBorder.copy(alpha = 0.55f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Add new place button
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = ::openAddNew,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HelpGreen,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 3.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    RidaIcon(
                        icon = RidaIcons.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Add new place",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Smooth animated editor overlay for adding/editing a saved place
        AnimatedVisibility(
            visible = editingType != null,
            enter = slideInHorizontally(
                animationSpec = tween(280, easing = SmoothNavEasing),
                initialOffsetX = { it / 3 }
            ) + fadeIn(tween(220, easing = LinearOutSlowInEasing)),
            exit = slideOutHorizontally(
                animationSpec = tween(220, easing = FastOutLinearInEasing),
                targetOffsetX = { it / 3 }
            ) + fadeOut(tween(160, easing = FastOutLinearInEasing))
        ) {
            val target = editingType
            val isShortcut = target in setOf("home", "work")
            val existingId = when (target) {
                "home" -> homePlaceId
                "work" -> workPlaceId
                "new", null -> null
                else -> target
            }
            val isEditingExisting = when (target) {
                "home" -> !homeAddress.isNullOrBlank()
                "work" -> !workAddress.isNullOrBlank()
                "new", null -> false
                else -> true
            }

            AddAddressScreen(
                initialLabel = editTitleDraft,
                initialAddress = editAddressDraft,
                isShortcut = isShortcut,
                isEditing = isEditingExisting,
                saving = saving,
                errorMessage = saveError,
                onBack = {
                    if (!saving) {
                        editingType = null
                        saveError = null
                    }
                },
                onSave = save@{ label, address ->
                    if (saving || target == null) return@save
                    saving = true
                    saveError = null
                    val kind = if (isShortcut) target else "custom"
                    scope.launch {
                        try {
                            val saved = writer.save(
                                kind,
                                existingId,
                                label.ifBlank { if (kind == "home") "Home" else "Work" },
                                address
                            )
                            when (kind) {
                                "home" -> homePlaceId = saved.id
                                "work" -> workPlaceId = saved.id
                            }
                            editingType = null
                            saveError = null
                            Toast.makeText(context, "Place saved", Toast.LENGTH_SHORT).show()
                            try {
                                refreshPlacesFromServer()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (e: Exception) {
                            saveError = e.message ?: "Could not save place. Check your connection and try again."
                        } finally {
                            saving = false
                        }
                    }
                },
                onDelete = if (existingId != null) {
                    {
                        if (!saving) {
                            saving = true
                            saveError = null
                            scope.launch {
                                try {
                                    val resp = RidaApiClient.api.deleteSavedPlace(existingId)
                                    if (!resp.isSuccessful) {
                                        saveError = "Could not remove this place right now."
                                    } else {
                                        when (target) {
                                            "home" -> {
                                                homePlaceId = null
                                                AppPrefs.clearPlace(context, home = true)
                                            }
                                            "work" -> {
                                                workPlaceId = null
                                                AppPrefs.clearPlace(context, home = false)
                                            }
                                            else -> {
                                                customPlaces = customPlaces.filterNot { it.id == existingId }
                                            }
                                        }
                                        editingType = null
                                        Toast.makeText(context, "Place removed", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (e: Exception) {
                                    saveError = e.message ?: "Could not remove this place. Try again."
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun SavedPlacesSection(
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
private fun SavedPlaceRow(
    icon: Int,
    title: String,
    address: String?,
    emptyHint: String,
    onPrimaryClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val hasAddress = !address.isNullOrBlank()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
            .clickable(role = Role.Button, onClickLabel = title, onClick = onPrimaryClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PlaceMintSoft, HelpGreen.copy(alpha = 0.11f))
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

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = HelpTitleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (hasAddress) address!! else emptyHint,
                style = MaterialTheme.typography.bodySmall,
                color = if (hasAddress) HelpMutedText else PlaceMintText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PlaceMintSoft)
                .border(1.dp, HelpGreen.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
                .clickable(
                    role = Role.Button,
                    onClickLabel = if (hasAddress) "Edit $title" else "Add $title",
                    onClick = onEditClick
                )
                .padding(horizontal = 13.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (hasAddress) "Edit" else "Add",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = HelpGreen,
                maxLines = 1
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun SavedPlacesScreenPreview() {
    RidaLightTheme {
        SavedPlacesScreen()
    }
}
