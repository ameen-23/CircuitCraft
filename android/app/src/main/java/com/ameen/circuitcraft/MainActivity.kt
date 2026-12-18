package com.ameen.circuitcraft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// CircuitCraft Android starter UI
private val Green = Color(0xFF31D17C)
private val Ink = Color(0xFF101713)
private val Panel = Color(0xFF1A251F)
private data class Project(val title: String, val category: String, val level: String, val summary: String)
private val starterProjects = listOf(
    Project("Arduino LED Blink", "Arduino", "Beginner", "Your first Arduino circuit: blink an LED safely."),
    Project("Ultrasonic Distance Meter", "Arduino", "Beginner", "Measure distance using an HC-SR04 sensor."),
    Project("Smart Night Lamp", "IoT & Smart Home", "Beginner", "Switch a lamp using an LDR light sensor."),
    Project("Bluetooth Robot Car", "Robotics", "Intermediate", "Build a mobile robot controlled by Bluetooth."),
    Project("AI Object Detection Robot", "AI Robots", "Advanced", "Explore camera-based object detection and robotics.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CircuitCraftApp() }
    }
}

@Composable
private fun CircuitCraftApp() {
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Imports are preview-only until secure admin publishing is connected.") }
    var preview by remember { mutableStateOf(emptyList<Project>()) }
    var selected by remember { mutableStateOf<Project?>(null) }
    var saved by remember { mutableStateOf(setOf<String>()) }
    val projects = starterProjects + preview
    MaterialTheme(colorScheme = darkColorScheme(primary = Green, background = Ink, surface = Panel)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Explore", "Saved", "Admin").forEach { name ->
                    val icon = when(name) { "Home" -> Icons.Default.Home; "Explore" -> Icons.Default.Search; "Saved" -> Icons.Default.Bookmark; else -> Icons.Default.AdminPanelSettings }
                    NavigationBarItem(selected = tab == name, onClick = { tab = name; selected = null }, icon = { Icon(icon, null) }, label = { Text(name) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, selectedTextColor = Green, indicatorColor = Green.copy(alpha=.14f), unselectedTextColor = Color.LightGray))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CircuitCraft", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Powered by Ameen", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("primeapk.primeapkstore.workers.dev", color = Color.LightGray, fontSize = 10.sp)
                    }
                    Surface(color = Green.copy(alpha=.14f), shape = RoundedCornerShape(14.dp)) { Text("550+ IDEAS", color = Green, modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                }
                Spacer(Modifier.height(18.dp))
                if (selected != null) {
                    TextButton(onClick = { selected = null }) { Text("← Back", color = Green) }
                    ProjectDetail(selected!!, saved.contains(selected!!.title), { title -> saved = if (saved.contains(title)) saved - title else saved + title })
                } else when(tab) {
                    "Admin" -> AdminScreen(importText, { importText = it }, message, { message = it }, preview, { preview = it })
                    "Explore" -> {
                        OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Search projects or category") }, singleLine = true)
                        Spacer(Modifier.height(10.dp))
                        ProjectList(projects.filter { it.title.contains(search, true) || it.category.contains(search, true) }) { selected = it }
                    }
                    "Saved" -> ProjectList(projects.filter { saved.contains(it.title) }) { selected = it }
                    else -> {
                        Text("Build something amazing.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Explore practical electronics, robotics and AI projects.", color = Color.LightGray)
                        Spacer(Modifier.height(16.dp))
                        Text("START EXPLORING", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        ProjectList(projects) { selected = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectList(items: List<Project>, onOpen: (Project) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
        items(items) { project ->
            Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(project) }) {
                Column(Modifier.padding(15.dp)) {
                    Text(project.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("${project.category}  •  ${project.level}", color = Green, fontSize = 12.sp)
                    Text(project.summary, color = Color.LightGray, fontSize = 13.sp)
                }
            }
        }
        if (items.isEmpty()) item { Text("No projects here yet.", color = Color.LightGray, modifier = Modifier.padding(18.dp)) }
    }
}

@Composable
private fun ProjectDetail(project: Project, isSaved: Boolean, onSave: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(project.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("${project.category} • ${project.level}", color = Green)
        Text(project.summary, color = Color.LightGray)
        InfoPanel("Project guide", "The full guide will include components, verified INR prices, wiring, code, build steps, troubleshooting and a relevant video.")
        InfoPanel("Content status", "Starter preview. Unverified prices, diagrams and video embeds will not be invented.")
        Button(onClick = { onSave(project.title) }, colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Ink)) { Icon(Icons.Default.Bookmark, null); Spacer(Modifier.width(8.dp)); Text(if(isSaved) "Remove saved" else "Save project") }
    }
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Column(Modifier.padding(14.dp)) { Text(title, color = Green, fontWeight = FontWeight.Bold); Text(body, color = Color.LightGray, fontSize = 13.sp) } }
}

@Composable
private fun AdminScreen(raw: String, onRaw: (String) -> Unit, message: String, onMessage: (String) -> Unit, preview: List<Project>, onPreview: (List<Project>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Admin panel", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Bulk project manager", color = Green, fontWeight = FontWeight.SemiBold)
        Text("Paste a JSON array or CSV rows. Preview validates the basic project fields before import.", color = Color.LightGray, fontSize = 13.sp)
        OutlinedTextField(raw, onRaw, modifier = Modifier.fillMaxWidth().height(180.dp), label = { Text("Paste JSON or CSV") }, placeholder = { Text("""[{"title":"Line Follower Robot","category":"Robotics","level":"Beginner","summary":"Build a line follower."}]""") }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                try {
                    val parsed = raw.lineSequence().drop(1).mapNotNull { line ->
                        val p = line.split(",").map { it.trim().trim('"') }
                        if (p.size >= 2 && p[0].isNotBlank() && p[1].isNotBlank()) Project(p[0], p[1], p.getOrNull(2) ?: "Beginner", p.getOrNull(3) ?: "Imported project") else null
                    }.toList()
                    if (parsed.isNotEmpty()) { onPreview(parsed); onMessage("CSV preview ready: ${parsed.size} project(s). Not published.") } else onMessage("CSV not recognised. Use headers: title,category,level,summary.")
                } catch (_: Exception) { onMessage("Could not read CSV.") }
            }, colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Ink)) { Text("Preview CSV") }
            OutlinedButton(onClick = {
                val rows = Regex("""\{[^{}]*}""").findAll(raw).mapNotNull { match ->
                    fun field(key: String) = Regex(""""$key"\s*:\s*"([^"]*)"""").find(match.value)?.groupValues?.get(1)
                    val title = field("title"); val category = field("category")
                    if (title != null && category != null) Project(title, category, field("level") ?: "Beginner", field("summary") ?: "Imported project") else null
                }.toList()
                if (rows.isNotEmpty()) { onPreview(rows); onMessage("JSON preview ready: ${rows.size} project(s). Not published.") } else onMessage("JSON not recognised. Provide title and category for each project.")
            }) { Text("Preview JSON") }
        }
        Surface(color = Panel, shape = RoundedCornerShape(12.dp)) { Text(message, color = Color.LightGray, modifier = Modifier.padding(12.dp), fontSize = 12.sp) }
        Text("Preview: ${preview.size} project(s)", color = Green, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(preview) { p -> Text("• ${p.title} — ${p.category}", color = Color.White, fontSize = 13.sp) }
        }
        Text("Security: publishing and deletion will be enabled only after server-side admin authentication is configured.", color = Color(0xFFFFC36B), fontSize = 12.sp)
    }
}
