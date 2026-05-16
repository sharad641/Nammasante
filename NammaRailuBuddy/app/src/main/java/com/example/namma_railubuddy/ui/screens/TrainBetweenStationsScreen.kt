package com.example.namma_railubuddy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.namma_railubuddy.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainBetweenStationsScreen(navController: NavHostController) {
    var fromStation by remember { mutableStateOf("") }
    var toStation by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }

    val mockTrains = listOf(
        TrainResult("12678", "Intercity Exp", "06:15", "12:30", "6h 15m", "Daily"),
        TrainResult("16022", "Kaveri Express", "23:50", "06:45", "6h 55m", "Daily"),
        TrainResult("12008", "Shatabdi Exp", "16:25", "21:25", "5h 00m", "Except Tue"),
        TrainResult("22625", "Double Decker", "14:30", "20:30", "6h 00m", "Daily")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Trains Between Stations", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = fromStation,
                                onValueChange = { fromStation = it },
                                label = { Text("From Station") },
                                placeholder = { Text("e.g. SBC") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = toStation,
                                onValueChange = { toStation = it },
                                label = { Text("To Station") },
                                placeholder = { Text("e.g. MAS") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        
                        IconButton(
                            onClick = {
                                val temp = fromStation
                                fromStation = toStation
                                toStation = temp
                            },
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.CompareArrows, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { if(fromStation.isNotEmpty() && toStation.isNotEmpty()) showResults = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Search, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find Trains")
                    }
                }
            }

            if (showResults) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Found ${mockTrains.size} Trains",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(mockTrains) { train ->
                        TrainResultItem(train) {
                            navController.navigate(Screen.LiveStatus.createRoute(train.number))
                        }
                    }
                }
            }
        }
    }
}

data class TrainResult(
    val number: String,
    val name: String,
    val departure: String,
    val arrival: String,
    val duration: String,
    val runsOn: String
)

@Composable
fun TrainResultItem(train: TrainResult, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(train.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(train.number, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        train.runsOn,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(train.departure, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text("Departure", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(train.duration, style = MaterialTheme.typography.labelSmall)
                    Box(modifier = Modifier.width(60.dp).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    Icon(Icons.Default.DirectionsTransit, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(train.arrival, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text("Arrival", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
