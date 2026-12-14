package com.example.data

import com.example.data.local.PlanTaskDao
import com.example.data.local.PlanTaskEntity
import com.example.data.model.BscPerspective
import com.example.data.seed.HospitalCatalogData
import com.example.data.seed.PlanSeedPart1
import com.example.data.seed.PlanSeedPart2
import com.example.data.seed.PlanSeedPart3
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PlanRepository(
    private val dao: PlanTaskDao
) {
    private val seedMutex = Mutex()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.countTasks() == 0) {
                val part1 = PlanSeedPart1.tasks()
                val part2 = PlanSeedPart2.tasks(startOrder = part1.size + 1)
                val part3 = PlanSeedPart3.tasks(startOrder = part1.size + part2.size + 1)
                dao.insertAll(part1 + part2 + part3)
            }
        }
    }

    fun observeAllTasks(): Flow<List<PlanTaskEntity>> = dao.observeAllTasks()

    fun observeTasksForAdmin(adminId: String): Flow<List<PlanTaskEntity>> =
        dao.observeTasksByAdmin(adminId)

    fun observeTasksForDepartment(departmentId: String): Flow<List<PlanTaskEntity>> =
        dao.observeAllTasks().map { tasks ->
            tasks.filter { it.isLinkedToDepartment(departmentId) }
        }

    suspend fun addCustomItTask(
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
        val sortedMonths = selectedMonths.filter { it in 1..12 }.sorted()
        val encodedMonths = sortedMonths.joinToString("|") { "$it:✓" }
        val deptCsv = linkedDepartmentIds.joinToString(",")
        val existingCount = dao.countTasks()

        val entity = PlanTaskEntity(
            adminId = "it",
            departmentIdsCsv = deptCsv,
            perspectiveKey = perspective.name,
            strategicGoal = "مهمة تشغيلية مضافة لـ إدارة نظم المعلومات لدعم التحول الرقمي والأتمتة لعام 2027م.",
            subGoal = initiative.trim(),
            initiative = initiative.trim(),
            activity = activity.trim(),
            kpi = kpi.trim().ifEmpty { "نسبة إنجاز المهمة الشهرية المحددة" },
            target = target.trim().ifEmpty { "100% وفق الأشهر المحددة" },
            executionOwner = executionOwner.trim().ifEmpty { "إدارة نظم المعلومات (أ/ هلال المقدشي)" },
            followUpOwner = followUpOwner.trim().ifEmpty { "المدير التنفيذي / إدارة الجودة" },
            costSource = costSource.trim().ifEmpty { "ضمن موازنة التحول الرقمي" },
            monthMarkersEncoded = encodedMonths,
            isCustomAdded = true,
            sortOrder = existingCount + 1
        )
        dao.insertTask(entity)
    }

    suspend fun deleteCustomTask(taskId: Int) {
        dao.deleteCustomTask(taskId)
    }

    fun getAdministrations() = HospitalCatalogData.administrations

    fun getDepartments() = HospitalCatalogData.departments

    fun findUnit(unitId: String) = HospitalCatalogData.findUnit(unitId)
}
