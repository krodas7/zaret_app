package com.example.telecomtechnologies.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsHomeScreen(navController: NavController, onOpenDrawer: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tipos de Reportes") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { navController.navigate("reports_nokia_list") }
                ) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Router, contentDescription = null) },
                        headlineContent = { Text("Routers Nokia Tigo", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Instalaciones y reportes de routers Nokia") }
                    )
                }
            }
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { navController.navigate("reports_ericsson_list") }
                ) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Wifi, contentDescription = null) },
                        headlineContent = { Text("Enlaces Ericsson Tigo", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Reportes de instalación y pruebas de enlaces") }
                    )
                }
            }
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { navController.navigate("reports_ran_list") }
                ) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Assignment, contentDescription = null) },
                        headlineContent = { Text("Radiobases n78 Nokia", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Instalaciones RAN y evidencias fotográficas") }
                    )
                }
            }
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { navController.navigate("reports_metro_celdas_list") }
                ) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Wifi, contentDescription = null) },
                        headlineContent = { Text("Metro Celdas Nokia", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Instalaciones Metro Celdas y evidencias fotográficas") }
                    )
                }
            }
        }
    }
}


