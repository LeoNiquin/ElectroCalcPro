package com.leoniquin.electrocalcpro

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

private val CalcBg = Color(0xFF15181C)
private val CalcPanel = Color(0xFF242A30)
private val CalcCard = Color(0xFF303840)
private val CalcYellow = Color(0xFFFFC329)
private val CalcText = Color(0xFFF5F6F7)
private val CalcMuted = Color(0xFFADB5BD)

@Composable
fun ElectricCalculatorScreen() {
    var mode by remember { mutableStateOf("Ley de Ohm") }
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var resistance by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var factor by remember { mutableStateOf("1") }
    var hours by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("") }
    var resistanceOne by remember { mutableStateOf("") }
    var resistanceTwo by remember { mutableStateOf("") }
    var conversionValue by remember { mutableStateOf("") }
    var conversionType by remember { mutableStateOf("kW a W") }
    var tariff by remember { mutableStateOf("0.70") }
    var conductor by remember { mutableStateOf("Cobre") }
    var phases by remember { mutableStateOf("Monofásico") }
    var result by remember { mutableStateOf("Ingresa los valores y pulsa CALCULAR.") }
    var formula by remember { mutableStateOf("") }

    fun calculate() {
        val v = voltage.toDoubleOrNull()
        val i = current.toDoubleOrNull()
        val r = resistance.toDoubleOrNull()
        val p = power.toDoubleOrNull()
        val pf = factor.toDoubleOrNull()
        val h = hours.toDoubleOrNull()
        val l = length.toDoubleOrNull()
        val a = section.toDoubleOrNull()
        result = ""
        formula = ""
        when (mode) {
            "Ley de Ohm" -> {
                when {
                    v != null && i != null && v >= 0 && i > 0 -> {
                        val rr = v / i
                        val pp = v * i
                        result = "Resistencia: %.3f Ω\nPotencia: %.2f W".format(rr, pp)
                        formula = "R = V / I    •    P = V × I"
                    }
                    v != null && r != null && v >= 0 && r > 0 -> {
                        val ii = v / r
                        result = "Corriente: %.3f A\nPotencia: %.2f W".format(ii, v * ii)
                        formula = "I = V / R    •    P = V × I"
                    }
                    i != null && r != null && i >= 0 && r > 0 -> {
                        val vv = i * r
                        result = "Voltaje: %.3f V\nPotencia: %.2f W".format(vv, vv * i)
                        formula = "V = I × R    •    P = V × I"
                    }
                    else -> result = "Completa dos valores válidos: voltaje, corriente o resistencia."
                }
            }
            "Potencia" -> {
                if (v != null && i != null && pf != null && v > 0 && i >= 0 && pf in 0.0..1.0) {
                    if (phases == "Trifásico") {
                        val watts = sqrt(3.0) * v * i * pf
                        result = "Potencia activa: %.2f W\nPotencia: %.3f kW".format(watts, watts / 1000.0)
                        formula = "P = √3 × V × I × cos φ"
                    } else {
                        val watts = v * i * pf
                        result = "Potencia activa: %.2f W\nPotencia: %.3f kW".format(watts, watts / 1000.0)
                        formula = "P = V × I × cos φ"
                    }
                } else result = "Ingresa voltaje, corriente y factor de potencia entre 0 y 1."
            }
            "Energía" -> {
                if (p != null && h != null && p >= 0 && h >= 0) {
                    val kwh = p * h
                    result = "Energía consumida: %.3f kWh\nEquivalente: %.0f Wh".format(kwh, kwh * 1000.0)
                    formula = "Energía (kWh) = Potencia (kW) × Tiempo (h)"
                } else result = "Ingresa potencia en kW y tiempo en horas."
            }
            "Resistencias" -> {
                val r1 = resistanceOne.toDoubleOrNull()
                val r2 = resistanceTwo.toDoubleOrNull()
                if (r1 != null && r2 != null && r1 > 0 && r2 > 0) {
                    val series = r1 + r2
                    val parallel = (r1 * r2) / (r1 + r2)
                    result = "En serie: %.3f Ω\\nEn paralelo: %.3f Ω".format(series, parallel)
                    formula = "Serie: Rₜ = R₁ + R₂\\nParalelo: Rₜ = (R₁ × R₂) / (R₁ + R₂)"
                } else result = "Ingresa dos resistencias mayores que cero."
            }
            "Conversiones" -> {
                val value = conversionValue.toDoubleOrNull()
                if (value == null || value < 0) result = "Ingresa un valor numérico válido."
                else {
                    val converted = when (conversionType) {
                        "kW a W" -> value * 1000.0
                        "W a kW" -> value / 1000.0
                        "kWh a Wh" -> value * 1000.0
                        "Wh a kWh" -> value / 1000.0
                        "A a mA" -> value * 1000.0
                        "mA a A" -> value / 1000.0
                        "kΩ a Ω" -> value * 1000.0
                        "Ω a kΩ" -> value / 1000.0
                        "V a mV" -> value * 1000.0
                        else -> value / 1000.0
                    }
                    val target = when (conversionType) {
                        "kW a W" -> "W"; "W a kW" -> "kW"; "kWh a Wh" -> "Wh"; "Wh a kWh" -> "kWh"
                        "A a mA" -> "mA"; "mA a A" -> "A"; "kΩ a Ω" -> "Ω"; "Ω a kΩ" -> "kΩ"
                        "V a mV" -> "mV"; else -> "V"
                    }
                    result = "%.6g %s".format(converted, target)
                    formula = "Conversión de unidades: $conversionType"
                }
            }
            "Costo" -> {
                if (p != null && h != null && tariff.toDoubleOrNull() != null && p >= 0 && h >= 0 && tariff.toDouble() >= 0) {
                    val kwh = p * h
                    val cost = kwh * tariff.toDouble()
                    result = "Consumo: %.3f kWh\\nCosto estimado: S/ %.2f".format(kwh, cost)
                    formula = "Consumo = kW × horas\\nCosto = kWh × tarifa (S/ por kWh)"
                } else result = "Ingresa potencia (kW), horas y tarifa válida en S/ por kWh."
            }
            "Caída de tensión" -> {
                if (i != null && l != null && a != null && i >= 0 && l > 0 && a > 0) {
                    val rho = if (conductor == "Cobre") 0.0175 else 0.0282
                    val factorFases = if (phases == "Trifásico") sqrt(3.0) else 2.0
                    val drop = factorFases * l * i * rho / a
                    val pct = if (v != null && v > 0) drop / v * 100.0 else null
                    result = "Caída estimada: %.3f V".format(drop) +
                        (if (pct != null) "\nPorcentaje: %.2f %%".format(pct) else "\nIngresa voltaje para obtener el porcentaje.")
                    formula = if (phases == "Trifásico") "ΔV ≈ √3 × L × I × ρ / S" else "ΔV ≈ 2 × L × I × ρ / S"
                    formula += "\nρ usado: %.4f Ω·mm²/m (%s)".format(rho, conductor)
                } else result = "Ingresa corriente, longitud de ida (m) y sección (mm²)."
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CALCULADORA ELÉCTRICA", color = CalcYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Herramientas del electricista", color = CalcText, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text("Cálculos rápidos con fórmulas y unidades visibles.", color = CalcMuted, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Ley de Ohm", "Potencia", "Energía", "Caída de tensión", "Resistencias", "Conversiones", "Costo").chunked(3).forEach { chipRow ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    chipRow.forEach { item ->
                        FilterChip(selected = mode == item, onClick = { mode = item; result = "Ingresa los valores y pulsa CALCULAR."; formula = "" },
                            label = { Text(item, fontSize = 9.sp) }, colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CalcYellow, selectedLabelColor = CalcBg,
                                labelColor = CalcText
                            ))
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CalcPanel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (mode) {
                    "Ley de Ohm" -> {
                        CalcInput("Voltaje (V)", voltage) { voltage = it }
                        CalcInput("Corriente (A)", current) { current = it }
                        CalcInput("Resistencia (Ω)", resistance) { resistance = it }
                        Text("Completa dos de los tres valores.", color = CalcMuted, fontSize = 11.sp)
                    }
                    "Potencia" -> {
                        CalcInput("Voltaje (V)", voltage) { voltage = it }
                        CalcInput("Corriente (A)", current) { current = it }
                        CalcInput("Factor de potencia (0–1)", factor) { factor = it }
                        CalcChoice("Tipo de circuito", phases, listOf("Monofásico", "Trifásico")) { phases = it }
                    }
                    "Energía" -> {
                        CalcInput("Potencia (kW)", power) { power = it }
                        CalcInput("Tiempo de uso (horas)", hours) { hours = it }
                    }
                    "Resistencias" -> {
                        CalcInput("Resistencia 1 (Ω)", resistanceOne) { resistanceOne = it }
                        CalcInput("Resistencia 2 (Ω)", resistanceTwo) { resistanceTwo = it }
                        Text("Calcula la resistencia equivalente en serie y paralelo.", color = CalcMuted, fontSize = 11.sp)
                    }
                    "Conversiones" -> {
                        CalcInput("Valor", conversionValue) { conversionValue = it }
                        CalcChoice("Conversión", conversionType, listOf("kW a W", "W a kW", "kWh a Wh", "Wh a kWh", "A a mA", "mA a A", "kΩ a Ω", "Ω a kΩ", "V a mV", "mV a V")) { conversionType = it }
                    }
                    "Costo" -> {
                        CalcInput("Potencia del equipo (kW)", power) { power = it }
                        CalcInput("Horas de uso", hours) { hours = it }
                        CalcInput("Tarifa (S/ por kWh)", tariff) { tariff = it }
                    }
                    "Caída de tensión" -> {
                        CalcInput("Voltaje del circuito (V, opcional)", voltage) { voltage = it }
                        CalcInput("Corriente (A)", current) { current = it }
                        CalcInput("Longitud de ida (m)", length) { length = it }
                        CalcInput("Sección del conductor (mm²)", section) { section = it }
                        CalcChoice("Material", conductor, listOf("Cobre", "Aluminio")) { conductor = it }
                        CalcChoice("Tipo de circuito", phases, listOf("Monofásico", "Trifásico")) { phases = it }
                    }
                }
                Button(onClick = { calculate() }, modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CalcYellow, contentColor = CalcBg)) {
                    Text("CALCULAR", fontWeight = FontWeight.Black)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CalcCard), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("RESULTADO", color = CalcYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(result, color = CalcText, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                if (formula.isNotBlank()) {
                    HorizontalDivider(color = CalcMuted.copy(alpha = 0.25f))
                    Text("FÓRMULA", color = CalcYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formula, color = CalcMuted, fontSize = 12.sp)
                }
            }
        }
        Text("Nota: resultados orientativos. La caída de tensión usa resistividad aproximada y no sustituye el cálculo normativo completo. Verifica el Código Nacional de Electricidad del Perú, las condiciones de instalación, temperatura, agrupamiento y protecciones antes de ejecutar una instalación.", color = CalcMuted, fontSize = 11.sp)
    }
}

@Composable
private fun CalcInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) },
        singleLine = true, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CalcYellow, focusedLabelColor = CalcYellow, cursorColor = CalcYellow,
            unfocusedTextColor = CalcText, focusedTextColor = CalcText
        ))
}

@Composable
private fun CalcChoice(label: String, value: String, options: List<String>, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = CalcMuted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(selected = value == option, onClick = { onChange(option) }, label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CalcYellow,
                        selectedLabelColor = CalcBg, labelColor = CalcText))
            }
        }
    }
}
