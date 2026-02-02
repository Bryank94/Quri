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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.quri.ui.components.BottomFiveButtonsBar

/* -------------------- MODELO -------------------- */

data class CategoryAmountRow(
    val label: String,
    var amount: String = ""
)

/* -------------------- PANTALLA -------------------- */

@Composable
fun SavingsCategoriesScreen() {
    var selectedIndex by remember { mutableIntStateOf(3) } // historial seleccionado (ajusta si quieres)

    val rows = remember {
        mutableStateListOf(
            CategoryAmountRow("Hogar"),
            CategoryAmountRow("Viajes"),
            CategoryAmountRow("Ocio"),
            CategoryAmountRow("Gastos fijos")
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

            /* 🔹 LOGO */
            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Quri Logo",
                modifier = Modifier
                    .padding(start = 20.dp, top = 16.dp)
                    .size(120.dp)
                    .align(Alignment.TopStart)
                    .clickable { }
            )

            /* 🔹 TITULO "MIS GASTOS" */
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
                        text = "Mis gastos",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                }
            }

            /* 🔹 CONTENIDO PRINCIPAL */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 175.dp)
                    .padding(bottom = 90.dp)
            ) {

                /* CABECERAS */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    GreyBox(text = "Categoría", height = 40.dp)
                    GreyBox(text = "€", width = 86.dp, height = 40.dp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                /* FILAS */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(rows) { item ->
                            GreyBox(text = item.label, height = 40.dp)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(rows) { item ->
                            AmountBox(
                                value = item.amount,
                                onValueChange = { item.amount = it },
                                height = 40.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

/* -------------------- COMPONENTES -------------------- */

@Composable
private fun GreyBox(
    text: String,
    width: Dp? = null,
    height: Dp = 42.dp
) {
    Surface(
        modifier = Modifier
            .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height),
        color = Color(0xFFD9D9D9),
        shape = RoundedCornerShape(6.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = text, color = Color.Black)
        }
    }
}

@Composable
private fun AmountBox(
    value: String,
    onValueChange: (String) -> Unit,
    height: Dp = 42.dp
) {
    TextField(
        value = value,
        onValueChange = {
            val filtered = it.filter { c -> c.isDigit() || c == '.' || c == ',' }
            onValueChange(filtered)
        },
        singleLine = true,
        shape = RoundedCornerShape(6.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFD9D9D9),
            unfocusedContainerColor = Color(0xFFD9D9D9),
            disabledContainerColor = Color(0xFFD9D9D9),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color.Black
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    )
}

/* -------------------- PREVIEW -------------------- */

@Preview(showBackground = true, device = "spec:width=360dp,height=800dp,dpi=440")
@Composable
fun SavingsCategoriesScreenPreview() {
    MaterialTheme {
        SavingsCategoriesScreen()
    }
}
