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

@Composable
private fun ModulePage(title: String) {
    val description = when (title) {
        "Voladuras" -> "Registro documental por proyecto, nivel, frente, fecha y responsable."
        "Sistemas" -> "Identificación y trazabilidad de sistemas eléctricos y electrónicos."
        "Inventario" -> "Control de equipos, números de serie, calibraciones y mantenimiento."
        "Seguridad" -> "Inspecciones, permisos, observaciones y evidencias."
        "Informes" -> "Preparación de reportes documentales e historial exportable."
        else -> "Consulta de registros y cambios documentados."
    }
    Text(title.uppercase(), color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Spacer(Modifier.height(10.dp))
    Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Filled.Construction, null, tint = MiningYellow, modifier = Modifier.size(34.dp))
            Text(description, color = SoftGray, fontSize = 14.sp)
            HorizontalDivider(color = CardGray)
            Text("Siguiente etapa: formularios, base de datos local y reportes PDF.",
                color = MiningYellow, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Módulo destinado a documentación, inventario e inspección. No controla ni calcula circuitos de iniciación.",
        color = SoftGray, fontSize = 11.sp)
}
