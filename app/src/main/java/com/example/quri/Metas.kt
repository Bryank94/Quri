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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.example.quri.ui.components.BottomFiveButtonsBar
import kotlin.math.roundToInt

/* -------------------- MODELO -------------------- */

data class MetaAhorro(
    val nombre: String,
    val objetivo: Double,
    val actual: Double
)

/* -------------------- PANTALLA -------------------- */

@Composable
fun MetasScreen() {
    var selectedIndex by remember { mutableIntStateOf(4) } // 🎯 seleccionado

    val metas = remember {
        mutableStateListOf(
            MetaAhorro("Viaje", 10000.0, 4200.0),
            MetaAhorro("Dinero de emergencia", 2000.0, 1200.0)
        )
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F2),
        bottomBar = {
            BottomFiveButtonsBar(
                selectedIndex = selectedIndex,
                onSelected = { selectedIndex = it }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2))
        ) {

            /* 🔹 LOGO */
            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Quri Logo",
                modifier = Modifier
                    .padding(start = 20.dp, top = 16.dp)
                    .size(120.dp)
                    .align(Alignment.TopStart)
            )

            /* 🔹 TÍTULO */
            WhiteBorderBox(
                text = "Metas de ahorro",
                height = 44.dp,
                modifier = Modifier
                    .padding(top = 120.dp, start = 20.dp, end = 20.dp)
                    .align(Alignment.TopCenter),
                bold = true
            )

            /* 🔹 CONTENIDO */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 180.dp)
                    .padding(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                metas.forEach { meta ->
                    MetaBloque(meta)
                }

                /* 🔹 BOTÓN NUEVA META */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    WhiteActionButton(
                        text = "Nueva Meta",
                        onClick = { /* TODO */ },
                        width = 160.dp
                    )
                }
            }
        }
    }
}

/* -------------------- BLOQUE META -------------------- */

@Composable
private fun MetaBloque(meta: MetaAhorro) {
    val progreso = if (meta.objetivo > 0)
        ((meta.actual / meta.objetivo) * 100).coerceIn(0.0, 999.0)
    else 0.0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        Text(meta.nombre, fontWeight = FontWeight.Bold, color = Color.Black)

        WhiteInputBox(
            text = meta.objetivo.toInt().toString()
        )

        WhiteBorderBox(
            text = "PROGRESO",
            height = 36.dp,
            bold = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WhiteActionButton("Editar", width = 90.dp) {}
            WhiteActionButton("Estado", width = 90.dp) {}
        }
    }
}

/* -------------------- COMPONENTES -------------------- */

@Composable
private fun WhiteBorderBox(
    text: String,
    height: Dp,
    modifier: Modifier = Modifier,
    bold: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black),
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun WhiteInputBox(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black),
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(text, color = Color.Black)
        }
    }
}

@Composable
private fun WhiteActionButton(
    text: String,
    width: Dp,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(width)
            .height(36.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black),
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

/* -------------------- PREVIEW -------------------- */

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun MetasScreenPreview() {
    MaterialTheme {
        MetasScreen()
    }
}
