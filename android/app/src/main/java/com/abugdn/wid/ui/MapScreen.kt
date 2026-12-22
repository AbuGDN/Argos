package com.abugdn.wid.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.abugdn.wid.data.REGION_CONTEXT
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abugdn.wid.data.TAG_LABELS
import com.abugdn.wid.repository
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import com.abugdn.wid.data.MILITARY_ICONS
import androidx.compose.foundation.horizontalScroll
import org.osmdroid.views.overlay.simplefastpoint.LabelledGeoPoint
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlay
import org.osmdroid.views.overlay.simplefastpoint.SimpleFastPointOverlayOptions
import org.osmdroid.views.overlay.simplefastpoint.SimplePointTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import com.abugdn.wid.data.BASES
import com.abugdn.wid.data.BASE_COLORS
import com.abugdn.wid.data.BASE_FLAGS
import com.abugdn.wid.data.RANGES
import com.abugdn.wid.data.RangeArc
import com.abugdn.wid.data.cities
import com.abugdn.wid.data.QUAKE_TYPES
import com.abugdn.wid.data.DISASTER_LEVELS
import com.abugdn.wid.data.DISASTER_TYPES
import com.abugdn.wid.data.title
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.roundToInt

/** Abre a aba Mapa com o círculo de alcance [String] em destaque (fornecido pelo MainActivity). */
val LocalOpenMap = androidx.compose.runtime.staticCompositionLocalOf<(String) -> Unit> { {} }

/**
 * Posição aproximada de cada região. Israel, Gaza, Cisjordânia e Líbano ficam afastados
 * do ponto real para não se empilharem no zoom de região.
 */
private val REGION_POINTS = mapOf(
    "israel" to GeoPoint(32.9, 34.6),
    "gaza" to GeoPoint(30.7, 33.8),
    "cisjordania" to GeoPoint(31.9, 36.4),
    "libano" to GeoPoint(34.6, 36.3),
    "siria" to GeoPoint(35.0, 38.5),
    "iraque" to GeoPoint(33.2, 43.7),
    "ira" to GeoPoint(32.4, 53.7),
    "iemen" to GeoPoint(15.5, 47.5),
    "ucrania_russia" to GeoPoint(49.0, 32.0),
    "sudao" to GeoPoint(15.5, 30.0),
    "egito" to GeoPoint(27.5, 30.5),
    "jordania" to GeoPoint(30.8, 37.2),
    "arabia" to GeoPoint(24.0, 45.0),
    "emirados" to GeoPoint(23.8, 54.3),
    "golfo" to GeoPoint(25.9, 51.2),
    "turquia" to GeoPoint(39.0, 34.5),
    "somalia" to GeoPoint(4.5, 45.5),
    "mediterraneo" to GeoPoint(35.0, 18.0),
    "ice" to GeoPoint(34.0, -104.0),
    "brasil" to GeoPoint(-15.8, -47.9),
    "otan" to GeoPoint(50.85, 4.35),
    "eua" to GeoPoint(38.9, -77.0),
    "africa" to GeoPoint(13.0, 2.0),
    "asia" to GeoPoint(28.0, 95.0),
)

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MapScreen(onRegion: (String) -> Unit, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val feed by context.repository.feed.collectAsStateWithLifecycle()
    val counts = remember(feed) {
        TAG_LABELS.keys.associateWith { tag -> feed?.clusters.orEmpty().count { tag in it.tags } }
            .filterValues { it > 0 }
    }

    val mapView = remember {
        // O OpenStreetMap exige um user-agent identificando o app.
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            // Cache de tiles na pasta privada do app (sem pedir permissão de armazenamento).
            osmdroidBasePath = java.io.File(context.cacheDir, "osmdroid")
            osmdroidTileCache = java.io.File(osmdroidBasePath, "tiles")
        }
        MapView(context).apply {
            useArgosTiles()
            setMultiTouchControls(true)
            // Por padrão o osmdroid se destrói ao sair da tela (trocar para Tendência, abrir outra
            // tela por cima) e o MapView guardado volta quebrado: desenhar nele derrubava o app.
            // Quem desmonta o mapa é o DisposableEffect abaixo, quando a tela sai de vez.
            setDestroyMode(false)
            // Sem mundo repetido nem área cinza fora do mapa.
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            setScrollableAreaLimitLatitude(80.0, -60.0, 0)
            minZoomLevel = 2.5
            maxZoomLevel = 10.0
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(4.0)
            controller.setCenter(GeoPoint(30.0, 42.0))
            // Deixa o mapa receber arrastos sem a tela rolar junto.
            setOnTouchListener { v, e ->
                if (e.action == MotionEvent.ACTION_DOWN) v.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }
    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose { mapView.onPause(); mapView.onDetach() }
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showRanges by rememberSaveable { mutableStateOf(false) }
    var byCity by rememberSaveable { mutableStateOf(false) }
    var highlight by rememberSaveable { mutableStateOf<String?>(null) }
    var showFires by rememberSaveable { mutableStateOf(false) }
    var showMilitary by rememberSaveable { mutableStateOf(false) }
    var showCarriers by rememberSaveable { mutableStateOf(false) }
    var showFront by rememberSaveable { mutableStateOf(false) }
    var showBases by rememberSaveable { mutableStateOf(false) }
    var satellite by rememberSaveable { mutableStateOf(false) }
    var showStraits by rememberSaveable { mutableStateOf(false) }
    var showQuakes by rememberSaveable { mutableStateOf(false) }
    var showDisasters by rememberSaveable { mutableStateOf(false) }
    var showLegend by rememberSaveable { mutableStateOf(true) }
    val reduceMotion = LocalReduceMotion.current
    val repo = context.repository
    val radar by repo.radar.collectAsStateWithLifecycle()
    val fireZones = radar?.fires?.zones.orEmpty().filter { it.points.isNotEmpty() }
    val militaryZones = radar?.military?.zones.orEmpty()
    val carriers = radar?.carriers?.ships.orEmpty()
    val straits = radar?.straits?.items.orEmpty().filter { !it.error && it.id in STRAIT_POINTS && it.avg7 != null }
    val quakes = radar?.quakes?.items.orEmpty().filter { it.lat != 0.0 || it.lon != 0.0 }
    val disasters = radar?.disasters?.items.orEmpty().filter { it.lat != 0.0 || it.lon != 0.0 }
    val front by repo.frontline.collectAsStateWithLifecycle()
    // Os polígonos da frente só são baixados quando a camada é ligada.
    LaunchedEffect(showFront) { if (showFront && repo.frontline.value == null) repo.loadFrontline() }
    // Cidade -> histórias que a citam (mais recentes primeiro).
    val cityStories = remember(feed) {
        val out = linkedMapOf<com.abugdn.wid.data.City, MutableList<com.abugdn.wid.data.Cluster>>()
        feed?.clusters.orEmpty().sortedByDescending { it.updated }.forEach { c ->
            c.cities(repo.translator::cached).forEach { city -> out.getOrPut(city) { mutableListOf() }.add(c) }
        }
        out
    }
    // Vindo da ficha de uma arma: liga os alcances e vai até o círculo pedido.
    val focus by repo.mapFocus.collectAsStateWithLifecycle()
    LaunchedEffect(focus) {
        val id = focus ?: return@LaunchedEffect
        // Vindo das Ferramentas ou da página de uma região.
        when {
            id == "trend" -> { tab = 1; repo.mapFocus.value = null; return@LaunchedEffect }
            id == "ranges" -> {
                tab = 0
                showRanges = true
                mapView.controller.animateTo(GeoPoint(30.0, 44.0), 3.6, 600L)
                repo.mapFocus.value = null
                return@LaunchedEffect
            }
            id.startsWith("at:") -> {
                tab = 0
                REGION_POINTS[id.removePrefix("at:")]?.let { mapView.controller.animateTo(it, 5.5, 600L) }
                repo.mapFocus.value = null
                return@LaunchedEffect
            }
        }
        tab = 0
        // Vindo do Radar: liga a camada pedida e vai até ela.
        when {
            id.startsWith("military:") -> {
                showMilitary = true
                val center = if (id.endsWith("mar_negro")) GeoPoint(47.0, 34.0) to 4.6 else GeoPoint(28.0, 44.0) to 4.0
                mapView.controller.animateTo(center.first, center.second, 600L)
            }
            id == "carriers" -> {
                showCarriers = true
                mapView.controller.animateTo(GeoPoint(25.0, 30.0), 2.6, 600L)
            }
            id == "frontline" -> {
                showFront = true
                mapView.controller.animateTo(GeoPoint(47.8, 36.5), 6.0, 600L)
            }
            id == "bases" -> {
                showBases = true
                mapView.controller.animateTo(GeoPoint(30.0, 42.0), 3.0, 600L)
            }
            id == "disasters" -> {
                showDisasters = true
                mapView.controller.animateTo(GeoPoint(20.0, 30.0), 2.5, 600L)
            }
            id.startsWith("disaster:") -> {
                showDisasters = true
                repo.radar.value?.disasters?.items?.firstOrNull { it.id == id.removePrefix("disaster:") }
                    ?.let { mapView.controller.animateTo(GeoPoint(it.lat, it.lon), 5.0, 600L) }
            }
        }
        if (id.startsWith("military:") || id == "carriers" || id == "frontline" || id == "bases" || id == "disasters" || id.startsWith("disaster:")) {
            repo.mapFocus.value = null
            return@LaunchedEffect
        }
        if (id.startsWith("fires:")) {
            showFires = true
            repo.radar.value?.fires?.zones?.firstOrNull { it.id == id.removePrefix("fires:") }?.let { z -> fireCenter(z)?.let { mapView.controller.animateTo(it, 7.0, 600L) } }
            repo.mapFocus.value = null
            return@LaunchedEffect
        }
        showRanges = true
        highlight = id
        RANGES.firstOrNull { it.id == id }?.let { mapView.controller.animateTo(GeoPoint(it.lat, it.lon), rangeZoom(it.km), 600L) }
        repo.mapFocus.value = null
    }
    var contextTag by remember { mutableStateOf<String?>(null) }
    contextTag?.let { RegionContextDialog(it, onOpen) { contextTag = null } }
    if (tab == 1) {
        Scaffold(
            contentWindowInsets = NoInsets,
            topBar = { TopAppBar(title = { Text("Tendência por região", fontWeight = FontWeight.Bold) }) },
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = false, onClick = { tab = 0 }, text = { Text("Mapa") })
                    Tab(selected = true, onClick = { }, text = { Text("Tendência") })
                }
                TrendBody(onRegion)
            }
        }
        return
    }
    // Mapa em tela cheia (21/12/2026): título, camadas e legenda em vidro por cima; a lista numa gaveta de
    // vidro que se puxa para cima. O vidro borra o próprio mapa (Haze sobre o MapView).
    val glass = remember { HazeState() }
    var layersOpen by rememberSaveable { mutableStateOf(false) }
    val activeLayers = listOf(satellite, byCity, showBases, showRanges, showFires, showMilitary, showCarriers, showStraits, showDisasters, showQuakes, showFront).count { it }
    // Sem o corte, a gaveta recolhida desenhava o resto da lista por baixo da barra de abas (o corte no
    // modifier do BottomSheetScaffold não bastou, medido no emulador).
    Box(Modifier.fillMaxSize().clipToBounds()) {
    androidx.compose.material3.BottomSheetScaffold(
        sheetPeekHeight = 150.dp,
        sheetContainerColor = androidx.compose.ui.graphics.Color.Transparent,
        sheetContentColor = MaterialTheme.colorScheme.onSurface,
        sheetShadowElevation = 0.dp,
        sheetTonalElevation = 0.dp,
        sheetDragHandle = null,
        sheetShape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        sheetContent = {
            Column(
                Modifier.fillMaxWidth().fillMaxHeight(0.72f)
                    .glass(glass, androidx.compose.foundation.shape.RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp), tint = 0.62f),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 6.dp).size(width = 36.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), androidx.compose.foundation.shape.RoundedCornerShape(2.dp)),
                )
                Text(
                    if (byCity) "Cidades citadas" else "Regiões · últimas 48 h",
                    style = salaLabel(),
                    color = Accent,
                    modifier = Modifier.padding(start = 20.dp, top = 4.dp, bottom = 4.dp),
                )
                LazyColumn(Modifier.weight(1f)) {
                if (byCity) {
                    if (cityStories.isEmpty()) {
                        item { Text("Nenhuma cidade conhecida citada no feed agora.", modifier = Modifier.padding(16.dp)) }
                    }
                    items(cityStories.entries.sortedByDescending { it.value.size }.toList(), key = { "city-" + it.key.name }) { (city, stories) ->
                        Column(
                            Modifier.fillMaxWidth()
                                .clickable { mapView.controller.animateTo(GeoPoint(city.lat, city.lon), 7.0, 600L) }
                                .padding(16.dp, 10.dp),
                        ) {
                            IconText(
                                "📍 ${city.name} · ${if (stories.size == 1) "1 história" else "${stories.size} histórias"}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            stories.take(2).forEach { c ->
                                Text(
                                    "• " + repo.translator.display(c.title, c.lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    modifier = Modifier.clickable { onOpen(c.id) }.padding(vertical = 2.dp),
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
                if (showFront) {
                    item {
                        radar?.frontline?.let { f ->
                            Column(Modifier.padding(16.dp, 10.dp)) {
                                IconText("🗺 Área ocupada: ${formatKm2(f.occupiedKm2)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                f.change7dKm2?.let { d ->
                                    Text(
                                        (if (d > 0) "▲ +${formatKm2(d)}" else if (d < 0) "▼ ${formatKm2(d)}" else "sem mudança") + " em 7 dias",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (d > 0) Alert else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    if (front == null) "Carregando o desenho da frente…" else "Vermelho: ocupado pela Rússia; cinza: situação incerta (DeepStateMap).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                }
                if (showBases) {
                    items(BASES, key = { "base-" + it.operator + it.name }) { b ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { mapView.controller.animateTo(GeoPoint(b.lat, b.lon), 7.0, 600L) }
                                .padding(16.dp, 10.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${BASE_FLAGS[b.operator] ?: "🪖"} ${b.name}", style = MaterialTheme.typography.bodyLarge)
                                Text(b.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(b.host, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Bases estrangeiras mais citadas nas guerras que o Argos acompanha, de fontes abertas (até 2025). " +
                                "Posições aproximadas. Ouro: EUA; osso: Rússia; azul: China; verde: França e Reino Unido; bronze: Turquia.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (showCarriers) {
                    items(carriers, key = { "cvn-" + it.hull }) { ship ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { mapView.controller.animateTo(GeoPoint(ship.lat, ship.lon), 5.0, 600L) }
                                .padding(16.dp, 10.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                IconText("⚓ ${ship.name}", style = MaterialTheme.typography.bodyLarge)
                                Text(ship.hull, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(ship.place, style = MaterialTheme.typography.bodyMedium)
                                Text(ship.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
                if (showStraits) {
                    items(straits, key = { "strait-" + it.id }) { st ->
                        val (lat, lon) = STRAIT_POINTS.getValue(st.id)
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { mapView.controller.animateTo(GeoPoint(lat, lon), 6.0, 600L) }
                                .padding(16.dp, 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconText("🚢 ${st.name}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${"%.1f".format(st.avg7 ?: 0.0)} navios/dia",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (st.dropped()) Alert else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (st.dropped()) FontWeight.Bold else FontWeight.Normal,
                                )
                                st.avg90?.let {
                                    Text("normal: ${"%.1f".format(it)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Navios por dia nos estreitos, média da última semana (IMF PortWatch, dados de satélite dos navios). " +
                                "Vermelho: menos de 75% da média de 90 dias.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (showDisasters) {
                    items(disasters, key = { "dis-" + it.id }) { e ->
                        DisasterRow(e) { mapView.controller.animateTo(GeoPoint(e.lat, e.lon), 5.0, 600L) }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Desastres dos últimos 10 dias pelo GDACS (sistema de alertas da ONU e da Comissão Europeia). " +
                                "O alerta mede o impacto esperado sobre as pessoas: vermelho é grave. Laranja e vermelho aparecem sempre; " +
                                "verde só ciclones, vulcões e terremotos. Evento apagado já terminou.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (showQuakes) {
                    items(quakes) { q ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { mapView.controller.animateTo(GeoPoint(q.lat, q.lon), 6.5, 600L) }
                                .padding(16.dp, 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                IconText(
                                    "🌋 " + (q.mag?.let { "M ${"%.1f".format(it)} · " } ?: "") + (QUAKE_TYPES[q.type] ?: q.type),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (q.type != "earthquake") Alert else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(q.place, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(relativeTime(q.time), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Sismos e explosões perto das zonas de guerra (Serviço Geológico dos EUA, USGS). " +
                                "O tamanho do ícone cresce com a magnitude; vermelho: explosão registrada pelos sismógrafos.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (showMilitary) {
                    items(militaryZones, key = { "mil-" + it.id }) { z ->
                        MilitaryZoneRow(z, radar?.military?.labels.orEmpty())
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
                if (showFires) {
                    items(fireZones, key = { "fire-" + it.id }) { z ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { fireCenter(z)?.let { mapView.controller.animateTo(it, 7.0, 600L) } }
                                .padding(16.dp, 10.dp),
                        ) {
                            IconText("🔥 ${z.name}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text("${z.count} focos", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Focos de calor das últimas 24 h (NASA FIRMS): explosões e incêndios, mas também queimadas e indústrias. " +
                                "Mostra os mais intensos de cada zona.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (showRanges) {
                    items(RANGES, key = { it.label }) { arc ->
                        RangeLegendRow(arc) { mapView.controller.animateTo(GeoPoint(arc.lat, arc.lon), rangeZoom(arc.km), 600L) }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                    item {
                        Text(
                            "Alcances aproximados, de fontes abertas (até 2025). Vermelho: ataque; ouro: defesa. " +
                                "As posições das defesas são ilustrativas.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                        HorizontalDivider()
                    }
                }
                if (!byCity) items(counts.entries.sortedByDescending { it.value }.toList(), key = { it.key }) { (tag, n) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onRegion(tag) }.padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(TAG_LABELS.getValue(tag), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (n == 1) "1 história" else "$n histórias", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            feed?.regions?.get(tag)?.let { r ->
                                Text(
                                    (if (r.spike) "⚠ " else "") + "tensão ${r.tension} · ${r.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tensionColor(r.level),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        if (tag in REGION_CONTEXT) {
                            IconButton(onClick = { onRegion(tag) }) {
                                Icon(Ph.Info, contentDescription = "Contexto de ${TAG_LABELS.getValue(tag)}")
                            }
                        } else {
                            Spacer(Modifier.width(48.dp))
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
                    item {
                        Text(
                            "Toque no ponto para ver os detalhes; nas regiões e cidades, toque de novo (ou na lista) para abrir as notícias.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 2.dp),
                        )
                        Text(
                            if (satellite) SATELLITE_CREDIT else DARK_MAP_CREDIT,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp, 2.dp, 16.dp, 16.dp),
                        )
                    }
                }
            }
        },
    ) { _ ->
        Box(Modifier.fillMaxSize().clipToBounds()) {
            // O MapView desenha fora dos próprios limites ao arrastar/dar zoom; a moldura com
            // clipChildren e o clipToBounds impedem que ele pinte por cima do resto da tela.
            AndroidView(
                factory = { ctx ->
                    (mapView.parent as? ViewGroup)?.removeView(mapView)
                    FrameLayout(ctx).apply {
                        clipChildren = true
                        clipToPadding = true
                        addView(mapView, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
                    }
                },
                modifier = Modifier.matchParentSize().clipToBounds().haze(glass),
                update = { _ -> runCatching {
                    val map = mapView
                    map.useArgosTiles(satellite)
                    map.overlays.removeAll { it is Marker || it is Polygon || it is SimpleFastPointOverlay || it is PulseOverlay }
                    // Área ocupada (vermelho) e cinzenta, por baixo de tudo.
                    if (showFront) front?.let { shapes ->
                        shapes.grey.forEach { map.overlays.add(frontPolygon(map, it, occupied = false)) }
                        shapes.occupied.forEach { map.overlays.add(frontPolygon(map, it, occupied = true)) }
                    }
                    // Círculos antes dos marcadores, para os marcadores ficarem por cima e receberem o toque.
                    if (showRanges) RANGES.forEach { map.overlays.add(rangePolygon(map, it, it.id == highlight)) }
                    if (showFires) firesOverlays(fireZones).forEach { map.overlays.add(it) }
                    if (showQuakes) quakes.forEach { q ->
                        val explosion = q.type != "earthquake"
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(q.lat, q.lon)
                            title = "🌋 ${q.mag?.let { "M ${"%.1f".format(it)}" } ?: "Sismo"} · ${QUAKE_TYPES[q.type] ?: q.type}"
                            snippet = listOfNotNull(q.place.ifBlank { null }, q.depth?.let { "${it.toInt()} km de profundidade" }, relativeTime(q.time).ifBlank { null })
                                .joinToString(" · ")
                            icon = MapGlyphs.drawable(context, MapGlyphs.quake(context, q.mag, explosion))
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        })
                    }
                    // Verdes primeiro, vermelhos por cima.
                    if (showDisasters) disasters.sortedBy { DISASTER_ORDER[it.level] ?: 0 }.forEach { e ->
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(e.lat, e.lon)
                            title = "${e.title()} · ${DISASTER_LEVELS[e.level] ?: e.level}"
                            snippet = listOfNotNull(
                                e.countries.take(4).joinToString(", ") { repo.translator.cached(it) }.ifBlank { null },
                                e.severity.ifBlank { null }?.let { repo.translator.cached(it) },
                                if (e.active) "em andamento" else relativeTime(e.to).ifBlank { null }?.let { "última atualização $it" },
                            ).joinToString(" · ")
                            icon = MapGlyphs.drawable(context, MapGlyphs.disaster(context, e.type, e.level, e.active))
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        })
                    }
                    if (byCity) cityStories.forEach { (city, stories) ->
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(city.lat, city.lon)
                            title = "${city.name} · ${stories.size}"
                            icon = MapGlyphs.drawable(context, MapGlyphs.cityPin(context, stories.size))
                            // A ponta do alfinete marca a cidade.
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            setOnMarkerClickListener { m, _ ->
                                if (m.isInfoWindowShown) onOpen(stories.first().id) else m.showInfoWindow()
                                true
                            }
                        })
                    }
                    if (showBases) BASES.forEach { b ->
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(b.lat, b.lon)
                            title = "${BASE_FLAGS[b.operator] ?: "🪖"} ${b.name} · ${b.host}"
                            snippet = b.note
                            icon = MapGlyphs.drawable(context, MapGlyphs.base(context, BASE_COLORS[b.operator] ?: 0xFF8A86A0.toInt()))
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        })
                    }
                    if (showStraits) straits.forEach { s ->
                        val (lat, lon) = STRAIT_POINTS.getValue(s.id)
                        val week = s.avg7 ?: 0.0
                        val bmp = MapGlyphs.strait(context, "${week.roundToInt()}/dia", s.dropped())
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(lat, lon)
                            title = "🚢 ${s.name} · ${"%.1f".format(week)} navios/dia"
                            snippet = listOfNotNull(
                                s.avg90?.let { "normal (90 dias): ${"%.1f".format(it)}" },
                                s.yearAgo?.let { "há um ano: ${"%.1f".format(it)}" },
                                if (s.dropped()) "tráfego bem abaixo do normal" else null,
                            ).joinToString(" · ")
                            icon = MapGlyphs.drawable(context, bmp)
                            setAnchor(Marker.ANCHOR_CENTER, MapGlyphs.labeledAnchorV(context, bmp, MapGlyphs.STRAIT_BADGE_DP))
                        })
                    }
                    if (showCarriers) carriers.forEach { ship ->
                        val bmp = MapGlyphs.carrier(context, ship.hull)
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(ship.lat, ship.lon)
                            title = "⚓ ${ship.name} (${ship.hull})"
                            snippet = "${ship.place} · ${ship.status}"
                            icon = MapGlyphs.drawable(context, bmp)
                            setAnchor(Marker.ANCHOR_CENTER, MapGlyphs.labeledAnchorV(context, bmp, MapGlyphs.CARRIER_BADGE_DP))
                        })
                    }
                    if (showMilitary) militaryZones.flatMap { it.aircraft }.forEach { ac ->
                        val grounded = ac.alt <= 0.0
                        map.overlays.add(Marker(map).apply {
                            position = GeoPoint(ac.lat, ac.lon)
                            title = "${MILITARY_ICONS[ac.category] ?: "•"} ${radar?.military?.labels?.get(ac.category) ?: ac.category} · ${ac.type}"
                            snippet = listOf(
                                ac.callsign,
                                ac.reg,
                                if (grounded) "no solo" else "${ac.alt.toInt()} pés",
                                ac.track?.let { "rumo ${it.toInt()}° (${compassPoint(it)})" } ?: "",
                            ).filter { it.isNotBlank() }.joinToString(" · ")
                            icon = MapGlyphs.drawable(context, MapGlyphs.aircraft(context, ac.category, ac.track, grounded))
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        })
                    }
                    if (!reduceMotion) {
                        // Onda de sonar sobre regiões em alta incomum, tensão crítica ou com sinal do Radar.
                        val alertPoints = feed?.regions.orEmpty()
                            .filter { (_, r) -> r.spike || r.level == "crítica" || r.signals.isNotEmpty() }
                            .mapNotNull { (tag, _) -> REGION_POINTS[tag] }
                        if (alertPoints.isNotEmpty()) map.overlays.add(PulseOverlay(alertPoints, 0xFFD6337F.toInt(), blink = false))
                        if (showMilitary) {
                            // Só os que estão no ar piscam, como num radar de controle aéreo.
                            val planes = militaryZones.flatMap { it.aircraft }.filter { it.alt > 0.0 }.map { GeoPoint(it.lat, it.lon) }
                            if (planes.isNotEmpty()) map.overlays.add(PulseOverlay(planes, 0xFF7B5BD6.toInt(), blink = true))
                        }
                        if (showDisasters) {
                            val red = disasters.filter { it.level == "red" && it.active }.map { GeoPoint(it.lat, it.lon) }
                            if (red.isNotEmpty()) map.overlays.add(PulseOverlay(red, 0xFFD6337F.toInt(), blink = false))
                        }
                        if (showStraits) {
                            val slow = straits.filter { it.dropped() }.map { STRAIT_POINTS.getValue(it.id).let { (la, lo) -> GeoPoint(la, lo) } }
                            if (slow.isNotEmpty()) map.overlays.add(PulseOverlay(slow, 0xFFD6337F.toInt(), blink = false))
                        }
                    }
                    // Só as 5 regiões com mais histórias levam nome no mapa; as outras mostram o nome ao toque.
                    // Região colada numa maior que já tem nome (Gaza junto de Israel) fica sem, senão os nomes se cobrem.
                    val named = mutableListOf<String>()
                    counts.entries.sortedByDescending { it.value }.forEach { (tag, _) ->
                        val p = REGION_POINTS[tag] ?: return@forEach
                        if (named.size < 5 && named.none { o -> REGION_POINTS[o]?.let { q -> p.distanceToAsDouble(q) < 700_000.0 } == true }) named += tag
                    }
                    // As menores primeiro, para as grandes (e as de tensão alta) ficarem por cima.
                    if (!byCity) counts.entries.sortedBy { it.value }.forEach { (tag, n) ->
                        val point = REGION_POINTS[tag] ?: return@forEach
                        val r = feed?.regions?.get(tag)
                        val bmp = MapGlyphs.region(
                            context, n, r?.level, r?.spike == true,
                            label = if (tag in named) "${TAG_LABELS.getValue(tag)} $n" else null,
                        )
                        map.overlays.add(Marker(map).apply {
                            position = point
                            title = "${TAG_LABELS.getValue(tag)} · $n"
                            snippet = r?.let { (if (it.spike) "⚠ alta incomum · " else "") + "tensão ${it.tension} · ${it.level}" } ?: ""
                            icon = MapGlyphs.drawable(context, bmp)
                            setAnchor(Marker.ANCHOR_CENTER, MapGlyphs.regionAnchorV(context, n, bmp))
                            setOnMarkerClickListener { m, _ ->
                                if (m.isInfoWindowShown) onRegion(tag) else m.showInfoWindow()
                                true
                            }
                        })
                    }
                    map.invalidate()
                }.onFailure { android.util.Log.w("Argos", "mapa: falha ao desenhar as camadas", it) } },
            )
            Column(Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Mapa · 48 h",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Bone,
                        modifier = Modifier.glass(glass, androidx.compose.foundation.shape.RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    MapGlassButton(glass, Ph.Trend, "Tendência por região") { tab = 1 }
                    Spacer(Modifier.width(8.dp))
                    Box {
                        MapGlassButton(glass, Ph.Layers, "Camadas do mapa", selected = layersOpen) { layersOpen = !layersOpen }
                        if (activeLayers > 0) {
                            Text(
                                "$activeLayers",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Bone,
                                modifier = Modifier.align(Alignment.TopEnd)
                                    .background(AccentDeep, androidx.compose.foundation.shape.CircleShape).padding(horizontal = 5.dp),
                            )
                        }
                    }
                }
                androidx.compose.animation.AnimatedVisibility(layersOpen) {
                    androidx.compose.foundation.layout.FlowRow(
                        Modifier.padding(top = 8.dp).fillMaxWidth()
                            .glass(glass, androidx.compose.foundation.shape.RoundedCornerShape(22.dp), tint = 0.55f)
                            .padding(10.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                FilterChip(selected = satellite, onClick = { satellite = !satellite }, label = { IconText("🛰 Satélite") })
                FilterChip(
                    selected = byCity,
                    onClick = { byCity = !byCity },
                    label = { IconText("📍 Por cidade") },
                )
                FilterChip(
                    selected = showBases,
                    onClick = {
                        showBases = !showBases
                        if (showBases) mapView.controller.animateTo(GeoPoint(30.0, 42.0), 3.0, 600L)
                    },
                    label = { IconText("🪖 Bases") },
                )
                FilterChip(
                    selected = showRanges,
                    onClick = {
                        showRanges = !showRanges
                        highlight = null
                        if (showRanges) mapView.controller.animateTo(GeoPoint(30.0, 42.0), 3.6, 600L)
                    },
                    label = { IconText("🎯 Alcances") },
                )
                if (fireZones.isNotEmpty()) {
                    FilterChip(
                        selected = showFires,
                        onClick = { showFires = !showFires },
                        label = { IconText("🔥 Focos") },
                    )
                }
                if (militaryZones.isNotEmpty()) {
                    FilterChip(
                        selected = showMilitary,
                        onClick = {
                            showMilitary = !showMilitary
                            if (showMilitary) mapView.controller.animateTo(GeoPoint(33.0, 40.0), 3.6, 600L)
                        },
                        label = { IconText("✈ Militares") },
                    )
                }
                if (carriers.isNotEmpty()) {
                    FilterChip(
                        selected = showCarriers,
                        onClick = {
                            showCarriers = !showCarriers
                            if (showCarriers) mapView.controller.animateTo(GeoPoint(25.0, 30.0), 2.6, 600L)
                        },
                        label = { IconText("⚓ Porta-aviões") },
                    )
                }
                if (straits.isNotEmpty()) {
                    FilterChip(
                        selected = showStraits,
                        onClick = {
                            showStraits = !showStraits
                            if (showStraits) mapView.controller.animateTo(GeoPoint(28.0, 42.0), 3.4, 600L)
                        },
                        label = { IconText("🚢 Estreitos") },
                    )
                }
                if (disasters.isNotEmpty()) {
                    FilterChip(
                        selected = showDisasters,
                        onClick = {
                            showDisasters = !showDisasters
                            if (showDisasters) mapView.controller.animateTo(GeoPoint(20.0, 30.0), 2.5, 600L)
                        },
                        label = { IconText("🌍 Desastres") },
                    )
                }
                if (quakes.isNotEmpty()) {
                    FilterChip(
                        selected = showQuakes,
                        onClick = { showQuakes = !showQuakes },
                        label = { IconText("🌋 Sismos") },
                    )
                }
                if (radar?.frontline != null) {
                    FilterChip(
                        selected = showFront,
                        onClick = {
                            showFront = !showFront
                            if (showFront) mapView.controller.animateTo(GeoPoint(47.8, 36.5), 5.5, 600L)
                        },
                        label = { IconText("🗺 Frente (Ucrânia)") },
                    )
                }
                    }
                }
            val legend = mapLegend(
                context = context,
                regions = !byCity,
                military = if (showMilitary) militaryZones.flatMap { it.aircraft }.map { it.category }.distinct() else emptyList(),
                militaryLabels = radar?.military?.labels.orEmpty(),
                carriers = showCarriers && carriers.isNotEmpty(),
                straits = showStraits && straits.isNotEmpty(),
                bases = showBases,
                quakes = showQuakes && quakes.isNotEmpty(),
                disasters = if (showDisasters) disasters.map { it.type }.distinct() else emptyList(),
                fires = showFires && fireZones.isNotEmpty(),
            )
            MapLegend(legend, expanded = showLegend, onToggle = { showLegend = !showLegend }, glass = glass)
            }
        }
    }
    }
}

/**
 * Animação desenhada pelo próprio mapa: onda de sonar que se expande (alertas) ou anel que pisca
 * (aviões militares, como num radar de controle aéreo). Pede um novo quadro a cada 50 ms.
 */
private class PulseOverlay(
    private val points: List<GeoPoint>,
    private val color: Int,
    private val blink: Boolean,
) : org.osmdroid.views.overlay.Overlay() {
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.STROKE
    }
    private val pixel = android.graphics.Point()

    override fun draw(canvas: android.graphics.Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow || points.isEmpty()) return
        val d = mapView.context.resources.displayMetrics.density
        val t = (android.os.SystemClock.uptimeMillis() % 1600L) / 1600f
        for (gp in points) {
            mapView.projection.toPixels(gp, pixel)
            if (blink) {
                val a = 0.5f + 0.5f * kotlin.math.sin(2 * Math.PI * t).toFloat()
                paint.strokeWidth = 2f * d
                paint.color = (color and 0x00FFFFFF) or ((a * 220).toInt() shl 24)
                canvas.drawCircle(pixel.x.toFloat(), pixel.y.toFloat(), 10f * d, paint)
            } else {
                paint.strokeWidth = 3f * d
                paint.color = (color and 0x00FFFFFF) or (((1f - t) * 200).toInt() shl 24)
                canvas.drawCircle(pixel.x.toFloat(), pixel.y.toFloat(), 16f * d + t * 42f * d, paint)
            }
        }
        mapView.postInvalidateDelayed(50)
    }
}

/** Polígono da frente: anel externo + buracos, em [lat, lon]. */
private fun frontPolygon(map: MapView, rings: List<List<List<Double>>>, occupied: Boolean): Polygon = Polygon(map).apply {
    points = rings.first().map { GeoPoint(it[0], it[1]) }
    holes = rings.drop(1).map { ring -> ring.map { GeoPoint(it[0], it[1]) } }
    val color = if (occupied) 0xFFD6337F.toInt() else 0xFFBCAAA4.toInt()
    outlinePaint.color = color
    outlinePaint.strokeWidth = 1.5f * map.context.resources.displayMetrics.density
    fillPaint.color = (color and 0x00FFFFFF) or (if (occupied) 0x55000000 else 0x40000000)
    setOnClickListener { _, _, _ -> false }
}

fun formatKm2(km2: Long): String = java.text.NumberFormat.getIntegerInstance(java.util.Locale("pt", "BR")).format(km2) + " km²"

@Composable
private fun MilitaryZoneRow(z: com.abugdn.wid.data.MilitaryZone, labels: Map<String, String>) {
    Column(Modifier.fillMaxWidth().padding(16.dp, 10.dp)) {
        IconText(
            "✈ ${z.name} · ${z.count} no ar" + if (z.unusual) " · ⚠ acima do normal" else "",
            style = MaterialTheme.typography.bodyLarge,
            color = if (z.unusual) Alert else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (z.unusual) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            z.counts.entries.sortedByDescending { it.value }
                .joinToString(" · ") { (k, v) -> "${MILITARY_ICONS[k] ?: "•"} ${labels[k] ?: k} $v" },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Centro aproximado de uma zona de focos (média dos pontos). */
private fun fireCenter(z: com.abugdn.wid.data.FireZone): GeoPoint? {
    val pts = z.points.filter { it.size >= 2 }
    if (pts.isEmpty()) return null
    return GeoPoint(pts.sumOf { it[0] } / pts.size, pts.sumOf { it[1] } / pts.size)
}

private val RANGE_RED = 0xFFD6337F.toInt()
private val RANGE_GOLD = 0xFF7B5BD6.toInt()

/** Círculo geodésico de alcance: vermelho para ataque, ouro para defesa. */
private fun rangePolygon(map: MapView, arc: RangeArc, highlighted: Boolean = false): Polygon = Polygon(map).apply {
    setPoints(Polygon.pointsAsCircle(GeoPoint(arc.lat, arc.lon), arc.km * 1000.0))
    val color = if (arc.defense) RANGE_GOLD else RANGE_RED
    outlinePaint.color = color
    outlinePaint.strokeWidth = (if (highlighted) 5f else 2.5f) * map.context.resources.displayMetrics.density
    fillPaint.color = (color and 0x00FFFFFF) or (if (arc.defense) 0x40000000 else 0x18000000)
    title = arc.label
    // Não "engole" o toque: o mapa continua arrastável e os marcadores clicáveis.
    setOnClickListener { _, _, _ -> false }
}

private fun rangeZoom(km: Int): Double = when {
    km >= 1500 -> 3.4
    km >= 400 -> 5.0
    km >= 150 -> 6.0
    else -> 7.2
}

@Composable
private fun RangeLegendRow(arc: RangeArc, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp, 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.padding(top = 5.dp).size(10.dp)
                .background(if (arc.defense) Accent else Alert, CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "${arc.label} · ${"%,d".format(arc.km).replace(',', '.')} km",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(arc.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private const val TREND_DAYS = 14

/**
 * Termômetro: histórias iniciadas por dia em cada região (últimos 14 dias), com a
 * variação da última semana contra a anterior.
 */
@Composable
private fun TrendBody(onRegion: (String) -> Unit) {
    val repo = LocalContext.current.repository
    val stats by repo.stats.collectAsStateWithLifecycle()
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { failed = repo.loadStats().isFailure && stats == null }

    val days = stats?.days.orEmpty().takeLast(TREND_DAYS)
    if (days.isEmpty()) {
        Text(
            if (failed) "Sem conexão." else "Carregando… (o servidor começou a contar em 25/09/2026; o gráfico enche com os dias)",
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    val rows = TAG_LABELS.keys.map { tag -> tag to days.map { it.counts[tag] ?: 0 } }
        .filter { (_, values) -> values.sum() > 0 }
        .sortedByDescending { (_, values) -> values.takeLast(7).sum() }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            TrendRow("Todas as regiões", days.map { it.total }, highlight = true, onClick = null)
            Text(
                "Histórias novas por dia, ${dayLabel(days.first().date)} a ${dayLabel(days.last().date)}. A seta compara os últimos 7 dias com os 7 anteriores.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp, 0.dp, 16.dp, 8.dp),
            )
            HorizontalDivider()
        }
        items(rows, key = { it.first }) { (tag, values) ->
            TrendRow(TAG_LABELS.getValue(tag), values, highlight = false) { onRegion(tag) }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
fun TrendRow(label: String, values: List<Int>, highlight: Boolean, onClick: (() -> Unit)?) {
    val last = values.takeLast(7).sum()
    val prev = values.dropLast(7).takeLast(7).sum()
    val change = when {
        prev == 0 && last == 0 -> ""
        prev == 0 -> "novo"
        else -> {
            val pct = (last - prev) * 100 / prev
            when {
                pct > 0 -> "▲ $pct%"
                pct < 0 -> "▼ ${-pct}%"
                else -> "= 0%"
            }
        }
    }
    val barColor = if (highlight) Accent else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(16.dp, 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
            Text(
                "$last na semana" + if (change.isNotEmpty()) " · $change" else "",
                style = MaterialTheme.typography.labelSmall,
                color = if (change.startsWith("▲") || change == "novo") Accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val max = (values.maxOrNull() ?: 0).coerceAtLeast(1)
        Canvas(Modifier.width(140.dp).height(36.dp)) {
            val slot = size.width / values.size
            val barWidth = slot * 0.7f
            values.forEachIndexed { i, v ->
                val h = if (v == 0) 1.dp.toPx() else size.height * v / max
                drawRect(
                    color = barColor,
                    topLeft = Offset(i * slot + (slot - barWidth) / 2, size.height - h),
                    size = Size(barWidth, h),
                )
            }
        }
    }
}

/**
 * Focos de calor: um halo largo e fraco por baixo e o ponto vivo por cima, para os focos parecerem
 * brasas no mapa escuro. Os dois são desenhados rápido (podem ser mais de mil pontos).
 */
private fun firesOverlays(zones: List<com.abugdn.wid.data.FireZone>): List<SimpleFastPointOverlay> {
    val points = zones.flatMap { z -> z.points.filter { it.size >= 2 }.map { LabelledGeoPoint(it[0], it[1], z.name) } }
    if (points.isEmpty()) return emptyList()
    fun layer(color: Int, radius: Float) = SimpleFastPointOverlay(
        SimplePointTheme(points, false),
        SimpleFastPointOverlayOptions.getDefaultStyle()
            .setAlgorithm(SimpleFastPointOverlayOptions.RenderingAlgorithm.MAXIMUM_OPTIMIZATION)
            .setRadius(radius)
            .setIsClickable(false)
            .setPointStyle(Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }),
    )
    return listOf(layer(0x40E0521B, 10f), layer(0xFFFF7A2E.toInt(), 3.5f))
}

/** Rumo em graus → ponto cardeal em português (N, NE, L, SE, S, SO, O, NO). */
private fun compassPoint(deg: Double): String {
    val names = listOf("N", "NE", "L", "SE", "S", "SO", "O", "NO")
    return names[(((deg % 360 + 360) % 360 + 22.5) / 45).toInt() % 8]
}

/** Item da legenda do mapa: o mesmo desenho do marcador e o que ele quer dizer. */
private class LegendItem(val bitmap: Bitmap, val label: String)

private val MILITARY_ORDER = listOf("bombardeiro", "caça", "reabastecedor", "radar", "espionagem", "transporte", "outro")

private fun mapLegend(
    context: Context,
    regions: Boolean,
    military: List<String>,
    militaryLabels: Map<String, String>,
    carriers: Boolean,
    straits: Boolean,
    bases: Boolean,
    quakes: Boolean,
    disasters: List<String>,
    fires: Boolean,
): List<LegendItem> = buildList {
    military.sortedBy { MILITARY_ORDER.indexOf(it).let { i -> if (i < 0) 99 else i } }.forEach { cat ->
        add(LegendItem(MapGlyphs.aircraft(context, cat, 45.0, grounded = false), militaryLabels[cat] ?: cat))
    }
    if (carriers) add(LegendItem(MapGlyphs.carrier(context, ""), "porta-aviões dos EUA"))
    if (straits) {
        add(LegendItem(MapGlyphs.strait(context, "", dropped = false), "navios/dia no estreito"))
        add(LegendItem(MapGlyphs.strait(context, "", dropped = true), "tráfego caiu"))
    }
    if (bases) {
        listOf("EUA" to "EUA", "Rússia" to "Rússia", "China" to "China", "França" to "França/Reino Unido", "Turquia" to "Turquia")
            .forEach { (op, label) -> add(LegendItem(MapGlyphs.base(context, BASE_COLORS[op] ?: 0xFF8A86A0.toInt()), "base: $label")) }
    }
    if (quakes) {
        add(LegendItem(MapGlyphs.quake(context, 4.5, explosion = false), "sismo"))
        add(LegendItem(MapGlyphs.quake(context, 4.5, explosion = true), "explosão"))
    }
    if (disasters.isNotEmpty()) {
        listOf("EQ", "TC", "FL", "VO", "DR", "WF").filter { it in disasters }.forEach { t ->
            add(LegendItem(MapGlyphs.disaster(context, t, "orange", active = true), DISASTER_TYPES[t]?.lowercase() ?: t))
        }
        listOf("red", "orange", "green").forEach { l ->
            add(LegendItem(MapGlyphs.disaster(context, "", l, active = true), DISASTER_LEVELS[l] ?: l))
        }
    }
    if (regions) {
        listOf("crítica", "alta", "moderada", "baixa").forEach { level ->
            add(LegendItem(MapGlyphs.region(context, -1, level, spike = false), if (level == "crítica") "tensão crítica" else level))
        }
    }
    if (fires) add(LegendItem(MapGlyphs.fire(context), "foco de calor (24 h)"))
}

/** Faixa no pé do mapa com o que cada ícone quer dizer; recolhe num toque. */
@Composable
private fun MapLegend(items: List<LegendItem>, expanded: Boolean, onToggle: () -> Unit, glass: HazeState, modifier: Modifier = Modifier) {
    if (items.isEmpty()) return
    Row(
        modifier.padding(8.dp)
            .glass(glass, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (expanded) "Legenda ‹" else "Legenda ›",
            style = MaterialTheme.typography.labelSmall,
            color = Accent,
            fontWeight = FontWeight.Bold,
        )
        if (expanded) {
            Row(
                Modifier.padding(start = 8.dp).horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val bmp = remember(item.bitmap) { item.bitmap.asImageBitmap() }
                        Image(bmp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Bone,
                            maxLines = 1,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

private val DISASTER_ORDER = mapOf("green" to 0, "orange" to 1, "red" to 2)

/** Botão redondo de vidro por cima do mapa. */
@Composable
private fun MapGlassButton(
    glass: HazeState,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        Modifier.size(44.dp)
            .glass(glass, androidx.compose.foundation.shape.CircleShape, tint = if (selected) 0.2f else 0.40f)
            .background(if (selected) AccentDeep.copy(alpha = 0.55f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = if (selected) Bone else Accent, modifier = Modifier.size(22.dp))
    }
}
