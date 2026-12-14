package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ArabicCalendar
import com.example.data.model.BscPerspective

@Entity(tableName = "plan_tasks")
data class PlanTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val adminId: String,
    val departmentIdsCsv: String,
    val perspectiveKey: String,
    val strategicGoal: String,
    val subGoal: String,
    val initiative: String,
    val activity: String,
    val kpi: String,
    val target: String,
    val executionOwner: String,
    val followUpOwner: String,
    val costSource: String,
    val monthMarkersEncoded: String,
    val isCustomAdded: Boolean = false,
    val sortOrder: Int = 0
) {
    val perspective: BscPerspective
        get() = BscPerspective.fromKey(perspectiveKey)

    fun monthMap(): Map<Int, String> {
        if (monthMarkersEncoded.isBlank()) return emptyMap()
        val result = linkedMapOf<Int, String>()
        monthMarkersEncoded.split("|").forEach { token ->
            val parts = token.split(":", limit = 2)
            if (parts.size == 2) {
                val month = parts[0].trim().toIntOrNull()
                val marker = parts[1].trim()
                if (month != null && month in 1..12 && marker.isNotEmpty()) {
                    result[month] = marker
                }
            }
        }
        return result
    }

    fun linkedDepartmentIds(): List<String> =
        departmentIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun isLinkedToDepartment(departmentId: String): Boolean =
        linkedDepartmentIds().contains(departmentId)

    fun isActiveInMonth(month: Int): Boolean = monthMap().containsKey(month)

    fun isActiveInQuarter(quarter: Int): Boolean {
        val range = ArabicCalendar.monthsInQuarter(quarter)
        val map = monthMap()
        return range.any { map.containsKey(it) }
    }

    fun activeMonthsCount(): Int = monthMap().size
}
