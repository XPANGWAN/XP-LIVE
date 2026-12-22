package com.xplive.studio

import android.os.Bundle
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Bg = Color(0xFF08090B)
private val Panel = Color(0xFF121519)
private val Panel2 = Color(0xFF1A1F24)
private val Panel3 = Color(0xFF252C33)
private val White = Color(0xFFF1F3F5)
private val Silver = Color(0xFFB9C0C8)
private val Muted = Color(0xFF7D8791)
private val Stroke = Color(0xFF2A3138)
private val Accent = Color(0xFFDCE2E8)
private val Green = Color(0xFF83C9A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent, onPrimary = Bg, secondary = Silver,
                background = Bg, surface = Panel, onSurface = White, outline = Stroke
            )) { XPApp() }
        }
    }
}

private enum class Tab { HOME, STUDIO, OVERLAYS, SETTINGS }
private enum class LayerKind { TEXT, BRAND, IMAGE, CHAT, WIDGET, ALERT }
private data class LayerItem(val id: Int, val name: String, val detail: String, val icon: ImageVector, val kind: LayerKind = LayerKind.TEXT, val visible: Boolean = true, val opacity: Float = 1f, val scale: Float = 1f, val x: Float = 0f, val y: Float = 0f, val imageUri: String? = null)

@Composable
private fun XPApp() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("xp_live_studio", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var liveTitle by remember { mutableStateOf(preferences.getString("stream_title", "My next big stream") ?: "My next big stream") }
    var category by remember { mutableStateOf(preferences.getString("category", "Gaming") ?: "Gaming") }
    var canvasFormat by remember { mutableStateOf(preferences.getString("canvas_format", "Portrait 9:16") ?: "Portrait 9:16") }
    val canvasRatio = if (canvasFormat == "Landscape 16:9") 16f / 9f else 9f / 16f
    var scene by remember { mutableStateOf(preferences.getString("active_scene", "Gameplay") ?: "Gameplay") }
    var selectedLayer by remember { mutableIntStateOf(1) }
    var nextId by remember { mutableIntStateOf(13) }
    val sceneLayers = remember {
        mutableStateMapOf(
            "Starting" to mutableStateListOf(
                LayerItem(1, "Starting soon", "Countdown title", Icons.Outlined.Timer, LayerKind.WIDGET),
                LayerItem(2, "XP LIVE logo", "Brand element", Icons.Outlined.AutoAwesome, LayerKind.BRAND),
                LayerItem(3, "Social handle", "Social identity", Icons.Outlined.AlternateEmail)
            ),
            "Gameplay" to mutableStateListOf(
                LayerItem(4, "Stream title", "Text overlay", Icons.Outlined.TextFields),
                LayerItem(5, "XP LIVE logo", "Brand element", Icons.Outlined.AutoAwesome, LayerKind.BRAND),
                LayerItem(6, "Social handle", "Text overlay", Icons.Outlined.AlternateEmail)
            ),
            "BRB" to mutableStateListOf(
                LayerItem(7, "Be right back", "Scene headline", Icons.Outlined.Coffee),
                LayerItem(8, "Back in a moment", "Supporting text", Icons.Outlined.TextFields)
            ),
            "Ending" to mutableStateListOf(
                LayerItem(9, "Thanks for watching", "Closing headline", Icons.Outlined.FavoriteBorder),
                LayerItem(10, "Follow for more", "Call to action", Icons.Outlined.NotificationsNone),
                LayerItem(11, "XP LIVE logo", "Brand element", Icons.Outlined.AutoAwesome, LayerKind.BRAND)
            )
        ).apply {
            val saved = preferences.getString("scene_layers", null)
            if (!saved.isNullOrBlank()) runCatching {
                val root = org.json.JSONObject(saved)
                root.keys().asSequence().forEach { sceneName ->
                    val array = root.optJSONArray(sceneName) ?: return@forEach
                    val restored = mutableStateListOf<LayerItem>()
                    for (index in 0 until array.length()) {
                        val item = array.optJSONObject(index) ?: continue
                        val kind = runCatching { LayerKind.valueOf(item.optString("kind", "TEXT")) }.getOrDefault(LayerKind.TEXT)
                        val icon = when (kind) {
                            LayerKind.TEXT -> Icons.Outlined.TextFields
                            LayerKind.BRAND -> Icons.Outlined.AutoAwesome
                            LayerKind.IMAGE -> Icons.Outlined.Image
                            LayerKind.CHAT -> Icons.Outlined.ChatBubbleOutline
                            LayerKind.WIDGET -> Icons.Outlined.Widgets
                            LayerKind.ALERT -> Icons.Outlined.NotificationsNone
                        }
                        restored.add(LayerItem(
                            item.optInt("id"), item.optString("name"), item.optString("detail"), icon, kind,
                            item.optBoolean("visible", true), item.optDouble("opacity", 1.0).toFloat(),
                            item.optDouble("scale", 1.0).toFloat(), item.optDouble("x", 0.0).toFloat(),
                            item.optDouble("y", 0.0).toFloat(), item.optString("imageUri").takeIf { it.isNotBlank() }
                        ))
                    }
                    this[sceneName] = restored
                }
            }
        }
    }
    val activeScene = scene.takeIf { sceneLayers.containsKey(it) } ?: "Gameplay"
    LaunchedEffect(activeScene) { if (scene != activeScene) scene = activeScene }
    var pendingImageLayerId by remember { mutableIntStateOf(-1) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sceneLayers.values.forEach { items ->
                val index = items.indexOfFirst { it.id == pendingImageLayerId }
                if (index >= 0) items[index] = items[index].copy(imageUri = uri.toString())
            }
        }
        pendingImageLayerId = -1
    }
    val persistenceKey = sceneLayers.entries.joinToString("|") { (sceneName, items) ->
        sceneName + ":" + items.joinToString(";") { item ->
            "${item.id},${item.name},${item.detail},${item.kind},${item.visible},${item.opacity},${item.scale},${item.x},${item.y},${item.imageUri}"
        }
    }
    LaunchedEffect(persistenceKey, liveTitle, category, activeScene, canvasFormat) {
        val root = org.json.JSONObject()
        sceneLayers.forEach { (sceneName, items) ->
            val array = org.json.JSONArray()
            items.forEach { item ->
                array.put(org.json.JSONObject().apply {
                    put("id", item.id); put("name", item.name); put("detail", item.detail)
                    put("kind", item.kind.name); put("visible", item.visible); put("opacity", item.opacity)
                    put("scale", item.scale); put("x", item.x); put("y", item.y); put("imageUri", item.imageUri ?: "")
                })
            }
            root.put(sceneName, array)
        }
        preferences.edit().putString("scene_layers", root.toString())
            .putString("stream_title", liveTitle).putString("category", category)
            .putString("active_scene", activeScene).putString("canvas_format", canvasFormat).apply()
    }
    val layers = sceneLayers.getValue(activeScene)
    LaunchedEffect(scene) {
        if (layers.none { it.id == selectedLayer }) selectedLayer = layers.firstOrNull()?.id ?: -1
    }
    LaunchedEffect(sceneLayers.size) {
        nextId = maxOf(nextId, sceneLayers.values.flatMap { it }.maxOfOrNull { it.id + 1 } ?: 1)
    }
    fun addLayer(name: String, detail: String, icon: ImageVector, kind: LayerKind = LayerKind.TEXT) {
        layers.add(LayerItem(nextId++, name, detail, icon, kind))
        selectedLayer = layers.last().id
        tab = Tab.STUDIO
    }
    fun duplicateLayer(layerId: Int) {
        val original = layers.firstOrNull { it.id == layerId } ?: return
        val copy = original.copy(id = nextId++, name = "${original.name} copy",
            x = (original.x + 12f).coerceIn(-100f, 100f), y = (original.y + 12f).coerceIn(-100f, 100f))
        layers.add(copy)
        selectedLayer = copy.id
    }
    fun createScene(name: String) {
        val cleanName = name.trim().replace("\\n", " ").take(24)
        if (cleanName.isBlank() || sceneLayers.containsKey(cleanName)) return
        val starter = mutableStateListOf(LayerItem(nextId++, "Scene title", "Custom scene title", Icons.Outlined.TextFields))
        sceneLayers[cleanName] = starter
        scene = cleanName
        selectedLayer = starter.first().id
        tab = Tab.STUDIO
    }
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0E1114), contentColor = White, tonalElevation = 0.dp) {
                NavigationBarItem(tab == Tab.HOME, { tab = Tab.HOME }, icon = { Icon(Icons.Outlined.Home, null) }, label = { Text("Home") })
                NavigationBarItem(tab == Tab.STUDIO, { tab = Tab.STUDIO }, icon = { Icon(Icons.Outlined.LiveTv, null) }, label = { Text("Studio") })
                NavigationBarItem(tab == Tab.SETTINGS, { tab = Tab.SETTINGS }, icon = { Icon(Icons.Outlined.Settings, null) }, label = { Text("Settings") })
            }
        }
    ) { padding ->
        when (tab) {
            Tab.HOME -> HomeScreen(Modifier.padding(padding), liveTitle, category, activeScene, layers, canvasRatio, sceneLayers.size, { tab = Tab.STUDIO }, { tab = Tab.OVERLAYS })
            Tab.STUDIO -> StudioScreen(
                Modifier.padding(padding), liveTitle, { liveTitle = it }, category, { category = it },
                activeScene, sceneLayers.keys.toList(), { nextScene ->
                    scene = nextScene
                    selectedLayer = sceneLayers[nextScene]?.firstOrNull()?.id ?: -1
                }, layers, selectedLayer, { selectedLayer = it }, { duplicateLayer(it) }, canvasFormat, { canvasFormat = it }, { createScene(it) },
                { addLayer(it, "Custom overlay", Icons.Outlined.TextFields, LayerKind.TEXT) }, { tab = Tab.OVERLAYS }
            )
            Tab.OVERLAYS -> OverlaysScreen(
                Modifier.padding(padding), layers, selectedLayer, { selectedLayer = it },
                {
                    pendingImageLayerId = nextId
                    addLayer("Image asset", "Imported artwork", Icons.Outlined.Image, LayerKind.IMAGE)
                    imagePicker.launch(arrayOf("image/*"))
                },
                onBack = { tab = Tab.STUDIO },
                addLayer = { name, kind ->
                    val icon = when (kind) {
                        LayerKind.TEXT -> Icons.Outlined.TextFields
                        LayerKind.BRAND -> Icons.Outlined.AutoAwesome
                        LayerKind.IMAGE -> Icons.Outlined.Image
                        LayerKind.CHAT -> Icons.Outlined.ChatBubbleOutline
                        LayerKind.WIDGET -> Icons.Outlined.Widgets
                        LayerKind.ALERT -> Icons.Outlined.NotificationsNone
                    }
                    addLayer(name, "Custom overlay", icon, kind)
                }
            )
            Tab.SETTINGS -> SettingsScreen(Modifier.padding(padding), canvasFormat)
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, streamTitle: String, category: String, scene: String, layers: SnapshotStateList<LayerItem>, canvasRatio: Float, sceneCount: Int, openStudio: () -> Unit, openOverlays: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(White, Silver))), contentAlignment = Alignment.Center) {
                    Text("XP", color = Bg, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("XP LIVE", color = White, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.8.sp)
                    Text("CONSOLE STREAMING STUDIO", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
                }
                Spacer(Modifier.weight(1f))
                StatusPill("STANDBY", Green)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Make every stream\nlook like a production.", color = White, fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
                Text("Your scenes. Your overlays. Your identity.", color = Muted, fontSize = 13.sp)
            }
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Panel2), border = BorderStroke(1.dp, Stroke)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("YOUR STUDIO", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                            Text("Ready to create?", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Build the look of your next live session.", color = Muted, fontSize = 12.sp)
                        }
                        Box(Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(Panel3), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Button(onClick = openStudio, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)) {
                        Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(9.dp))
                        Text("Open studio editor", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Outlined.ArrowForward, null)
                    }
                }
            }
        }
        item { SectionHeading("WORKSPACE", "Your current production setup") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MetricCard(Modifier.weight(1f), Icons.Outlined.Layers, layers.size.toString(), "Overlay layers")
                MetricCard(Modifier.weight(1f), Icons.Outlined.Movie, sceneCount.toString().padStart(2, '0'), "Scenes")
                MetricCard(Modifier.weight(1f), Icons.Outlined.Cast, "—", "Video source")
            }
        }
        item { Text("SCENE COLLECTION", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Stroke)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    PreviewCanvas(scene, layers, streamTitle, category = category, canvasRatio = canvasRatio)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(scene, color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Your active layout", color = Muted, fontSize = 10.sp)
                        }
                        StatusPill("DRAFT", Silver)
                    }
                }
            }
        }
        item {
            Surface(Modifier.fillMaxWidth().clickable(onClick = openOverlays), color = Panel, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Stroke)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Panel3), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Widgets, null, tint = White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Customize your overlays", color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Text, branding, chat panels and more", color = Muted, fontSize = 10.sp)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                }
            }
        }
        item { Text("XP LIVE  •  INTERFACE DEVELOPMENT", color = Color(0xFF59616A), fontSize = 9.sp, letterSpacing = 1.2.sp) }
    }
}

@Composable
private fun StudioScreen(
    modifier: Modifier, title: String, onTitle: (String) -> Unit, category: String, onCategory: (String) -> Unit,
    scene: String, sceneNames: List<String>, onScene: (String) -> Unit, layers: SnapshotStateList<LayerItem>, selectedLayer: Int,
    onSelectLayer: (Int) -> Unit, duplicateLayer: (Int) -> Unit, canvasFormat: String, onCanvasFormat: (String) -> Unit,
    onCreateScene: (String) -> Unit, addText: (String) -> Unit, openOverlays: () -> Unit
) {
    val ratio = if (canvasFormat == "Landscape 16:9") 16f / 9f else 9f / 16f
    var showCreate by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    fun move(id: Int, direction: Int) {
        val from = layers.indexOfFirst { it.id == id }
        val to = from + direction
        if (from >= 0 && to in layers.indices) {
            val item = layers.removeAt(from)
            layers.add(to, item)
        }
    }
    val active = layers.firstOrNull { it.id == selectedLayer }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("CREATOR WORKSPACE", color = Silver, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Studio", color = White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Build the visual identity of your live.", color = Muted, fontSize = 11.sp)
                }
                StatusPill("DRAFT MODE", Green)
            }
        }
        item {
            Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Stroke)) {
                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("CANVAS PREVIEW", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("Select and drag elements to arrange them", color = Muted, fontSize = 9.sp)
                        }
                        StatusPill("EDITOR", Silver)
                    }
                    PreviewCanvas(scene, layers, title, selectedLayer, category, onSelectLayer, { id, dx, dy ->
                        val index = layers.indexOfFirst { it.id == id }
                        if (index >= 0) layers[index] = layers[index].copy(x = (layers[index].x + dx).coerceIn(-100f, 100f), y = (layers[index].y + dy).coerceIn(-100f, 100f))
                    }, ratio)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(layers.count { it.visible }.toString() + " VISIBLE ELEMENTS", color = Silver, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (ratio < 1f) "PORTRAIT · 9:16" else "LANDSCAPE · 16:9", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("SCENES", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Switch between your stream moments", color = Muted, fontSize = 10.sp)
                }
                Button(onClick = { showCreate = true }, shape = RoundedCornerShape(11.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("NEW SCENE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sceneNames.forEach { name -> SceneChip(name, scene == name) { onScene(name) } }
            }
        }
        item {
            SectionCard("CANVAS FORMAT", "Choose the shape for your destination.") {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Panel2).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (canvasFormat == "Portrait 9:16") Panel3 else Color.Transparent).clickable { onCanvasFormat("Portrait 9:16") }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Smartphone, null, tint = if (canvasFormat == "Portrait 9:16") White else Muted, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("9:16 Portrait", color = if (canvasFormat == "Portrait 9:16") White else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (canvasFormat == "Landscape 16:9") Panel3 else Color.Transparent).clickable { onCanvasFormat("Landscape 16:9") }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Tv, null, tint = if (canvasFormat == "Landscape 16:9") White else Muted, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("16:9 Landscape", color = if (canvasFormat == "Landscape 16:9") White else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item {
            SectionCard("LIVE DETAILS", "Set the information for this broadcast.") {
                OutlinedTextField(value = title, onValueChange = onTitle, modifier = Modifier.fillMaxWidth(), label = { Text("Stream title") }, placeholder = { Text("Give your live a title") }, singleLine = true, shape = RoundedCornerShape(13.dp), colors = fieldColors())
                Text("CONTENT CATEGORY", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Gaming", "Chat", "Other").forEach { ChoiceChip(it, category == it) { onCategory(it) } }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("LAYERS", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(layers.size.toString() + " elements · " + layers.count { it.visible } + " visible", color = Muted, fontSize = 10.sp)
                }
                Button(onClick = openOverlays, shape = RoundedCornerShape(11.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Add element", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (layers.isEmpty()) {
            item {
                Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Stroke)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Outlined.Layers, null, tint = Silver, modifier = Modifier.size(27.dp))
                        Text("Your scene is empty", color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Add text, artwork or a panel to start designing.", color = Muted, fontSize = 10.sp)
                        TextButton(onClick = openOverlays) { Text("Browse elements") }
                    }
                }
            }
        }
        items(layers, key = { it.id }) { layer ->
            LayerRow(layer, selectedLayer == layer.id, { onSelectLayer(layer.id) }, {
                val index = layers.indexOfFirst { it.id == layer.id }
                if (index >= 0) layers[index] = layers[index].copy(visible = !layers[index].visible)
            }, {
                layers.removeAll { it.id == layer.id }
                if (selectedLayer == layer.id) onSelectLayer(layers.firstOrNull()?.id ?: -1)
            }, { move(layer.id, -1) }, { move(layer.id, 1) }, { duplicateLayer(layer.id) })
        }
        item {
            if (active != null) {
                LayerPropertiesCard(active) { changed ->
                    val index = layers.indexOfFirst { it.id == changed.id }
                    if (index >= 0) layers[index] = changed
                }
            }
        }
        item {
            Surface(color = Panel2, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Stroke)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, null, tint = Silver, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Design workspace only. Video capture and broadcast controls will be integrated after the interface is finalized.", color = Muted, fontSize = 9.sp, lineHeight = 14.sp)
                }
            }
        }
    }
    if (showCreate) {
        AlertDialog(onDismissRequest = { showCreate = false }, title = { Text("Create a scene") },
            text = { OutlinedTextField(value = draft, onValueChange = { draft = it }, label = { Text("Scene name") }, singleLine = true, colors = fieldColors()) },
            confirmButton = { TextButton(onClick = { onCreateScene(draft); draft = ""; showCreate = false }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } })
    }
}
@Composable
private fun LayerPropertiesCard(layer: LayerItem, onChange: (LayerItem) -> Unit) {
    SectionCard("LAYER PROPERTIES", "Fine-tune the selected element.") {
        OutlinedTextField(value = layer.name, onValueChange = { onChange(layer.copy(name = it)) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Layer name") }, singleLine = true,
            shape = RoundedCornerShape(12.dp), colors = fieldColors())
        Text("OPACITY  ${(layer.opacity * 100).toInt()}%", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Slider(value = layer.opacity, onValueChange = { onChange(layer.copy(opacity = it)) }, valueRange = 0f..1f)
        Text("SIZE  ${(layer.scale * 100).toInt()}%", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Slider(value = layer.scale, onValueChange = { onChange(layer.copy(scale = it)) }, valueRange = 0.5f..1.8f)
        Text("HORIZONTAL POSITION  ${layer.x.toInt()}", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Slider(value = layer.x, onValueChange = { onChange(layer.copy(x = it)) }, valueRange = -100f..100f)
        Text("VERTICAL POSITION  ${layer.y.toInt()}", color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Slider(value = layer.y, onValueChange = { onChange(layer.copy(y = it)) }, valueRange = -100f..100f)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onChange(layer.copy(x = 0f, y = 0f)) }, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Outlined.CenterFocusStrong, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(5.dp)); Text("Center layer", fontSize = 10.sp)
            }
            OutlinedButton(onClick = { onChange(layer.copy(opacity = 1f, scale = 1f)) }, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Outlined.RestartAlt, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(5.dp)); Text("Reset style", fontSize = 10.sp)
            }
        }
        Text("Drag an element directly on the preview to reposition it. Each scene keeps its own independent layout.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun OverlaysScreen(modifier: Modifier, layers: SnapshotStateList<LayerItem>, selectedLayer: Int, onSelect: (Int) -> Unit, pickImage: () -> Unit, onBack: () -> Unit, addLayer: (String, LayerKind) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.ArrowBack, null, tint = White)
                }
                Spacer(Modifier.width(5.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ELEMENT LIBRARY", color = Silver, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Add to your scene", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            SectionCard("ADD ELEMENT", "Choose an element to place in your scene.") {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AddTile(Modifier.weight(1f), Icons.Outlined.TextFields, "Text", "Titles & labels") { addLayer("New text", LayerKind.TEXT) }
                    AddTile(Modifier.weight(1f), Icons.Outlined.Image, "Image", "Choose from device") { pickImage() }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AddTile(Modifier.weight(1f), Icons.Outlined.ChatBubbleOutline, "Chat panel", "Comment frame") { addLayer("Live chat panel", LayerKind.CHAT) }
                    AddTile(Modifier.weight(1f), Icons.Outlined.Widgets, "Widget", "Info panel") { addLayer("Stream info widget", LayerKind.WIDGET) }
                }
            }
        }
        item { SectionHeading("STARTER DESIGNS", "Quick starting points for your broadcast") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                TemplateRow("Minimal silver", "Clean lines and subtle branding", Icons.Outlined.Layers) { addLayer("Minimal silver frame", LayerKind.BRAND) }
                TemplateRow("Gamer identity", "Nameplate and social handle", Icons.Outlined.Badge) { addLayer("Gamer nameplate", LayerKind.TEXT) }
                TemplateRow("Live chat frame", "Dedicated space for audience chat", Icons.Outlined.Forum) { addLayer("Live chat frame", LayerKind.CHAT) }
                TemplateRow("Stream alerts", "Visual area for event notifications", Icons.Outlined.NotificationsNone) { addLayer("Alert panel", LayerKind.ALERT) }
            }
        }
        item {
            SectionCard("YOUR ELEMENTS", "${layers.size} elements in your workspace.") {
                if (layers.isEmpty()) Text("Your overlay library is empty. Add an element above to begin.", color = Muted, fontSize = 12.sp)
                layers.forEach { layer -> LayerRow(layer, selectedLayer == layer.id, { onSelect(layer.id) }, null, null) }
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, canvasFormat: String) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Settings", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Your studio preferences", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            SectionCard("APP EXPERIENCE", "Personalize the workspace.") {
                SettingLine(Icons.Outlined.DarkMode, "Appearance", "Dark graphite")
                SettingLine(Icons.Outlined.Language, "Language", "System default")
                SettingLine(Icons.Outlined.Palette, "Accent style", "Silver")
                SettingLine(Icons.Outlined.AspectRatio, "Canvas format", canvasFormat)
            }
        }
        item {
            SectionCard("PRODUCTION", "Options become available as systems are integrated.") {
                SettingLine(Icons.Outlined.HighQuality, "Video quality", "Not connected")
                SettingLine(Icons.Outlined.Mic, "Audio sources", "Not connected")
                SettingLine(Icons.Outlined.Cast, "Stream destination", "Not configured")
            }
        }
        item {
            SectionCard("ABOUT", "XP LIVE Console Streaming Studio") {
                SettingLine(Icons.Outlined.Info, "Version", "1.0 • Interface development")
                SettingLine(Icons.Outlined.Code, "Build", "Design phase")
            }
        }
    }
}

@Composable
private fun PreviewCanvas(scene: String, layers: List<LayerItem>, streamTitle: String, selectedLayer: Int? = null, category: String = "Gaming", onSelectLayer: ((Int) -> Unit)? = null, onMoveLayer: ((Int, Float, Float) -> Unit)? = null, canvasRatio: Float = 16f / 9f) {
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    val visibleLayers = layers.count { it.visible }
    val canvasColors = when (scene) {
        "Starting" -> listOf(Color(0xFF29313A), Color(0xFF151B22), Color(0xFF080A0D))
        "BRB" -> listOf(Color(0xFF34302B), Color(0xFF191715), Color(0xFF090909))
        "Ending" -> listOf(Color(0xFF292D35), Color(0xFF171A20), Color(0xFF08090B))
        else -> listOf(Color(0xFF202830), Color(0xFF10151B), Color(0xFF080A0D))
    }
    Box(Modifier.fillMaxWidth().aspectRatio(canvasRatio).clip(RoundedCornerShape(21.dp))
        .background(Brush.linearGradient(canvasColors))) {
        Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xAA090C10), shape = RoundedCornerShape(8.dp)) {
                    Text("DESIGN PREVIEW", Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = Silver, fontSize = 8.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xAA090C10), shape = CircleShape) {
                        Text(category.uppercase(), Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Silver, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = Color(0xAA090C10), shape = CircleShape) {
                        Row(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(5.dp).background(Green, CircleShape))
                            Spacer(Modifier.width(5.dp))
                            Text(scene.uppercase(), color = White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0x332F3944)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Monitor, null, tint = Silver, modifier = Modifier.size(27.dp))
                }
                val sceneHeadline = when (scene) {
                    "Starting" -> "STREAM STARTING SOON"
                    "BRB" -> "BE RIGHT BACK"
                    "Ending" -> "THANKS FOR WATCHING"
                    else -> "GAMEPLAY LAYOUT"
                }
                val sceneSubline = when (scene) {
                    "Starting" -> "The show will begin shortly"
                    "BRB" -> "We'll be back in a moment"
                    "Ending" -> "See you in the next stream"
                    else -> "Your console content goes here"
                }
                Text(sceneHeadline, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text(sceneSubline, color = Muted, fontSize = 10.sp)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(streamTitle.ifBlank { "Your stream title" }, color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("XP LIVE  •  $visibleLayers ACTIVE LAYERS", color = Silver, fontSize = 8.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = Color(0xCC090C10), shape = RoundedCornerShape(7.dp)) {
                    Text(if (canvasRatio < 1f) "9:16 • PORTRAIT" else "16:9 • LANDSCAPE", Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Muted, fontSize = 8.sp)
                }
            }
        }
        val anchors = listOf(Alignment.BottomStart, Alignment.TopStart, Alignment.TopEnd, Alignment.BottomEnd, Alignment.Center)
        layers.filter { it.visible }.forEachIndexed { index, layer ->
            val isSelected = selectedLayer == layer.id
            Surface(
                modifier = Modifier.align(anchors[index % anchors.size])
                    .then(if (onSelectLayer != null) Modifier.clickable { onSelectLayer(layer.id) } else Modifier)
                    .then(if (onMoveLayer != null) Modifier.pointerInput(layer.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onMoveLayer(layer.id, dragAmount.x / density, dragAmount.y / density)
                        }
                    } else Modifier)
                    .padding(9.dp)
                    .offset(x = layer.x.dp, y = layer.y.dp)
                    .graphicsLayer { alpha = layer.opacity; scaleX = layer.scale; scaleY = layer.scale },
                color = if (isSelected) Color(0xEE252C33) else Color(0xDD090C10),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) White else Color(0x667D8791))
            ) {
                LayerPreview(layer)
            }
        }
    }
}

@Composable
private fun LayerImagePreview(uri: String?, label: String) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            if (uri.isNullOrBlank()) null else runCatching {
                context.contentResolver.openInputStream(Uri.parse(uri))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(bitmap = bitmap!!, contentDescription = label,
            modifier = Modifier.size(width = 86.dp, height = 54.dp).clip(RoundedCornerShape(7.dp)),
            contentScale = ContentScale.Crop)
    } else {
        Column(Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(Icons.Outlined.Image, null, tint = Silver, modifier = Modifier.size(18.dp))
            Text("SELECT IMAGE", color = White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            Text("Logo & artwork", color = Muted, fontSize = 7.sp)
        }
    }
}

@Composable
private fun LayerPreview(layer: LayerItem) {
    when (layer.kind) {
        LayerKind.TEXT -> Text(layer.name, Modifier.padding(horizontal = 9.dp, vertical = 7.dp), color = White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        LayerKind.BRAND -> Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AutoAwesome, null, tint = Silver, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(6.dp))
            Text(layer.name, color = White, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
        LayerKind.IMAGE -> LayerImagePreview(layer.imageUri, layer.name)
        LayerKind.CHAT -> Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Forum, null, tint = Silver, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(5.dp))
                Text("LIVE CHAT", color = White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            }
            Text("Viewer: GG!", color = Silver, fontSize = 8.sp)
            Text("Viewer: Nice game", color = Silver, fontSize = 8.sp)
        }
        LayerKind.WIDGET -> Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(layer.name.uppercase(), color = White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text("STREAM WIDGET", color = Silver, fontSize = 7.sp)
        }
        LayerKind.ALERT -> Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.NotificationsActive, null, tint = Silver, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(layer.name, color = White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LayerRow(
    layer: LayerItem, selected: Boolean, onSelect: () -> Unit,
    onToggle: (() -> Unit)?, onDelete: (() -> Unit)?,
    onMoveUp: (() -> Unit)? = null, onMoveDown: (() -> Unit)? = null, onDuplicate: (() -> Unit)? = null
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        Modifier.fillMaxWidth().clickable(onClick = onSelect),
        color = if (selected) Panel3 else Panel,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) Silver.copy(alpha = 0.55f) else Stroke)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Panel2), contentAlignment = Alignment.Center) {
                Icon(layer.icon, null, tint = Silver, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(layer.name, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(layer.detail, color = Muted, fontSize = 10.sp)
            }
            if (onToggle != null) {
                IconButton(onClick = onToggle, modifier = Modifier.size(36.dp)) {
                    Icon(if (layer.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null, tint = if (layer.visible) Silver else Muted, modifier = Modifier.size(18.dp))
                }
            }
            if (onDelete != null || onDuplicate != null || onMoveUp != null || onMoveDown != null) {
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.MoreVert, null, tint = Silver, modifier = Modifier.size(19.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        if (onDuplicate != null) DropdownMenuItem(text = { Text("Duplicate") }, leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) }, onClick = { menuOpen = false; onDuplicate() })
                        if (onMoveUp != null) DropdownMenuItem(text = { Text("Move up") }, leadingIcon = { Icon(Icons.Outlined.ArrowUpward, null) }, onClick = { menuOpen = false; onMoveUp() })
                        if (onMoveDown != null) DropdownMenuItem(text = { Text("Move down") }, leadingIcon = { Icon(Icons.Outlined.ArrowDownward, null) }, onClick = { menuOpen = false; onMoveDown() })
                        if (onDelete != null) DropdownMenuItem(text = { Text("Delete layer") }, leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null) }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
        }
    }
}
@Composable
private fun AddTile(modifier: Modifier, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = Panel2, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Stroke)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = White, modifier = Modifier.size(22.dp))
            Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TemplateRow(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), color = Panel, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Stroke)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Panel3), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = White)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = Muted, fontSize = 10.sp)
            }
            Icon(Icons.Outlined.AddCircleOutline, null, tint = Silver, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun MetricCard(modifier: Modifier, icon: ImageVector, value: String, label: String) {
    Card(modifier, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Stroke)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = Muted, modifier = Modifier.size(17.dp))
            Text(value, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(color = Panel2, shape = CircleShape, border = BorderStroke(1.dp, Stroke)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(text, color = Silver, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Silver, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Stroke)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            content()
        }
    }
}

@Composable
private fun SceneChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(Modifier.clip(CircleShape).clickable(onClick = onClick), color = if (selected) Accent else Panel2,
        shape = CircleShape, border = BorderStroke(1.dp, if (selected) Accent else Stroke)) {
        Text(text, Modifier.padding(horizontal = 11.dp, vertical = 9.dp), color = if (selected) Bg else Silver, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(Modifier.clip(CircleShape).clickable(onClick = onClick), color = if (selected) Accent else Panel2,
        shape = CircleShape, border = BorderStroke(1.dp, if (selected) Accent else Stroke)) {
        Text(text, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = if (selected) Bg else Silver, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingLine(icon: ImageVector, title: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Silver,
    unfocusedBorderColor = Stroke, focusedLabelColor = Silver, unfocusedLabelColor = Muted,
    cursorColor = White, focusedContainerColor = Panel2, unfocusedContainerColor = Panel2
)
