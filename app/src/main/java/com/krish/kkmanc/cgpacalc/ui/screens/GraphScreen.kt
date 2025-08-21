package com.krish.kkmanc.cgpacalc.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.barchart.BarChart
import co.yml.charts.ui.barchart.models.BarChartData
import co.yml.charts.ui.barchart.models.BarData
import com.krish.kkmanc.cgpacalc.R
import com.krish.kkmanc.cgpacalc.data.repository.PreferencesRepository
import com.krish.kkmanc.cgpacalc.ui.components.GradientCard
import com.krish.kkmanc.cgpacalc.ui.theme.SastraBlue
import com.krish.kkmanc.cgpacalc.ui.theme.SastraLightBlue

@Composable
fun GraphScreen(
    preferencesRepository: PreferencesRepository,
    modifier: Modifier = Modifier
) {
    val semesters by preferencesRepository.getSemesters().collectAsState(initial = emptyList())
    
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GradientCard {
                Text(
                    text = stringResource(R.string.graph),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Visualize your SGPA progression across semesters",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        if (semesters.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.update_sems_first),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "SGPA Progression",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        val barData = semesters.mapIndexed { index, semester ->
                            BarData(
                                point = Point(index.toFloat(), semester.sgpa.toFloat()),
                                color = SastraBlue,
                                label = "Sem ${semester.semesterNumber}"
                            )
                        }
                        
                        val xAxisData = AxisData.Builder()
                            .axisStepSize(100.dp)
                            .backgroundColor(Color.Transparent)
                            .steps(semesters.size - 1)
                            .labelData { index ->
                                if (index < semesters.size) "Sem ${index + 1}" else ""
                            }
                            .labelAndAxisLinePadding(15.dp)
                            .build()
                        
                        val yAxisData = AxisData.Builder()
                            .steps(10)
                            .backgroundColor(Color.Transparent)
                            .labelAndAxisLinePadding(20.dp)
                            .labelData { index ->
                                index.toString()
                            }
                            .build()
                        
                        val barChartData = BarChartData(
                            chartData = barData,
                            xAxisData = xAxisData,
                            yAxisData = yAxisData,
                            backgroundColor = Color.Transparent
                        )
                        
                        BarChart(
                            modifier = Modifier.fillMaxSize(),
                            barChartData = barChartData
                        )
                    }
                }
            }
            
            // Statistics Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Statistics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        val maxSgpa = semesters.maxOfOrNull { it.sgpa } ?: 0.0
                        val minSgpa = semesters.minOfOrNull { it.sgpa } ?: 0.0
                        val avgSgpa = semesters.map { it.sgpa }.average()
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatisticItem(
                                label = "Highest SGPA",
                                value = String.format("%.2f", maxSgpa),
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatisticItem(
                                label = "Lowest SGPA",
                                value = String.format("%.2f", minSgpa),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            StatisticItem(
                                label = "Average SGPA",
                                value = String.format("%.2f", avgSgpa),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

