// File: app/src/main/java/com/invent/ui/dashboard/DashboardScreen.kt
package com.invent.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.invent.ui.machines.MachineViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.invent.data.model.MaintenanceLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MachineViewModel = hiltViewModel(),
    onNavigateToFilteredList: (String) -> Unit
) {
    val state by viewModel.dashboardState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Dashboard") }) }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Stats Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DashboardStatCard(
                            label = "Operating",
                            count = state.operatingCount,
                            onClick = { onNavigateToFilteredList("Working") },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardStatCard(
                            label = "Needs Service",
                            count = state.needsMaintenanceCount,
                            onClick = { onNavigateToFilteredList("Needs Maintenance") },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardStatCard(
                            label = "Out of Service",
                            count = state.outOfServiceCount,
                            onClick = { onNavigateToFilteredList("Out of Service") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Recent Activity Section
                item {
                    Text(
                        "Recent Maintenance Logs",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                if (state.recentLogs.isEmpty()) {
                    item {
                        Text("No recent maintenance logs found.")
                    }
                } else {
                    items(state.recentLogs) { log ->
                        RecentLogItem(log)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardStatCard(
    label: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun RecentLogItem(log: MaintenanceLog) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Build, contentDescription = "Maintenance")
            Column {
                Text(log.description, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    "Machine: ${log.machineId} • By: ${log.performedBy}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    dateFormat.format(Date(log.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}