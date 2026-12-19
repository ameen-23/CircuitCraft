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
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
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
   Project(o.optString("title"),o.optString("category"),o.optString("level"),o.optString("summary"),o.optString("id"),o.optString("guideStatus"),o.optInt("buildTimeMinutes"),componentText,wt,listText("steps"),listText("testing"),listText("troubleshooting"),listText("safety"),o.optString("arduinoCode").takeIf{it.isNotBlank() && !it.startsWith("Project-specific") && !it.startsWith("Add project")},o.optString("pythonCode").takeIf{it.isNotBlank() && !it.startsWith("Project-specific") && !it.startsWith("Add project")},media?.optString("youtubeEmbedUrl")?.takeIf{media.optString("videoStatus")=="verified-video" && !it.isNullOrBlank() && it!="null"},media?.optString("videoStatus")?:"")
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
                    Image(painter = painterResource(id = R.drawable.ic_circuitcraft_logo), contentDescription = "CircuitCraft logo", modifier = Modifier.size(52.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("CircuitCraft", color = Color(0xFF17202A), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("Powered by Ameen", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("primeapk.primeapkstore.workers.dev", color = Muted, fontSize = 10.sp)
                    }
                    Surface(color = Green.copy(alpha=.14f), shape = RoundedCornerShape(14.dp)) { Text("PROJECT LAB", color = Green, modifier = Modifier.padding(10.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp) }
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
                        Spacer(Modifier.height(10.dp))
                        Surface(color = Color(0xFF10243A), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("AI PROJECT LAB", color = Color(0xFF74F0C0), fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    Text("Design • Build • Code • Learn", color = Color.White, fontSize = 12.sp)
                                    Text("100+ hands-on electronics ideas", color = Color(0xFFB8C9D8), fontSize = 11.sp)
                                }
                                ProjectArtwork("CircuitCraft AI", "AI Robotics", Modifier.size(112.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("START EXPLORING", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        ProjectList(projects) { selected = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectArtwork(title: String, category: String, modifier: Modifier = Modifier) {
    val seed = (title + category).hashCode()
    val palette = listOf(Color(0xFF14324A), Color(0xFF176B59), Color(0xFF263A70), Color(0xFF5A3C79), Color(0xFF275B72))
    val base = palette[kotlin.math.abs(seed % palette.size)]
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawRoundRect(brush = Brush.linearGradient(listOf(base, Color(0xFF101B32))), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
        val cx = w * (0.48f + ((seed ushr 3) % 12) / 100f); val cy = h * 0.5f
        val radius = kotlin.math.min(w, h) * 0.19f
        drawCircle(Color(0xFF6EF0C0).copy(alpha = .16f), radius * 1.55f, androidx.compose.ui.geometry.Offset(cx, cy))
        drawRoundRect(Color(0xFFB7FFE5), topLeft = androidx.compose.ui.geometry.Offset(cx-radius, cy-radius*.65f), size = androidx.compose.ui.geometry.Size(radius*2, radius*1.3f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f,7f), style = Stroke(width = 2.2f))
        for (i in 0..4) {
            val angle = (i * 1.2566f) + ((seed and 15) * .04f)
            val x = cx + kotlin.math.cos(angle) * radius * 1.85f; val y = cy + kotlin.math.sin(angle) * radius * 1.45f
            drawLine(Color(0xFF6EF0C0).copy(alpha=.85f), androidx.compose.ui.geometry.Offset(cx,cy), androidx.compose.ui.geometry.Offset(x,y), strokeWidth = 2f)
            drawCircle(Color(0xFFFFD166), radius*.13f, androidx.compose.ui.geometry.Offset(x,y))
        }
        drawCircle(Color.White, radius*.18f, androidx.compose.ui.geometry.Offset(cx,cy))
        drawCircle(Color(0xFF6EF0C0), radius*.1f, androidx.compose.ui.geometry.Offset(cx,cy))
        for (i in 0..2) { val yy = h * (.16f + i*.12f); drawLine(Color.White.copy(alpha=.18f), androidx.compose.ui.geometry.Offset(w*.08f, yy), androidx.compose.ui.geometry.Offset(w*.25f, yy), strokeWidth=1.4f) }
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
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProjectArtwork(project.title, project.category, Modifier.width(92.dp).height(68.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(project.title, color = Color(0xFF17202A), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text(project.category + " • " + project.level, color = Green, fontSize = 11.sp)
                    Text(project.summary, color = Muted, fontSize = 12.sp, maxLines = 2)
                    }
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

private fun componentKnowledge(raw: String): List<Pair<String, String>> {
    return raw.lines().filter { it.trim().startsWith("•") }.map { line ->
        val name = line.substringAfter("×").substringBefore("—").trim()
        val n = name.lowercase()
        val details = when {
            "ultrasonic" in n || "hc-sr04" in n ->
                "What it does: sends an ultrasonic pulse and measures the echo time to estimate distance.\nWhy we use it: obstacle detection, parking sensors and distance measurement.\nPins: VCC = supply (many HC-SR04 boards use 5 V); GND = ground; TRIG = trigger input from a digital output; ECHO = pulse output to a digital input. Check 3.3 V board compatibility because ECHO may be 5 V."
            "dht11" in n || "dht22" in n ->
                "What it does: measures air temperature and relative humidity.\nWhy we use it: weather stations and room monitoring.\nPins: VCC = rated supply; DATA = one digital data pin; NC = leave unconnected if present; GND = ground. Some bare sensors need a pull-up resistor; module boards may already include one."
            "servo" in n ->
                "What it does: moves its shaft to a commanded angle.\nWhy we use it: robot steering, arms, gates and pointer mechanisms.\nPins/wires: signal (often yellow/orange/white) goes to a PWM-capable control pin; red = rated positive supply; brown/black = GND. Use a separate suitable supply for larger servos and join grounds."
            "ldr" in n || "photoresistor" in n ->
                "What it does: resistance changes with light level.\nWhy we use it: automatic night lamps and light meters.\nPins: a bare LDR has two non-polarized leads and is normally paired with a fixed resistor as a voltage divider; the divider midpoint goes to an analog input such as A0. No +/− polarity on the bare LDR."
            "push button" in n || "button" in n || "switch" in n ->
                "What it does: provides a user-operated open/closed contact.\nWhy we use it: start/stop, mode selection and manual input.\nPins: usually two electrical sides; connect one side to GND and the other to a digital input configured with INPUT_PULLUP, or use an external pull-up/down resistor. Check the button's leg pairs."
            "rgb led" in n ->
                "What it does: combines red, green and blue LED dies to make colours.\nWhy we use it: status indicators and colour effects.\nPins: common cathode connects to GND; common anode connects to supply; R, G and B each need their own current-limiting resistor and a PWM-capable control pin. Confirm common-anode/cathode type."
            "led" in n ->
                "What it does: emits light when forward biased.\nWhy we use it: status, alerts and visual output.\nPins: long leg is usually anode (+) and short leg cathode (−); connect through a series current-limiting resistor. Check polarity and LED rating."
            "resistor" in n ->
                "What it does: limits current or forms a voltage divider/pull-up.\nWhy we use it: protects LEDs and stabilizes input signals.\nPins: two leads, no polarity; connect in series for LED current limiting or in the correct divider/pull-up position. Read the resistance and power rating."
            "potentiometer" in n ->
                "What it does: adjustable three-terminal resistor/voltage divider.\nWhy we use it: manual brightness, threshold or speed settings.\nPins: two outer legs go to the reference supply and GND; centre wiper goes to an analog input. Swap outer legs to reverse adjustment direction."
            "buzzer" in n ->
                "What it does: creates an audible tone or beep.\nWhy we use it: alarms and user feedback.\nPins: module +/VCC and GND; signal/S may connect to a digital output. A bare magnetic buzzer may need a transistor driver; check active/passive type and voltage."
            "dc motor" in n || "motor" in n ->
                "What it does: converts electrical energy into rotation.\nWhy we use it: wheels, fans and moving mechanisms.\nPins: motor terminals connect to a correctly rated motor-driver output, not directly to a microcontroller pin. Driver inputs connect to control pins; motor supply and logic supply follow the driver datasheet."
            "ir sensor" in n || "infrared" in n ->
                "What it does: detects reflected infrared light or an IR beam, depending on module.\nWhy we use it: line following, proximity and object detection.\nPins: VCC = rated supply; GND = ground; OUT/DO = digital signal; AO (if fitted) = analog signal. Potentiometer may adjust sensitivity."
            "relay" in n ->
                "What it does: an electrically controlled switch.\nWhy we use it: switching a separate load with isolation when using a correctly rated module.\nPins: module VCC/GND and IN control; contact terminals COM, NO and NC. Never connect mains wiring on a breadboard; use rated enclosed equipment and qualified supervision."
            "esp32" in n ->
                "What it does: microcontroller with Wi-Fi/Bluetooth on many variants.\nWhy we use it: wireless sensors and IoT projects.\nPins: 3V3 = 3.3 V rail; GND = ground; GPIO pins = digital/ADC/PWM functions vary by board. Most ESP32 GPIOs are not 5 V tolerant; check the exact board pinout."
            "arduino uno" in n || "uno r3" in n ->
                "What it does: runs the program and reads sensors/controls outputs.\nWhy we use it: beginner-friendly controller for electronics projects.\nPins: 5V/3.3V = regulated rails; GND = common ground; D0–D13 = digital I/O; A0–A5 = analog inputs; VIN/barrel jack = board input power within its rating. Avoid shorting power pins."
            "raspberry pi" in n ->
                "What it does: small Linux computer that can run Python and network services.\nWhy we use it: camera vision, AI and higher-level processing.\nPins: 5V and 3V3 power rails; GND; GPIO pins use 3.3 V logic and are not 5 V tolerant. Exact physical pin numbers depend on model."
            "camera" in n ->
                "What it does: captures still images or video frames.\nWhy we use it: computer vision, object detection and monitoring.\nPins/connector: use the board-specific CSI ribbon or USB interface; do not assume generic GPIO wiring. Check connector orientation, voltage and supported camera model."
            "breadboard" in n ->
                "What it does: holds components and makes temporary connections without soldering.\nWhy we use it: quickly test and change circuits.\nConnections: centre terminal strips connect groups of five holes; side power rails run lengthwise and may be split. It has no electronic signal pins; verify rail continuity."
            "jumper" in n || "wire" in n ->
                "What it does: connects circuit nodes.\nWhy we use it: carries power, ground and signals between modules.\nPins: male/female ends must match the header; wire colour is only a convention, not proof of signal. Check continuity and avoid loose shorts."
            else ->
                "What it does: component function depends on the exact model.\nWhy we use it: selected for the role named in this project; confirm that the module actually supports that function.\nPins: identify VCC, GND, signal/input/output from the exact manufacturer's pinout or datasheet before connecting. Do not guess pin numbers or voltage."
        }
        name to details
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
        ProjectArtwork(project.title, project.category, Modifier.fillMaxWidth().height(128.dp))
        Text(project.title, color = Color(0xFF17202A), fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("${project.category} • ${project.level}", color = Green)
        Text(project.summary, color = Muted)
        if (project.title == "Arduino LED Blink") {
            InfoPanel("What you will build", "A red LED connected to Arduino UNO pin D8 will blink: 0.5 seconds ON and 0.5 seconds OFF.")
            InfoPanel("Components and observed prices", "1 × UNO R3 compatible board with cable — ₹280\n1 × red 5 mm LED — ₹1.80\n1 × 220 Ω, ¼ W resistor — ₹2\n1 × 400-point breadboard — ₹50\n2 × jumper wires (10-piece set price) — ₹15\n\nObserved item subtotal: about ₹348.80. Shipping and final checkout prices may vary. Check seller links before buying.")
            Text("ABOUT EACH COMPONENT", color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            componentKnowledge(project.components).forEach { item -> InfoPanel("About: " + item.first, item.second) }
            InfoPanel("Pin connections — step by step", "1. UNO digital pin D8 → one end of the 220 Ω resistor.\n2. Other end of resistor → LED long leg (anode +).\n3. LED short leg (cathode −) → UNO GND.\n4. Check polarity and resistor placement before connecting USB.")
            InfoPanel("Pin-to-pin wiring", "D8 → 220 Ω resistor → LED anode (+)\nLED cathode (−) → GND\n\nNever connect the LED directly without the series resistor.")
            Text("CIRCUIT DIAGRAM", color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Image(painter = painterResource(id = R.drawable.led_circuit_diagram), contentDescription = "LED Blink circuit diagram", modifier = Modifier.fillMaxWidth().height(150.dp))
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
            if(project.components.isNotBlank()) {
                Text("ABOUT EACH COMPONENT", color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                componentKnowledge(project.components).forEach { item -> InfoPanel("About: " + item.first, item.second) }
            }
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
