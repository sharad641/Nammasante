package com.example.nimmaguru123.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nimmaguru123.R
import com.example.nimmaguru123.ui.components.*
import com.example.nimmaguru123.ui.viewmodel.MentorViewModel
import kotlinx.coroutines.launch

@Composable
fun BecomeGuruScreen(
    viewModel: MentorViewModel,
    onSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Technology") }
    
    val categories = listOf("Technology", "Agriculture", "Business", "Education", "Arts")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            GradientHeader(
                title = stringResource(id = R.string.become_guru),
                subtitle = "Share your knowledge with your community."
            )

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(id = R.string.full_name),
                    leadingIcon = Icons.Default.Person
                )

                AppTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = stringResource(id = R.string.subject_expertise),
                    leadingIcon = Icons.Default.Book
                )

                AppTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = stringResource(id = R.string.village_city),
                    leadingIcon = Icons.Default.LocationOn
                )

                AppTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = stringResource(id = R.string.experience_years),
                    leadingIcon = Icons.Default.Work
                )

                AppTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = stringResource(id = R.string.phone_number),
                    leadingIcon = Icons.Default.Phone
                )

                Text(
                    text = stringResource(id = R.string.category),
                    style = MaterialTheme.typography.titleMedium
                )

                // Category selection using Row of Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.drop(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    text = stringResource(id = R.string.submit_registration),
                    onClick = {
                        viewModel.registerMentor(
                            name = name,
                            subject = subject,
                            village = village,
                            category = category,
                            experience = experience,
                            phone = phone,
                            onSuccess = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Registration Successful! Admin will review.")
                                    name = ""
                                    subject = ""
                                    village = ""
                                    experience = ""
                                    phone = ""
                                    onSuccess()
                                }
                            }
                        )
                    },
                    enabled = name.isNotBlank() && subject.isNotBlank() && phone.length >= 10,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}
