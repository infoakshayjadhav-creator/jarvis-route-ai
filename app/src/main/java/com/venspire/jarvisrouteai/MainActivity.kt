package com.venspire.jarvisrouteai

import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF061126)
private val Panel = Color(0xFF0D1D38)
private val Panel2 = Color(0xFF142B50)
private val Neon = Color(0xFF168BFF)
private val Blue = Color(0xFF3AA6FF)
private val Muted = Color(0xFF9CB4D4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisDashboard() }
    }
}

@Composable
fun JarvisDashboard() {
    val context = LocalContext.current
    var mainApp by remember { mutableStateOf("Uber") }
    var start by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var radius by remember { mutableFloatStateOf(5f) }
    var isOn by remember { mutableStateOf(false) }
    var activeOrders by remember { mutableIntStateOf(0) }
    val settings = remember { context.getSharedPreferences("jarvis_settings", android.content.Context.MODE_PRIVATE) }
    var fareFilterEnabled by remember { mutableStateOf(settings.getBoolean("fare_filter_enabled", true)) }
    var minimumFareText by remember { mutableStateOf(settings.getInt("minimum_fare", 100).toString()) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Neon, secondary = Blue, background = Bg, surface = Panel,
        onPrimary = Bg, onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("J A R V I S", color = Neon, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                        Text("ROUTE AI", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("INTELLIGENT RIDE ASSISTANT", color = Muted, fontSize = 9.sp, letterSpacing = 1.8.sp)
                    }
                    Box(
                        Modifier.size(58.dp).clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0xFF1B5CA8), Color(0xFF10284B), Bg))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("J", color = Neon, fontSize = 30.sp, fontWeight = FontWeight.Light)
                    }
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(if (isOn) Color(0xFF102F59) else Color(0xFF182338))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(if (isOn) Neon else Muted))
                        Text(if (isOn) "SYSTEM ACTIVE" else "SYSTEM STANDBY", color = if (isOn) Neon else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    }
                    Text("PHASE 01", color = Muted, fontSize = 10.sp)
                }

                PanelCard {
                    SectionHeading("00", "PHASE 02 • NOTIFICATION ACCESS", "Allow JARVIS to hear supported ride-app notifications")
                    Text("This step only reads notifications and speaks their details. It does not accept orders automatically.", color = Muted, fontSize = 11.sp)
                    Button(
                        onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)
                    ) {
                        Text("OPEN NOTIFICATION ACCESS", fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                    }
                }

                PanelCard {
                    SectionHeading("01", "MAIN ORDER APP", "Select the app for your primary ride")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Porter", "Rapido", "Uber").forEach { app ->
                            val selected = mainApp == app
                            Surface(
                                onClick = { mainApp = app },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(11.dp),
                                color = if (selected) Color(0xFF123E75) else Panel2,
                                border = BorderStroke(1.dp, if (selected) Neon else Color(0xFF293951))
                            ) {
                                Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(if (app == "Porter") "P" else if (app == "Rapido") "R" else "U", color = if (selected) Neon else Muted, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(app, color = if (selected) Color.White else Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = start, onValueChange = { start = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("STARTING POINT") }, placeholder = { Text("e.g. Panvel") },
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        colors = fieldColors()
                    )
                    OutlinedTextField(
                        value = destination, onValueChange = { destination = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text("DESTINATION") }, placeholder = { Text("e.g. Thane") },
                        singleLine = true, shape = RoundedCornerShape(12.dp),
                        colors = fieldColors()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("EXTRA ORDER RADIUS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("${radius.toInt()} KM", color = Neon, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(value = radius, onValueChange = { radius = it }, valueRange = 1f..10f, colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon, inactiveTrackColor = Color(0xFF304F78)))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("1 KM", color = Muted, fontSize = 10.sp)
                        Text("10 KM", color = Muted, fontSize = 10.sp)
                    }
                }

                PanelCard {
                    SectionHeading("01A", "MINIMUM ORDER AMOUNT", "Ignore low-fare offers when a fare is clearly shown")
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("AMOUNT FILTER", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(if (fareFilterEnabled) "Below minimum: stay silent" else "Amount filter is disabled", color = Muted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = fareFilterEnabled,
                            onCheckedChange = {
                                fareFilterEnabled = it
                                settings.edit().putBoolean("fare_filter_enabled", it).apply()
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Bg, checkedTrackColor = Neon)
                        )
                    }
                    OutlinedTextField(
                        value = minimumFareText,
                        onValueChange = { value ->
                            val digits = value.filter { it.isDigit() }.take(5)
                            minimumFareText = digits
                            digits.toIntOrNull()?.let { amount ->
                                if (amount > 0) settings.edit().putInt("minimum_fare", amount).apply()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("MINIMUM FARE (₹)") },
                        placeholder = { Text("100") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors()
                    )
                    Text("Default ₹100. Only clearly detected order-fare amounts below this limit are ignored. If fare is not readable, JARVIS will not assume it is low.", color = Muted, fontSize = 10.sp)
                }

                PanelCard {
                    SectionHeading("02", "ORDER MANAGER", "Keep your active rides under control")
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ACTIVE ORDERS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("Maximum 3 including main order", color = Muted, fontSize = 11.sp)
                        }
                        Text("$activeOrders / 3", color = Neon, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        repeat(3) { index ->
                            Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(if (index < activeOrders) Neon else Color(0xFF29466B)))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { if (activeOrders < 3) activeOrders++ }, enabled = activeOrders < 3, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Neon)) {
                            Text("＋  ADD TEST", color = Neon, fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { if (activeOrders > 0) activeOrders-- }, enabled = activeOrders > 0, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(0xFF52647D))) {
                            Text("ORDER DONE", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                PanelCard {
                    SectionHeading("03", "JARVIS CONTROL", "Start assistance after accepting your main order")
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isOn) "JARVIS IS ONLINE" else "JARVIS IS OFFLINE", color = if (isOn) Neon else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(if (isOn) "Ready state enabled" else "Waiting for your command", color = Muted, fontSize = 11.sp)
                        }
                        Box(Modifier.size(42.dp).clip(CircleShape).background(if (isOn) Color(0xFF123E75) else Panel2), contentAlignment = Alignment.Center) {
                            Text(if (isOn) "ON" else "OFF", color = if (isOn) Neon else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            if (isOn) isOn = false
                            else if (start.isNotBlank() && destination.isNotBlank() && activeOrders > 0) isOn = true
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isOn) Color(0xFF9E3549) else Neon, contentColor = if (isOn) Color.White else Bg)
                    ) {
                        Text(if (isOn) "TURN JARVIS OFF" else "ACTIVATE JARVIS", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                    }
                    if (!isOn && (start.isBlank() || destination.isBlank() || activeOrders == 0)) {
                        Text("Enter your route and add the main order to activate.", color = Muted, fontSize = 10.sp)
                    }
                    Text("Prototype only: other-app order detection and automatic acceptance are not active yet.", color = Muted, fontSize = 10.sp)
                }

                Text("JARVIS ROUTE AI  •  BUILT FOR THE ROAD", color = Color(0xFF53647B), fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = BorderStroke(1.dp, Color(0xFF29466B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp), content = content)
    }
}

@Composable
private fun SectionHeading(number: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(number, color = Neon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Neon,
    unfocusedBorderColor = Color(0xFF34465F),
    focusedLabelColor = Neon,
    unfocusedLabelColor = Muted,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Neon
)
