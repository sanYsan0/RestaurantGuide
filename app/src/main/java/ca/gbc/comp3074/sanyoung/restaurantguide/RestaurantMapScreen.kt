package ca.gbc.comp3074.sanyoung.restaurantguide

import android.location.Geocoder
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

@Suppress("DEPRECATION")
@Composable
fun RestaurantMapScreen(
    restaurants: List<RestaurantEntity>,
    onNavigate: (String) -> Unit,
    onRestaurantClick: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val visible = restaurants.filter { it.name.contains(search, true) || it.cuisines.contains(search, true) }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val map = remember {
        Configuration.getInstance().load(context, context.getSharedPreferences("map_settings", 0))
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(12.0)
            controller.setCenter(GeoPoint(43.6532, -79.3832))
        }
    }
    DisposableEffect(map, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> map.onResume()
                Lifecycle.Event.ON_PAUSE -> map.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); map.onPause(); map.onDetach() }
    }
    var locations by remember { mutableStateOf<List<Pair<RestaurantEntity, GeoPoint>>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<RestaurantEntity?>(null) }
    LaunchedEffect(visible, retry) {
        loading = true
        selected = null
        locations = withContext(Dispatchers.IO) {
            val geocoder = Geocoder(context, Locale.getDefault())
            visible.mapNotNull { restaurant ->
                try {
                    if (restaurant.address.isBlank() || !Geocoder.isPresent()) null
                    else geocoder.getFromLocationName(restaurant.address, 1)?.firstOrNull()?.let {
                        restaurant to GeoPoint(it.latitude, it.longitude)
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { null }
            }
        }
        loading = false
    }
    LaunchedEffect(locations) {
        map.overlays.clear()
        locations.forEach { (restaurant, point) ->
            map.overlays.add(Marker(map).apply {
                position = point
                title = restaurant.name
                snippet = restaurant.address
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { marker, _ ->
                    selected = restaurant
                    marker.showInfoWindow()
                    true
                }
            })
        }
        locations.firstOrNull()?.let { map.controller.setCenter(it.second) }
        map.invalidate()
    }
    Scaffold(bottomBar = {
        Row(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = { onNavigate("Home") }) { Text("Home") }
            TextButton(onClick = { onNavigate("List") }) { Text("List") }
            TextButton(onClick = { onNavigate("Add") }) { Text("Add") }
            TextButton(onClick = { onNavigate("About") }) { Text("About") }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
            Text("Restaurant Map", style = MaterialTheme.typography.headlineSmall)
            Text("© OpenStreetMap contributors", style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), label = { Text("Search name or tag") }, singleLine = true)
            AndroidView(factory = { map }, modifier = Modifier.weight(1f).fillMaxWidth())
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(if (restaurants.isEmpty()) "Add a restaurant to see it on the map." else if (loading) "Finding restaurant addresses…" else "${locations.size} of ${visible.size} restaurants located")
            if (!loading && locations.size < visible.size) {
                Text("Some addresses could not be located. Check the full street address and internet connection.")
                TextButton(onClick = { retry++ }) { Text("Retry") }
            }
            selected?.let { restaurant ->
                Button(onClick = { onRestaurantClick(restaurant.id) }, modifier = Modifier.fillMaxWidth()) { Text("View ${restaurant.name}") }
                OutlinedButton(onClick = { openRestaurantDirections(context, restaurant.address) }, modifier = Modifier.fillMaxWidth()) { Text("Directions") }
            }
            Column(Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())) {
                locations.forEach { (restaurant, point) ->
                    TextButton(onClick = { selected = restaurant; map.controller.setZoom(16.0); map.controller.animateTo(point) }) { Text(restaurant.name) }
                }
            }
        }
    }
}
