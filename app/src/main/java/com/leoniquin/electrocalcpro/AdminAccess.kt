package com.leoniquin.electrocalcpro

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

internal const val ELECTRO_ORG_ID = "electrocalcpro"
internal val ELECTRO_MODULES = linkedMapOf(
    "calculadora" to "Calculadora eléctrica",
    "voladuras" to "Voladuras (documentación)",
    "sistemas" to "Sistemas",
    "inventario" to "Inventario",
    "seguridad" to "Seguridad",
    "informes" to "Informes",
    "historial" to "Historial"
)

internal data class MemberAccess(
    val uid: String,
    val displayName: String,
    val email: String,
    val role: String,
    val active: Boolean,
    val modules: Map<String, Boolean>
) {
    fun canOpen(module: String): Boolean =
        role == "admin" || modules[module.lowercase()] == true
}

@Composable
internal fun CloudLoginScreen(onLogin: (MemberAccess) -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandHeader()
        Spacer(Modifier.height(30.dp))
        Text("ACCESO SEGURO", color = Color(0xFFFFC329), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF242A30)), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("Iniciar sesión", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        message = ""
                        if (email.isBlank() || password.isBlank()) {
                            message = "Escribe tu correo y contraseña."
                        } else {
                            busy = true
                            auth.signInWithEmailAndPassword(email.trim(), password)
                                .addOnSuccessListener { result ->
                                    val uid = result.user?.uid
                                    if (uid == null) {
                                        busy = false
                                        message = "No se pudo validar la cuenta."
                                    } else {
                                        db.collection("organizations").document(ELECTRO_ORG_ID)
                                            .collection("members").document(uid).get()
                                            .addOnSuccessListener { doc ->
                                                busy = false
                                                if (!doc.exists() || doc.getBoolean("active") != true) {
                                                    auth.signOut()
                                                    message = "Cuenta sin autorización. Contacta al administrador."
                                                } else {
                                                    @Suppress("UNCHECKED_CAST")
                                                    val perms = (doc.get("modules") as? Map<String, Boolean>) ?: emptyMap()
                                                    onLogin(MemberAccess(
                                                        uid, doc.getString("displayName") ?: "",
                                                        doc.getString("email") ?: email.trim(),
                                                        doc.getString("role") ?: "worker",
                                                        doc.getBoolean("active") ?: false, perms
                                                    ))
                                                }
                                            }
                                            .addOnFailureListener { e ->
                                                auth.signOut()
                                                busy = false
                                                message = "No se pudo consultar los permisos: ${e.localizedMessage ?: "error"}"
                                            }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    busy = false
                                    message = e.localizedMessage ?: "No se pudo iniciar sesión."
                                }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC329), contentColor = Color(0xFF15181C))
                ) {
                    Text(if (busy) "VERIFICANDO..." else "INGRESAR", fontWeight = FontWeight.Black)
                }
                if (message.isNotBlank()) Text(message, color = Color(0xFFFFC329), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Acceso administrado por la organización ElectroCalcPro.", color = Color(0xFFADB5BD), fontSize = 11.sp)
    }
}

private data class ManagedMember(
    val uid: String,
    val displayName: String,
    val email: String,
    val role: String,
    val active: Boolean,
    val modules: Map<String, Boolean>
)

@Composable
internal fun AdminPanelScreen(admin: MemberAccess) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    var members by remember { mutableStateOf<List<ManagedMember>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedModules by remember { mutableStateOf(ELECTRO_MODULES.keys.associateWith { true }) }

    fun loadMembers() {
        loading = true
        db.collection("organizations").document(ELECTRO_ORG_ID).collection("members").get()
            .addOnSuccessListener { snap ->
                members = snap.documents.map { d ->
                    @Suppress("UNCHECKED_CAST")
                    ManagedMember(
                        d.id, d.getString("displayName") ?: "",
                        d.getString("email") ?: "", d.getString("role") ?: "worker",
                        d.getBoolean("active") ?: false,
                        (d.get("modules") as? Map<String, Boolean>) ?: emptyMap()
                    )
                }.filter { it.role != "admin" }
                loading = false
            }
            .addOnFailureListener { e ->
                loading = false
                message = "No se pudieron cargar los usuarios: ${e.localizedMessage ?: "error"}"
            }
    }
    LaunchedEffect(Unit) { loadMembers() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("ADMINISTRACIÓN", color = Color(0xFFFFC329), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Control de trabajadores", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text("Administrador: ${admin.email}", color = Color(0xFFADB5BD), fontSize = 12.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF242A30)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CREAR CUENTA DE TRABAJADOR", color = Color(0xFFFFC329), fontWeight = FontWeight.Bold)
                OutlinedTextField(name, { name = it }, label = { Text("Nombre del trabajador") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("Correo de acceso") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("Contraseña inicial (mínimo 8)") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Text("PERMISOS DE MÓDULOS", color = Color(0xFFADB5BD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                ELECTRO_MODULES.forEach { (key, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = selectedModules[key] == true, onCheckedChange = { checked ->
                            selectedModules = selectedModules.toMutableMap().also { it[key] = checked }
                        }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFFC329)))
                        Text(label, color = Color.White, fontSize = 13.sp)
                    }
                }
                Button(
                    onClick = {
                        message = ""
                        if (name.isBlank() || email.isBlank() || password.length < 8) {
                            message = "Completa nombre, correo y contraseña de al menos 8 caracteres."
                        } else if (selectedModules.values.none { it }) {
                            message = "Activa al menos un módulo."
                        } else {
                            loading = true
                            try {
                                val options = FirebaseApp.getInstance().options
                                val secondary = try { FirebaseApp.getInstance("worker-provisioning") }
                                catch (_: IllegalStateException) { FirebaseApp.initializeApp(context, options, "worker-provisioning") }
                                val workerAuth = FirebaseAuth.getInstance(secondary)
                                workerAuth.createUserWithEmailAndPassword(email.trim(), password)
                                    .addOnSuccessListener { result ->
                                        val uid = result.user?.uid
                                        if (uid == null) {
                                            loading = false
                                            message = "Firebase no devolvió el identificador del trabajador."
                                        } else {
                                            val memberData = hashMapOf(
                                                "displayName" to name.trim(),
                                                "email" to email.trim(),
                                                "role" to "worker",
                                                "active" to true,
                                                "modules" to selectedModules,
                                                "createdAt" to FieldValue.serverTimestamp()
                                            )
                                            db.collection("organizations").document(ELECTRO_ORG_ID)
                                                .collection("members").document(uid).set(memberData)
                                                .addOnSuccessListener {
                                                    workerAuth.signOut()
                                                    loading = false
                                                    name = ""; email = ""; password = ""
                                                    message = "Usuario creado y permisos guardados."
                                                    loadMembers()
                                                }
                                                .addOnFailureListener { e ->
                                                    result.user?.delete()
                                                    workerAuth.signOut()
                                                    loading = false
                                                    message = "No se guardaron los permisos. Cuenta cancelada: ${e.localizedMessage ?: "error"}"
                                                }
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        loading = false
                                        message = e.localizedMessage ?: "No se pudo crear la cuenta."
                                    }
                            } catch (e: Exception) {
                                loading = false
                                message = e.localizedMessage ?: "No se pudo iniciar el registro seguro."
                            }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC329), contentColor = Color(0xFF15181C))
                ) { Text(if (loading) "PROCESANDO..." else "CREAR TRABAJADOR", fontWeight = FontWeight.Black) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("TRABAJADORES (${members.size})", color = Color(0xFFFFC329), fontWeight = FontWeight.Bold)
            TextButton(onClick = { loadMembers() }) { Text("Actualizar", color = Color(0xFFFFC329)) }
        }
        if (members.isEmpty() && !loading) Text("Todavía no hay trabajadores registrados.", color = Color(0xFFADB5BD))
        members.forEach { member ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF303840)), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(member.displayName.ifBlank { member.email }, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(member.email, color = Color(0xFFADB5BD), fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (member.active) "ACTIVO" else "BLOQUEADO", color = if (member.active) Color(0xFFFFC329) else Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            db.collection("organizations").document(ELECTRO_ORG_ID).collection("members").document(member.uid)
                                .update("active", !member.active)
                                .addOnSuccessListener { message = "Estado actualizado."; loadMembers() }
                                .addOnFailureListener { e -> message = e.localizedMessage ?: "No se pudo actualizar." }
                        }) { Text(if (member.active) "Bloquear" else "Activar", color = Color(0xFFFFC329)) }
                    }
                    Text("Permisos", color = Color(0xFFADB5BD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    ELECTRO_MODULES.forEach { (key, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = member.modules[key] == true,
                                onCheckedChange = { checked ->
                                    val updated = member.modules.toMutableMap().also { it[key] = checked }
                                    db.collection("organizations").document(ELECTRO_ORG_ID).collection("members").document(member.uid)
                                        .update("modules", updated)
                                        .addOnSuccessListener { message = "Permisos actualizados."; loadMembers() }
                                        .addOnFailureListener { e -> message = e.localizedMessage ?: "No se pudo cambiar el permiso." }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFFC329))
                            )
                            Text(label, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (message.isNotBlank()) Text(message, color = Color(0xFFFFC329), fontSize = 12.sp)
        Text("Solo el administrador puede gestionar cuentas. Los trabajadores no pueden cambiar su propio rol ni sus permisos.", color = Color(0xFFADB5BD), fontSize = 11.sp)
    }
}
