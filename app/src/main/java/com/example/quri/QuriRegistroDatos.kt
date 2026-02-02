package com.example.quri

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// ✅ Un solo DataStore para toda la app
val Context.dataStore by preferencesDataStore(name = "quri_prefs")

// ✅ Keys compartidas
val KEY_INGRESOS = stringPreferencesKey("ingresos_v1")
val KEY_GASTOS = stringPreferencesKey("gastos_v1")

// (Ya la usas en PrimerObjetivo)
val KEY_GOALS = stringPreferencesKey("monthly_goals_v1")
