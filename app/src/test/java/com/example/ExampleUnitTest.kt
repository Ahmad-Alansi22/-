package com.example

import com.example.data.seed.HospitalCatalogData
import com.example.data.seed.PlanSeedPart1
import com.example.data.seed.PlanSeedPart2
import com.example.data.seed.PlanSeedPart3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun all_administrations_and_departments_have_seeded_tasks() {
        val part1 = PlanSeedPart1.tasks()
        val part2 = PlanSeedPart2.tasks(startOrder = part1.size + 1)
        val part3 = PlanSeedPart3.tasks(startOrder = part1.size + part2.size + 1)
        val allTasks = part1 + part2 + part3

        assertEquals(10, HospitalCatalogData.administrations.size)
        HospitalCatalogData.administrations.forEach { admin ->
            val count = allTasks.count { it.adminId == admin.id }
            assertTrue("Expected tasks for admin ${admin.id}", count > 0)
        }

        assertEquals(13, HospitalCatalogData.departments.size)
        HospitalCatalogData.departments.forEach { dept ->
            val count = allTasks.count { it.isLinkedToDepartment(dept.id) }
            assertTrue("Expected tasks for department ${dept.id}", count > 0)
        }

        // Verify month parsing and numeric targets
        val hasNumericMarker = allTasks.any { task ->
            task.monthMap().values.any { it != "✓" && it.isNotEmpty() }
        }
        assertTrue("Expected numeric monthly targets (e.g. 40, 1000)", hasNumericMarker)

        // Verify every month 1..12 has active tasks
        (1..12).forEach { month ->
            assertTrue("Month $month should have tasks", allTasks.any { it.isActiveInMonth(month) })
        }
    }
}
