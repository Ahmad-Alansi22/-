package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.PlanRepository
import com.example.data.local.TaibaPlanDatabase
import com.example.data.model.BscPerspective
import com.example.data.seed.HospitalCatalogData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: TaibaPlanDatabase
    private lateinit var repository: PlanRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TaibaPlanDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PlanRepository(database.planTaskDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("خطة طيبة 2027", appName)
    }

    @Test
    fun `every administration and department has seeded monthly tasks`() = runTest {
        repository.ensureSeeded()
        val tasks = repository.observeAllTasks().first()
        assertTrue("Expected seeded tasks", tasks.isNotEmpty())

        assertEquals(10, HospitalCatalogData.administrations.size)
        HospitalCatalogData.administrations.forEach { admin ->
            val count = tasks.count { it.adminId == admin.id }
            assertTrue("Admin ${admin.id} has no tasks", count > 0)
        }

        assertEquals(13, HospitalCatalogData.departments.size)
        HospitalCatalogData.departments.forEach { dept ->
            val count = tasks.count { it.isLinkedToDepartment(dept.id) }
            assertTrue("Department ${dept.id} has no linked tasks", count > 0)
        }
    }

    @Test
    fun `custom IT task can be added and deleted locally`() = runTest {
        repository.ensureSeeded()
        val initialCount = repository.observeAllTasks().first().size

        repository.addCustomItTask(
            perspective = BscPerspective.INTERNAL,
            initiative = "ربط الطوارئ",
            activity = "تفعيل الفرز الإلكتروني في الطوارئ",
            kpi = "نسبة التفعيل",
            target = "100%",
            executionOwner = "نظم المعلومات",
            followUpOwner = "الجودة",
            costSource = "دون تكلفة إضافية",
            selectedMonths = setOf(2, 3, 4),
            linkedDepartmentIds = setOf("dept_emergency")
        )

        val afterAdd = repository.observeAllTasks().first()
        assertEquals(initialCount + 1, afterAdd.size)
        val added = afterAdd.first { it.isCustomAdded }
        assertTrue(added.isActiveInMonth(3))
        assertTrue(added.isLinkedToDepartment("dept_emergency"))

        repository.deleteCustomTask(added.id)
        val afterDelete = repository.observeAllTasks().first()
        assertEquals(initialCount, afterDelete.size)
    }
}
