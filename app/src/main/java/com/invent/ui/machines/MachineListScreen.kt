// File: app/src/main/java/com/invent/ui/machines/MachineListScreen.kt
package com.invent.ui.machines

// REMOVED the problematic import for ChipDefaults
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.invent.data.model.Machine
import com.invent.ui.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineListScreen(
    machineViewModel: MachineViewModel,
    authViewModel: AuthViewModel,
    onMachineClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    val machineListState by machineViewModel.machines.collectAsStateWithLifecycle()
    val searchQuery by machineViewModel.searchQuery.collectAsStateWithLifecycle()
    val syncState by machineViewModel.syncState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(syncState) {
        when (val state = syncState) {
            is SyncState.Success -> Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            is SyncState.Error -> Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Machines") },
                actions = {
                    IconButton(onClick = { machineViewModel.syncLogs() }) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload Logs")
                    }
                    IconButton(onClick = { machineViewModel.loadMachines() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // --- Search Bar ---
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { machineViewModel.onSearchQueryChanged(it) },
                label = { Text("Search by name or ID") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // --- Machine List ---
            Box(Modifier.fillMaxSize()) {
                when (val state = machineListState) {
                    is MachineListUiState.Loading ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    is MachineListUiState.Error ->
                        Text(state.message, Modifier.align(Alignment.Center))

                    is MachineListUiState.Success -> {
                        if (state.machines.isEmpty()) {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) { Text("No machines found.") }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.machines, key = { it.id }) { machine ->
                                    MachineListItem(
                                        machine = machine,
                                        onClick = { onMachineClick(machine.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (syncState is SyncState.Syncing) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineListItem(machine: Machine, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                machine.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(machine.type, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = machine.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusChip(status = machine.currentStatus)
            }
        }
    }
}

// --- MODIFIED: This is our new custom StatusChip composable ---
@Composable
fun StatusChip(status: String) {
    // This logic to pick colors remains the same
    val (backgroundColor, contentColor) = when (status.lowercase()) {
        "working" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "needs maintenance" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    // We use a Surface to create the chip's background and shape
    Surface(
        shape = CircleShape,
        color = backgroundColor,
        contentColor = contentColor,
        tonalElevation = 2.dp // Adds a slight shadow to lift it off the card
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}