@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.quri

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quri.ui.components.BottomFiveButtonsBar
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.map

@Composable
fun TrackSavingsScreen() {
    var selectedIndex by remember { mutableIntStateOf(1) } // ✅ progreso seleccionado
    val context = LocalContext.current

    // ✅ ingresos y gastos (persistentes)
    val ingresos by context.dataStore.data
        .map { prefs -> prefs[KEY_INGRESOS]?.toDoubleOrNull() ?: 0.0 }
        .collectAsState(initial = 0.0)

    val gastos by context.dataStore.data
        .map { prefs -> prefs[KEY_GASTOS]?.toDoubleOrNull() ?: 0.0 }
        .collectAsState(initial = 0.0)

    // ✅ objetivo anual desde goals (persistente)
    val objetivoAnual by context.dataStore.data
        .map { prefs -> parseAnnualGoal(prefs[KEY_GOALS]) }
        .collectAsState(initial = 0.0)

    val ahorrosActuales = (ingresos - gastos).coerceAtLeast(0.0)
    val progresoPct =
        if (objetivoAnual > 0) ((ahorrosActuales / objetivoAnual) * 100.0).coerceIn(0.0, 999.0) else 0.0
    val progresoTexto = if (objetivoAnual > 0) "${progresoPct.roundToInt()}%" else ""

    Scaffold(
        containerColor = Color(0xFFF2F2F2),
        bottomBar = {
            BottomFiveButtonsBar(
                selectedIndex = selectedIndex,
                onSelected = { index -> selectedIndex = index }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2))
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Quri Logo",
                modifier = Modifier
                    .padding(start = 20.dp, top = 16.dp)
                    .size(120.dp)
                    .align(Alignment.TopStart)
                    .clickable { }
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 110.dp)
                    .height(44.dp)
                    .align(Alignment.TopCenter),
                color = Color.White,
                border = BorderStroke(2.dp, Color.Black),
                shape = RoundedCornerShape(0.dp),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Progreso",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 175.dp)
                    .padding(bottom = 90.dp)
            ) {

                Text(text = "Ahorros actuales", color = Color.Black)
                Spacer(modifier = Modifier.height(6.dp))
                WhiteReadOnlyBox(value = formatMoney(ahorrosActuales), height = 44.dp)

                Spacer(modifier = Modifier.height(14.dp))

                Text(text = "Objetivo anual", color = Color.Black)
                Spacer(modifier = Modifier.height(6.dp))
                WhiteReadOnlyBox(value = if (objetivoAnual > 0) formatMoney(objetivoAnual) else "", height = 44.dp)

                Spacer(modifier = Modifier.height(14.dp))

                Text(text = "Progreso", color = Color.Black)
                Spacer(modifier = Modifier.height(6.dp))
                WhiteReadOnlyBox(value = progresoTexto, height = 44.dp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Solo análisis. Edita ingresos/gastos en Resumen y objetivos en Objetivos.",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun WhiteReadOnlyBox(
    value: String,
    height: Dp
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black),
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(value, color = Color.Black)
        }
    }
}

private fun formatMoney(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

// payload: "annual=10000|Enero=500|Febrero=600..."
private fun parseAnnualGoal(payload: String?): Double {
    if (payload.isNullOrBlank()) return 0.0
    val start = payload.indexOf("annual=")
    if (start == -1) return 0.0
    val from = start + "annual=".length
    val end = payload.indexOf("|", startIndex = from).let { if (it == -1) payload.length else it }
    return payload.substring(from, end).trim().toDoubleOrNull() ?: 0.0
}

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun TrackSavingsScreenPreview() {
    MaterialTheme { TrackSavingsScreen() }
}
