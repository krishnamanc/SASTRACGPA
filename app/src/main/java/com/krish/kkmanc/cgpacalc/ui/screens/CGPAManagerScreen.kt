package com.krish.kkmanc.cgpacalc.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.krish.kkmanc.cgpacalc.R
import com.krish.kkmanc.cgpacalc.data.model.Semester
import com.krish.kkmanc.cgpacalc.data.repository.PreferencesRepository
import com.krish.kkmanc.cgpacalc.ui.components.GradientCard
import com.krish.kkmanc.cgpacalc.ui.components.NumberDropdown
import com.krish.kkmanc.cgpacalc.ui.components.ResultCard
import com.krish.kkmanc.cgpacalc.utils.CalculationUtils
import kotlinx.coroutines.launch

@Composable
fun CGPAManagerScreen(
    preferencesRepository: PreferencesRepository,
    modifier: Modifier = Modifier
) {
    var numberOfSemesters by remember { mutableIntStateOf(0) }
    var semesters by remember { mutableStateOf(MutableList(10) { Semester(it + 1) }) }
    var showError by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var currentCgpa by remember { mutableDoubleStateOf(0.0) }

    // State to hold the raw string inputs for the TextFields
    var creditInputStrings by remember { mutableStateOf(List(10) { "" }) }
    var sgpaInputStrings by remember { mutableStateOf(List(10) { "" }) }

    val savedSemesters by preferencesRepository.getSemesters().collectAsState(initial = emptyList())
    val savedCgpa by preferencesRepository.currentCgpa.collectAsState(initial = 0.0)
    val scope = rememberCoroutineScope()

    // Load saved data
    LaunchedEffect(Unit) {
        if (savedSemesters.isNotEmpty()) {
            numberOfSemesters = savedSemesters.size
            val newCreditStrings = creditInputStrings.toMutableList()
            val newSgpaStrings = sgpaInputStrings.toMutableList()
            val newSemesters = semesters.toMutableList() // Create a mutable copy

            savedSemesters.forEachIndexed { index, semester ->
                if (index < newSemesters.size) { // Use newSemesters
                    newSemesters[index] = semester // Modify the mutable copy
                    newCreditStrings[index] = if (semester.credits > 0) semester.credits.toString() else ""
                    newSgpaStrings[index] = if (semester.sgpa > 0.0) semester.sgpa.toString() else ""
                }
            }
            creditInputStrings = newCreditStrings
            sgpaInputStrings = newSgpaStrings
            semesters = newSemesters // Assign the modified mutable list back to the state
            currentCgpa = savedCgpa
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GradientCard {
                Text(
                    text = stringResource(R.string.cgpa_manager),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Manage your sem CGPA data till now",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    NumberDropdown(
                        label = stringResource(R.string.number_of_semesters),
                        selectedValue = numberOfSemesters,
                        range = 0..10,
                        onValueChange = {
                            numberOfSemesters = it
                            showError = false
                            showSuccess = false
                            // Optionally, clear inputs for semesters beyond the new count
                            val currentCredits = creditInputStrings.toMutableList()
                            val currentSgpas = sgpaInputStrings.toMutableList()
                            val currentSemesters = semesters.toMutableList()
                            for(i in it until 10) {
                                currentCredits[i] = ""
                                currentSgpas[i] = ""
                                currentSemesters[i] = currentSemesters[i].copy(credits = 0, sgpa = 0.0)
                            }
                            creditInputStrings = currentCredits
                            sgpaInputStrings = currentSgpas
                            semesters = currentSemesters
                        }
                    )
                }
            }
        }

        itemsIndexed(semesters.take(numberOfSemesters)) { index, semester ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Semester ${index + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = creditInputStrings[index],
                            onValueChange = { value ->
                                val newCreditStrings = creditInputStrings.toMutableList()
                                newCreditStrings[index] = value
                                creditInputStrings = newCreditStrings

                                val parsedCredits = value.toIntOrNull()
                                semesters = semesters.toMutableList().apply {
                                    this[index] = semester.copy(credits = parsedCredits ?: 0)
                                }
                                showError = false
                                showSuccess = false
                            },
                            label = { Text(stringResource(R.string.credits)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = sgpaInputStrings[index],
                            onValueChange = { value ->
                                val newSgpaStrings = sgpaInputStrings.toMutableList()
                                newSgpaStrings[index] = value
                                sgpaInputStrings = newSgpaStrings
                                
                                val parsedSgpa = value.toDoubleOrNull()
                                semesters = semesters.toMutableList().apply {
                                     // Only update sgpa if it's a valid double or empty (which defaults to 0.0)
                                    this[index] = semester.copy(sgpa = parsedSgpa ?: 0.0)
                                }
                                showError = false
                                showSuccess = false
                            },
                            label = { Text(stringResource(R.string.sgpa)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val validSemesters = semesters.take(numberOfSemesters).filter { it.isValid() }
                    if (validSemesters.size == numberOfSemesters || numberOfSemesters == 0) {
                        scope.launch {
                            preferencesRepository.saveSemesterData(validSemesters)
                            currentCgpa = if (validSemesters.isNotEmpty()) {
                                CalculationUtils.calculateCgpa(validSemesters)
                            } else {
                                0.0
                            }
                            showSuccess = true
                            showError = false
                        }
                    } else {
                        showError = true
                        showSuccess = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = stringResource(R.string.save),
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
                        text = stringResource(R.string.enter_all_details),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (showSuccess) {
            item {
                AnimatedVisibility(
                    visible = showSuccess,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "${stringResource(R.string.saved)} Current CGPA: ${CalculationUtils.formatGpa(currentCgpa)}",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (currentCgpa > 0.0) {
            item {
                ResultCard {
                    Text(
                        text = "Current CGPA: ${CalculationUtils.formatGpa(currentCgpa)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
