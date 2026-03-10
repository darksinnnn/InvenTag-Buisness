// File: app/src/main/java/com/invent/ui/machines/AddMachineScreen.kt
package com.invent.ui.machines

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// ADDED: Predefined options for the dropdowns
private val machineTypes = listOf("Lathe", "Milling Machine", "Grinder", "Drill Press", "Welder", "Compressor")
private val machineLocations = listOf("Shop A", "Shop B", "Warehouse 1", "Mobile Unit")
private val machineStatuses = listOf("Working", "Needs Maintenance", "Out of Service")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMachineScreen(
    viewModel: MachineViewModel,
    onNavigateBack: () -> Unit
) {
    var machineId by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    // MODIFIED: State variables for dropdowns now have default values
    var type by remember { mutableStateOf(machineTypes[0]) }
    var location by remember { mutableStateOf(machineLocations[0]) }
    var status by remember { mutableStateOf(machineStatuses[0]) } // ADDED: State for status

    val addState by viewModel.addMachineState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(addState) {
        when (val state = addState) {
            is AddMachineState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetAddMachineState()
                onNavigateBack()
            }
            is AddMachineState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetAddMachineState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Machine") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(value = machineId, onValueChange = { machineId = it }, label = { Text("Machine ID (e.g., MX100)")}, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Machine Name")}, modifier = Modifier.fillMaxWidth())

            // MODIFIED: Replaced TextFields with dropdowns
            ExposedDropdownMenu(
                label = "Machine Type",
                options = machineTypes,
                selectedOption = type,
                onOptionSelected = { type = it }
            )
            ExposedDropdownMenu(
                label = "Location",
                options = machineLocations,
                selectedOption = location,
                onOptionSelected = { location = it }
            )
            ExposedDropdownMenu(
                label = "Initial Status",
                options = machineStatuses,
                selectedOption = status,
                onOptionSelected = { status = it }
            )

            Button(
                // MODIFIED: Updated function call to include status
                onClick = { viewModel.addMachine(machineId, name, type, location, status) },
                modifier = Modifier.fillMaxWidth(),
                enabled = addState !is AddMachineState.Loading
            ) {
                if (addState is AddMachineState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Add Machine")
                }
            }
        }
    }
}

// ADDED: A reusable dropdown composable to keep the screen clean
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExposedDropdownMenu(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            readOnly = true,
            value = selectedOption,
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onOptionSelected(selectionOption)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}