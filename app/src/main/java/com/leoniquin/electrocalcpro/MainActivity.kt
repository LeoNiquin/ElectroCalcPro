package com.leoniquin.electrocalcpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Graphite = Color(0xFF15181C)
private val Panel = Color(0xFF242A30)
private val CardGray = Color(0xFF303840)
private val MiningYellow = Color(0xFFFFC329)
private val SoftGray = Color(0xFFADB5BD)
private val White = Color(0xFFF5F6F7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ElectroCalcProApp() }
    }
}

@Composable
private fun ElectroCalcProApp() {
    var signedIn by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf("Inicio") }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = MiningYellow,
        background = Graphite,
        surface = Panel,
        onPrimary = Graphite,
        onBackground = White,
        onSurface = White
    )) {
        Surface(Modifier.fillMaxSize(), color = Graphite) {
            if (signedIn) {
                MainScreen(selected, { selected = it }, { signedIn = false })
            } else {
                LoginScreen { signedIn = true }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = MiningYellow, shape = RoundedCornerShape(15.dp), modifier = Modifier.size(52.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Engineering, contentDescription = "Casco minero", tint = Graphite,
                    modifier = Modifier.size(34.dp))
                Icon(Icons.Filled.Bolt, contentDescription = "Símbolo eléctrico", tint = Graphite,
                    modifier = Modifier.size(17.dp).offset(x = 10.dp, y = 8.dp))
            }
        }
        Column {
            Text("ElectroCalcPro", color = White, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("MINING TECHNOLOGY", color = SoftGray, fontSize = 10.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandHeader()
        Spacer(Modifier.height(34.dp))
        Text("ACCESO A LA PLATAFORMA", color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Iniciar sesión", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Usuario") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it },
                    label = { Text("Contraseña") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Button(onClick = { notice = true }, modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite),
                    shape = RoundedCornerShape(14.dp)) {
                    Text("INGRESAR", fontWeight = FontWeight.Black)
                }
                if (notice) {
                    Text("Acceso de demostración: la autenticación segura se integrará en una siguiente etapa.",
                        color = MiningYellow, fontSize = 12.sp)
                    TextButton(onClick = onContinue) { Text("Entrar a la demostración") }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("REGISTRO Y CONTROL DOCUMENTAL MINERO", color = SoftGray, fontSize = 10.sp)
    }
}

@Composable
private fun MainScreen(selected: String, onSelect: (String) -> Unit, onLogout: () -> Unit) {
    Scaffold(
        containerColor = Graphite,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                val tabs = listOf("Inicio", "Voladuras", "Seguridad", "Informes")
                tabs.forEach { tab ->
                    val icon = when (tab) {
                        "Inicio" -> Icons.Filled.Home
                        "Voladuras" -> Icons.Filled.Assignment
                        "Seguridad" -> Icons.Filled.Shield
                        else -> Icons.Filled.Description
                    }
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { onSelect(tab) },
                        icon = { Icon(icon, contentDescription = tab) },
                        label = { Text(tab, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MiningYellow,
                            selectedTextColor = MiningYellow,
                            indicatorColor = CardGray,
                            unselectedIconColor = SoftGray,
                            unselectedTextColor = SoftGray
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BrandHeader()
                IconButton(onClick = onLogout) {
                    Icon(Icons.Filled.Logout, contentDescription = "Cerrar sesión", tint = MiningYellow)
                }
            }
            Spacer(Modifier.height(24.dp))
            if (selected == "Inicio") {
                Text("PANEL PRINCIPAL", color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Gestión minera", color = White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("Registro, trazabilidad y seguridad documental", color = SoftGray, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, null, tint = MiningYellow, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("SEGURIDAD PRIMERO", color = MiningYellow, fontWeight = FontWeight.Black)
                            Text("Registra inspecciones y verifica autorizaciones vigentes.", color = SoftGray, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                val modules = listOf(
                    "Voladuras" to Icons.Filled.Assignment,
                    "Sistemas" to Icons.Filled.Memory,
                    "Inventario" to Icons.Filled.Inventory2,
                    "Seguridad" to Icons.Filled.Security,
                    "Informes" to Icons.Filled.Description,
                    "Historial" to Icons.Filled.History
                )
                modules.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { (name, icon) ->
                            Card(
                                modifier = Modifier.weight(1f).height(108.dp).clickable { onSelect(name) },
                                colors = CardDefaults.cardColors(containerColor = CardGray),
                                shape = RoundedCornerShape(18.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                            ) {
                                Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                    Icon(icon, null, tint = MiningYellow, modifier = Modifier.size(27.dp))
                                    Text(name, color = White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            } else {
                ModulePage(selected)
            }
        }
    }
}

private data class SavedRecord(val title: String, val detail: String, val module: String, val date: String)

private fun decodeRecords(raw: String): List<SavedRecord> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val item = array.getJSONObject(i)
        SavedRecord(item.optString("title"), item.optString("detail"), item.optString("module"), item.optString("date"))
    }
} catch (_: Exception) { emptyList() }

private fun encodeRecords(records: List<SavedRecord>): String {
    val array = JSONArray()
    records.forEach { r ->
        array.put(JSONObject().put("title", r.title).put("detail", r.detail).put("module", r.module).put("date", r.date))
    }
    return array.toString()
}

@Composable
private fun ModulePage(title: String) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("electrocalc_records", android.content.Context.MODE_PRIVATE) }
    var records by remember { mutableStateOf(decodeRecords(prefs.getString("records", "[]") ?: "[]")) }
    var name by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    val description = when (title) {
        "Voladuras" -> "Documenta proyecto, nivel, frente y responsable. No incluye instrucciones de iniciación."
        "Sistemas" -> "Identifica equipos eléctricos o electrónicos por fabricante, modelo y número de serie."
        "Inventario" -> "Controla herramientas, equipos, cantidades, estado y mantenimiento."
        "Seguridad" -> "Registra inspecciones, permisos, observaciones y acciones correctivas."
        "Informes" -> "Consulta los registros guardados para preparar reportes documentales."
        else -> "Consulta el historial de registros almacenados en este dispositivo."
    }
    val visibleRecords = if (title == "Historial" || title == "Informes") records else records.filter { it.module == title }
    Text(title.uppercase(), color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(8.dp))
    Text(description, color = SoftGray, fontSize = 13.sp)
    if (title != "Historial" && title != "Informes") {
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("NUEVO REGISTRO", color = MiningYellow, fontWeight = FontWeight.Bold)
                OutlinedTextField(name, { name = it }, label = { Text("Nombre / identificación") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(detail, { detail = it }, label = { Text("Detalle / observación") },
                    minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (name.isNotBlank()) {
                        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                        val updated = listOf(SavedRecord(name.trim(), detail.trim(), title, date)) + records
                        records = updated
                        prefs.edit().putString("records", encodeRecords(updated)).apply()
                        name = ""
                        detail = ""
                    }
                }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite)) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("GUARDAR REGISTRO", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    Text("REGISTROS GUARDADOS (" + visibleRecords.size + ")", color = MiningYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    if (visibleRecords.isEmpty()) {
        Text("Todavía no hay registros. Los que guardes aparecerán aquí.", color = SoftGray, modifier = Modifier.padding(vertical = 14.dp))
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleRecords.forEach { record ->
                Card(colors = CardDefaults.cardColors(containerColor = CardGray), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(record.title, color = White, fontWeight = FontWeight.Bold)
                        if (record.detail.isNotBlank()) Text(record.detail, color = SoftGray, fontSize = 13.sp)
                        Text(record.module + " • " + record.date, color = MiningYellow, fontSize = 10.sp)
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("Módulo de documentación, inventario e inspección. No controla, calcula ni activa circuitos de iniciación.", color = SoftGray, fontSize = 11.sp)
}
