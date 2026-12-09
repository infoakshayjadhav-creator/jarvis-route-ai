package com.venspire.jarvisrouteai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Bg = Color(0xFF020B1C)
private val Panel = Color(0xFF071A38)
private val PanelEdge = Color(0xFF14549B)
private val Royal = Color(0xFF075BE8)
private val Electric = Color(0xFF08A9FF)
private val Pale = Color(0xFFB8DFFF)
private val Muted = Color(0xFF9AB7D8)
private val White = Color(0xFFF5F9FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisDashboard() }
    }
}

@Composable
fun JarvisDashboard() {
    val context = LocalContext.current
    val settings = remember { context.getSharedPreferences("jarvis_settings", android.content.Context.MODE_PRIVATE) }
    var mainApp by remember { mutableStateOf(settings.getString("main_app", "Rapido") ?: "Rapido") }
    var start by remember { mutableStateOf(settings.getString("route_start", "Panvel") ?: "Panvel") }
    var destination by remember { mutableStateOf(settings.getString("route_destination", "Thane") ?: "Thane") }
    var pickupRadius by remember { mutableFloatStateOf(settings.getFloat("pickup_radius", 5f)) }
    var dropRadius by remember { mutableFloatStateOf(settings.getFloat("drop_radius", 5f)) }
    var isOn by remember { mutableStateOf(settings.getBoolean("jarvis_enabled", false)) }
    var activeOrders by remember { mutableIntStateOf(settings.getInt("active_orders", 1)) }
    var fareFilterEnabled by remember { mutableStateOf(settings.getBoolean("fare_filter_enabled", true)) }
    var offerVoiceEnabled by remember { mutableStateOf(settings.getBoolean("offer_voice_enabled", true)) }
    var minimumFareText by remember { mutableStateOf(settings.getInt("minimum_fare", 100).toString()) }
    var detectedApp by remember { mutableStateOf(settings.getString("detected_offer_app", "") ?: "") }
    var detectedPickup by remember { mutableStateOf(settings.getString("detected_offer_pickup", "") ?: "") }
    var detectedDrop by remember { mutableStateOf(settings.getString("detected_offer_drop", "") ?: "") }
    var detectedFare by remember { mutableStateOf(settings.getString("detected_offer_fare", "") ?: "") }
    fun refreshDetectedOffer() {
        detectedApp = settings.getString("detected_offer_app", "") ?: ""
        detectedPickup = settings.getString("detected_offer_pickup", "") ?: ""
        detectedDrop = settings.getString("detected_offer_drop", "") ?: ""
        detectedFare = settings.getString("detected_offer_fare", "") ?: ""
    }


    LaunchedEffect(mainApp, start, destination, pickupRadius, dropRadius, isOn, activeOrders, fareFilterEnabled, offerVoiceEnabled, minimumFareText) {
        settings.edit()
            .putString("main_app", mainApp)
            .putString("route_start", start)
            .putString("route_destination", destination)
            .putFloat("pickup_radius", pickupRadius)
            .putFloat("drop_radius", dropRadius)
            .putBoolean("jarvis_enabled", isOn)
            .putInt("active_orders", activeOrders)
            .putBoolean("fare_filter_enabled", fareFilterEnabled)
            .putBoolean("offer_voice_enabled", offerVoiceEnabled)
            .putInt("minimum_fare", minimumFareText.toIntOrNull() ?: 100)
            .apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Electric, secondary = Royal, background = Bg, surface = Panel, onPrimary = White, onBackground = White, onSurface = White)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF061B42), Bg, Color(0xFF010611))))) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                // Header / brand
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(70.dp), contentAlignment = Alignment.Center) {
                        Text("➤", color = Electric, fontSize = 58.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("JARVIS ROUTE", color = White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                        Text("SMART RIDE ASSISTANT", color = Pale, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Row(
                        Modifier.clip(RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF087B32), Color(0xFF075D39))))
                            .borderGlow(Color(0xFF12D85B)).padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF53FF75)))
                        Text(if (isOn) "ACTIVE" else "STANDBY", color = White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Route display
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF0B2C5C), Color(0xFF06152F))))
                        .borderGlow(Color(0xFF174D91)).padding(horizontal = 16.dp, vertical = 17.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        RouteField("●", start, { start = it }, Modifier.weight(1f))
                        Text("➜", color = Electric, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        RouteField("⚑", destination, { destination = it }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Electric))))
                        Text("ROUTE MONITORING", color = Pale, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Electric, Color.Transparent))))
                    }
                }

                // Independent pickup and drop route corridor controls
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(Panel)
                        .borderGlow(Color(0xFF1B579B)).padding(horizontal = 17.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("◎", color = Electric, fontSize = 24.sp)
                            Spacer(Modifier.width(10.dp))
                            Text("Pickup Range", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${pickupRadius.toInt()} km", color = White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Slider(value = pickupRadius, onValueChange = { pickupRadius = it }, valueRange = 0f..10f, steps = 9, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = Electric, inactiveTrackColor = Color(0xFF244A7C)))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("0 km", color = Muted, fontSize = 10.sp)
                            Text("10 km", color = Muted, fontSize = 10.sp)
                        }
                    }
                    HorizontalDivider(color = PanelEdge.copy(alpha = 0.6f))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("⚑", color = Electric, fontSize = 23.sp)
                            Spacer(Modifier.width(10.dp))
                            Text("Drop Range", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${dropRadius.toInt()} km", color = White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Slider(value = dropRadius, onValueChange = { dropRadius = it }, valueRange = 0f..10f, steps = 9, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = Electric, inactiveTrackColor = Color(0xFF244A7C)))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("0 km", color = Muted, fontSize = 10.sp)
                            Text("10 km", color = Muted, fontSize = 10.sp)
                        }
                    }
                }

                // Fare + active orders
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("₹", "MINIMUM FARE", "₹${minimumFareText.ifBlank { "100" }}", Modifier.weight(1f), Color(0xFF06A9FF))
                    StatCard("▤", "ACTIVE ORDERS", "%02d".format(activeOrders), Modifier.weight(1f), Color(0xFF168BFF))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { activeOrders++ }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, PanelEdge), contentPadding = PaddingValues(5.dp)) { Text("+ ADD ORDER", color = Pale, fontSize = 10.sp) }
                    OutlinedButton(onClick = { if (activeOrders > 0) activeOrders-- }, enabled = activeOrders > 0, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, PanelEdge), contentPadding = PaddingValues(5.dp)) { Text("ORDER DONE", color = Pale, fontSize = 10.sp) }
                }

                // Main glowing action
                Button(
                    onClick = {
                        if (isOn) isOn = false
                        else if (start.isNotBlank() && destination.isNotBlank() && activeOrders > 0) isOn = true
                    },
                    modifier = Modifier.fillMaxWidth().height(82.dp).shadow(15.dp, RoundedCornerShape(48.dp), ambientColor = Electric, spotColor = Royal),
                    shape = RoundedCornerShape(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = White),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(48.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF05B7FF), Color(0xFF0755E8), Color(0xFF063EBA)))), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(if (isOn) "◉  JARVIS OFF" else "◉  JARVIS ON", color = White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text(if (isOn) "Route Assistance Paused" else "Route Assistance Enabled", color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (!isOn && (start.isBlank() || destination.isBlank() || activeOrders == 0)) {
                    Text("Enter route and add your main order to switch JARVIS ON.", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }

                // Platform selector
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    PlatformButton("P", "PORTER", mainApp == "Porter", Color(0xFF168BFF)) { mainApp = "Porter" }
                    PlatformButton("♟", "RAPIDO", mainApp == "Rapido", Color(0xFFFFD21C)) { mainApp = "Rapido" }
                    PlatformButton("U", "UBER", mainApp == "Uber", Color(0xFFE8F1FF)) { mainApp = "Uber" }
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Box(Modifier.width(55.dp).height(1.dp).background(PanelEdge))
                    Text("  Drive Smart • Earn Better  ", color = Pale, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.width(55.dp).height(1.dp).background(PanelEdge))
                }


                // Latest offer detected from a supported ride-app screen
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel)
                        .borderGlow(Color(0xFF1B579B)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("OFFER DETECTION TEST", color = Pale, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    if (detectedApp.isNotBlank()) {
                        Text("App: $detectedApp", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Pickup: $detectedPickup", color = White, fontSize = 12.sp)
                        Text("Drop: $detectedDrop", color = White, fontSize = 12.sp)
                        Text("Fare: $detectedFare", color = Electric, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    } else {
                        Text("Abhi koi complete offer identify nahi hua.", color = Muted, fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { refreshDetectedOffer() }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, PanelEdge)) {
                        Text("REFRESH DETECTED OFFER", color = Pale, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Test mode: JARVIS offer details pehchanne ki koshish karega. Abhi automatic accept nahi karega.", color = Muted, fontSize = 10.sp)
                }

                // Compact settings retained from previous build
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF06152D)).borderGlow(Color(0xFF163C69)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("QUICK SETTINGS", color = Pale, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Accepted order voice confirmation", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Sirf order confirm hone par Hindi voice message", color = Muted, fontSize = 10.sp)
                        }
                        Switch(checked = offerVoiceEnabled, onCheckedChange = {
                            offerVoiceEnabled = it
                            settings.edit().putBoolean("offer_voice_enabled", it).apply()
                        }, colors = SwitchDefaults.colors(checkedThumbColor = Bg, checkedTrackColor = Electric))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Minimum fare filter", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Below this amount, stay silent", color = Muted, fontSize = 10.sp)
                        }
                        Switch(checked = fareFilterEnabled, onCheckedChange = {
                            fareFilterEnabled = it
                            settings.edit().putBoolean("fare_filter_enabled", it).apply()
                        }, colors = SwitchDefaults.colors(checkedThumbColor = Bg, checkedTrackColor = Electric))
                    }
                    OutlinedTextField(
                        value = minimumFareText,
                        onValueChange = { v ->
                            val digits = v.filter { it.isDigit() }.take(5)
                            minimumFareText = digits
                            digits.toIntOrNull()?.let { if (it > 0) settings.edit().putInt("minimum_fare", it).apply() }
                        },
                        modifier = Modifier.fillMaxWidth(), label = { Text("MINIMUM FARE (₹)") }, singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Electric, unfocusedBorderColor = PanelEdge, focusedLabelColor = Electric, unfocusedLabelColor = Muted, focusedTextColor = White, unfocusedTextColor = White, cursorColor = Electric)
                    )
                    OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, PanelEdge)) {
                        Text("OPEN ACCESSIBILITY SETTINGS", color = Pale, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("General phone notifications are never read. Automatic order acceptance and route matching are still under development.", color = Muted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun Modifier.borderGlow(color: Color): Modifier = this.then(Modifier)

@Composable
private fun RouteField(icon: String, value: String, onValue: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text(icon, color = Electric, fontSize = 25.sp)
        Spacer(Modifier.width(8.dp))
        BasicTextField(value = value, onValueChange = onValue, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center), modifier = Modifier.widthIn(min = 55.dp, max = 115.dp))
    }
}

@Composable
private fun StatCard(icon: String, label: String, value: String, modifier: Modifier, accent: Color) {
    Column(modifier.height(118.dp).clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Color(0xFF0C2B57), Color(0xFF06152F))))
        .borderGlow(accent.copy(alpha = 0.75f)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text(icon, color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(7.dp))
            Text(label, color = Pale, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        }
        Text(value, color = White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun PlatformButton(symbol: String, label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFF06152D)).then(Modifier), contentAlignment = Alignment.Center) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(Color.Transparent).then(Modifier), contentAlignment = Alignment.Center) {
                Text(symbol, color = accent, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Text(label, color = if (selected) White else Muted, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}
