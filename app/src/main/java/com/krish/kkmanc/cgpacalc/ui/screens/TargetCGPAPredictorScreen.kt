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
import com.krish.kkmanc.cgpacalc.ui.components.CustomDropdown
import com.krish.kkmanc.cgpacalc.ui.components.GradientCard
import com.krish.kkmanc.cgpacalc.ui.components.ResultCard
import com.krish.kkmanc.cgpacalc.utils.CalculationUtils

@Composable
fun TargetCGPAPredictorScreen(
    preferencesRepository: PreferencesRepository,
    modifier: Modifier = Modifier
) {
    var totalSemesters by remember { mutableStateOf("8") }
    var totalCredits by remember { mutableStateOf("") }
    var targetCgpa by remember { mutableStateOf("") }
    var requiredAverageSgpa by remember { mutableDoubleStateOf(0.0) }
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
                    text = "Target CGPA Predictor",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Predict required SGPA for remaining semesters to achieve final target CGPA",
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
                        
                        CustomDropdown(
                            label = "Total Semesters",
                            selectedValue = totalSemesters,
                            options = listOf("8", "9", "10"),
                            onValueChange = { 
                                totalSemesters = it
                                showResult = false
                                showError = false
                            }
                        )
                        
                        OutlinedTextField(
                            value = totalCredits,
                            onValueChange = { 
                                totalCredits = it
                                showResult = false
                                showError = false
                            },
                            label = { Text(stringResource(R.string.total_credits)) },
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
                        val credits = totalCredits.toIntOrNull()
                        val target = targetCgpa.toDoubleOrNull()
                        
                        if (credits != null && target != null && credits > currentCredits && target > 0) {
                            requiredAverageSgpa = CalculationUtils.calculateRequiredAverageSgpaForTarget(
                                currentCgpa = currentCgpa,
                                currentCredits = currentCredits,
                                totalCredits = credits,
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
                                text = "Required Average SGPA: ${CalculationUtils.formatGpa(requiredAverageSgpa)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (requiredAverageSgpa <= 10.0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                            
                            if (requiredAverageSgpa > 10.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "⚠️ Required average SGPA exceeds maximum (10.0). Target may not be achievable.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (requiredAverageSgpa < 0.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "✅ Target already achieved! You can maintain any positive SGPA.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



