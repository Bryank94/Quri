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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quri.ui.components.BottomFiveButtonsBar

/* -------------------- MODELO -------------------- */

data class ProgressRow(
    var mes: String = "",
    var ahorro: String = "",
    var objetivo: String = ""
)

/* -------------------- PANTALLA -------------------- */

@Composable
fun NewGoalScreen() {
    var selectedIndex by remember { mutableIntStateOf(2) } // + seleccionado (como en la foto)

    var objetivoAnual by remember { mutableStateOf("10000") }

    val rows = remember {
        mutableStateListOf(
            ProgressRow(),
            ProgressRow(),
            ProgressRow(),
            ProgressRow()
        )
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F2),
        bottomBar = {
            BottomFiveButtonsBar(
                selectedIndex = selectedIndex,
                onSelected = { index ->
                    selectedIndex = index
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2))
        ) {

            /* ✅ LOGO QURI ARRIBA IZQUIERDA (como la foto) */
            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Quri Logo",
                modifier = Modifier
                    .padding(start = 18.dp, top = 14.dp)
                    .size(120.dp)
                    .align(Alignment.TopStart)
                    .clickable { }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 95.dp)   // ✅ baja el contenido para dejar espacio al logo
                    .padding(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                /* ---------- TITULO: Nuevo Objetivo ---------- */
                WhiteBorderBox(
                    text = "Nuevo Objetivo",
                    height = 48.dp,
                    bold = true,
                    fontSizeLikeTitle = true
                )

                /* ---------- Objetivo Anual | 10000 ---------- */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    WhiteBorderBox(
                        text = "Objetivo Anual",
                        height = 44.dp,
                        modifier = Modifier.weight(1.35f)
                    )

                    WhiteInputBox(
                        value = objetivoAnual,
                        onValueChange = { objetivoAnual = it },
                        height = 44.dp,
                        modifier = Modifier.weight(0.85f),
                        centerText = true
                    )
                }

                /* ---------- PROGRESO ---------- */
                WhiteBorderBox(
                    text = "PROGRESO",
                    height = 40.dp,
                    bold = false
                )

                /* ---------- CABECERAS ---------- */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    WhiteBorderBox(
                        text = "Mes",
                        height = 36.dp,
                        modifier = Modifier.weight(1f)
                    )
                    WhiteBorderBox(
                        text = "Ahorro",
                        height = 36.dp,
                        modifier = Modifier.weight(1f)
                    )
                    WhiteBorderBox(
                        text = "Objetivo",
                        height = 36.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                /* ---------- 4 FILAS ---------- */
                rows.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        WhiteInputBox(
                            value = item.mes,
                            onValueChange = { rows[index] = rows[index].copy(mes = it) },
                            height = 34.dp,
                            modifier = Modifier.weight(1f),
                            allowMoney = false
                        )

                        WhiteInputBox(
                            value = item.ahorro,
                            onValueChange = { rows[index] = rows[index].copy(ahorro = it) },
                            height = 34.dp,
                            modifier = Modifier.weight(1f),
                            allowMoney = true
                        )

                        WhiteInputBox(
                            value = item.objetivo,
                            onValueChange = { rows[index] = rows[index].copy(objetivo = it) },
                            height = 34.dp,
                            modifier = Modifier.weight(1f),
                            allowMoney = true
                        )
                    }
                }
            }
        }
    }
}

/* -------------------- COMPONENTES (BLANCO + BORDE NEGRO) -------------------- */

@Composable
private fun WhiteBorderBox(
    text: String,
    height: Dp,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    fontSizeLikeTitle: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black),
        shape = RoundedCornerShape(0.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = Color.Black,
                style = if (fontSizeLikeTitle)
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                else
                    MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
                    )
            )
        }
    }
}

@Composable
private fun WhiteInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    height: Dp,
    modifier: Modifier = Modifier,
    centerText: Boolean = false,
    allowMoney: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            val filtered = if (allowMoney) {
                newValue.filter { c -> c.isDigit() || c == '.' || c == ',' }
            } else {
                newValue.take(12)
            }
            onValueChange(filtered)
        },
        singleLine = true,
        shape = RoundedCornerShape(0.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color.Black,
            cursorColor = Color.Black
        ),
        modifier = modifier.height(height),
        textStyle = LocalTextStyle.current.copy(
            color = Color.Black,
            textAlign = if (centerText) androidx.compose.ui.text.style.TextAlign.Center
            else androidx.compose.ui.text.style.TextAlign.Start
        )
    )
}

/* -------------------- PREVIEW -------------------- */

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun NewGoalScreenPreview() {
    MaterialTheme {
        NewGoalScreen()
    }
}
