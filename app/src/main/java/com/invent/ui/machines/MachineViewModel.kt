package com.invent.ui.machines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.invent.data.model.Machine
import com.invent.data.model.MachineStatusDto
import com.invent.data.model.MaintenanceLog
import com.invent.repository.MachineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

// ---------------- UI STATES ----------------

sealed class MachineListUiState {
    object Loading : MachineListUiState()
    data class Success(val machines: List<Machine>) : MachineListUiState()
    data class Error(val message: String) : MachineListUiState()
}

data class DashboardUiState(
    val operatingCount: Int = 0,
    val needsMaintenanceCount: Int = 0,
    val outOfServiceCount: Int = 0,
    val recentLogs: List<MaintenanceLog> = emptyList(),
    val isLoading: Boolean = true
)

sealed class MachineDetailUiState {
    object Loading : MachineDetailUiState()
    data class Success(
        val machine: Machine,
        val logs: List<MaintenanceLog>,
        val lastServiced: Date?
    ) : MachineDetailUiState()
    data class Error(val message: String) : MachineDetailUiState()
}

sealed class AddMachineState {
    object Idle : AddMachineState()
    object Loading : AddMachineState()
    data class Success(val message: String) : AddMachineState()
    data class Error(val message: String) : AddMachineState()
}

sealed class ScanState {
    object Idle : ScanState()
    object Loading : ScanState()
    data class Success(val machineStatus: MachineStatusDto) : ScanState()
    data class Error(val message: String) : ScanState()
}

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
    data class Success(val message: String) : SyncState()
    data class Error(val message: String) : SyncState()
}

// ---------------- VIEWMODEL ----------------

@HiltViewModel
class MachineViewModel @Inject constructor(
    private val repository: MachineRepository
) : ViewModel() {

    // Source state
    private val _machinesSource = MutableStateFlow<List<Machine>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow<String?>(null)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined machine list state (SEARCH + STATUS FILTER)
    val machines: StateFlow<MachineListUiState> =
        combine(
            _machinesSource,
            _searchQuery,
            _statusFilter,
            _isLoading,
            _error
        ) { machines, query, statusFilter, loading, error ->

            when {
                loading -> MachineListUiState.Loading
                error != null -> MachineListUiState.Error(error)
                else -> {
                    val filtered = machines.filter { machine ->
                        val statusMatch =
                            statusFilter == null ||
                                    machine.currentStatus.equals(
                                        statusFilter,
                                        ignoreCase = true
                                    )

                        val queryMatch =
                            query.isBlank() ||
                                    machine.name.contains(query, true) ||
                                    machine.id.contains(query, true)

                        statusMatch && queryMatch
                    }
                    MachineListUiState.Success(filtered)
                }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            MachineListUiState.Loading
        )

    // Dashboard
    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> =
        _dashboardState.asStateFlow()

    // Detail
    private val _machineDetails =
        MutableStateFlow<MachineDetailUiState>(MachineDetailUiState.Loading)
    val machineDetails: StateFlow<MachineDetailUiState> =
        _machineDetails.asStateFlow()

    // Other states
    private val _addMachineState =
        MutableStateFlow<AddMachineState>(AddMachineState.Idle)
    val addMachineState: StateFlow<AddMachineState> =
        _addMachineState.asStateFlow()

    private val _scanState =
        MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> =
        _scanState.asStateFlow()

    private val _syncState =
        MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> =
        _syncState.asStateFlow()

    init {
        loadMachines()
    }

    // ---------------- FILTER ----------------

    fun applyStatusFilter(status: String?) {
        _statusFilter.value = status
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // ---------------- LOAD MACHINES ----------------

    fun loadMachines() {
        viewModelScope.launch {

            _isLoading.value = true

            repository.getMachines()
                .onSuccess {
                    _machinesSource.value = it
                    _error.value = null
                }
                .onFailure {
                    _error.value =
                        it.message ?: "Failed to load machines"
                }

            _isLoading.value = false
        }
    }

    // ---------------- DASHBOARD ----------------

    fun loadDashboardData() {
        viewModelScope.launch {

            _dashboardState.value =
                DashboardUiState(isLoading = true)

            val machinesResult = repository.getMachines()
            val machines = machinesResult.getOrDefault(emptyList())

            val allLogs = mutableListOf<MaintenanceLog>()

            machines.forEach { machine ->
                repository.getLocalLogsForMachine(machine.id)
                    .first()
                    .let { allLogs.addAll(it) }
            }

            _dashboardState.value = DashboardUiState(
                operatingCount = machines.count {
                    it.currentStatus.equals("Working", true)
                },
                needsMaintenanceCount = machines.count {
                    it.currentStatus.equals("Needs Maintenance", true)
                },
                outOfServiceCount = machines.count {
                    it.currentStatus.equals("Out of Service", true)
                },
                recentLogs = allLogs
                    .sortedByDescending { it.timestamp }
                    .take(3),
                isLoading = false
            )
        }
    }

    // ---------------- DETAILS ----------------

    fun loadMachineDetails(machineId: String) {
        viewModelScope.launch {

            _machineDetails.value =
                MachineDetailUiState.Loading

            repository.getMachineDetails(machineId)
                .onSuccess { machine ->

                    repository.getLocalLogsForMachine(machineId)
                        .collect { logs ->

                            val lastServiceDate =
                                logs.maxByOrNull { it.timestamp }
                                    ?.let { Date(it.timestamp) }

                            _machineDetails.value =
                                MachineDetailUiState.Success(
                                    machine,
                                    logs,
                                    lastServiceDate
                                )
                        }
                }
                .onFailure {
                    _machineDetails.value =
                        MachineDetailUiState.Error(
                            it.message ?: "Failed to load details"
                        )
                }
        }
    }

    // ---------------- ADD MACHINE ----------------

    fun addMachine(
        id: String,
        name: String,
        type: String,
        location: String,
        status: String
    ) {
        viewModelScope.launch {

            if (id.isBlank() || name.isBlank()) {
                _addMachineState.value =
                    AddMachineState.Error(
                        "Machine ID and Name cannot be empty."
                    )
                return@launch
            }

            _addMachineState.value =
                AddMachineState.Loading

            val machine = Machine(
                id = id,
                name = name,
                type = type,
                location = location,
                currentStatus = status,
                lastUpdated = System.currentTimeMillis()
            )

            repository.addMachine(machine)
                .onSuccess {
                    _addMachineState.value =
                        AddMachineState.Success(
                            "Machine '$name' added successfully."
                        )
                    loadMachines()
                }
                .onFailure {
                    _addMachineState.value =
                        AddMachineState.Error(
                            it.message ?: "Failed to add machine."
                        )
                }
        }
    }

    fun resetAddMachineState() {
        _addMachineState.value = AddMachineState.Idle
    }

    // ---------------- ESP ----------------

    fun refreshMachineStatusFromEsp(machineId: String) {
        viewModelScope.launch {
            repository.fetchMachineStatusFromEsp(machineId)
                .onSuccess { loadMachines() }
        }
    }

    fun scanForMachine() {
        viewModelScope.launch {

            _scanState.value = ScanState.Loading

            repository.scanForMachine()
                .onSuccess {
                    _scanState.value =
                        ScanState.Success(it)
                }
                .onFailure {
                    _scanState.value =
                        ScanState.Error(
                            it.message ?: "Scan failed."
                        )
                }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanState.Idle
    }

    // ---------------- LOGS & SYNC ----------------

    fun addMaintenanceLog(
        machineId: String,
        description: String,
        type: String
    ) {
        viewModelScope.launch {
            repository.saveMaintenanceLogLocally(
                description,
                type,
                machineId
            )
        }
    }

    fun syncLogs() {
        viewModelScope.launch {

            _syncState.value = SyncState.Syncing

            repository.syncLocalLogsToFirestore()
                .onSuccess {
                    _syncState.value =
                        SyncState.Success(
                            "$it logs synced successfully."
                        )
                }
                .onFailure {
                    _syncState.value =
                        SyncState.Error(
                            it.message ?: "Sync failed"
                        )
                }
        }
    }
}
