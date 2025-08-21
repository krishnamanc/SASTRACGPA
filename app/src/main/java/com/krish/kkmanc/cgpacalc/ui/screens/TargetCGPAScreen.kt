package com.krish.kkmanc.cgpacalc.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.krish.kkmanc.cgpacalc.R
import com.krish.kkmanc.cgpacalc.data.repository.PreferencesRepository
import com.krish.kkmanc.cgpacalc.ui.components.GradientCard
import com.krish.kkmanc.cgpacalc.ui.components.ResultCard
import com.krish.kkmanc.cgpacalc.utils.CalculationUtils

@Composable
fun TargetCGPAScreen(
    preferencesRepository: PreferencesRepository,
    modifier: Modifier = Modifier
) {
    var nextSemesterCredits by remember { mutableStateOf("") }
    var targetCgpa by remember { mutableStateOf("") }
    var requiredSgpa by remember { mutableDoubleStateOf(0.0) }
    var showResult by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    
    val currentCgpa by preferencesRepository.currentCgpa.collectAsState(initial = 0.0)
    val currentCredits by preferencesRepository.currentCredits.collectAsState(initial = 0)
    val numberOfSemesters by preferencesRepository.numberOfSemesters.collectAsState(initial = 0)
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GradientCard {
                Text(
                    text = stringResource(R.string.target_cgpa),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Calculate required SGPA for next semester",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        if (numberOfSemesters == 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = stringResource(R.string.set_cgpa_first),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Current Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Current CGPA",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CalculationUtils.formatGpa(currentCgpa),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            Column {
                                Text(
                                    text = "Current Credits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = currentCredits.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Target Calculation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        OutlinedTextField(
                            value = nextSemesterCredits,
                            onValueChange = { 
                                nextSemesterCredits = it
                                showResult = false
                                showError = false
                            },
                            label = { Text(stringResource(R.string.next_semester_credits)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        OutlinedTextField(
                            value = targetCgpa,
                            onValueChange = { newValue ->
                                val filteredValue = newValue.filter { it.isDigit() || it == '.' }
                                if (filteredValue.count { it == '.' } <= 1) {
                                    targetCgpa = filteredValue
                                }
                                showResult = false
                                showError = false
                            },
                            label = { Text(stringResource(R.string.target_cgpa_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            item {
                Button(
                    onClick = {
                        val credits = nextSemesterCredits.toIntOrNull()
                        val target = targetCgpa.toDoubleOrNull()
                        
                        if (credits != null && target != null && credits > 0 && target > 0) {
                            requiredSgpa = CalculationUtils.calculateRequiredSgpaForTarget(
                                currentCgpa = currentCgpa,
                                currentCredits = currentCredits,
                                nextSemesterCredits = credits,
                                targetCgpa = target
                            )
                            showResult = true
                            showError = false
                        } else {
                            showError = true
                            showResult = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.calculate),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            
            if (showError) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.fill_required_details),
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            if (showResult) {
                item {
                    AnimatedVisibility(
                        visible = showResult,
                        enter = slideInVertically() + fadeIn(),
                        exit = slideOutVertically() + fadeOut()
                    ) {
                        ResultCard {
                            Text(
                                text = "Required SGPA: ${CalculationUtils.formatGpa(requiredSgpa)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (requiredSgpa <= 10.0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                            
                            if (requiredSgpa > 10.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "⚠️ Required SGPA exceeds maximum (10.0). Target may not be achievable.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

