package com.invent.ui.machines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.invent.data.model.MaintenanceLog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineDetailScreen(
    machineId: String,
    viewModel: MachineViewModel,
    onNavigateBack: () -> Unit,
    onAddLog: (String) -> Unit
) {

    val detailState by viewModel.machineDetails.collectAsStateWithLifecycle()

    LaunchedEffect(machineId) {
        viewModel.loadMachineDetails(machineId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Machine Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.refreshMachineStatusFromEsp(machineId)
                    }) {
                        Icon(Icons.Default.Refresh, "Refresh Status")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddLog(machineId) }) {
                Icon(Icons.Default.Add, "Add Log")
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (val state = detailState) {

                is MachineDetailUiState.Loading ->
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )

                is MachineDetailUiState.Error ->
                    Text(
                        state.message,
                        modifier = Modifier.align(Alignment.Center)
                    )

                is MachineDetailUiState.Success -> {

                    val machine = state.machine
                    val logs = state.logs
                    val dateFormat =
                        remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // -------- MAIN INFO CARD --------

                        item {
                            Card {
                                Column(Modifier.padding(16.dp)) {

                                    Text(
                                        machine.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "ID: ${machine.id}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(Modifier.height(16.dp))

                                    InfoRow("Type", machine.type)
                                    InfoRow("Location", machine.location)

                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Status",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        StatusChip(machine.currentStatus)
                                    }
                                }
                            }
                        }

                        // -------- HEALTH CARD --------

                        item {
                            Card {
                                Column(Modifier.padding(16.dp)) {

                                    Text(
                                        "Machine Health",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(Modifier.height(16.dp))

                                    InfoRow("Uptime", "98.5%")

                                    InfoRow(
                                        "Last Serviced",
                                        state.lastServiced?.let {
                                            dateFormat.format(it)
                                        } ?: "N/A"
                                    )
                                }
                            }
                        }

                        // -------- HISTORY TITLE --------

                        item {
                            Text(
                                "Maintenance History",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        // -------- LOGS --------

                        if (logs.isEmpty()) {
                            item {
                                Text("No maintenance logs recorded.")
                            }
                        } else {
                            items(logs, key = { it.id }) { log ->
                                MaintenanceLogItem(log)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- INFO ROW ----------------

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
        Text(value)
    }
}

// ---------------- LOG ITEM ----------------

@Composable
fun MaintenanceLogItem(log: MaintenanceLog) {

    val dateFormat =
        remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    val icon = when (log.maintenanceType.lowercase()) {
        "repair" -> Icons.Default.Build
        "routine check" -> Icons.Default.Event
        else -> Icons.Default.Science
    }

    Card {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = log.maintenanceType,
                modifier = Modifier.padding(end = 16.dp)
            )

            Column {

                Text(
                    log.maintenanceType,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    log.description,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "By: ${log.performedBy}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    dateFormat.format(Date(log.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!log.synced) {
                    Text(
                        "Not Synced",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
