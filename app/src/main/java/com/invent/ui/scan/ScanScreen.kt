// File: app/src/main/java/com/invent/ui/scan/ScanScreen.kt
package com.invent.ui.scan

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.invent.ui.machines.MachineViewModel
import com.invent.ui.machines.ScanState // Make sure this import is present
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: MachineViewModel,
    onScanResult: (String) -> Unit
) {
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Scan Machine Tag") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = scanState) {
                // For 'object' types, you check for equality.
                // For 'data class' types, you use 'is'.
                ScanState.Idle -> {
                    Text("Press the button below to scan for an NFC/RFID tag via the ESP32.", textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { viewModel.scanForMachine() }) {
                        Text("Start Scan")
                    }
                }
                ScanState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("Waiting for ESP32...")
                }
                is ScanState.Error -> {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { viewModel.resetScanState() }) {
                        Text("Try Again")
                    }
                }
                is ScanState.Success -> {
                    val status = state.machineStatus
                    // Assuming timestamp from ESP32 is a Unix timestamp in seconds
                    val timestampInMillis = try {
                        status.timestamp.toLong() * 1000
                    } catch (e: NumberFormatException) {
                        System.currentTimeMillis() // Fallback to current time
                    }
                    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

                    Text("Scan Successful!", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(16.dp))
                    Text("Machine ID: ${status.machineId}")
                    Text("Status: ${status.status}")
                    Text("Timestamp: ${dateFormat.format(Date(timestampInMillis))}")
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = { viewModel.resetScanState() }) {
                            Text("Scan Another")
                        }
                        Button(onClick = { onScanResult(status.machineId) }) {
                            Text("View Details")
                        }
                    }
                }
            }
        }
    }
}