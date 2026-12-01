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
    // Modo de prueba sin autenticación: acceso local directo.
    var member by remember { mutableStateOf<MemberAccess?>(
        MemberAccess(
            uid = "local-demo",
            displayName = "Usuario de prueba",
            email = "prueba@electrocalcpro.local",
            role = "worker",
            active = true
        )
    ) }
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
                    // En esta versión de prueba no hay sesión que cerrar.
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
            Text("CREADO POR LEO NIQUIN", color = MiningYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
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
                    true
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
                    add("Calculadora" to Icons.Filled.Calculate)
                    add("Voladuras" to Icons.Filled.Assignment)
                    add("Sistemas" to Icons.Filled.Memory)
                    add("Inventario" to Icons.Filled.Inventory2)
                    add("Seguridad" to Icons.Filled.Security)
                    add("Informes" to Icons.Filled.Description)
                    add("Historial" to Icons.Filled.History)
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
            } else if (selected == "Calculadora") {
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
private fun MeasureReadout(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = CardGray), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = SoftGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value.ifBlank { "—" }, color = MiningYellow, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun ModulePage(title: String) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("electrocalc_records", android.content.Context.MODE_PRIVATE) }
    var records by remember { mutableStateOf(decodeRecords(prefs.getString("records", "[]") ?: "[]")) }
    var name by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var expandedInfo by remember(title) { mutableStateOf(-1) }
    var approvedDesign by remember(title) { mutableStateOf("") }
    var designReference by remember(title) { mutableStateOf("") }
    var authorizedReviewer by remember(title) { mutableStateOf("") }
    var arranqueRecord by remember(title) { mutableStateOf("") }
    var rompeBocaRecord by remember(title) { mutableStateOf("") }
    var ayudasRecord by remember(title) { mutableStateOf("") }
    var cuadradoresRecord by remember(title) { mutableStateOf("") }
    var techoRecord by remember(title) { mutableStateOf("") }
    var pisoRecord by remember(title) { mutableStateOf("") }

    val info: List<Triple<String, String, String>> = when (title) {
        "Voladuras" -> listOf(
            Triple("Documentación y alcance", "Módulo de consulta y trazabilidad documental. La planificación y ejecución corresponden exclusivamente a personal autorizado y al diseño técnico aprobado.", "Mantén disponibles evaluación de riesgos, autorizaciones, plano aprobado, identificación del responsable, fichas técnicas y registros de inspección."),
            Triple("Evaluación del terreno y clasificación de la labor", "Registra las condiciones observadas del macizo rocoso y el tipo de labor: roca dura, material suelto, desquinche o cuadradores. Estas categorías sirven para describir el terreno, no para determinar medidas de mecha ni parámetros de disparo.", "Describe fracturamiento, humedad, estabilidad, presencia de agua, cambios geológicos y observaciones del frente. La evaluación técnica y cualquier decisión de diseño deben quedar a cargo del profesional autorizado."),
            Triple("Terminología: arranque, ayudas y cuadradores", "Arranque, ayudas y cuadradores son términos usados para identificar zonas o grupos de taladros dentro de un esquema de trabajo. Su significado y ubicación dependen del diseño aprobado y de las condiciones reales de la labor.", "La aplicación puede ayudar a registrar la identificación y observaciones de cada zona, pero no entrega distribución, cantidades, longitudes, retardos ni secuencias de iniciación."),
            Triple("Sistemas de iniciación: visión general", "Existen sistemas de iniciación eléctricos y no eléctricos. Se diferencian por su principio general de funcionamiento y por los controles técnicos y de seguridad que exige cada sistema.", "Consulta únicamente documentación oficial del fabricante y procedimientos aprobados. Esta guía no incluye esquemas de conexión, circuitos, selección de detonadores, cálculos eléctricos ni instrucciones de activación."),
            Triple("Control de seguridad y autorizaciones", "Antes de cualquier actividad, la organización debe verificar evaluación de riesgos vigente, personal autorizado, área controlada y coordinación con seguridad.", "Si falta autorización o existe una condición insegura, detén la actividad y comunícalo al responsable. No improvises cambios al diseño aprobado."),
            Triple("Señalización y área restringida", "La delimitación, señalización, control de acceso y comunicación de emergencias deben estar definidos por el plan aprobado y la normativa aplicable.", "No ingreses a un área restringida ni retires barreras por cuenta propia. Sigue las indicaciones del responsable autorizado."),
            Triple("Anomalías y posible tiro fallado", "Toda anomalía, falta de confirmación o sospecha de tiro fallado debe tratarse como una condición de alto riesgo.", "No te acerques, manipules, desconectes ni intentes volver a iniciar. Aléjate, impide el acceso, comunica de inmediato al supervisor autorizado y aplica el procedimiento oficial del sitio. La inspección y liberación del área corresponden únicamente a personal competente."),
            Triple("Inspección posterior e incidentes", "La revisión posterior, declaración de área segura y autorización de reingreso deben realizarse conforme al procedimiento formal y por personal autorizado.", "Registra fecha, lugar, condiciones observadas, personas notificadas y acciones correctivas. No alteres evidencias ni ingreses antes de la liberación formal.")
        )
        "Sistemas" -> listOf(
            Triple("Sistema monofásico", "Una instalación monofásica normalmente distribuye energía mediante fase y neutro; la puesta a tierra cumple una función de protección y no debe usarse como conductor de trabajo.", "Identifica tensión nominal, frecuencia, esquema de conexión, sección de conductores y protecciones antes de intervenir."),
            Triple("Sistema trifásico", "Utiliza tres fases, con o sin neutro según el diseño. Es común en motores, equipos industriales y cargas de mayor potencia.", "Verifica secuencia de fases, tensión entre fases, balance de cargas, protección del motor y datos de placa."),
            Triple("Puesta a tierra", "La puesta a tierra y la unión equipotencial ayudan a limitar tensiones peligrosas y facilitan la actuación de las protecciones.", "No elimines ni puentes conductores de protección. Las mediciones deben realizarse con instrumentos adecuados y por personal competente."),
            Triple("Protecciones eléctricas", "Interruptores termomagnéticos, diferenciales, fusibles y relés cumplen funciones distintas. Su selección depende de la carga, conductores y esquema de instalación.", "No aumentes la capacidad de un interruptor para evitar disparos sin investigar la causa. Una protección sobredimensionada puede dejar conductores sin protección."),
            Triple("Motores y tableros", "Los motores tienen datos de tensión, corriente, potencia y frecuencia en su placa. Los tableros deben estar identificados, cerrados y protegidos contra contactos accidentales.", "Antes del mantenimiento aplica el procedimiento de aislamiento de energías y confirma ausencia de tensión con equipo apropiado.")
        )
        "Inventario" -> listOf(
            Triple("Herramientas manuales", "Alicates aislados, destornilladores, llaves, cortacables y pelacables deben ser adecuados para la tarea y mantenerse en buen estado.", "Retira herramientas con aislamiento dañado, grietas, deformaciones o piezas sueltas."),
            Triple("Instrumentos de medición", "Multímetros, pinzas amperimétricas, detectores de tensión y medidores de aislamiento permiten verificar distintas magnitudes.", "Comprueba categoría de medición, tensión máxima, estado de puntas, fusibles y calibración. Usa cada instrumento según su manual."),
            Triple("Equipos de protección", "Casco, lentes, guantes apropiados, calzado, protección auditiva y ropa de trabajo se seleccionan según la evaluación de riesgos.", "Inspecciona antes de usar y reemplaza equipos dañados. Los EPP no sustituyen controles de ingeniería ni procedimientos seguros."),
            Triple("Cables y materiales", "Conductores, terminales, canalizaciones y conectores deben corresponder al ambiente, corriente, tensión y condiciones mecánicas.", "Verifica sección, material, aislamiento, temperatura admisible y compatibilidad de terminales. Almacena materiales protegidos de humedad y golpes."),
            Triple("Mantenimiento y control", "Un inventario útil identifica cada artículo, ubicación, responsable, condición, fecha de revisión y próxima inspección.", "El registro opcional de esta pantalla permite documentar entradas, salidas, mantenimiento, reparación o baja.")
        )
        "Seguridad" -> listOf(
            Triple("Desenergización y bloqueo", "Antes de intervenir, identifica las fuentes de energía, informa al personal afectado y aplica el procedimiento de bloqueo y etiquetado de la empresa.", "Aísla las fuentes y verifica ausencia de tensión con un comprobador adecuado. Nunca confíes únicamente en un interruptor apagado."),
            Triple("Riesgo eléctrico", "El contacto directo o indirecto, arco eléctrico, energía almacenada y ambientes húmedos pueden producir lesiones graves.", "Mantén distancias y barreras apropiadas, usa herramientas y EPP adecuados y evita trabajos energizados sin procedimiento autorizado y personal calificado."),
            Triple("Inspección del área", "Revisa orden y limpieza, iluminación, humedad, cables expuestos, tableros, señalización, accesos y condiciones del entorno.", "Señaliza y reporta peligros que no puedan controlarse de forma segura. Corrige solo aquello para lo que estés autorizado."),
            Triple("EPP y herramientas", "El equipo de protección debe seleccionarse según el peligro y mantenerse limpio, completo y en condiciones de servicio.", "Inspecciona guantes, lentes, casco, calzado, ropa y herramientas antes de cada uso. No uses equipos dañados."),
            Triple("Emergencias", "Conoce el plan de emergencia, rutas de evacuación, medios de comunicación y ubicación de equipos de respuesta.", "No toques a una persona que pueda seguir en contacto con electricidad hasta aislar la energía. Activa la respuesta de emergencia y solicita ayuda médica.")
        )
        else -> emptyList()
    }

    val visibleRecords = if (title == "Historial" || title == "Informes") records else records.filter { it.module == title }
    Text(title.uppercase(), color = MiningYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Black)
    Spacer(Modifier.height(8.dp))

    if (info.isNotEmpty()) {
        Text("GUÍA E INFORMACIÓN", color = MiningYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Contenido de consulta disponible sin crear registros.", color = SoftGray, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        info.forEachIndexed { index, item ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { expandedInfo = if (expandedInfo == index) -1 else index },
                colors = CardDefaults.cardColors(containerColor = if (expandedInfo == index) Panel else CardGray),
                shape = RoundedCornerShape(15.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(item.first, color = MiningYellow, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Icon(if (expandedInfo == index) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = MiningYellow)
                    }
                    Text(item.second, color = White, fontSize = 13.sp)
                    if (expandedInfo == index) {
                        HorizontalDivider(color = SoftGray.copy(alpha = 0.25f))
                        Text("PUNTOS IMPORTANTES", color = MiningYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(item.third, color = SoftGray, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (title == "Voladuras") {
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF3A2D0B)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MiningYellow)
                    Text("IMPORTANTE · SEGURIDAD EN VOLADURAS", color = MiningYellow, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
                Text("Registra únicamente los datos que figuran en el diseño técnico aprobado. No improvises ni modifiques medidas. Si encuentras diferencias o dudas, detén el trabajo y consulta al responsable autorizado. La ejecución requiere autorización y supervisión competente.", color = White, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("CALCULADORA · CONSULTA DE MEDIDAS", color = MiningYellow, fontSize = 14.sp, fontWeight = FontWeight.Black)
        Text("Vista tipo calculadora para copiar, consultar y guardar los valores del documento aprobado. Cada casilla es independiente: la aplicación no calcula progresiones ni recomienda medidas.", color = SoftGray, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PANTALLA DE VALORES", color = MiningYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureReadout("ARRANQUE", arranqueRecord, Modifier.weight(1f))
                    MeasureReadout("ROMPE BOCA", rompeBocaRecord, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureReadout("AYUDAS", ayudasRecord, Modifier.weight(1f))
                    MeasureReadout("CUADRADORES", cuadradoresRecord, Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureReadout("TECHO", techoRecord, Modifier.weight(1f))
                    MeasureReadout("PISO", pisoRecord, Modifier.weight(1f))
                }
                HorizontalDivider(color = SoftGray.copy(alpha = 0.25f))
                Text("INGRESO MANUAL DE DATOS APROBADOS", color = MiningYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(approvedDesign, { approvedDesign = it }, label = { Text("Código / nombre del diseño aprobado") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(designReference, { designReference = it }, label = { Text("Documento o versión de referencia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(arranqueRecord, { arranqueRecord = it }, label = { Text("Arranque — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(rompeBocaRecord, { rompeBocaRecord = it }, label = { Text("Rompe boca — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ayudasRecord, { ayudasRecord = it }, label = { Text("Ayudas — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(cuadradoresRecord, { cuadradoresRecord = it }, label = { Text("Cuadradores — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(techoRecord, { techoRecord = it }, label = { Text("Techo — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pisoRecord, { pisoRecord = it }, label = { Text("Piso — valor del documento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(authorizedReviewer, { authorizedReviewer = it }, label = { Text("Responsable autorizado que revisó") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (approvedDesign.isNotBlank() && designReference.isNotBlank() && authorizedReviewer.isNotBlank()) {
                            val detailText = listOf(
                                "Documento: $designReference",
                                "Arranque: ${arranqueRecord.ifBlank { "No consignado" }}",
                                "Rompe boca: ${rompeBocaRecord.ifBlank { "No consignado" }}",
                                "Ayudas: ${ayudasRecord.ifBlank { "No consignado" }}",
                                "Cuadradores: ${cuadradoresRecord.ifBlank { "No consignado" }}",
                                "Techo: ${techoRecord.ifBlank { "No consignado" }}",
                                "Piso: ${pisoRecord.ifBlank { "No consignado" }}",
                                "Revisado por: $authorizedReviewer",
                                "Constancia: datos transcritos; la app no calcula ni valida parámetros operativos."
                            ).joinToString("\\n")
                            val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                            val updated = listOf(SavedRecord(approvedDesign.trim(), detailText, title, date)) + records
                            records = updated
                            prefs.edit().putString("records", encodeRecords(updated)).apply()
                            approvedDesign = ""; designReference = ""; authorizedReviewer = ""
                            arranqueRecord = ""; rompeBocaRecord = ""; ayudasRecord = ""
                            cuadradoresRecord = ""; techoRecord = ""; pisoRecord = ""
                            Toast.makeText(context, "Ficha documental guardada", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = approvedDesign.isNotBlank() && designReference.isNotBlank() && authorizedReviewer.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite)
                ) {
                    Icon(Icons.Filled.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("GUARDAR FICHA DOCUMENTAL", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (title != "Historial" && title != "Informes") {
        Spacer(Modifier.height(12.dp))
        Text("REGISTRO OPCIONAL", color = MiningYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Guarda observaciones o controles cuando lo necesites.", color = SoftGray, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre / identificación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(detail, { detail = it }, label = { Text("Detalle / observación") }, minLines = 3, modifier = Modifier.fillMaxWidth())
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
    Text(
        (if (title == "Voladuras") "FICHAS TÉCNICAS GUARDADAS (" else "REGISTROS GUARDADOS (") + visibleRecords.size + ")",
        color = MiningYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp
    )
    if (visibleRecords.isEmpty()) {
        Text("No hay registros guardados todavía.", color = SoftGray, modifier = Modifier.padding(vertical = 14.dp))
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
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MiningYellow, contentColor = Graphite)) {
            Icon(Icons.Filled.PictureAsPdf, null)
            Spacer(Modifier.width(8.dp))
            Text("EXPORTAR INFORME PDF", fontWeight = FontWeight.Bold)
        }
    }
    if (title == "Voladuras") {
        Text("Contenido exclusivamente informativo y de seguridad. No incluye instrucciones operativas para manipular, conectar o iniciar explosivos.", color = SoftGray, fontSize = 11.sp)
    }
}
