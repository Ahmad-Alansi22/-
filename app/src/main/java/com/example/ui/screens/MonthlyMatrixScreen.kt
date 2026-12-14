package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlanTaskEntity
import com.example.data.model.ArabicCalendar
import com.example.data.model.BscPerspective
import com.example.data.model.OrganizationalUnit
import com.example.data.model.UnitType
import com.example.ui.components.HospitalLogoBadge
import com.example.ui.components.MonthFilterStrip
import com.example.ui.components.PerspectiveBadge
import com.example.ui.components.UnitAvatarBadge

@Composable
fun MonthlyMatrixScreen(
    allTasks: List<PlanTaskEntity>,
    administrations: List<OrganizationalUnit>,
    departments: List<OrganizationalUnit>,
    selectedMonth: Int,
    groupByDepartments: Boolean,
    onSelectMonth: (Int) -> Unit,
    onToggleGrouping: (Boolean) -> Unit,
    onOpenUnit: (String, Int) -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val activeUnits = if (groupByDepartments) departments else administrations
    val monthName = ArabicCalendar.monthNames[selectedMonth].orEmpty()

    val activeTasksInMonth = remember(allTasks, selectedMonth) {
        allTasks.filter { it.isActiveInMonth(selectedMonth) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("monthly_matrix_list"),
        contentPadding = PaddingValues(top = statusTop + 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HospitalLogoBadge(size = 48.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "المصفوفة الشهرية للخطة 2027م",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "متابعة شاملة لجميع المهام التنفيذية الشهرية على مستوى كل إدارة وكل قسم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "month_strip") {
            MonthFilterStrip(
                selectedMonth = selectedMonth,
                onSelectMonth = { if (it != null) onSelectMonth(it) },
                allowAllOption = false
            )
        }

        item(key = "grouping_toggle") {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SegmentedButton(
                    selected = !groupByDepartments,
                    onClick = { onToggleGrouping(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("matrix_toggle_admins")
                ) {
                    Text("حسب الإدارات (${administrations.size})")
                }
                SegmentedButton(
                    selected = groupByDepartments,
                    onClick = { onToggleGrouping(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("matrix_toggle_departments")
                ) {
                    Text("حسب الأقسام (${departments.size})")
                }
            }
        }

        // Summary Banner for the chosen month
        item(key = "month_summary_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "شهر $monthName ($selectedMonth / 2027)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${activeTasksInMonth.size} مهمة نشطة",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BscPerspective.entries.forEach { persp ->
                            val count = activeTasksInMonth.count { it.perspective == persp }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = persp.shortTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grouped Unit Cards
        items(activeUnits, key = { it.id }) { unit ->
            val unitMonthTasks = remember(activeTasksInMonth, unit) {
                if (unit.type == UnitType.ADMINISTRATION) {
                    activeTasksInMonth.filter { it.adminId == unit.id }
                } else {
                    activeTasksInMonth.filter { it.isLinkedToDepartment(unit.id) }
                }
            }

            MatrixUnitCard(
                unit = unit,
                selectedMonth = selectedMonth,
                tasksInMonth = unitMonthTasks,
                onOpenUnit = { onOpenUnit(unit.id, selectedMonth) }
            )
        }
    }
}

@Composable
private fun MatrixUnitCard(
    unit: OrganizationalUnit,
    selectedMonth: Int,
    tasksInMonth: List<PlanTaskEntity>,
    onOpenUnit: () -> Unit
) {
    val isAdmin = unit.type == UnitType.ADMINISTRATION
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("matrix_unit_card_${unit.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UnitAvatarBadge(
                    iconType = unit.iconType,
                    number = unit.number,
                    isAdmin = isAdmin
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.shortTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${tasksInMonth.size} مهام نشطة في شهر $selectedMonth",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    onClick = onOpenUnit,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("matrix_open_unit_${unit.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "فتح النافذة",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "فتح نافذة ${unit.shortTitle}",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (tasksInMonth.isEmpty()) {
                Text(
                    text = "لا توجد مهام مجدولة لهذا الشهر، اضغط فتح النافذة لاستعراض الخطة الكاملة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                val previewTasks = tasksInMonth.take(4)
                previewTasks.forEach { task ->
                    val marker = task.monthMap()[selectedMonth] ?: "✓"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = marker,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.activity,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PerspectiveBadge(perspective = task.perspective)
                                Text(
                                    text = task.target,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (tasksInMonth.size > 4) {
                    Text(
                        text = "+ ${tasksInMonth.size - 4} مهام أخرى داخل النافذة المستقلة...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
