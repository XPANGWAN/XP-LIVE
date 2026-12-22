package com.xplive.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Monitor
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090A0C)
private val Panel = Color(0xFF141619)
private val PanelRaised = Color(0xFF1B1E22)
private val Silver = Color(0xFFE5E7EB)
private val Muted = Color(0xFF9298A1)
private val Line = Color(0xFF292D32)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Silver,
                    onPrimary = Background,
                    secondary = Muted,
                    background = Background,
                    surface = Panel,
                    onSurface = Silver,
                    outline = Line
                )
            ) { XPApp() }
        }
    }
}

private enum class Tab { HOME, STUDIO, SETTINGS }

@Composable
private fun XPApp() {
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF101215), contentColor = Silver) {
                NavigationBarItem(selected = selectedTab == Tab.HOME, onClick = { selectedTab = Tab.HOME },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") }, label = { Text("Home") })
                NavigationBarItem(selected = selectedTab == Tab.STUDIO, onClick = { selectedTab = Tab.STUDIO },
                    icon = { Icon(Icons.Outlined.LiveTv, contentDescription = "Studio") }, label = { Text("Studio") })
                NavigationBarItem(selected = selectedTab == Tab.SETTINGS, onClick = { selectedTab = Tab.SETTINGS },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") }, label = { Text("Settings") })
            }
        }
    ) { padding ->
        when (selectedTab) {
            Tab.HOME -> HomeScreen(Modifier.padding(padding)) { selectedTab = Tab.STUDIO }
            Tab.STUDIO -> StudioScreen(Modifier.padding(padding))
            Tab.SETTINGS -> SettingsScreen(Modifier.padding(padding))
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, onOpenStudio: () -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Silver), contentAlignment = Alignment.Center) {
                    Text("XP", color = Background, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("XP LIVE", color = Silver, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("BROADCAST STUDIO", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = PanelRaised, shape = CircleShape) {
                    Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFB7BDC5)))
                        Spacer(Modifier.width(6.dp))
                        Text("STANDBY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Your stream. Your stage.", color = Silver, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                Text("Everything you need to prepare your next broadcast.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = PanelRaised), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("LIVE CONTROL", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                            Text("Ready when you are.", color = Silver, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Set up your stream in the studio.", color = Muted, fontSize = 13.sp)
                        }
                        Icon(Icons.Outlined.LiveTv, contentDescription = null, tint = Silver, modifier = Modifier.size(43.dp))
                    }
                    Button(onClick = onOpenStudio, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Silver, contentColor = Background)) {
                        Text("Open studio", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
        item { Text("WORKSPACE", color = Muted, fontSize = 11.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WorkspaceCard(Modifier.weight(1f), { Icon(Icons.Outlined.Monitor, contentDescription = null) }, "Video source", "Not connected")
                WorkspaceCard(Modifier.weight(1f), { Icon(Icons.Outlined.Cast, contentDescription = null) }, "Stream output", "Not configured")
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, tint = Muted, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Studio configuration", color = Silver, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Sources, stream details and output settings", color = Muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Muted)
                }
            }
        }
        item { Text("XP LIVE  •  VERSION 1.0", color = Color(0xFF626870), fontSize = 10.sp, letterSpacing = 1.2.sp) }
    }
}

@Composable
private fun WorkspaceCard(modifier: Modifier = Modifier, icon: @Composable () -> Unit, title: String, subtitle: String) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(PanelRaised), contentAlignment = Alignment.Center) { icon() }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Silver, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioScreen(modifier: Modifier = Modifier) {
    var streamTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Gaming") }
    var source by remember { mutableStateOf("PS4 Remote Play") }
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { ScreenHeading("Studio", "Prepare your broadcast") }
        item {
            SectionCard("STREAM DETAILS", "Give your live session an identity.") {
                OutlinedTextField(value = streamTitle, onValueChange = { streamTitle = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Live title") }, placeholder = { Text("Enter your stream title") }, singleLine = true,
                    shape = RoundedCornerShape(14.dp), colors = fieldColors())
                Text("CATEGORY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Gaming", "Just Chatting", "Other").forEach { item -> ChoiceChip(item, category == item) { category = item } }
                }
            }
        }
        item {
            SectionCard("VIDEO SOURCE", "Choose what you want to broadcast.") {
                SourceOption("PS4 Remote Play", "Console gameplay source", Icons.Outlined.Monitor, source == "PS4 Remote Play") { source = "PS4 Remote Play" }
                SourceOption("Phone screen", "Android display capture", Icons.Outlined.Cast, source == "Phone screen") { source = "Phone screen" }
            }
        }
        item {
            SectionCard("STREAM DESTINATION", "Broadcast destination will be configured here.") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LiveTv, contentDescription = null, tint = Silver, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Custom RTMP", color = Silver, fontWeight = FontWeight.SemiBold)
                        Text("Server connection not configured", color = Muted, fontSize = 11.sp)
                    }
                    Text("LATER", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Surface(color = PanelRaised, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Muted)
                    Spacer(Modifier.width(10.dp))
                    Text("The streaming engine will be integrated in a later stage. This screen is the interface foundation.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        item {
            Button(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(disabledContainerColor = PanelRaised, disabledContentColor = Muted)) {
                Icon(Icons.Outlined.LiveTv, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Start broadcast", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Silver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Silver, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            content()
        }
    }
}

@Composable
private fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick), color = if (selected) Silver else PanelRaised,
        shape = RoundedCornerShape(50), border = BorderStroke(1.dp, if (selected) Silver else Line)) {
        Text(text, modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = if (selected) Background else Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SourceOption(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick), color = if (selected) PanelRaised else Color.Transparent,
        shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, if (selected) Silver.copy(alpha = 0.55f) else Line)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Silver, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Silver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            if (selected) Icon(Icons.Outlined.CheckCircle, contentDescription = "Selected", tint = Silver)
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Silver, unfocusedTextColor = Silver, focusedBorderColor = Silver,
    unfocusedBorderColor = Line, focusedLabelColor = Silver, unfocusedLabelColor = Muted, cursorColor = Silver
)

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { ScreenHeading("Settings", "Make XP LIVE work your way") }
        item {
            SectionCard("APP PREFERENCES", "General application options.") {
                SettingsRow("Appearance", "Dark studio theme")
                SettingsRow("Language", "System default")
                SettingsRow("About XP LIVE", "Version 1.0")
            }
        }
        item {
            SectionCard("BROADCAST", "Streaming options will appear here.") {
                SettingsRow("Video quality", "Available after engine integration")
                SettingsRow("Audio", "Available after engine integration")
                SettingsRow("Connection", "Not connected")
            }
        }
        item {
            Text("XP LIVE", color = Silver, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("A new stage for your live broadcasts.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingsRow(title: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Silver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = Muted, fontSize = 11.sp)
    }
}
