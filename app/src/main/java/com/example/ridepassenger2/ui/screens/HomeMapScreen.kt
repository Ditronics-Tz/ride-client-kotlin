package com.example.ridepassenger2.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ridepassenger2.data.local.AppPrefs
import com.example.ridepassenger2.data.local.SessionManager
import com.example.ridepassenger2.data.repository.ActiveRide
import com.example.ridepassenger2.data.repository.NotificationRepository
import com.example.ridepassenger2.data.repository.RidePhase
import com.example.ridepassenger2.data.repository.RideRepository
import com.example.ridepassenger2.data.remote.MapServiceFactory
import com.example.ridepassenger2.data.remote.NominatimPlace
import com.example.ridepassenger2.data.remote.osrmCoords
import com.example.ridepassenger2.ui.components.RidaBottomBarClearance
import com.example.ridepassenger2.ui.components.RidaIcon
import com.example.ridepassenger2.ui.components.RidaIcons
import com.example.ridepassenger2.ui.components.RidaLogo
import com.example.ridepassenger2.ui.components.UserAvatar
import com.example.ridepassenger2.ui.map.RidaMapView
import com.example.ridepassenger2.ui.theme.RIDEPASSENGER2Theme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

// ---------------------------------------------------------------------------
// Palette — clean light home (Rida mint + white sheet + light map)
// ---------------------------------------------------------------------------
private val DarkPageBg = Color(0xFFF4F8F6)
private val DarkSheetBg = Color.White
private val DarkCardBg = Color(0xFFFAFCFB)
private val DarkCardBg2 = Color(0xFFF0F5F3)
private val DarkBorder = Color(0xFFDCE8E3)
private val DarkDivider = Color(0xFFE8EFF0)
private val DarkPill = Color(0xFFEEF5F2)

private val DarkTitle = Color(0xFF111827)
private val DarkBody = Color(0xFF374151)
private val DarkMuted = Color(0xFF667085)
private val DarkFaint = Color(0xFF98A6A0)
private val DarkChevron = Color(0xFF9CA3AF)

private val Mint = Color(0xFF00C878)
private val MintSoft = Color(0xFF00B368)
private val OnMintDark = Color.White

private val HomeGlassShape = RoundedCornerShape(24.dp)
private val HomeGlassFill = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.50f),
        Color(0xFFE9F8F1).copy(alpha = 0.22f),
        Color.White.copy(alpha = 0.36f)
    )
)
private val HomeGlassEdge = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.75f),
        Color.White.copy(alpha = 0.15f),
        Color.White.copy(alpha = 0.55f)
    )
)

private val DarCenter = GeoPoint(-6.7924, 39.2083)

// ---------------------------------------------------------------------------
// Home — dark, matched to reference: dark CARTO tiles + dark sheet
// ---------------------------------------------------------------------------
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeMapScreen(
    onProfile: () -> Unit = {},
    onNotification: () -> Unit = {},
    onRequestRide: () -> Unit = {},
    onPackage: () -> Unit = {},
    onSavedPlaces: () -> Unit = {},
    onPayment: () -> Unit = {},
    onSharedRides: () -> Unit = {}
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedTab by remember { mutableStateOf("Ride") }
    var selectedOption by remember { mutableStateOf("Car") }
    var showPaymentSheet by remember { mutableStateOf(false) }
    val paymentMethod by com.example.ridepassenger2.data.local.AppPrefs.payment(context).collectAsState(initial = "Cash")
    val savedHome by com.example.ridepassenger2.data.local.AppPrefs.homeQuery(context).collectAsState(initial = null)
    val savedWork by com.example.ridepassenger2.data.local.AppPrefs.workQuery(context).collectAsState(initial = null)
    val storedRecents by com.example.ridepassenger2.data.local.AppPrefs.recents(context).collectAsState(initial = emptyList())
    val historyItems by RideRepository.history.collectAsState()
    val quotedFare by RideRepository.quoteTzs.collectAsState()
    val rideError by RideRepository.rideActionError.collectAsState()
    val unreadCount by NotificationRepository.unreadCount.collectAsState()
    val scope = rememberCoroutineScope()

    // Saved passenger profile, including the uploaded avatar.
    val session by SessionManager.observe(context).collectAsState(initial = SessionManager.Session())

    LaunchedEffect(Unit) {
        RideRepository.refreshHistory()
        RideRepository.restoreActiveRideIfAny()
    }

    // Map state
    var currentLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var destination by remember { mutableStateOf<GeoPoint?>(null) }
    var destinationLabel by remember { mutableStateOf<String?>(null) }
    var routePoints by remember { mutableStateOf<List<GeoPoint>>(emptyList()) }
    var routeDistanceM by remember { mutableStateOf<Double?>(null) }
    var routeDurationS by remember { mutableStateOf<Double?>(null) }
    var mapCenter by remember { mutableStateOf(DarCenter) }
    var mapZoom by remember { mutableStateOf(13.8) }

    // Search (Nominatim)
    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<NominatimPlace>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchFocused by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf(false) }
    var resultsQuery by remember { mutableStateOf("") }
    var searchCompleted by remember { mutableStateOf(false) }
    var searchAttempt by remember { mutableIntStateOf(0) }
    val searchFocusRequester = remember { FocusRequester() }

    fun selectDestination(place: NominatimPlace) {
        destination = GeoPoint(place.lat.toDouble(), place.lon.toDouble())
        destinationLabel = place.displayName.substringBefore(",")
        query = destinationLabel.orEmpty()
        searchFocused = false
        searchResults = emptyList()
        keyboardController?.hide()
        scope.launch { AppPrefs.pushRecent(context, query) }
    }

    fun searchRides() {
        if (query.trim().length < 2) {
            searchFocusRequester.requestFocus()
            keyboardController?.show()
        } else {
            val firstResult = searchResults.firstOrNull()?.takeIf { resultsQuery == query }
            if (firstResult != null) selectDestination(firstResult)
            else {
                searchFocused = true
                searchAttempt++
            }
        }
    }

    val isPreview = LocalInspectionMode.current
    val permissionState = if (isPreview) null else rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val isPermissionGranted = permissionState?.status?.isGranted == true
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        if (!isPermissionGranted) return
        fusedClient.lastLocation.addOnSuccessListener { loc: Location? ->
            if (loc != null) {
                val gp = GeoPoint(loc.latitude, loc.longitude)
                currentLocation = gp; mapCenter = gp; mapZoom = 15.0
            } else {
                fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { cur ->
                        if (cur != null) {
                            val gp = GeoPoint(cur.latitude, cur.longitude)
                            currentLocation = gp; mapCenter = gp; mapZoom = 15.0
                        }
                    }
            }
        }
    }

    LaunchedEffect(Unit) { if (!isPermissionGranted && !isPreview) permissionState?.launchPermissionRequest() }
    LaunchedEffect(isPermissionGranted) { if (isPermissionGranted) fetchLocation() }

    LaunchedEffect(query, searchAttempt) {
        searchResults = emptyList()
        searchCompleted = false
        if (query.trim().length < 2) { searchResults = emptyList(); isSearching = false; searchError = false; return@LaunchedEffect }
        delay(520)
        isSearching = true
        searchError = false
        try {
            val q = if (query.contains(",")) query else "$query, Dar es Salaam"
            searchResults = MapServiceFactory.nominatim.search(query = q, limit = 6)
            resultsQuery = query
            searchCompleted = true
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) { searchResults = emptyList(); searchError = true } finally { isSearching = false }
    }

    // Road-following mint route (OSRM fastest). Falls back to the map center
    // as origin so a route still draws before the GPS fix lands.
    LaunchedEffect(destination, currentLocation) {
        val dest = destination
        if (dest == null) {
            routePoints = emptyList(); routeDistanceM = null; routeDurationS = null
            return@LaunchedEffect
        }
        val origin = currentLocation ?: mapCenter
        try {
            val coords = osrmCoords(origin.longitude, origin.latitude, dest.longitude, dest.latitude)
            val resp = MapServiceFactory.osrm.route(coords = coords)
            val route = resp.routes.firstOrNull()
            if (route != null && route.geometry.coordinates.size >= 2) {
                routePoints = route.geometry.coordinates.map { (lon, lat) -> GeoPoint(lat, lon) }
                routeDistanceM = route.distance; routeDurationS = route.duration
                // Snapshot for the Details screen + ride engine (real route, no fake map).
                RideRepository.saveRoute(
                    origin = origin,
                    destination = dest,
                    destinationLabel = destinationLabel ?: "Destination",
                    points = routePoints,
                    distanceM = route.distance,
                    durationS = route.duration
                )
                mapCenter = GeoPoint((origin.latitude + dest.latitude) / 2, (origin.longitude + dest.longitude) / 2)
                mapZoom = when { route.distance < 3000 -> 15.0; route.distance < 8000 -> 13.8; route.distance < 15000 -> 12.8; else -> 11.5 }
            } else {
                routePoints = emptyList()
                Toast.makeText(context, "No road route found to that pin", Toast.LENGTH_SHORT).show()
            }
        } catch (cancelled: CancellationException) { throw cancelled
        } catch (_: Exception) {
            routePoints = emptyList()
            Toast.makeText(context, "Couldn't calculate the route — check connection", Toast.LENGTH_SHORT).show()
        }
    }

    val driverPins = emptyList<GeoPoint>()

    val etaText = routeDurationS?.let { "${(it / 60).toInt()} min" } ?: "—"
    val priceText = quotedFare?.let { "TZS ${"%,d".format(it)}" } ?: "—"

    LaunchedEffect(rideError) {
        rideError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    // ---- Live ride from backend (RideRepository polls API) ----
    val activeRide by RideRepository.activeRide.collectAsState()
    val justCompleted by RideRepository.lastCompleted.collectAsState()
    val driverPin by RideRepository.driverPin.collectAsState()
    val actionPending by RideRepository.rideActionPending.collectAsState()
    val busy = activeRide != null || actionPending

    // Jump to live tracking the moment the driver starts arriving.
    LaunchedEffect(activeRide?.phase) {
        if (activeRide?.phase == RidePhase.ARRIVING) onRequestRide()
    }

    // Completion toast (fires when returning from the ride screen too)
    LaunchedEffect(justCompleted) {
        justCompleted?.let {
            Toast.makeText(context, "Trip completed • ${it.price} • saved to Activity", Toast.LENGTH_LONG).show()
            RideRepository.consumeCompleted()
        }
    }

    // Freeze the current road route for the engine + Details screen.
    // (The OSRM effect above also saves on every recalc; this guards the
    // tap-Request-instantly race.)
    fun snapshotRoute() {
        val dest = destination ?: return
        RideRepository.saveRoute(
            origin = currentLocation ?: mapCenter,
            destination = dest,
            destinationLabel = destinationLabel ?: "Destination",
            points = routePoints,
            distanceM = routeDistanceM,
            durationS = routeDurationS,
            vehicleType = selectedOption
        )
    }

    LaunchedEffect(selectedOption, destination, currentLocation) {
        val dest = destination ?: return@LaunchedEffect
        RideRepository.refreshQuote(currentLocation ?: mapCenter, dest, selectedOption)
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkPageBg)) {
        RidaMapView(
            modifier = Modifier.fillMaxSize(),
            center = mapCenter,
            zoom = mapZoom,
            useGoogleTiles = false,
            useSatellite = false,
            useDarkTiles = false,
            currentLocation = currentLocation,
            destination = destination,
            routePoints = routePoints,
            driverLocations = if (driverPin != null && busy) listOf(driverPin!!) else driverPins,
            enableMyLocation = isPermissionGranted
        )

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(6.dp))

            // Translucent glass lets the map show through while controls stay crisp.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = HomeGlassShape,
                        ambientColor = Color(0xFF163C2F).copy(alpha = 0.05f),
                        spotColor = Color(0xFF163C2F).copy(alpha = 0.08f)
                    )
                    .clip(HomeGlassShape)
                    .background(HomeGlassFill)
                    .border(1.dp, HomeGlassEdge, HomeGlassShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        RidaLogo(green = Mint)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.26f))
                                    .border(1.dp, Color.White.copy(alpha = 0.80f), CircleShape)
                                    .clickable(onClick = onNotification),
                                contentAlignment = Alignment.Center
                            ) {
                                RidaIcon(RidaIcons.Notifications, contentDescription = "Notifications", modifier = Modifier.size(16.dp), tint = DarkTitle)
                                if (unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Mint)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.26f))
                                    .border(1.dp, Color.White.copy(alpha = 0.80f), CircleShape)
                                    .clickable(onClick = onProfile),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    name = session.name,
                                    photoUrl = session.profilePictureUrl,
                                    modifier = Modifier.fillMaxSize(),
                                    contentDescription = "Profile",
                                    photoVersion = session.profilePictureVersion
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.40f)))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        RidaIcon(RidaIcons.Rides, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.Black)
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it; searchFocused = true },
                            modifier = Modifier.weight(1f).focusRequester(searchFocusRequester)
                                .onFocusChanged { if (it.isFocused) searchFocused = true },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { searchRides() }),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.5.sp, color = DarkTitle),
                            cursorBrush = SolidColor(Color.Black),
                            decorationBox = { innerTextField ->
                                if (query.isEmpty()) {
                                    Text(text = "Look for rides", fontSize = 13.sp, color = DarkBody)
                                }
                                innerTextField()
                            }
                        )
                        if (query.isNotEmpty()) {
                            HomeGlassIconButton(icon = RidaIcons.Close, label = "Clear search") {
                                query = ""; destination = null; destinationLabel = null; RideRepository.clearRoute()
                                routePoints = emptyList(); searchResults = emptyList()
                            }
                        }
                        HomeGlassIconButton(icon = RidaIcons.Search, label = "Search rides", onClick = { searchRides() })
                    }
                }
            }

            // Mode bar: Shared rides entry integrated cleanly below search without pushing the map down
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SharedTripEntry(onOpen = onSharedRides, label = "Find a shared ride")
            }

            // Nominatim results — dark dropdown under the search card
            AnimatedVisibility(visible = searchFocused && (isSearching || searchError || searchCompleted)) {
                Box(modifier = Modifier.padding(top = 8.dp).fillMaxWidth().shadow(8.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(DarkCardBg2).border(1.dp, DarkBorder, RoundedCornerShape(16.dp))) {
                    if (isSearching) Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Mint)
                        Text(text = "Searching destinations…", fontSize = 12.sp, color = DarkMuted)
                    } else if (searchError) Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RidaIcon(RidaIcons.Warning, contentDescription = null, modifier = Modifier.size(18.dp), tint = DarkMuted)
                        Text(text = "Couldn't search — check your connection and retry", fontSize = 12.sp, color = DarkMuted)
                    } else if (searchResults.isEmpty()) {
                        Text("No matching destinations. Try another name.", modifier = Modifier.padding(14.dp), fontSize = 12.sp, color = DarkMuted)
                    } else LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                        items(searchResults) { place ->
                            Row(modifier = Modifier.fillMaxWidth().clickable { selectDestination(place) }.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(DarkPill), contentAlignment = Alignment.Center) { RidaIcon(RidaIcons.SavedPlace, contentDescription = null, modifier = Modifier.size(16.dp), tint = Mint) }
                                Column(modifier = Modifier.weight(1f)) { Text(text = place.displayName.substringBefore(","), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = DarkTitle); Text(text = place.displayName, fontSize = 11.sp, color = DarkMuted, maxLines = 1) }
                            }
                            if (place != searchResults.last()) Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DarkDivider))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = RidaBottomBarClearance + 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val current = activeRide
            if (current != null) {
                RideStatusCard(
                    phase = current.phase,
                    ride = current,
                    onOpenDetails = onRequestRide,
                    onCancel = { RideRepository.cancelRide() }
                )
            } else if (destination != null) {
                val vehicleOptions = listOf("Car", "Bajaji", "Boda", "XL")
                val distLabel = routeDistanceM?.let {
                    if (it >= 1000.0) String.format(java.util.Locale.US, "%.1f km", it / 1000.0)
                    else "${it.toInt()} m"
                }
                val routeMeta = listOfNotNull(distLabel, etaText.takeIf { it != "—" }).joinToString(" · ")

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, DarkBorder),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = destinationLabel ?: "Destination",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (routeMeta.isNotBlank()) "From your location · $routeMeta" else "From your current location",
                                    fontSize = 12.sp,
                                    color = DarkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    query = ""
                                    destination = null
                                    destinationLabel = null
                                    routePoints = emptyList()
                                    routeDistanceM = null
                                    routeDurationS = null
                                    RideRepository.clearRoute()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                RidaIcon(RidaIcons.Close, contentDescription = "Clear destination", modifier = Modifier.size(18.dp), tint = DarkMuted)
                            }
                        }

                        // Vehicle type selector matching driver enrollment wire types (car, bajaji, boda, xl)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            vehicleOptions.forEach { option ->
                                val selected = selectedOption == option
                                Surface(
                                    onClick = { selectedOption = option },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) Mint.copy(alpha = 0.14f) else DarkCardBg,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) Mint else DarkBorder
                                    )
                                ) {
                                    Text(
                                        text = option,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) DarkTitle else DarkMuted,
                                        maxLines = 1,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Estimated fare", fontSize = 11.5.sp, color = DarkMuted)
                                Text(
                                    text = if (quotedFare != null) priceText else "Estimating…",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkTitle
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DarkPill,
                                border = BorderStroke(1.dp, DarkBorder)
                            ) {
                                Text(
                                    text = paymentMethod,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkTitle
                                )
                            }
                        }

                        Button(
                            enabled = !actionPending && currentLocation != null,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Mint,
                                contentColor = Color.White,
                                disabledContainerColor = DarkCardBg2,
                                disabledContentColor = DarkMuted
                            ),
                            onClick = {
                                snapshotRoute()
                                RideRepository.requestRide("Pickup", destinationLabel ?: "Destination", priceText, selectedOption, onRequestRide)
                            }
                        ) {
                            Text(
                                text = when {
                                    actionPending -> "Requesting ride…"
                                    currentLocation == null -> "Enable location to request a ride"
                                    quotedFare != null -> "Request $selectedOption · $priceText"
                                    else -> "Request $selectedOption ride"
                                },
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Keep the location control accessible without overlapping the booking/status card.
        val hasBottomCard = activeRide != null || destination != null
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = RidaBottomBarClearance + if (hasBottomCard) 250.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HomeGlassIconButton(icon = RidaIcons.Locate, label = "Use current location") {
                if (!isPermissionGranted) permissionState?.launchPermissionRequest() else fetchLocation()
            }
        }
    }

    // Pending saved-place handoff (SavedPlaces "Go here" → search + focus)
    LaunchedEffect(Unit) {
        // Consumed on every resume: if we just popped back from Saved Places, fill the box.
        // Poll once per composition; PendingSearch is cleared after use.
    }
    LaunchedEffect(savedHome, savedWork) { /* keep cards fresh */ }
    if (com.example.ridepassenger2.ui.screens.PendingSearch.query != null) {
        LaunchedEffect(com.example.ridepassenger2.ui.screens.PendingSearch.query) {
            val q = com.example.ridepassenger2.ui.screens.PendingSearch.query
            com.example.ridepassenger2.ui.screens.PendingSearch.query = null
            if (!q.isNullOrBlank()) { query = q; searchFocused = true }
        }
    }

    // Payment picker — replaces the old "coming soon" toast
    if (showPaymentSheet) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            containerColor = DarkSheetBg
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(text = "Choose payment", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
                Text(text = "Driver sees this before pickup.", fontSize = 12.sp, color = DarkMuted)
                Spacer(modifier = Modifier.height(12.dp))
                com.example.ridepassenger2.data.local.AppPrefs.PAYMENT_OPTIONS.forEach { method ->
                    val sel = paymentMethod == method
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(if (sel) DarkCardBg else DarkCardBg.copy(alpha = 0.6f))
                            .border(1.dp, if (sel) Mint else DarkBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch {
                                    com.example.ridepassenger2.data.local.AppPrefs.setPayment(context, method)
                                    showPaymentSheet = false
                                }
                            }
                            .padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = method, fontSize = 13.5.sp, color = DarkTitle, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        if (sel) RidaIcon(RidaIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = Mint)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = { showPaymentSheet = false; onPayment() })
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Text(text = "Manage payment methods", color = Mint, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold); RidaIcon(RidaIcons.Forward, contentDescription = null, modifier = Modifier.size(16.dp), tint = Mint) } }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Dark helpers
// ---------------------------------------------------------------------------
data class ShareRideItem(val time: String, val seatsTaken: Int, val price: String, val full: Boolean = false)

@Composable
private fun SharedRidesSection(onJoin: (ShareRideItem) -> Unit) {
    val rides = emptyList<ShareRideItem>()
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(Mint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) { RidaIcon(RidaIcons.Users, contentDescription = null, modifier = Modifier.size(16.dp), tint = Mint) }
            Text(text = "Shared rides", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
        }
        Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(DarkPill).padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text(text = "Split the cost", fontSize = 11.sp, color = DarkMuted, fontWeight = FontWeight.Medium)
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    if (rides.isEmpty()) {
        Text(
            text = "No shared rides available nearby right now.",
            fontSize = 12.sp,
            color = DarkMuted,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rides.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkCardBg)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkPill)
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        RidaIcon(RidaIcons.Rides, contentDescription = null, modifier = Modifier.size(24.dp), tint = Mint)
                    }
                    Column {
                        Text(text = item.time, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 2.dp)) {
                            RidaIcon(RidaIcons.Account, contentDescription = null, modifier = Modifier.size(14.dp), tint = DarkMuted)
                            Text(text = "${item.seatsTaken}/3 seats", fontSize = 11.sp, color = DarkMuted)
                        }
                        Text(text = item.price, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkTitle, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                if (item.full) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(DarkPill)
                            .border(1.dp, DarkBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(text = "Full", fontSize = 12.sp, color = DarkMuted)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MintSoft)
                            .clickable(onClick = { onJoin(item) })
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Join", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnMintDark)
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun HomeGlassIconButton(icon: Int, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
            .shadow(6.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.10f))
            .clip(CircleShape)
            .background(HomeGlassFill)
            .border(1.dp, HomeGlassEdge, CircleShape)
    ) {
        RidaIcon(icon, contentDescription = label, modifier = Modifier.size(22.dp), tint = Color.Black)
    }
}

@Composable
private fun RideStatusCard(
    phase: RidePhase,
    ride: ActiveRide,
    onOpenDetails: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        onClick = onOpenDetails,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Mint.copy(alpha = 0.45f)),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (phase) {
                RidePhase.SEARCHING -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp, color = Mint)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Finding your driver…", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
                            Text(text = "Usually under a minute", fontSize = 11.5.sp, color = DarkMuted)
                        }
                    }
                }
                RidePhase.DRIVER_FOUND, RidePhase.ARRIVING -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Mint.copy(alpha = 0.14f)).border(1.dp, Mint.copy(alpha = 0.25f), CircleShape), contentAlignment = Alignment.Center) {
                            Text(text = ride.driver?.name?.firstOrNull()?.toString() ?: "D", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Mint)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (phase == RidePhase.ARRIVING) "Driver arriving now" else "Driver found!",
                                fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkTitle
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = ride.driver?.name.orEmpty(), fontSize = 12.sp, color = DarkBody, fontWeight = FontWeight.SemiBold)
                                ride.driver?.rating?.takeIf { it > 0 }?.let { rating ->
                                    RidaIcon(RidaIcons.Star, contentDescription = null, modifier = Modifier.size(13.dp), tint = Mint)
                                    Text(text = rating.toString(), fontSize = 12.sp, color = DarkBody, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(
                                text = "${ride.driver?.car ?: ""} • ${ride.driver?.plate ?: ""}",
                                fontSize = 11.sp, color = DarkMuted
                            )
                        }
                        ride.etaMin?.takeIf { it > 0 }?.let { eta ->
                            Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Mint.copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(text = "$eta min", fontSize = 11.sp, color = Mint, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                RidePhase.IN_TRIP -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Mint), contentAlignment = Alignment.Center) {
                            RidaIcon(RidaIcons.Forward, contentDescription = null, modifier = Modifier.size(20.dp), tint = OnMintDark)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "You're on your way", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
                            Text(text = "Heading to ${ride.destination}", fontSize = 11.5.sp, color = DarkMuted)
                        }
                    }
                }
                else -> Unit
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenDetails,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Color.White)
                ) {
                    Text("Open active ride", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                if (phase != RidePhase.IN_TRIP) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD92D20))
                    ) {
                        Text("Cancel", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrustItem(value: String, label: String, showRatingStar: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
            if (showRatingStar) RidaIcon(RidaIcons.Star, contentDescription = null, modifier = Modifier.size(13.dp), tint = Mint)
        }
        Text(text = label, fontSize = 10.5.sp, color = DarkMuted)
    }
}

@Composable
private fun SavedPlaceCard(icon: Int, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCardBg)
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(DarkPill), contentAlignment = Alignment.Center) { RidaIcon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = Mint) }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = DarkBody)
            Text(text = subtitle, fontSize = 11.sp, color = DarkMuted)
        }
    }
}

@Composable
private fun PaymentRow(method: String = "Cash", onChange: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCardBg2)
            .border(1.dp, DarkBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(onClick = onChange)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(DarkPill), contentAlignment = Alignment.Center) {
            RidaIcon(
                icon = when (method) { "M-Pesa", "Tigo Pesa" -> RidaIcons.MobileMoney; "HaloPesa", "Card" -> RidaIcons.Payment; else -> RidaIcons.Cash },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Mint,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = method, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = DarkBody)
            Text(text = "Default payment", fontSize = 11.sp, color = DarkMuted)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = "Change", fontSize = 11.5.sp, color = Mint, fontWeight = FontWeight.SemiBold)
            RidaIcon(RidaIcons.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = Mint)
        }
    }
}

@Composable
private fun PremiumRideOption(title: String, subtitle: String, price: String, eta: String, badge: String? = null, selected: Boolean, onClick: () -> Unit) {
    val border = if (selected) Mint else DarkBorder
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = if (selected) 6.dp else 1.dp, shape = RoundedCornerShape(18.dp), ambientColor = if (selected) Mint.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(18.dp))
            .background(DarkCardBg)
            .border(width = if (selected) 1.6.dp else 1.dp, color = border, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) Mint.copy(alpha = 0.14f) else DarkPill).border(1.dp, if (selected) Mint.copy(alpha = 0.25f) else DarkBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                RidaIcon(RidaIcons.Rides, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (selected) Mint else DarkFaint)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkTitle)
                    if (badge != null && selected) Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(Mint.copy(alpha = 0.14f)).border(1.dp, Mint.copy(alpha = 0.20f), RoundedCornerShape(999.dp)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                        Text(text = badge, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Mint)
                    }
                }
                Text(text = subtitle, fontSize = 11.5.sp, color = DarkMuted, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = price, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = DarkTitle)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (selected) Mint else DarkChevron))
                Text(text = eta, fontSize = 11.sp, color = if (selected) Mint else DarkMuted, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
            }
            if (selected) Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(Mint), contentAlignment = Alignment.Center) { RidaIcon(RidaIcons.Check, contentDescription = null, modifier = Modifier.size(13.dp), tint = OnMintDark) }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun HomeMapScreenPreview() {
    RIDEPASSENGER2Theme {
        HomeMapScreen()
    }
}
