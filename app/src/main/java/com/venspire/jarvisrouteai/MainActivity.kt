package com.venspire.jarvisrouteai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Cyan = Color(0xFF37D6D0)
private val Muted = Color(0xFF9BA9C4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisDashboard() }
    }
}

@Composable
fun JarvisDashboard() {
    var mainApp by remember { mutableStateOf("Uber") }
    var start by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var radius by remember { mutableFloatStateOf(5f) }
    var isOn by remember { mutableStateOf(false) }
    var activeOrders by remember { mutableIntStateOf(0) }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Night) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text("JARVIS", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("ROUTE AI", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Smart route assistance", color = Muted, fontSize = 14.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("01  MAIN ORDER APP")
                        Text("Choose the app carrying your main order", color = Muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Porter", "Rapido", "Uber").forEach { app ->
                                FilterChip(selected = mainApp == app, onClick = { mainApp = app }, label = { Text(app) })
                            }
                        }
                        OutlinedTextField(start, { start = it }, Modifier.fillMaxWidth(), label = { Text("Starting location") }, placeholder = { Text("e.g. Panvel") }, singleLine = true)
                        OutlinedTextField(destination, { destination = it }, Modifier.fillMaxWidth(), label = { Text("Destination") }, placeholder = { Text("e.g. Thane") }, singleLine = true)
                        Text("Extra-order route radius: ${radius.toInt()} km", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Slider(value = radius, onValueChange = { radius = it }, valueRange = 1f..10f)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("02  ORDER CONTROL")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Active orders", color = Muted)
                            Text("$activeOrders / 3", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Maximum 3 total orders, including the main order.", color = Muted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { if (activeOrders < 3) activeOrders++ }, enabled = activeOrders < 3,
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)) { Text("Add test order") }
                            Button(onClick = { if (activeOrders > 0) activeOrders-- }, enabled = activeOrders > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34415C))) { Text("Order complete") }
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("03  ROUTE ASSISTANT")
                        Text(if (isOn) "Assistant is ON" else "Assistant is OFF",
                            color = if (isOn) Cyan else Muted, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("This prototype does not yet monitor other apps or accept orders. Start only after your main order is accepted.",
                            color = Muted, fontSize = 12.sp)
                        Button(onClick = {
                            if (!isOn && start.isNotBlank() && destination.isNotBlank() && activeOrders > 0) isOn = true
                            else isOn = false
                        }, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOn) Color(0xFFB94C5C) else Cyan,
                                contentColor = if (isOn) Color.White else Night
                            )) { Text(if (isOn) "TURN JARVIS OFF" else "TURN JARVIS ON") }
                        if (!isOn && (start.isBlank() || destination.isBlank() || activeOrders == 0)) {
                            Text("Enter route and add your main order before switching ON.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
                Text("Phase 1 prototype • More integrations will be added after testing.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
}
