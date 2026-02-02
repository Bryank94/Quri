package com.example.quri

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomBar(navController: NavHostController) {

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val selectedIndex = when (currentRoute) {
        Routes.SUMMARY -> 0
        Routes.PROGRESS -> 1
        Routes.ADD -> 2
        Routes.HISTORY -> 3
        Routes.GOALS -> 4
        else -> 0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        BottomIconItem(
            selected = selectedIndex == 0,
            painter = painterResource(id = R.drawable.resumen)
        ) {
            navController.navigate(Routes.SUMMARY) { launchSingleTop = true }
        }

        BottomIconItem(
            selected = selectedIndex == 1,
            painter = painterResource(id = R.drawable.progreso)
        ) {
            navController.navigate(Routes.PROGRESS) { launchSingleTop = true }
        }

        BottomPlusItem(
            selected = selectedIndex == 2
        ) {
            navController.navigate(Routes.ADD) { launchSingleTop = true }
        }

        BottomIconItem(
            selected = selectedIndex == 3,
            painter = painterResource(id = R.drawable.historial)
        ) {
            navController.navigate(Routes.HISTORY) { launchSingleTop = true }
        }

        BottomIconItem(
            selected = selectedIndex == 4,
            painter = painterResource(id = R.drawable.metas)
        ) {
            navController.navigate(Routes.GOALS) { launchSingleTop = true }
        }
    }
}

@Composable
private fun BottomIconItem(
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
private fun BottomPlusItem(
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
