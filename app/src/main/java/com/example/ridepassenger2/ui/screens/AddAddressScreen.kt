package com.example.ridepassenger2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.remote.MapServiceFactory
import com.example.ridepassenger2.data.remote.NominatimPlace
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.theme.RidaLightTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val AddrMintSoft = Color(0xFFECF8F2)
private val AddrMintText = Color(0xFF365C4D)
private val AddrErrorRed = Color(0xFFD92D20)
private val AddrErrorBg = Color(0xFFFFF1F0)
private val AddrErrorBorder = Color(0xFFFECDD3)

private val LabelSuggestions = listOf("Gym", "Airport", "Mall", "University", "Family")

@Composable
fun AddAddressScreen(
    initialLabel: String = "",
    initialAddress: String = "",
    onBack: () -> Unit = {},
    onSave: (label: String, address: String) -> Unit = { _, _ -> },
    isShortcut: Boolean = false,
    isEditing: Boolean = false,
    saving: Boolean = false,
    errorMessage: String? = null,
    onDelete: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<NominatimPlace>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchAttempted by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var locationLabel by remember(initialLabel) { mutableStateOf(initialLabel) }
    var addressDetails by remember(initialAddress) { mutableStateOf(initialAddress) }
    var localError by remember(errorMessage) { mutableStateOf<String?>(null) }

    val activeError = localError ?: errorMessage
    val screenTitle = when {
        isShortcut && initialLabel.isNotBlank() -> "${if (isEditing) "Edit" else "Set"} $initialLabel"
        isEditing -> "Edit saved place"
        else -> "Add a place"
    }

    fun runSearch() {
        val raw = searchQuery.trim()
        if (raw.length < 2 || searching) return
        keyboardController?.hide()
        searching = true
        searchError = null
        searchAttempted = true
        scope.launch {
            try {
                val scoped = if (raw.contains(",")) raw else "$raw, Dar es Salaam, Tanzania"
                searchResults = MapServiceFactory.nominatim.search(query = scoped, limit = 5)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                searchResults = emptyList()
                searchError = "Couldn't search right now. You can still type the address below."
            } finally {
                searching = false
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
                    .clickable(enabled = !saving, role = Role.Button, onClickLabel = "Back", onClick = onBack)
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
                    text = screenTitle,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = HelpTitleText
                )
                Text(
                    text = "Search for a landmark or enter the address manually.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpMutedText
                )
            }

            // Live place search section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SEARCH LOCATION",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = HelpMutedText,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, HelpCardBorder.copy(alpha = 0.9f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    searchError = null
                                    if (it.isBlank()) {
                                        searchResults = emptyList()
                                        searchAttempted = false
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = "Search street or landmark",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = HelpMutedText.copy(alpha = 0.75f)
                                    )
                                },
                                leadingIcon = {
                                    RidaIcon(
                                        icon = RidaIcons.Search,
                                        contentDescription = null,
                                        tint = HelpGreen,
                                        modifier = Modifier.size(19.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable(role = Role.Button, onClickLabel = "Clear search") {
                                                    searchQuery = ""
                                                    searchResults = emptyList()
                                                    searchAttempted = false
                                                    searchError = null
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            RidaIcon(
                                                icon = RidaIcons.Close,
                                                contentDescription = "Clear",
                                                tint = HelpMutedText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                enabled = !saving,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = HelpPageBg,
                                    focusedTextColor = HelpTitleText,
                                    unfocusedTextColor = HelpTitleText,
                                    focusedBorderColor = HelpGreen,
                                    unfocusedBorderColor = HelpCardBorder,
                                    cursorColor = HelpGreen
                                )
                            )

                            Button(
                                onClick = { runSearch() },
                                enabled = !searching && !saving && searchQuery.trim().length >= 2,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HelpGreen,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                modifier = Modifier.heightIn(min = 52.dp)
                            ) {
                                if (searching) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text("Find", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        if (searchError != null) {
                            Text(
                                text = searchError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = HelpMutedText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        } else if (searchResults.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(HelpPageBg)
                                    .border(1.dp, HelpCardBorder, RoundedCornerShape(16.dp))
                            ) {
                                searchResults.forEachIndexed { idx, place ->
                                    val shortName = place.displayName.substringBefore(",").trim()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(role = Role.Button) {
                                                addressDetails = place.displayName
                                                if (!isShortcut && locationLabel.isBlank()) {
                                                    locationLabel = shortName
                                                }
                                                localError = null
                                                searchResults = emptyList()
                                                searchAttempted = false
                                                keyboardController?.hide()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.White)
                                                .border(1.dp, HelpCardBorder, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            RidaIcon(
                                                icon = RidaIcons.SavedPlace,
                                                contentDescription = null,
                                                tint = HelpGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = shortName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = HelpTitleText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = place.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = HelpMutedText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (idx < searchResults.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 54.dp, end = 12.dp),
                                            color = HelpCardBorder.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        } else if (searchAttempted && !searching) {
                            Text(
                                text = "No matching places found. Try another name or type the address below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = HelpMutedText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            // Place details form card
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PLACE DETAILS",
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
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (isShortcut) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AddrMintSoft)
                                    .border(1.dp, HelpGreen.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RidaIcon(
                                    icon = if (initialLabel.equals("Home", ignoreCase = true)) RidaIcons.Home else RidaIcons.Work,
                                    contentDescription = null,
                                    tint = HelpGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$initialLabel shortcut",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AddrMintText
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Label",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HelpTitleText
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LabelSuggestions.forEach { preset ->
                                        val selected = locationLabel.equals(preset, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (selected) HelpGreen else HelpPageBg)
                                                .border(
                                                    1.dp,
                                                    if (selected) HelpGreen else HelpCardBorder,
                                                    RoundedCornerShape(999.dp)
                                                )
                                                .clickable(enabled = !saving, role = Role.Button) {
                                                    locationLabel = preset
                                                    localError = null
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = if (selected) Color.White else AddrMintText
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = locationLabel,
                                    onValueChange = {
                                        locationLabel = it
                                        localError = null
                                    },
                                    placeholder = {
                                        Text(
                                            text = "e.g. Gym, Airport, Mom's house",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = HelpMutedText.copy(alpha = 0.75f)
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !saving,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = HelpPageBg,
                                        focusedTextColor = HelpTitleText,
                                        unfocusedTextColor = HelpTitleText,
                                        focusedBorderColor = HelpGreen,
                                        unfocusedBorderColor = HelpCardBorder,
                                        cursorColor = HelpGreen
                                    )
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Address",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = HelpTitleText
                            )
                            OutlinedTextField(
                                value = addressDetails,
                                onValueChange = {
                                    addressDetails = it
                                    localError = null
                                },
                                placeholder = {
                                    Text(
                                        text = "Building, street or nearby landmark",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = HelpMutedText.copy(alpha = 0.75f)
                                    )
                                },
                                leadingIcon = {
                                    RidaIcon(
                                        icon = RidaIcons.SavedPlace,
                                        contentDescription = null,
                                        tint = HelpGreen,
                                        modifier = Modifier.size(19.dp)
                                    )
                                },
                                singleLine = true,
                                enabled = !saving,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = HelpPageBg,
                                    focusedTextColor = HelpTitleText,
                                    unfocusedTextColor = HelpTitleText,
                                    focusedBorderColor = HelpGreen,
                                    unfocusedBorderColor = HelpCardBorder,
                                    cursorColor = HelpGreen
                                )
                            )
                        }

                        AnimatedVisibility(
                            visible = !activeError.isNullOrBlank(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            activeError?.let { err ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { liveRegion = LiveRegionMode.Polite }
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AddrErrorBg)
                                        .border(1.dp, AddrErrorBorder, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RidaIcon(
                                        icon = RidaIcons.Info,
                                        contentDescription = null,
                                        tint = AddrErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AddrErrorRed,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    enabled = !saving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AddrErrorBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = AddrErrorBg,
                        contentColor = AddrErrorRed
                    )
                ) {
                    Text(
                        text = "Remove saved place",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        // Sticky save button
        Box(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = {
                    val resolvedAddress = addressDetails.trim().ifBlank { searchQuery.trim() }
                    if (resolvedAddress.isBlank()) {
                        localError = "Enter an address or pick a location from search."
                        return@Button
                    }
                    val resolvedLabel = locationLabel.trim().ifBlank {
                        if (isShortcut) initialLabel else "Saved Place"
                    }
                    keyboardController?.hide()
                    onSave(resolvedLabel, resolvedAddress)
                },
                enabled = !saving,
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
                if (saving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Saving…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (isEditing) "Update place" else "Save place",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AddAddressScreenPreview() {
    RidaLightTheme {
        AddAddressScreen()
    }
}
