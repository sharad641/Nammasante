package com.example.namma_railubuddy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationLiveBoardScreen(navController: NavHostController) {
    var stationQuery by remember { mutableStateOf("") }
    var showBoard by remember { mutableStateOf(false) }

    val mockTrains = listOf(
        LiveBoardTrain("12678", "Intercity Exp", "15:20", "15:25", "4", "On Time"),
        LiveBoardTrain("16022", "Kaveri Express", "15:45", "15:50", "2", "Late 10m"),
        LiveBoardTrain("22625", "SBC-MAS Double Decker", "16:00", "16:05", "1", "On Time"),
        LiveBoardTrain("12609", "Mysore Express", "16:30", "16:35", "5", "On Time"),
        LiveBoardTrain("16532", "Golconda Express", "17:10", "17:15", "3", "Late 25m")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Live Station Board", fontWeight = FontWeight.Bold) },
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
            // Station Input
            OutlinedTextField(
                value = stationQuery,
                onValueChange = { stationQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter Station Name or Code") },
                leadingIcon = { Icon(Icons.Default.Business, null) },
                trailingIcon = {
                    IconButton(onClick = { if (stationQuery.isNotEmpty()) showBoard = true }) {
                        Icon(Icons.Default.Search, null)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (showBoard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Trains in next 4 hours",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilterChip(
                        selected = true,
                        onClick = { },
                        label = { Text("4 Hours") },
                        leadingIcon = { Icon(Icons.Default.Timer, null, modifier = Modifier.size(18.dp)) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(mockTrains) { train ->
                        LiveBoardItem(train)
                    }
                }
            } else {
                // Placeholder
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Business,
                        null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Search for a station to see upcoming trains",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

data class LiveBoardTrain(
    val number: String,
    val name: String,
    val arrival: String,
    val departure: String,
    val platform: String,
    val status: String
)

@Composable
fun LiveBoardItem(train: LiveBoardTrain) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = train.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = train.number,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "PF ${train.platform}",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = train.status,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (train.status == "On Time") Color(0xFF2E7D32) else Color(0xFFD32F2F),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = train.arrival,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Dep: ${train.departure}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
