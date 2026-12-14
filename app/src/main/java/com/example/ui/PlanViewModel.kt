package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PlanRepository
import com.example.data.local.PlanTaskEntity
import com.example.data.model.BscPerspective
import com.example.data.model.OrganizationalUnit
import com.example.data.model.ProductivityKpi
import com.example.data.model.UnitType
import com.example.data.seed.HospitalCatalogData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnitFilterState(
    val selectedMonth: Int? = null,
    val selectedQuarter: Int? = null,
    val selectedPerspective: BscPerspective? = null,
    val searchQuery: String = ""
)

class PlanViewModel(
    private val repository: PlanRepository
) : ViewModel() {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    val allTasks: StateFlow<List<PlanTaskEntity>> = repository.observeAllTasks()
        .onEach { if (it.isNotEmpty()) _isReady.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _directoryMonthFilter = MutableStateFlow<Int?>(null)
    val directoryMonthFilter: StateFlow<Int?> = _directoryMonthFilter.asStateFlow()

    private val _matrixSelectedMonth = MutableStateFlow(1)
    val matrixSelectedMonth: StateFlow<Int> = _matrixSelectedMonth.asStateFlow()

    private val _matrixGroupByDepartments = MutableStateFlow(false)
    val matrixGroupByDepartments: StateFlow<Boolean> = _matrixGroupByDepartments.asStateFlow()

    private val _unitFilterState = MutableStateFlow(UnitFilterState())
    val unitFilterState: StateFlow<UnitFilterState> = _unitFilterState.asStateFlow()

    val administrations: List<OrganizationalUnit> = repository.getAdministrations()
    val departments: List<OrganizationalUnit> = repository.getDepartments()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun setDirectoryMonthFilter(month: Int?) {
        _directoryMonthFilter.value = month
    }

    fun setMatrixSelectedMonth(month: Int) {
        if (month in 1..12) {
            _matrixSelectedMonth.value = month
        }
    }

    fun setMatrixGroupByDepartments(groupByDept: Boolean) {
        _matrixGroupByDepartments.value = groupByDept
    }

    fun initUnitFilter(initialMonth: Int?) {
        _unitFilterState.value = UnitFilterState(selectedMonth = initialMonth)
    }

    fun setUnitMonth(month: Int?) {
        _unitFilterState.update { current ->
            current.copy(
                selectedMonth = month,
                selectedQuarter = if (month != null) null else current.selectedQuarter
            )
        }
    }

    fun setUnitQuarter(quarter: Int?) {
        _unitFilterState.update { current ->
            current.copy(
                selectedQuarter = quarter,
                selectedMonth = if (quarter != null) null else current.selectedMonth
            )
        }
    }

    fun setUnitPerspective(perspective: BscPerspective?) {
        _unitFilterState.update { it.copy(selectedPerspective = perspective) }
    }

    fun setUnitSearchQuery(query: String) {
        _unitFilterState.update { it.copy(searchQuery = query) }
    }

    fun clearUnitFilters() {
        _unitFilterState.value = UnitFilterState()
    }

    fun findUnit(unitId: String): OrganizationalUnit? = repository.findUnit(unitId)

    fun tasksForUnit(tasks: List<PlanTaskEntity>, unit: OrganizationalUnit): List<PlanTaskEntity> {
        return when (unit.type) {
            UnitType.ADMINISTRATION -> tasks.filter { it.adminId == unit.id }
            UnitType.DEPARTMENT -> tasks.filter { it.isLinkedToDepartment(unit.id) }
        }
    }

    fun filterTasks(
        unitTasks: List<PlanTaskEntity>,
        filter: UnitFilterState
    ): List<PlanTaskEntity> {
        val q = filter.searchQuery.trim()
        return unitTasks.filter { task ->
            val monthMatch = filter.selectedMonth == null || task.isActiveInMonth(filter.selectedMonth)
            val quarterMatch = filter.selectedQuarter == null || task.isActiveInQuarter(filter.selectedQuarter)
            val perspectiveMatch = filter.selectedPerspective == null || task.perspective == filter.selectedPerspective
            val queryMatch = q.isEmpty() ||
                task.activity.contains(q, ignoreCase = true) ||
                task.initiative.contains(q, ignoreCase = true) ||
                task.strategicGoal.contains(q, ignoreCase = true) ||
                task.subGoal.contains(q, ignoreCase = true) ||
                task.kpi.contains(q, ignoreCase = true) ||
                task.executionOwner.contains(q, ignoreCase = true)
            monthMatch && quarterMatch && perspectiveMatch && queryMatch
        }
    }

    fun kpisForUnit(unit: OrganizationalUnit): List<ProductivityKpi> {
        return HospitalCatalogData.productivityKpis.filter { it.relatedUnitId == unit.id }
    }

    fun addCustomItTask(
        perspective: BscPerspective,
        initiative: String,
        activity: String,
        kpi: String,
        target: String,
        executionOwner: String,
        followUpOwner: String,
        costSource: String,
        selectedMonths: Set<Int>,
        linkedDepartmentIds: Set<String>
    ) {
        viewModelScope.launch {
            repository.addCustomItTask(
                perspective = perspective,
                initiative = initiative,
                activity = activity,
                kpi = kpi,
                target = target,
                executionOwner = executionOwner,
                followUpOwner = followUpOwner,
                costSource = costSource,
                selectedMonths = selectedMonths,
                linkedDepartmentIds = linkedDepartmentIds
            )
        }
    }

    fun deleteCustomTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteCustomTask(taskId)
        }
    }

    class Factory(private val repository: PlanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlanViewModel(repository) as T
        }
    }
}
