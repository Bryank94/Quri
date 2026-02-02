@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.quri

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.edit

@Composable
fun MainScreen(navController: NavHostController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Datos desde DataStore
    val ingresos by context.dataStore.data
        .map { prefs -> prefs[KEY_INGRESOS]?.toIntOrNull() ?: 0 }
        .collectAsState(initial = 0)

    val gastos by context.dataStore.data
        .map { prefs -> prefs[KEY_GASTOS]?.toIntOrNull() ?: 0 }
        .collectAsState(initial = 0)

    val ahorroTotal = ingresos - gastos
    val boxShape = RoundedCornerShape(0.dp)

    var editTarget by remember { mutableStateOf<EditTarget?>(null) }

    Scaffold(
        containerColor = Color(0xFFF2F2F2),
        bottomBar = {
            BottomBar(navController)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF2F2F2))
                .padding(20.dp)
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_quri),
                contentDescription = "Quri Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = Color(0xFFD9D9D9),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Resumen",
                    modifier = Modifier.padding(vertical = 14.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryBoxEditable(
                    title = "Ingresos",
                    value = ingresos,
                    modifier = Modifier.weight(1f),
                    shape = boxShape,
                    onEdit = { editTarget = EditTarget.Ingresos }
                )

                SummaryBoxEditable(
                    title = "Gastos",
                    value = gastos,
                    modifier = Modifier.weight(1f),
                    shape = boxShape,
                    onEdit = { editTarget = EditTarget.Gastos }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SummaryBox(
                title = "Total ahorro",
                value = ahorroTotal,
                modifier = Modifier.fillMaxWidth(),
                shape = boxShape,
                big = true
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = Color.White,
                shape = boxShape,
                border = BorderStroke(2.dp, Color.Black),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Vista general",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aquí verás un resumen rápido de tus ingresos, gastos y el total de ahorro calculado.",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }

    EditAmountDialog(
        target = editTarget,
        currentValue = when (editTarget) {
            EditTarget.Ingresos -> ingresos
            EditTarget.Gastos -> gastos
            null -> 0
        },
        onDismiss = { editTarget = null },
        onSave = { newValue ->
            scope.launch {
                context.dataStore.edit { prefs ->
                    when (editTarget) {
                        EditTarget.Ingresos -> prefs[KEY_INGRESOS] = newValue.toString()
                        EditTarget.Gastos -> prefs[KEY_GASTOS] = newValue.toString()
                        null -> Unit
                    }
                }
            }
            editTarget = null
        }
    )
}

private enum class EditTarget { Ingresos, Gastos }

/* --- Componentes auxiliares (sin cambios) --- */

@Composable
private fun SummaryBoxEditable(
    title: String,
    value: Int,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape,
    onEdit: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = shape,
        border = BorderStroke(2.dp, Color.Black),
        modifier = modifier.height(80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Editar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onEdit)
                )
            }

            Text(
                text = "$value",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SummaryBox(
    title: String,
    value: Int,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape,
    big: Boolean = false
) {
    Surface(
        color = Color.White,
        shape = shape,
        border = BorderStroke(2.dp, Color.Black),
        modifier = modifier.height(if (big) 90.dp else 80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$value",
                fontSize = if (big) 22.sp else 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EditAmountDialog(
    target: EditTarget?,
    currentValue: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    if (target == null) return

    var text by remember(target) { mutableStateOf(currentValue.toString()) }
    val newValue = text.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar ${if (target == EditTarget.Ingresos) "Ingresos" else "Gastos"}") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter(Char::isDigit) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(newValue) }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MaterialTheme {
        // Preview sin navegación
    }
}
