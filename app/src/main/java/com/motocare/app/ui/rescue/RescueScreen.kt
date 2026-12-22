package com.motocare.app.ui.rescue

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motocare.app.data.nearby.NearbyPlace
import com.motocare.app.data.nearby.PlaceCategory
import com.motocare.app.data.nearby.RescueHotline
import com.motocare.app.data.nearby.RescueHotlines
import com.motocare.app.data.nearby.UserCoordinates
import com.motocare.app.ui.AppViewModelProvider
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescueScreen(
    onBack: () -> Unit,
    viewModel: RescueViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasLocationPermission by remember {
        mutableStateOf(context.hasLocationPermission())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            viewModel.loadNearby()
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission && !state.hasSearched && !state.loading) {
            viewModel.loadNearby()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Repair & Rescue", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (hasLocationPermission) {
                                viewModel.loadNearby()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                        },
                        enabled = !state.loading,
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SosQuickCard(
                    coordinates = state.coordinates,
                    onShareSos = { shareSosLocation(context, state.coordinates) },
                    onOpenGoogleMaps = { openGoogleMapsSearch(context, state.coordinates) },
                )
            }

            item {
                HotlinesCard(
                    hotlines = RescueHotlines.defaultList,
                    onDial = { dialNumber(context, it) },
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Nearby Repair Shops & Gas Stations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    RadiusRow(
                        selectedRadius = state.radiusMeters,
                        onSelectRadius = { r ->
                            if (hasLocationPermission) {
                                viewModel.loadNearby(r)
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                        },
                    )
                    CategoryRow(
                        selected = state.selectedCategory,
                        onSelect = viewModel::selectCategory,
                    )
                }
            }

            when {
                !hasLocationPermission -> item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                "Location permission needed",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Grant GPS access to measure distance and get directions to the nearest repair shops and gas stations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                        )
                                    )
                                },
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Grant Location Access")
                            }
                        }
                    }
                }

                state.loading -> item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator()
                            Text(
                                "Locating & searching nearby shops...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                state.error != null -> item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                state.error!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            OutlinedButton(onClick = { viewModel.loadNearby() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                state.filteredPlaces.isEmpty() && state.hasSearched -> item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "No places found within ${state.radiusMeters / 1000} km on OpenStreetMap.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                "Try expanding the radius to 10 km or tap \"Search on Google Maps\" for broader results.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(onClick = { openGoogleMapsSearch(context, state.coordinates) }) {
                                Icon(Icons.Filled.Map, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Search on Google Maps")
                            }
                        }
                    }
                }

                else -> items(state.filteredPlaces, key = { it.id }) { place ->
                    PlaceCard(
                        place = place,
                        onNavigate = { openDirections(context, place) },
                        onCall = place.phone?.let { phone -> { dialNumber(context, phone) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SosQuickCard(
    coordinates: UserCoordinates?,
    onShareSos: () -> Unit,
    onOpenGoogleMaps: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Sos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Emergency Roadside SOS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Text(
                if (coordinates != null) {
                    "Current GPS: %.5f, %.5f".format(coordinates.lat, coordinates.lon)
                } else {
                    "Broken down? Share your GPS location with a friend or open Google Maps to find the nearest mechanic."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onShareSos,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.ShareLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share SOS", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenGoogleMaps,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Google Maps", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HotlinesCard(
    hotlines: List<RescueHotline>,
    onDial: (String) -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Emergency Hotlines",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            hotlines.forEachIndexed { idx, item ->
                if (idx > 0) HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${item.number} · ${item.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalIconButton(onClick = { onDial(item.number) }) {
                        Icon(Icons.Filled.Call, contentDescription = "Call ${item.name}")
                    }
                }
            }
        }
    }
}

@Composable
private fun RadiusRow(
    selectedRadius: Int,
    onSelectRadius: (Int) -> Unit,
) {
    val radii = listOf(2000 to "2 km", 5000 to "5 km", 10000 to "10 km")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        radii.forEach { (meters, label) ->
            FilterChip(
                selected = selectedRadius == meters,
                onClick = { onSelectRadius(meters) },
                label = { Text("Within $label") },
            )
        }
    }
}

@Composable
private fun CategoryRow(
    selected: PlaceCategory?,
    onSelect: (PlaceCategory?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text("All") },
            )
        }
        items(PlaceCategory.entries) { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(if (selected == cat) null else cat) },
                label = { Text(cat.label) },
            )
        }
    }
}

@Composable
private fun PlaceCard(
    place: NearbyPlace,
    onNavigate: () -> Unit,
    onCall: (() -> Unit)?,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (place.category) {
                        PlaceCategory.REPAIR -> Icons.Filled.Build
                        PlaceCategory.FUEL -> Icons.Filled.LocalGasStation
                        PlaceCategory.TYRES -> Icons.Filled.TireRepair
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        place.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        place.category.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    formatDistance(place.distanceMeters),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (place.address.isNotBlank()) {
                Text(
                    place.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!place.openingHours.isNullOrBlank()) {
                Text(
                    "Hours: ${place.openingHours}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                FilledTonalButton(onClick = onNavigate) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Directions")
                }
                if (onCall != null) {
                    OutlinedButton(onClick = onCall) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call")
                    }
                }
            }
        }
    }
}

private fun formatDistance(meters: Double): String =
    if (meters < 1000) "${meters.roundToInt()} m"
    else "%.1f km".format(meters / 1000.0)

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

private fun dialNumber(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    context.startActivity(intent)
}

private fun openDirections(context: Context, place: NearbyPlace) {
    val navUri = Uri.parse("google.navigation:q=${place.lat},${place.lon}")
    val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (navIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(navIntent)
    } else {
        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${place.lat},${place.lon}")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}

private fun openGoogleMapsSearch(context: Context, coords: UserCoordinates?) {
    val query = Uri.encode("motorcycle repair shop near me")
    val geoUri = if (coords != null) {
        Uri.parse("geo:${coords.lat},${coords.lon}?q=$query")
    } else {
        Uri.parse("geo:0,0?q=$query")
    }
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}

private fun shareSosLocation(context: Context, coords: UserCoordinates?) {
    val message = if (coords != null) {
        "SOS! My motorcycle broke down at this location, please help:\n" +
            "https://maps.google.com/?q=${coords.lat},${coords.lon}"
    } else {
        "SOS! My motorcycle broke down on the road, please help!"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "Share SOS location via"))
}
