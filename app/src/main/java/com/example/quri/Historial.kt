@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.quri

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.max

/* -------------------- MODELO -------------------- */

data class MonthSavingRow(
    val month: String,
    val ingresos: String = "",
    val gastos: String = "",
    val ahorro: Double = 0.0
)

/* -------------------- SCREEN -------------------- */

@Composable
fun HistorialScreen() {
    TrackSavingsTableScreen()
}


@Composable
fun TrackSavingsTableScreen() {

    var selectedIndex by remember { mutableIntStateOf(3) } // piggy

    val months = listOf(
        "Enero", "Febrero", "Marzo", "Abril",
        "Mayo", "Junio", "Julio", "Agosto",
        "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    var rows by remember {
        mutableStateOf(months.map { MonthSavingRow(it) })
    }

    var editingRow by remember { mutableStateOf<MonthSavingRow?>(null) }
    var ingresos by remember { mutableStateOf("") }
    var gastos by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFFF2F2F2),
        bottomBar = {
            // ✅ nombre único para evitar conflicto con tus otras BottomFiveButtonsBar
            QuriBottomBar(
                selectedIndex = selectedIndex,
                onSelected = { index -> selectedIndex = index } // ✅ sin "it"
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2))
        ) {

            /* LOGO */
            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Logo",
                modifier = Modifier
                    .padding(start = 20.dp, top = 16.dp)
                    .size(120.dp)
            )

            /* TITULO */
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 110.dp)
                    .height(44.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color.Black),
                shape = RoundedCornerShape(0.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Rastrear ahorros",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            /* TABLA */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 175.dp, bottom = 90.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GreyCell("Mes", Modifier.weight(1.6f))
                    GreyCell("$", Modifier.weight(1f), center = true)
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(rows) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                            GreyCell(row.month, Modifier.weight(1.6f))

                            val ahorroTexto = if (row.ahorro == 0.0 && row.ingresos.isBlank() && row.gastos.isBlank()) {
                                ""
                            } else {
                                if (row.ahorro % 1.0 == 0.0) row.ahorro.toInt().toString() else row.ahorro.toString()
                            }

                            GreyCell(
                                text = ahorroTexto,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        editingRow = row
                                        ingresos = row.ingresos
                                        gastos = row.gastos
                                    },
                                center = true
                            )
                        }
                    }
                }
            }
        }

        /* DIALOGO CALCULO */
        editingRow?.let { row ->
            AlertDialog(
                onDismissRequest = { editingRow = null },
                containerColor = Color.White,
                title = {
                    Text(
                        text = "Calcular ahorro (${row.month})",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Ahorro = Ingresos - Gastos", color = Color.Black)

                        MoneyField("Ingresos", ingresos) { ingresos = filterMoney(it) }
                        MoneyField("Gastos", gastos) { gastos = filterMoney(it) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val ahorro = max(
                            0.0,
                            (ingresos.toDoubleOrNull() ?: 0.0) - (gastos.toDoubleOrNull() ?: 0.0)
                        )

                        rows = rows.map {
                            if (it.month == row.month) it.copy(
                                ingresos = ingresos,
                                gastos = gastos,
                                ahorro = ahorro
                            ) else it
                        }

                        editingRow = null
                    }) {
                        Text("Guardar", color = Color.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingRow = null }) {
                        Text("Cancelar", color = Color.Black)
                    }
                }
            )
        }
    }
}

/* -------------------- COMPONENTES UI -------------------- */

@Composable
private fun GreyCell(
    text: String,
    modifier: Modifier,
    center: Boolean = false
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(Color(0xFFD9D9D9), RoundedCornerShape(0.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = if (center) Alignment.Center else Alignment.CenterStart
    ) {
        Text(text = text, color = Color.Black)
    }
}

@Composable
private fun MoneyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(label, color = Color.Black)
        Spacer(modifier = Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF2F2F2),
                unfocusedContainerColor = Color(0xFFF2F2F2),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color.Black
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun filterMoney(text: String): String =
    text.filter { it.isDigit() || it == '.' || it == ',' }

/* -------------------- ✅ BOTTOM BAR (NOMBRE ÚNICO) -------------------- */

@Composable
private fun QuriBottomBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuriBottomIconItem(
            selected = selectedIndex == 0,
            painter = painterResource(id = R.drawable.resumen),
            onClick = { onSelected(0) }
        )
        QuriBottomIconItem(
            selected = selectedIndex == 1,
            painter = painterResource(id = R.drawable.progreso),
            onClick = { onSelected(1) }
        )
        QuriBottomPlusItem(
            selected = selectedIndex == 2,
            onClick = { onSelected(2) }
        )
        QuriBottomIconItem(
            selected = selectedIndex == 3,
            painter = painterResource(id = R.drawable.historial),
            onClick = { onSelected(3) }
        )
        QuriBottomIconItem(
            selected = selectedIndex == 4,
            painter = painterResource(id = R.drawable.metas),
            onClick = { onSelected(4) }
        )
    }
}

@Composable
private fun QuriBottomIconItem(
    selected: Boolean,
    painter: Painter,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(
                if (selected) Color(0xFFD9D9D9) else Color.Transparent,
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun QuriBottomPlusItem(
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(
                if (selected) Color(0xFFD9D9D9) else Color.Transparent,
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.Black
        )
    }
}

/* -------------------- PREVIEW -------------------- */

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun TrackSavingsTableScreenPreview() {
    MaterialTheme {
        TrackSavingsTableScreen()
    }
}
