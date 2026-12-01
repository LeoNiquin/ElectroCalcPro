package com.leoniquin.electrocalcpro

import android.os.Bundle
import android.content.ContentValues
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.util.Base64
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
    var member by remember { mutableStateOf<MemberAccess?>(null) }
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
            if (member != null) {
                MainScreen(selected, { selected = it }, member!!) {
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                    member = null
                    selected = "Inicio"
                }
            } else {
                CloudLoginScreen { access ->
                    member = access
                    selected = "Inicio"
                }
            }
        }
    }
}

@Composable
internal fun BrandHeader() {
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

private fun passwordHash(password: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(password.toCharArray(), salt, 120000, 256)
    return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
}

@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("electrocalc_account", android.content.Context.MODE_PRIVATE) }
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val hasAccount = remember(refresh) { prefs.contains("username") && prefs.contains("salt") && prefs.contains("password_hash") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandHeader()
        Spacer(Modifier.height(34.dp))
        Text(if (hasAccount) "ACCESO A LA PLATAFORMA" else "CREA TU CUENTA LOCAL",
            color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(if (hasAccount) "Iniciar sesión" else "Registrar administrador",
                    color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(user, { user = it }, label = { Text("Usuario") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Contraseña (mínimo 8 caracteres)") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                if (!hasAccount) {
                    OutlinedTextField(confirmation, { confirmation = it }, label = { Text("Repetir contraseña") },
                        singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                }
                Button(onClick = {
                    message = ""
                    if (user.isBlank() || password.length < 8) {
                        message = "Escribe un usuario y una contraseña de al menos 8 caracteres."
                    } else if (hasAccount) {
                        val savedUser = prefs.getString("username", "") ?: ""
                        val salt = Base64.decode(prefs.getString("salt", ""), Base64.NO_WRAP)
                        val expected = Base64.decode(prefs.getString("password_hash", ""), Base64.NO_WRAP)
                        val actual = passwordHash(password, salt)
                        if (user.trim() == savedUser && MessageDigest.isEqual(expected, actual)) onContinue()
                        else message = "Usuario o contraseña incorrectos."
                    } else if (password != confirmation) {
                        message = "Las contraseñas no coinciden."
                    } else {
                        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                        val hash = passwordHash(password, salt)
                        prefs.edit()
                            .putString("username", user.trim())
                            .putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                            .putString("password_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
                            .apply()
                        refresh++
                        password = ""
                        confirmation = ""
                        message = "Cuenta local creada. Ya puedes iniciar sesión."
                    }
                }, modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite),
                    shape = RoundedCornerShape(14.dp)) {
                    Text(if (hasAccount) "INGRESAR" else "CREAR CUENTA", fontWeight = FontWeight.Black)
                }
                if (message.isNotBlank()) Text(message, color = MiningYellow, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("La cuenta se guarda en este dispositivo. No es una cuenta en la nube.", color = SoftGray, fontSize = 10.sp)
    }
}

@Composable
private fun MainScreen(selected: String, onSelect: (String) -> Unit, member: MemberAccess, onLogout: () -> Unit) {
    Scaffold(
        containerColor = Graphite,
        bottomBar = {
            Column {
                NavigationBar(containerColor = Panel) {
                val tabs = listOf("Inicio", "Voladuras", "Seguridad", "Informes").filter { tab ->
                    tab == "Inicio" || member.canOpen(tab.lowercase())
                }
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
                val modules = buildList {
                    if (member.canOpen("calculadora")) add("Calculadora" to Icons.Filled.Calculate)
                    if (member.canOpen("voladuras")) add("Voladuras" to Icons.Filled.Assignment)
                    if (member.canOpen("sistemas")) add("Sistemas" to Icons.Filled.Memory)
                    if (member.canOpen("inventario")) add("Inventario" to Icons.Filled.Inventory2)
                    if (member.canOpen("seguridad")) add("Seguridad" to Icons.Filled.Security)
                    if (member.canOpen("informes")) add("Informes" to Icons.Filled.Description)
                    if (member.canOpen("historial")) add("Historial" to Icons.Filled.History)
                    if (member.role == "admin") add("Administración" to Icons.Filled.AdminPanelSettings)
                }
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
            } else if (selected == "Calculadora" && member.canOpen("calculadora")) {
                ElectricCalculatorScreen()
            } else if (selected == "Administración" && member.role == "admin") {
                AdminPanelScreen(member)
            } else {
                val key = when (selected) {
                    "Voladuras" -> "voladuras"
                    "Sistemas" -> "sistemas"
                    "Inventario" -> "inventario"
                    "Seguridad" -> "seguridad"
                    "Informes" -> "informes"
                    "Historial" -> "historial"
                    else -> ""
                }
                if (member.canOpen(key)) ModulePage(selected)
                else Text("No tienes permiso para abrir este módulo.", color = MiningYellow)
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


private fun exportReportPdf(context: android.content.Context, records: List<SavedRecord>): Boolean {
    val document = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val titlePaint = Paint().apply { textSize = 20f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); color = android.graphics.Color.BLACK }
    val headerPaint = Paint().apply { textSize = 11f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); color = android.graphics.Color.DKGRAY }
    val bodyPaint = Paint().apply { textSize = 10f; color = android.graphics.Color.BLACK }
    var pageNumber = 1
    var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
    var canvas = page.canvas
    var y = 52f
    canvas.drawText("ElectroCalcPro - Informe documental", 40f, y, titlePaint)
    y += 24f
    canvas.drawText("Generado: " + SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()), 40f, y, bodyPaint)
    y += 28f
    fun newPage() {
        document.finishPage(page)
        pageNumber++
        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        canvas = page.canvas
        y = 48f
    }
    canvas.drawText("REGISTROS: " + records.size, 40f, y, headerPaint)
    y += 22f
    if (records.isEmpty()) {
        canvas.drawText("No hay registros guardados.", 40f, y, bodyPaint)
    } else {
        records.forEachIndexed { index, record ->
            if (y > 770f) newPage()
            canvas.drawText((index + 1).toString() + ". " + record.module + " - " + record.title.take(65), 40f, y, headerPaint)
            y += 16f
            val detailLines = (record.detail.ifBlank { "Sin detalle adicional." }).chunked(88)
            detailLines.forEach { line ->
                if (y > 790f) newPage()
                canvas.drawText(line, 52f, y, bodyPaint)
                y += 13f
            }
            if (y > 790f) newPage()
            canvas.drawText("Fecha: " + record.date, 52f, y, bodyPaint)
            y += 20f
        }
    }
    document.finishPage(page)
    return try {
        val fileName = "ElectroCalcPro_Informe_" + SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date()) + ".pdf"
        val output = if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ElectroCalcPro")
            }
            val uri = context.contentResolver.insert(MediaStore.Files.getContentUri("external"), values)
                ?: throw IllegalStateException("No se pudo crear el archivo PDF")
            context.contentResolver.openOutputStream(uri) ?: throw IllegalStateException("No se pudo abrir el archivo PDF")
        } else {
            java.io.FileOutputStream(java.io.File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName))
        }
        output.use { document.writeTo(it) }
        true
    } catch (_: Exception) {
        false
    } finally {
        document.close()
    }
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
    if (title == "Informes") {
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            val ok = exportReportPdf(context, records)
            Toast.makeText(context, if (ok) "Informe PDF guardado en Documentos/ElectroCalcPro" else "No se pudo generar el PDF", Toast.LENGTH_LONG).show()
        }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite)) {
            Icon(Icons.Filled.PictureAsPdf, null)
            Spacer(Modifier.width(8.dp))
            Text("EXPORTAR INFORME PDF", fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("Módulo de documentación, inventario e inspección. No controla, calcula ni activa circuitos de iniciación.", color = SoftGray, fontSize = 11.sp)
}
