package com.example.certamen2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    private val viewModel: SharedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "client") {
                composable("client") {
                    ClientScreen(viewModel = viewModel, navController = navController)
                }
                composable("dashboard") {
                    DashboardScreen(viewModel = viewModel, navController = navController)
                }
            }
        }
    }
}

@Composable
fun ClientScreen(viewModel: SharedViewModel, navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { viewModel.increment() }) {
            Text("Aumentar")
        }
        Button(onClick = { navController.navigate("dashboard") }) {
            Text("Ir a Dashboard")
        }
    }
}

@Composable
fun DashboardScreen(viewModel: SharedViewModel, navController: NavController) {
    val count by viewModel.count.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    val alert = count >= 10

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Contador: $count",
            fontSize = 32.sp,
            color = if (alert) Color.Red else MaterialTheme.colorScheme.onSurface
        )
        if (alert) {
            Text("Límite alcanzado", color = Color.Red)
            val image = painterResource(id = R.drawable.alert)
            Image(
                painter = image,
                contentDescription = "Alerta"
            )
        }
        Button(onClick = { viewModel.reset() }) {
            Text("Reiniciar")
        }

        Spacer(modifier = Modifier.height(32.dp))

        AlertsChart(alerts = alerts)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver a Cliente")
        }
    }
}

@Composable
fun AlertsChart(alerts: List<Long>, modifier: Modifier = Modifier) {
    val now = System.currentTimeMillis()
    val fiveMinutesInMillis = 5 * 60 * 1000


    val intervalStart = now - fiveMinutesInMillis
    val alertsCount = alerts.count { it >= intervalStart }


    val maxAlertsForScale = 10

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Alertas en los últimos 5 min", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            val barHeight = ((alertsCount.toFloat() / maxAlertsForScale.toFloat()) * 100).coerceAtMost(100f)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(barHeight.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(text = alertsCount.toString())
                Text(text = "Alertas en total", fontSize = 10.sp)
            }
        }
    }
}
