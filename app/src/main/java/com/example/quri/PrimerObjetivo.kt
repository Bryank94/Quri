@file:OptIn(ExperimentalMaterial3Api::class)

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quri.R
import kotlinx.coroutines.launch

// ✅ DataStore (Preferences)
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

private val Context.dataStore by preferencesDataStore(name = "quri_prefs")
private val KEY_GOALS = stringPreferencesKey("monthly_goals_v1")

data class MonthlyGoalRow(
    val id: Long = System.currentTimeMillis(),
    var month: String? = null,
    var goal: String = ""
)

@Composable
fun AddGoalScreen(
    onNavigateHome: () -> Unit = {} // ✅ Conecta aquí tu navController.navigate("home")
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val months = remember {
        listOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
    }

    var annualAmount by remember { mutableStateOf("10000") }
    val rows = remember { mutableStateListOf(MonthlyGoalRow()) }

    val boxShape = RoundedCornerShape(0.dp)

    // ✅ Mensajes de error / éxito
    var message by remember { mutableStateOf<String?>(null) }

    // ✅ NUEVO: para habilitar “Continuar” solo si ya guardó bien
    var savedOk by remember { mutableStateOf(false) }

    // ✅ Validaciones
    val annualIsValid by remember(annualAmount) {
        derivedStateOf { annualAmount.toIntOrNull()?.let { it > 0 } == true }
    }

    val rowsAreValid by remember(rows) {
        derivedStateOf {
            rows.all { row ->
                val monthOk = !row.month.isNullOrBlank()
                val goalOk = row.goal.toIntOrNull()?.let { it > 0 } == true
                monthOk && goalOk
            }
        }
    }

    val noRepeatedMonths by remember(rows) {
        derivedStateOf {
            val used = rows.mapNotNull { it.month?.trim() }.filter { it.isNotBlank() }
            used.size == used.distinct().size
        }
    }

    val formIsValid by remember(annualIsValid, rowsAreValid, noRepeatedMonths) {
        derivedStateOf { annualIsValid && rowsAreValid && noRepeatedMonths }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {

        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo_quri),
            contentDescription = "Logo Quri",
            modifier = Modifier
                .height(140.dp)
                .padding(bottom = 16.dp)
        )

        // Botón principal "Añadir objetivo"
        OutlinedButton(
            onClick = { /* opcional */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = boxShape,
            border = BorderStroke(2.dp, Color.Black),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Text("Añadir objetivo", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Objetivo anual + monto
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BoxLabel(
                text = "Objetivo Anual",
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )

            OutlinedTextField(
                value = annualAmount,
                onValueChange = {
                    annualAmount = it.filter(Char::isDigit)
                    savedOk = false // ✅ si cambia algo, ya no consideramos “guardado”
                },
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp),
                singleLine = true,
                shape = boxShape,
                textStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = outlinedBoxColors(),
                isError = !annualIsValid
            )
        }

        if (!annualIsValid) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "El objetivo anual debe ser mayor que 0.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Título sección mensual
        BoxLabel(
            text = "Objetivo mensual",
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Headers Mes / Objetivo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BoxLabel(
                text = "Mes",
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            )
            BoxLabel(
                text = "Objetivo",
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lista dinámica
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(
                items = rows,
                key = { _, item -> item.id }
            ) { index, item ->

                val usedByOthers = rows
                    .mapIndexedNotNull { i, r -> if (i != index) r.month else null }
                    .toSet()

                MonthlyGoalDynamicRow(
                    months = months,
                    selectedMonth = item.month,
                    usedMonths = usedByOthers,
                    onMonthSelected = { newMonth ->
                        rows[index] = rows[index].copy(month = newMonth)
                        savedOk = false
                    },
                    goalValue = item.goal,
                    onGoalChange = { newGoal ->
                        rows[index] = rows[index].copy(goal = newGoal.filter(Char::isDigit))
                        savedOk = false
                    },
                    onAddAfter = {
                        rows.add(MonthlyGoalRow())
                        savedOk = false
                    },
                    onRemove = {
                        if (rows.size > 1) rows.removeAt(index)
                        savedOk = false
                    },
                    canRemove = rows.size > 1,
                    showRowErrors = message != null
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!rowsAreValid && message != null) {
            Text(
                text = "Completa todas las filas: mes y objetivo (mayor que 0).",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (!noRepeatedMonths && message != null) {
            Text(
                text = "No puedes repetir meses. Elige meses distintos.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        message?.let {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ✅ Guardar (persistencia) — ahora SOLO guarda, no navega
        OutlinedButton(
            onClick = {
                message = null

                if (!formIsValid) {
                    savedOk = false
                    message = "Revisa los campos antes de guardar."
                    return@OutlinedButton
                }

                scope.launch {
                    saveGoalsToDataStore(
                        context = context,
                        annualAmount = annualAmount,
                        rows = rows.toList()
                    )
                    savedOk = true
                    message = "Guardado correctamente ✅"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = boxShape,
            border = BorderStroke(2.dp, Color.Black),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ✅ NUEVO: Botón “Continuar / Siguiente”
        OutlinedButton(
            onClick = onNavigateHome,
            enabled = savedOk, // ✅ solo cuando ya guardó
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = boxShape,
            border = BorderStroke(2.dp, Color.Black),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black,
                disabledContainerColor = Color.White,
                disabledContentColor = Color.LightGray
            )
        ) {
            Text("Continuar")
        }
    }
}

@Composable
private fun MonthlyGoalDynamicRow(
    months: List<String>,
    selectedMonth: String?,
    usedMonths: Set<String?>,
    onMonthSelected: (String) -> Unit,
    goalValue: String,
    onGoalChange: (String) -> Unit,
    onAddAfter: () -> Unit,
    onRemove: () -> Unit,
    canRemove: Boolean,
    showRowErrors: Boolean
) {
    val boxShape = RoundedCornerShape(0.dp)
    var expanded by remember { mutableStateOf(false) }

    val monthOk = !selectedMonth.isNullOrBlank()
    val goalOk = goalValue.toIntOrNull()?.let { it > 0 } == true

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedMonth ?: "",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Selecciona") },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
                    .height(44.dp),
                singleLine = true,
                shape = boxShape,
                textStyle = TextStyle(fontSize = 16.sp),
                colors = outlinedBoxColors(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                isError = showRowErrors && !monthOk
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                months.forEach { m ->
                    val alreadyUsed = usedMonths.contains(m)
                    DropdownMenuItem(
                        text = { Text(if (alreadyUsed) "$m (usado)" else m) },
                        enabled = !alreadyUsed || selectedMonth == m,
                        onClick = {
                            if (!alreadyUsed || selectedMonth == m) {
                                onMonthSelected(m)
                                expanded = false
                            }
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = goalValue,
            onValueChange = onGoalChange,
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            placeholder = { Text("0") },
            singleLine = true,
            shape = boxShape,
            textStyle = TextStyle(fontSize = 16.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = outlinedBoxColors(),
            isError = showRowErrors && !goalOk
        )

        OutlinedButton(
            onClick = onAddAfter,
            modifier = Modifier.height(44.dp),
            shape = boxShape,
            border = BorderStroke(2.dp, Color.Black),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            contentPadding = PaddingValues(horizontal = 10.dp)
        ) { Text("+") }

        OutlinedButton(
            onClick = onRemove,
            enabled = canRemove,
            modifier = Modifier.height(44.dp),
            shape = boxShape,
            border = BorderStroke(2.dp, Color.Black),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Black,
                disabledContainerColor = Color.White,
                disabledContentColor = Color.LightGray
            ),
            contentPadding = PaddingValues(horizontal = 10.dp)
        ) { Text("X") }
    }
}

@Composable
private fun BoxLabel(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .border(BorderStroke(2.dp, Color.Black))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.Black, fontSize = 16.sp)
    }
}

@Composable
private fun outlinedBoxColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color.Black,
    unfocusedBorderColor = Color.Black,
    cursorColor = Color.Black,
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

private suspend fun saveGoalsToDataStore(
    context: Context,
    annualAmount: String,
    rows: List<MonthlyGoalRow>
) {
    val payload = buildString {
        append("annual=")
        append(annualAmount)
        rows.forEach { row ->
            val m = row.month?.trim().orEmpty()
            val g = row.goal.trim()
            append("|")
            append(m)
            append("=")
            append(g)
        }
    }

    context.dataStore.edit { prefs ->
        prefs[KEY_GOALS] = payload
    }
}

@Preview(showBackground = true)
@Composable
private fun AddGoalScreenPreview() {
    MaterialTheme { AddGoalScreen(onNavigateHome = {}) }
}
