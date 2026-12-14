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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlanTaskEntity
import com.example.data.model.ArabicCalendar
import com.example.data.model.OrganizationalUnit
import com.example.data.model.UnitType
import com.example.ui.components.HospitalLogoBadge
import com.example.ui.components.MonthFilterStrip
import com.example.ui.components.UnitAvatarBadge

@Composable
fun UnitsDirectoryScreen(
    unitType: UnitType,
    units: List<OrganizationalUnit>,
    allTasks: List<PlanTaskEntity>,
    selectedMonth: Int?,
    onMonthSelected: (Int?) -> Unit,
    onOpenUnit: (String) -> Unit
) {
    var searchQuery by remember(unitType) { mutableStateOf("") }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val isAdminDirectory = unitType == UnitType.ADMINISTRATION

    val filteredUnits = remember(units, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) units
        else units.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.shortTitle.contains(q, ignoreCase = true) ||
                it.leaderTitle.contains(q, ignoreCase = true) ||
                it.institutionalLink.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag(if (isAdminDirectory) "administrations_directory_list" else "departments_directory_list"),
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
                        text = if (isAdminDirectory) "إدارات مستشفى طيبة (10)" else "الأقسام والوحدات المستقلة (13)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isAdminDirectory) {
                            "اختر أي إدارة لفتح نافذتها المستقلة واستعراض خطتها ومهامها الشهرية"
                        } else {
                            "اختر أي قسم لفتح نافذته المستقلة ومؤشرات إنتاجيته ومهامه الشهرية"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.label_search_units)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "مسح البحث"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("directory_search_input")
            )
        }

        item(key = "month_filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (selectedMonth == null) {
                        "عرض إجمالي المهام السنوية (يمكنك التصفية بشهر محدد):"
                    } else {
                        "تصفية حسب شهر ${ArabicCalendar.monthNames[selectedMonth]} ($selectedMonth):"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                MonthFilterStrip(
                    selectedMonth = selectedMonth,
                    onSelectMonth = onMonthSelected,
                    allowAllOption = true
                )
            }
        }

        items(filteredUnits, key = { it.id }) { unit ->
            val unitTasks = remember(allTasks, unit) {
                if (isAdminDirectory) allTasks.filter { it.adminId == unit.id }
                else allTasks.filter { it.isLinkedToDepartment(unit.id) }
            }
            val activeCount = remember(unitTasks, selectedMonth) {
                if (selectedMonth == null) unitTasks.size
                else unitTasks.count { it.isActiveInMonth(selectedMonth) }
            }

            UnitDirectoryCard(
                unit = unit,
                totalCount = unitTasks.size,
                activeCount = activeCount,
                selectedMonth = selectedMonth,
                onClick = { onOpenUnit(unit.id) }
            )
        }
    }
}

@Composable
private fun UnitDirectoryCard(
    unit: OrganizationalUnit,
    totalCount: Int,
    activeCount: Int,
    selectedMonth: Int?,
    onClick: () -> Unit
) {
    val isAdmin = unit.type == UnitType.ADMINISTRATION
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("unit_card_${unit.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UnitAvatarBadge(
                    iconType = unit.iconType,
                    number = unit.number,
                    isAdmin = isAdmin
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = unit.leaderTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "فتح نافذة ${unit.shortTitle}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = unit.institutionalLink,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = if (isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isAdmin) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val label = if (selectedMonth == null) {
                            "$totalCount مهمة سنوية"
                        } else {
                            "$activeCount نشطة في شهر $selectedMonth (من $totalCount)"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (unit.id == "it") {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "إضافة مهام مفعّلة",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = unit.pdfReference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
