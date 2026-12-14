package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlanTaskEntity
import com.example.data.model.ArabicCalendar
import com.example.data.model.OrganizationalUnit
import com.example.data.seed.HospitalCatalogData
import com.example.ui.components.HospitalLogoBadge
import com.example.ui.components.MonthFilterStrip
import com.example.ui.components.PerspectiveBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.UnitAvatarBadge

@Composable
fun HomeOverviewScreen(
    allTasks: List<PlanTaskEntity>,
    isReady: Boolean,
    administrations: List<OrganizationalUnit>,
    departments: List<OrganizationalUnit>,
    onOpenUnit: (String, Int?) -> Unit,
    onOpenAdministrations: () -> Unit,
    onOpenDepartments: () -> Unit,
    onOpenMatrix: () -> Unit
) {
    var selectedMonth by remember { mutableIntStateOf(1) }
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val activeTasksThisMonth = remember(allTasks, selectedMonth) {
        allTasks.count { it.isActiveInMonth(selectedMonth) }
    }
    val activeAdminsThisMonth = remember(allTasks, administrations, selectedMonth) {
        administrations.count { admin ->
            allTasks.any { it.adminId == admin.id && it.isActiveInMonth(selectedMonth) }
        }
    }
    val activeDeptsThisMonth = remember(allTasks, departments, selectedMonth) {
        departments.count { dept ->
            allTasks.any { it.isLinkedToDepartment(dept.id) && it.isActiveInMonth(selectedMonth) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_overview_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(248.dp + statusTopPadding)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hospital_banner),
                    contentDescription = stringResource(R.string.hospital_full_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = statusTopPadding + 16.dp,
                            start = 18.dp,
                            end = 18.dp,
                            bottom = 16.dp
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            contentColor = Color.White,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "بطاقة الأداء المتوازن BSC • 2027م / 1448هـ",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "التصنيف المستهدف (A)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HospitalLogoBadge(size = 72.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.hospital_full_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.plan_subtitle_2027),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    // Executive Summary Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricChip(
                            label = "إدارات المستشفى",
                            value = "${administrations.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            label = "الأقسام والوحدات",
                            value = "${departments.size}",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            label = "إجمالي المهام",
                            value = if (isReady) "${allTasks.size}" else "...",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Month selector & Live Monthly Summary
        item(key = "month_snapshot") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = "ملخص المتابعة الشهرية",
                    subtitle = "اختر الشهر لاستعراض المهام النشطة في الإدارات والأقسام",
                    actionLabel = "المصفوفة",
                    onActionClick = onOpenMatrix
                )
                MonthFilterStrip(
                    selectedMonth = selectedMonth,
                    onSelectMonth = { if (it != null) selectedMonth = it },
                    allowAllOption = false
                )

                if (!isReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "شهر ${ArabicCalendar.monthNames[selectedMonth]} ($selectedMonth / 2027)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$activeTasksThisMonth مهمة نشطة في $activeAdminsThisMonth إدارات و $activeDeptsThisMonth أقسام",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                onClick = onOpenMatrix,
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_open_matrix_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "عرض الجدول",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick-access Administrations strip
        item(key = "admins_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = "نوافذ الإدارات المستقلة (10)",
                    subtitle = "نافذة خاصة لكل إدارة بمهامها ومؤشراتها الشهرية",
                    actionLabel = "عرض الكل",
                    onActionClick = onOpenAdministrations
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(administrations, key = { it.id }) { admin ->
                        val activeCount = allTasks.count {
                            it.adminId == admin.id && it.isActiveInMonth(selectedMonth)
                        }
                        QuickUnitCard(
                            unit = admin,
                            activeMonthCount = activeCount,
                            monthNumber = selectedMonth,
                            onClick = { onOpenUnit(admin.id, selectedMonth) }
                        )
                    }
                }
            }
        }

        // Quick-access Departments strip
        item(key = "depts_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = "نوافذ الأقسام والوحدات المستقلة (13)",
                    subtitle = "مهام كل قسم مرتبطة بخطط الإدارات وملحق الإنتاجية",
                    actionLabel = "عرض الكل",
                    onActionClick = onOpenDepartments
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(departments, key = { it.id }) { dept ->
                        val activeCount = allTasks.count {
                            it.isLinkedToDepartment(dept.id) && it.isActiveInMonth(selectedMonth)
                        }
                        QuickUnitCard(
                            unit = dept,
                            activeMonthCount = activeCount,
                            monthNumber = selectedMonth,
                            onClick = { onOpenUnit(dept.id, selectedMonth) }
                        )
                    }
                }
            }
        }

        // Quick navigation cards (Admins vs Depts)
        item(key = "quick_directories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DirectoryJumpCard(
                    title = "دليل الإدارات (10)",
                    subtitle = "استعراض كافة الإدارات التنفيذية والفنية والمساندة",
                    icon = Icons.Rounded.AccountBalance,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onOpenAdministrations,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_jump_admins")
                )
                DirectoryJumpCard(
                    title = "دليل الأقسام (13)",
                    subtitle = "نوافذ الأقسام الطبية والتمريضية والتشخيصية والخدمية",
                    icon = Icons.Rounded.MedicalServices,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onOpenDepartments,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_jump_depts")
                )
            }
        }

        // Strategic Pillars 2027
        item(key = "pillars_header") {
            SectionHeaderRow(
                title = "الركائز الاستراتيجية لعام 2027م",
                subtitle = "الأولويات التوجيهية المعتمدة من الخطة العامة"
            )
        }
        item(key = "pillars_row") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(HospitalCatalogData.strategicPillars, key = { it.pillar }) { pillar ->
                    Card(
                        modifier = Modifier.width(280.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = pillar.pillar,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pillar.translation2027,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 10 Institutional Goals
        item(key = "goals_header") {
            SectionHeaderRow(
                title = "الأهداف المؤسسية العشرة (2027م)",
                subtitle = "اضغط على أي هدف لفتح نافذة الإدارة القائدة"
            )
        }
        items(HospitalCatalogData.institutionalGoals, key = { it.number }) { goal ->
            Card(
                onClick = { onOpenUnit(goal.leadAdminId, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("institutional_goal_${goal.number}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text(
                                    text = "هدف ${goal.number}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            PerspectiveBadge(perspective = goal.perspective)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "فتح الإدارة القائدة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = goal.goal,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrackChanges,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = goal.target,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "القيادة: ${goal.leadAdminName} • الدعم: ${goal.supportAdmins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickUnitCard(
    unit: OrganizationalUnit,
    activeMonthCount: Int,
    monthNumber: Int,
    onClick: () -> Unit
) {
    val isAdmin = unit.type == com.example.data.model.UnitType.ADMINISTRATION
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(176.dp)
            .testTag("quick_unit_${unit.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UnitAvatarBadge(
                    iconType = unit.iconType,
                    number = unit.number,
                    isAdmin = isAdmin
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = "$activeMonthCount مهمة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = unit.shortTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "نشط في شهر $monthNumber • اضغط للفتح",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DirectoryJumpCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
