package com.ameen.circuitcraft

import android.os.Bundle
import android.content.Context
import org.json.JSONArray
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri

// CircuitCraft Android starter UI
private val Green = Color(0xFF16834A)
private val Ink = Color(0xFFF7F8FA)
private val Panel = Color(0xFFFFFFFF)
private val Muted = Color(0xFF52606D)
private data class Project(
 val title:String,val category:String,val level:String,val summary:String,
 val id:String="",val guideStatus:String="",val buildTime:Int=0,val components:String="",val wiring:String="",val steps:String="",val testing:String="",val troubleshooting:String="",val safety:String="",val arduinoCode:String?=null,val pythonCode:String?=null,val videoUrl:String?=null,val videoStatus:String=""
)
private fun loadCatalogue(context:Context):List<Project>{
 return try {
  val raw=context.assets.open("projects-200.json").bufferedReader().use{it.readText()}
  val array=JSONArray(raw)
  (0 until array.length()).map{i->
   val o=array.getJSONObject(i); val parts=o.optJSONArray("components")
   val componentText=if(parts==null) "" else (0 until parts.length()).joinToString("\n"){n->val p=parts.getJSONObject(n);"• "+p.optString("quantity","1")+" × "+p.optString("name")+(if(p.isNull("priceInr")) " — price not verified" else " — ₹"+p.opt("priceInr"))}
   val guide=o.optJSONObject("guide")
   fun listText(key:String):String{val a=guide?.optJSONArray(key);return if(a==null) "" else (0 until a.length()).joinToString("\n"){n->(n+1).toString()+". "+a.optString(n)}}
   val w=o.optJSONObject("wiring"); val wa=w?.optJSONArray("connections")
   val wt=if(w==null) "" else (if(wa==null) "" else (0 until wa.length()).joinToString("\n"){"• "+wa.optString(it)})+"\n\n"+w.optString("diagram","")
   val media=o.optJSONObject("media")
   Project(o.optString("title"),o.optString("category"),o.optString("level"),o.optString("summary"),o.optString("id"),o.optString("guideStatus"),o.optInt("buildTimeMinutes"),componentText,wt,listText("steps"),listText("testing"),listText("troubleshooting"),listText("safety"),if(o.isNull("arduinoCode")) null else o.optString("arduinoCode"),if(o.isNull("pythonCode")) null else o.optString("pythonCode"),media?.optString("youtubeEmbedUrl")?.takeIf{!it.isNullOrBlank()&&it!="null"},media?.optString("videoStatus")?:"")
  }
 } catch(_:Exception){starterProjects}
}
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
    val context = LocalContext.current
    val catalogue = remember { loadCatalogue(context) }
    val projects = catalogue + preview
    MaterialTheme(colorScheme = lightColorScheme(primary = Green, background = Ink, surface = Panel, onBackground = Color(0xFF17202A), onSurface = Color(0xFF17202A))) {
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
                        Text("CircuitCraft", color = Color(0xFF17202A), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Powered by Ameen", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("primeapk.primeapkstore.workers.dev", color = Muted, fontSize = 10.sp)
                    }
                    Surface(color = Green.copy(alpha=.14f), shape = RoundedCornerShape(14.dp)) { Text("200 PROJECTS", color = Green, modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp) }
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
                        Text("Build something amazing.", color = Color(0xFF17202A), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Explore practical electronics, robotics and AI projects.", color = Muted)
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
    var page by remember(items.size) { mutableStateOf(0) }
    val pageSize = 5
    val pageCount = ((items.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val visible = items.drop(page * pageSize).take(pageSize)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        visible.forEach { project ->
            Surface(color = Panel, shape = RoundedCornerShape(14.dp), shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth().clickable { onOpen(project) }) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(project.title, color = Color(0xFF17202A), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text(project.category + " • " + project.level, color = Green, fontSize = 11.sp)
                    Text(project.summary, color = Muted, fontSize = 12.sp, maxLines = 2)
                }
            }
        }
        if (items.isEmpty()) Text("No projects here yet.", color = Muted, modifier = Modifier.padding(18.dp))
        if (items.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Page " + (page + 1) + " of " + pageCount + " • " + items.size + " projects", color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { page = (page - 1).coerceAtLeast(0) }, enabled = page > 0) { Text("Previous") }
                    Button(onClick = { page = (page + 1).coerceAtMost(pageCount - 1) }, enabled = page < pageCount - 1,
                        colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White)) { Text("Next") }
                }
            }
        }
    }
}

private fun componentExplanations(raw: String): String {
    return raw.lines().filter { it.startsWith("•") }.joinToString("\n\n") { line ->
        val name = line.substringAfter("×").substringBefore("—").trim()
        val n = name.lowercase()
        val explanation = when {
            "arduino uno" in n -> "Main controller board: runs the sketch and provides input/output pins."
            "led" in n -> "Light output with polarity. Long leg is usually anode (+); short leg is cathode (−). Use a current-limiting resistor."
            "resistor" in n -> "Limits current or divides voltage. Check its resistance and power rating."
            "breadboard" in n -> "Solderless prototyping board. Internal strips connect groups of holes."
            "jumper" in n || "wire" in n -> "Connecting wire used to link board pins and components."
            "ultrasonic" in n -> "Distance sensor that measures the echo time of an ultrasonic pulse."
            "servo" in n -> "Position-controlled motor. Check its voltage/current needs and common ground."
            "motor" in n -> "Actuator; use a correctly rated driver and never power it directly from a GPIO pin."
            "sensor" in n -> "Detects a physical condition and sends a signal to the controller."
            "esp32" in n -> "Wi-Fi/Bluetooth microcontroller family. Pin capabilities vary by board."
            "camera" in n -> "Captures image frames for processing; check the host board's camera interface."
            "raspberry pi" in n -> "Small single-board computer that can run Linux and Python."
            "relay" in n -> "Electrically controlled switch. Use a rated driver/isolated module."
            "solar panel" in n -> "Converts light into electrical energy; match it to a suitable charge controller."
            else -> "Check this exact component model's datasheet for its function, pinout, voltage and current limits."
        }
        name + ": " + explanation
    }
}

private fun numberedPinSteps(raw: String): String {
    val lines = raw.lines().filter { it.trim().startsWith("•") }
    if (lines.isEmpty()) return "Exact pin-by-pin wiring has not been verified for the selected hardware. Check the module datasheets before connecting."
    return lines.mapIndexed { index, line -> (index + 1).toString() + ". " + line.trim().removePrefix("•").trim() }.joinToString("\n")
}

@Composable
private fun ProjectDetail(project: Project, isSaved: Boolean, onSave: (String) -> Unit) {
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(project.title, color = Color(0xFF17202A), fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("${project.category} • ${project.level}", color = Green)
        Text(project.summary, color = Muted)
        if (project.title == "Arduino LED Blink") {
            InfoPanel("What you will build", "A red LED connected to Arduino UNO pin D8 will blink: 0.5 seconds ON and 0.5 seconds OFF.")
            InfoPanel("Components and observed prices", "1 × UNO R3 compatible board with cable — ₹280\n1 × red 5 mm LED — ₹1.80\n1 × 220 Ω, ¼ W resistor — ₹2\n1 × 400-point breadboard — ₹50\n2 × jumper wires (10-piece set price) — ₹15\n\nObserved item subtotal: about ₹348.80. Shipping and final checkout prices may vary. Check seller links before buying.")
            InfoPanel("About each item", "Arduino UNO: controller board that runs the sketch.\n\nLED: light output; long leg is usually anode (+), short leg cathode (−).\n\n220 Ω resistor: limits current to protect the LED.\n\nBreadboard: holds components without soldering.\n\nJumper wires: make electrical connections.")
            InfoPanel("Pin connections — step by step", "1. UNO digital pin D8 → one end of the 220 Ω resistor.\n2. Other end of resistor → LED long leg (anode +).\n3. LED short leg (cathode −) → UNO GND.\n4. Check polarity and resistor placement before connecting USB.")
            InfoPanel("Pin-to-pin wiring", "D8 → 220 Ω resistor → LED anode (+)\nLED cathode (−) → GND\n\nNever connect the LED directly without the series resistor.")
            InfoPanel("Circuit diagram", "D8 ──[220 Ω]──|>|── GND\n                 LED\n\nThe separate SVG wiring diagram is included in the project repository.")
            InfoPanel("Arduino UNO code", "const byte LED_PIN = 8;\n\nvoid setup() {\n  pinMode(LED_PIN, OUTPUT);\n}\n\nvoid loop() {\n  digitalWrite(LED_PIN, HIGH);\n  delay(500);\n  digitalWrite(LED_PIN, LOW);\n  delay(500);\n}")
            InfoPanel("How to build", "1. Disconnect USB power.\n2. Place the LED across the breadboard centre gap.\n3. Connect D8 to one side of the 220 Ω resistor.\n4. Connect the resistor's other side to the LED long leg.\n5. Connect the LED short leg to GND.\n6. Check polarity and all rows.\n7. Connect UNO by USB.\n8. Select Arduino Uno and the correct port in Arduino IDE.\n9. Upload the code. The LED should blink continuously.")
            InfoPanel("Test and troubleshoot", "Expected: 0.5 s ON / 0.5 s OFF. If it does not light, reverse the LED if polarity is wrong, check D8 and GND, and confirm the resistor is 220 Ω (not 220 kΩ). If upload fails, check board and port selection.")
            InfoPanel("Safety", "Disconnect power before rewiring. Use the series resistor. This project uses USB power only; do not connect external mains voltage.")
            TextButton(onClick = { uriHandler.openUri("https://www.youtube.com/watch?v=eHD_6CdTHKU") }) { Text("▶ Watch verified LED Blink tutorial", color = Green) }
            TextButton(onClick = { uriHandler.openUri("https://www.google.com/search?tbm=shop&q=Arduino+UNO+LED+resistor+breadboard+India") }) { Text("₹ Check online component prices", color = Green) }
            Text("Video: verified tutorial link", color = Muted, fontSize = 11.sp)
            InfoPanel("Price checking", "Online retailer search opens current shopping results. Gemini price analysis needs a secure server endpoint; the Gemini key must not be placed inside this APK.")
        } else {
            if(project.id.isNotBlank()) Text("Project ID: " + project.id + " • " + project.buildTime + " min", color=Color.Gray,fontSize=11.sp)
            if(project.components.isNotBlank()) InfoPanel("Components and quantities",project.components)
            if(project.components.isNotBlank()) InfoPanel("About each item",componentExplanations(project.components))
            if(project.wiring.isNotBlank()) InfoPanel("Pin connections — step by step",numberedPinSteps(project.wiring))
            if(project.wiring.isNotBlank()) InfoPanel("Circuit wiring overview",project.wiring)
            if(project.title != "Arduino LED Blink") InfoPanel("Circuit diagram status", "A verified project-specific schematic is not available for this blueprint yet. Do not wire hardware from a generic block diagram; exact modules and pin numbers must be validated first.")
            if(project.steps.isNotBlank()) InfoPanel("Build steps",project.steps)
            if(project.arduinoCode!=null) InfoPanel("Arduino code",project.arduinoCode)
            if(project.pythonCode!=null) InfoPanel("Python code",project.pythonCode)
            if(project.testing.isNotBlank()) InfoPanel("Testing",project.testing)
            if(project.troubleshooting.isNotBlank()) InfoPanel("Troubleshooting",project.troubleshooting)
            if(project.safety.isNotBlank()) InfoPanel("Safety",project.safety)
            val videoLink = project.videoUrl ?: "https://www.youtube.com/results?search_query=" + Uri.encode(project.title + " project tutorial")
            TextButton(onClick={uriHandler.openUri(videoLink)}) { Text("▶ Find video tutorial on YouTube", color=Green) }
            TextButton(onClick={uriHandler.openUri("https://www.google.com/search?tbm=shop&q=" + Uri.encode(project.title + " components India"))}) { Text("₹ Check online component prices", color=Green) }
            InfoPanel("Price checking", "Online retailer search opens current shopping results. Gemini price analysis is not connected yet; it needs a deployed secure API endpoint with the Gemini key stored as a server secret.")
            if(project.guideStatus!="complete-first-guide") InfoPanel("Guide status","This is a project blueprint, not yet a fully validated build recipe. Exact pin numbers, working code, prices, circuit image and video need hardware-specific verification.")
        }
        Button(onClick = { onSave(project.title) }, colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Ink)) { Icon(Icons.Default.Bookmark, null); Spacer(Modifier.width(8.dp)); Text(if(isSaved) "Remove saved" else "Save project") }
    }
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Column(Modifier.padding(14.dp)) { Text(title, color = Green, fontWeight = FontWeight.Bold); Text(body, color = Muted, fontSize = 13.sp) } }
}

@Composable
private fun AdminScreen(raw: String, onRaw: (String) -> Unit, message: String, onMessage: (String) -> Unit, preview: List<Project>, onPreview: (List<Project>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Admin panel", color = Color(0xFF17202A), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Bulk project manager", color = Green, fontWeight = FontWeight.SemiBold)
        Text("Paste a JSON array or CSV rows. Preview validates the basic project fields before import.", color = Muted, fontSize = 13.sp)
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
        Surface(color = Panel, shape = RoundedCornerShape(12.dp)) { Text(message, color = Muted, modifier = Modifier.padding(12.dp), fontSize = 12.sp) }
        Text("Preview: ${preview.size} project(s)", color = Green, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(preview) { p -> Text("• ${p.title} — ${p.category}", color = Color(0xFF17202A), fontSize = 13.sp) }
        }
        Text("Security: publishing and deletion will be enabled only after server-side admin authentication is configured.", color = Color(0xFFFFC36B), fontSize = 12.sp)
    }
}
