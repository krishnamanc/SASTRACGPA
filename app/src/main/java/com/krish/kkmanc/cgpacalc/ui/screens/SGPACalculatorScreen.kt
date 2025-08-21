package com.krish.kkmanc.cgpacalc.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.krish.kkmanc.cgpacalc.R
import com.krish.kkmanc.cgpacalc.data.model.Grade
import com.krish.kkmanc.cgpacalc.data.model.Subject
import com.krish.kkmanc.cgpacalc.data.repository.PreferencesRepository
import com.krish.kkmanc.cgpacalc.ui.components.CustomDropdown
import com.krish.kkmanc.cgpacalc.ui.components.GradientCard
import com.krish.kkmanc.cgpacalc.ui.components.NumberDropdown
import com.krish.kkmanc.cgpacalc.ui.components.ResultCard
import com.krish.kkmanc.cgpacalc.utils.CalculationUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun SGPACalculatorScreen(
    preferencesRepository: PreferencesRepository,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    var numberOfSubjects by remember { mutableIntStateOf(1) }
    var subjects by rememberSaveable { mutableStateOf(List(8) { Subject() }) }
    var sgpa by remember { mutableDoubleStateOf(0.0) }
    var cgpa by remember { mutableDoubleStateOf(0.0) }
    var showResults by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    
    val semesters by preferencesRepository.getSemesters().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    
    val welcomeMessageShown by preferencesRepository.welcomeMessageShown.collectAsState(initial = false)
    var showWelcomeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val isWelcomeMessageShown = preferencesRepository.welcomeMessageShown.first()
        if (semesters.isEmpty() && !isWelcomeMessageShown) {
            showWelcomeDialog = true
        }
    }

    if (showWelcomeDialog) {
        AlertDialog(
            onDismissRequest = { /* Do nothing, force user to click Go Now */ },
            title = { Text(stringResource(R.string.welcome_title)) },
            text = { Text(stringResource(R.string.welcome_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            preferencesRepository.setWelcomeMessageShown(true)
                        }
                        showWelcomeDialog = false
                        navController.navigate(Screen.CGPAManager.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                ) {
                    Text(stringResource(R.string.go_now))
                }
            }
        )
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
                    text = stringResource(R.string.sgpa_calculator),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Calculate your current sem SGPA",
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
                        label = stringResource(R.string.number_of_subjects),
                        selectedValue = numberOfSubjects,
                        range = 1..8,
                        onValueChange = { 
                            numberOfSubjects = it
                            showResults = false
                        }
                    )
                }
            }
        }
        
        itemsIndexed(subjects.take(numberOfSubjects)) { index, subject ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Subject ${index + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NumberDropdown(
                            label = stringResource(R.string.credits),
                            selectedValue = subject.credits,
                            range = 0..6,
                            onValueChange = { credits ->
                                subjects = subjects.toMutableList().apply {
                                    this[index] = subject.copy(credits = credits)
                                }
                                showResults = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        
                        CustomDropdown(
                            label = stringResource(R.string.grade),
                            selectedValue = subject.grade?.displayName ?: "",
                            options = Grade.getAllGrades(),
                            onValueChange = { gradeString ->
                                val grade = Grade.fromString(gradeString)
                                subjects = subjects.toMutableList().apply {
                                    this[index] = subject.copy(grade = grade)
                                }
                                showResults = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        
        item {
            Button(
                onClick = {
                    val validSubjects = subjects.take(numberOfSubjects).filter { it.isValid() }
                    if (validSubjects.size == numberOfSubjects) {
                        sgpa = CalculationUtils.calculateSgpa(validSubjects)
                        cgpa = CalculationUtils.calculateCgpaWithCurrentSemester(semesters, validSubjects)
                        showResults = true
                        showError = false
                    } else {
                        showError = true
                        showResults = false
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
                        text = stringResource(R.string.enter_valid_details),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        if (showResults) {
            item {
                AnimatedVisibility(
                    visible = showResults,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResultCard {
                            Text(
                                text = "SGPA: ${CalculationUtils.formatGpa(sgpa)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        ResultCard {
                            Text(
                                text = "CGPA: ${CalculationUtils.formatGpa(cgpa)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
