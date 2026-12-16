package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.PoliceStation
import com.example.data.model.PncReferenceData
import com.example.data.model.PublicMapIncident
import com.example.ui.components.PncTopHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.LocalPncSemanticColors
import com.example.util.GeoResult
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.launch

private sealed interface MapPinSelection {
    data class StationPin(val station: PoliceStation) : MapPinSelection
    data class IncidentPin(val incident: PublicMapIncident) : MapPinSelection
}

// Kinshasa bounding box for projection onto canvas
private const val MIN_LAT = -4.43
private const val MAX_LAT = -4.28
private const val MIN_LNG = 15.23
private const val MAX_LNG = 15.42

@Composable
fun IncidentMapScreen(
    incidents: List<PublicMapIncident>,
    stations: List<PoliceStation>,
    focusDistrict: String?,
    onFetchLocation: suspend (Context) -> GeoResult?,
    onOpenDirections: (lat: Double, lng: Double, label: String) -> Unit,
    onReportAtLocation: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalPncSemanticColors.current

    var satelliteMode by remember { mutableStateOf(false) }
    var filterMode by remember { mutableStateOf("tous") } // tous, sos, accident, incident, stations
    var zoom by remember { mutableFloatStateOf(1.1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var selectedPin by remember { mutableStateOf<MapPinSelection?>(null) }
    var userGeo by remember { mutableStateOf<GeoResult?>(null) }

    BackHandler { onBack() }

    val locPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch {
                userGeo = onFetchLocation(context)
            }
        }
    }

    val filteredIncidents = remember(incidents, filterMode) {
        when (filterMode) {
            "sos" -> incidents.filter { it.isSos || it.category.contains("Braquage", true) }
            "accident" -> incidents.filter { it.category.contains("Accident", true) }
            "incident" -> incidents.filter { !it.isSos && !it.category.contains("Accident", true) }
            "stations" -> emptyList()
            else -> incidents
        }
    }

    val showStations = filterMode == "tous" || filterMode == "stations"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Carte de sécurité",
            subtitle = focusDistrict?.let { "Secteur : $it" } ?: "Kinshasa · Postes & incidents",
            onBack = onBack,
            trailingContent = {
                TextButton(
                    onClick = { satelliteMode = !satelliteMode },
                    modifier = Modifier.testTag("map_style_toggle")
                ) {
                    Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (satelliteMode) "Plan" else "Vue réelle")
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "tous" to "Tous",
                    "sos" to "Braquage / SOS",
                    "accident" to "Accidents",
                    "incident" to "Incidents",
                    "stations" to "Postes PNC"
                )
            ) { (key, label) ->
                FilterChip(
                    selected = filterMode == key,
                    onClick = {
                        filterMode = key
                        selectedPin = null
                    },
                    label = { Text(label) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(if (satelliteMode) Color(0xFF1A2A22) else Color(0xFFEAF0F6))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        zoom = (zoom * zoomChange).coerceIn(0.85f, 2.8f)
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-400f, 400f),
                            y = (panOffset.y + pan.y).coerceIn(-400f, 400f)
                        )
                    }
                }
        ) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

            fun project(lat: Double, lng: Double): Offset {
                val nx = ((lng - MIN_LNG) / (MAX_LNG - MIN_LNG)).toFloat()
                val ny = ((MAX_LAT - lat) / (MAX_LAT - MIN_LAT)).toFloat()
                val cx = widthPx / 2f
                val cy = heightPx / 2f
                return Offset(
                    x = cx + (nx - 0.5f) * widthPx * zoom + panOffset.x,
                    y = cy + (ny - 0.5f) * heightPx * zoom + panOffset.y
                )
            }

            // Custom Kinshasa vector map backdrop
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridColor = if (satelliteMode) Color.White.copy(alpha = 0.08f) else Color(0xFFCBD5E1)
                val roadMajorColor = if (satelliteMode) Color(0xFFFACC15).copy(alpha = 0.5f) else Color.White
                val riverColor = if (satelliteMode) Color(0xFF0E4A6B) else Color(0xFF93C5FD)

                // Grid lines
                val step = 72.dp.toPx()
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += step
                }

                // Fleuve Congo along the north edge
                val riverStart = project(-4.290, 15.23)
                val riverMid = project(-4.294, 15.31)
                val riverEnd = project(-4.315, 15.42)
                val riverPath = Path().apply {
                    moveTo(riverStart.x - 100f, riverStart.y - 80f)
                    lineTo(riverEnd.x + 100f, riverEnd.y - 80f)
                    lineTo(riverEnd.x + 100f, riverEnd.y + 34f)
                    quadraticTo(riverMid.x, riverMid.y + 42f, riverStart.x - 100f, riverStart.y + 30f)
                    close()
                }
                drawPath(riverPath, riverColor)

                // Boulevard du 30 Juin (Gombe -> Kintambo)
                val b30Start = project(-4.303, 15.275)
                val b30End = project(-4.318, 15.320)
                drawLine(roadMajorColor, b30Start, b30End, strokeWidth = 9f, cap = StrokeCap.Round)

                // Boulevard Lumumba (Limete -> Ndjili)
                val lumStart = project(-4.342, 15.330)
                val lumEnd = project(-4.395, 15.405)
                drawLine(roadMajorColor, lumStart, lumEnd, strokeWidth = 10f, cap = StrokeCap.Round)

                // Avenue Kasa-Vubu (Gombe -> Kalamu -> Matete)
                val kvStart = project(-4.312, 15.302)
                val kvMid = project(-4.340, 15.312)
                val kvEnd = project(-4.392, 15.345)
                drawLine(roadMajorColor, kvStart, kvMid, strokeWidth = 7f, cap = StrokeCap.Round)
                drawLine(roadMajorColor, kvMid, kvEnd, strokeWidth = 7f, cap = StrokeCap.Round)

                // Route de Matadi (Kintambo -> Ngaliema UPN)
                val matStart = project(-4.326, 15.276)
                val matEnd = project(-4.370, 15.245)
                drawLine(roadMajorColor, matStart, matEnd, strokeWidth = 7f, cap = StrokeCap.Round)

                // Subtle pulse rings around incidents
                filteredIncidents.forEach { inc ->
                    val lat = inc.latitude ?: -4.33
                    val lng = inc.longitude ?: 15.31
                    val pt = project(lat, lng)
                    val color = if (inc.isSos) semantic.sos else semantic.warning
                    drawCircle(color = color.copy(alpha = 0.16f), radius = 28.dp.toPx(), center = pt)
                    drawCircle(
                        color = color.copy(alpha = 0.5f),
                        radius = 28.dp.toPx(),
                        center = pt,
                        style = Stroke(width = 2f)
                    )
                }
            }

            // Commune Name Watermark Labels
            listOf(
                "Gombe" to (-4.304 to 15.301),
                "Kintambo" to (-4.326 to 15.272),
                "Kalamu" to (-4.342 to 15.305),
                "Limete" to (-4.353 to 15.341),
                "Ngaliema" to (-4.356 to 15.252),
                "Lemba" to (-4.397 to 15.326),
                "Matete" to (-4.388 to 15.349),
                "Ndjili" to (-4.392 to 15.388)
            ).forEach { (name, coords) ->
                val p = project(coords.first, coords.second)
                Text(
                    text = name.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (satelliteMode) Color.White.copy(alpha = 0.6f)
                    else Color(0xFF475569).copy(alpha = 0.72f),
                    modifier = Modifier.offset {
                        IntOffset((p.x - 24.dp.toPx()).roundToInt(), (p.y + 18.dp.toPx()).roundToInt())
                    }
                )
            }

            // Station Markers
            if (showStations) {
                stations.forEach { st ->
                    val p = project(st.latitude ?: -4.32, st.longitude ?: 15.31)
                    Surface(
                        color = BrandNavy,
                        shape = CircleShape,
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .offset {
                                IntOffset((p.x - 18.dp.toPx()).roundToInt(), (p.y - 18.dp.toPx()).roundToInt())
                            }
                            .size(36.dp)
                            .clickable { selectedPin = MapPinSelection.StationPin(st) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPolice,
                                contentDescription = st.name,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Incident Markers
            filteredIncidents.forEach { inc ->
                val p = project(inc.latitude ?: -4.33, inc.longitude ?: 15.31)
                val markerColor = if (inc.isSos) semantic.sos else semantic.warning
                Surface(
                    color = markerColor,
                    shape = CircleShape,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .offset {
                            IntOffset((p.x - 19.dp.toPx()).roundToInt(), (p.y - 19.dp.toPx()).roundToInt())
                        }
                        .size(38.dp)
                        .clickable { selectedPin = MapPinSelection.IncidentPin(inc) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = inc.category,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // User GPS blue dot
            userGeo?.let { geo ->
                val p = project(geo.latitude, geo.longitude)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((p.x - 10.dp.toPx()).roundToInt(), (p.y - 10.dp.toPx()).roundToInt())
                        }
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB))
                )
            }

            // Top-left Legend Pill
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    LegendDot(color = BrandNavy, label = "Poste PNC")
                    LegendDot(color = semantic.warning, label = "Incident")
                    LegendDot(color = semantic.sos, label = "SOS")
                }
            }

            // Right Map Controls (GPS + Zoom)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                scope.launch {
                                    userGeo = onFetchLocation(context)
                                    panOffset = Offset.Zero
                                }
                            } else {
                                locPermLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("map_locate_button")
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Ma position")
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 4.dp
                ) {
                    Column {
                        IconButton(onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.8f) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Zoomer")
                        }
                        IconButton(onClick = { zoom = (zoom - 0.25f).coerceAtLeast(0.85f) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Dézoomer")
                        }
                    }
                }
            }

            // Selected Pin Bottom Card
            selectedPin?.let { sel ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                ) {
                    when (sel) {
                        is MapPinSelection.StationPin -> {
                            val st = sel.station
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = st.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { selectedPin = null }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                                    }
                                }
                                Text(
                                    text = "${st.address} · ${st.hours}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        onOpenDirections(
                                            st.latitude ?: -4.32,
                                            st.longitude ?: 15.31,
                                            st.name
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Directions, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Itinéraire vers ce poste")
                                }
                            }
                        }

                        is MapPinSelection.IncidentPin -> {
                            val inc = sel.incident
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${inc.category} · ${inc.reference}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { selectedPin = null }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                                    }
                                }
                                Text(
                                    text = "${inc.location} · ${inc.status.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onReportAtLocation(inc.location) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Signaler dans cette zone")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PoliceStationsScreen(
    stations: List<PoliceStation>,
    onToggleFavorite: (PoliceStation) -> Unit,
    onCallStation: (String) -> Unit,
    onLocateOnMap: (String) -> Unit,
    onFetchLocation: suspend (Context) -> GeoResult?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val semantic = LocalPncSemanticColors.current

    var searchQuery by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf("tous") } // proches, tous, favoris
    var userGeo by remember { mutableStateOf<GeoResult?>(null) }
    var selectedStation by remember { mutableStateOf<PoliceStation?>(null) }

    BackHandler { onBack() }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            // Best effort
        }
    }

    val refLat = userGeo?.latitude ?: -4.325
    val refLng = userGeo?.longitude ?: 15.312

    val displayedStations = remember(stations, searchQuery, filterTab, refLat, refLng) {
        val base = stations.filter { st ->
            val q = searchQuery.trim()
            q.isEmpty() || st.name.contains(q, true) || st.commune.contains(q, true) || st.address.contains(q, true)
        }
        when (filterTab) {
            "favoris" -> base.filter { it.isFavorite }
            "proches" -> base.sortedBy {
                haversineKm(refLat, refLng, it.latitude ?: -4.32, it.longitude ?: 15.31)
            }
            else -> base
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Postes de police",
            subtitle = "Commissariats et sous-commissariats",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher une commune ou un commissariat…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stations_search_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "proches" to "Proches",
                    "tous" to "Tous",
                    "favoris" to "Favoris"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterTab == key,
                        onClick = {
                            filterTab = key
                            if (key == "proches") {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!hasPerm) {
                                    locLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                        },
                        label = { Text(label) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(displayedStations, key = { it.id }) { st ->
                val distKm = haversineKm(refLat, refLng, st.latitude ?: -4.32, st.longitude ?: 15.31)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .clickable { selectedStation = st }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = st.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${st.commune} · ~${String.format("%.1f", distKm)} km",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavorite(st) },
                                modifier = Modifier.testTag("station_fav_${st.id}")
                            ) {
                                Icon(
                                    imageVector = if (st.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = if (st.isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                                    tint = if (st.isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = st.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "${st.operationalStatus} · ${st.hours}",
                                containerColor = semantic.successContainer,
                                contentColor = semantic.onSuccessContainer
                            )
                            Text(
                                text = st.phone,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    selectedStation?.let { st ->
        AlertDialog(
            onDismissRequest = { selectedStation = null },
            title = { Text(st.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(st.address, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${st.hours} · ${st.activeUnits} unités actives",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Téléphone : ${st.phone}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(st.phone))
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copier")
                    }
                    TextButton(
                        onClick = {
                            val commune = st.commune
                            selectedStation = null
                            onLocateOnMap(commune)
                        }
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Carte")
                    }
                    Button(
                        onClick = {
                            val phone = st.phone
                            selectedStation = null
                            onCallStation(phone)
                        }
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Appeler")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedStation = null }) {
                    Text("Fermer")
                }
            }
        )
    }
}

private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}
