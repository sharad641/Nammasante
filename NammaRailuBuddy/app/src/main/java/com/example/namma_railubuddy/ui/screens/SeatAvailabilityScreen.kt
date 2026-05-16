package com.example.namma_railubuddy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Search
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
fun SeatAvailabilityScreen(navController: NavHostController) {
    var trainInput by remember { mutableStateOf("") }
    var showResults by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Seat Availability", fontWeight = FontWeight.Bold) },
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
                    Text("Check Availability", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = trainInput,
                        onValueChange = { trainInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Train Name or Number") },
                        placeholder = { Text("e.g. 12678") },
                        leadingIcon = { Icon(Icons.Default.Chair, null) },
                        shape = RoundedCornerShape(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = "25 Oct 2024",
                            onValueChange = {},
                            modifier = Modifier.weight(1f),
                            label = { Text("Date") },
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, null) },
                            shape = RoundedCornerShape(16.dp)
                        )
                        OutlinedTextField(
                            value = "General",
                            onValueChange = {},
                            modifier = Modifier.weight(1f),
                            label = { Text("Quota") },
                            readOnly = true,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { showResults = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Search, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Availability")
                    }
                }
            }

            if (showResults) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("Available Classes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf(
                        SeatClassInfo("Sleeper (SL)", "Available", "245", Color(0xFF2E7D32)),
                        SeatClassInfo("3rd AC (3A)", "Available", "42", Color(0xFF2E7D32)),
                        SeatClassInfo("2nd AC (2A)", "RAC", "12", Color(0xFFFFA000)),
                        SeatClassInfo("1st AC (1A)", "WL", "5", Color(0xFFD32F2F))
                    )) { info ->
                        SeatAvailabilityItem(info)
                    }
                }
            }
        }
    }
}

data class SeatClassInfo(val className: String, val status: String, val count: String, val color: Color)

@Composable
fun SeatAvailabilityItem(info: SeatClassInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(info.className, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Last updated 5 mins ago", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(info.status, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = info.color)
                Text(info.count, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = info.color)
            }
        }
    }
}
