package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlanTaskEntity
import com.example.data.model.ArabicCalendar
import com.example.data.model.BscPerspective
import com.example.data.model.OrganizationalUnit
import com.example.data.model.UnitIconType
import com.example.ui.theme.badgeColors

fun unitIconFor(iconType: UnitIconType): ImageVector = when (iconType) {
    UnitIconType.EXECUTIVE -> Icons.Rounded.AccountBalance
    UnitIconType.FINANCE -> Icons.Rounded.AccountBalanceWallet
    UnitIconType.MAINTENANCE -> Icons.Rounded.Build
    UnitIconType.AUDIT -> Icons.Rounded.FactCheck
    UnitIconType.HR -> Icons.Rounded.Groups
    UnitIconType.CLINICAL_NURSING -> Icons.Rounded.LocalHospital
    UnitIconType.QUALITY -> Icons.Rounded.Verified
    UnitIconType.IT -> Icons.Rounded.Computer
    UnitIconType.SUPPLY -> Icons.Rounded.Inventory2
    UnitIconType.PR_MEDIA -> Icons.Rounded.Campaign
    UnitIconType.CLINICS -> Icons.Rounded.MedicalInformation
    UnitIconType.EMERGENCY -> Icons.Rounded.Emergency
    UnitIconType.SURGERY -> Icons.Rounded.MedicalServices
    UnitIconType.ICU -> Icons.Rounded.MonitorHeart
    UnitIconType.OBGYN -> Icons.Rounded.PregnantWoman
    UnitIconType.LAB_RADIOLOGY -> Icons.Rounded.Biotech
    UnitIconType.DENTAL -> Icons.Rounded.MedicalServices
    UnitIconType.DIALYSIS -> Icons.Rounded.WaterDrop
    UnitIconType.PHARMACY -> Icons.Rounded.LocalPharmacy
    UnitIconType.HOUSEKEEPING_SECURITY -> Icons.Rounded.CleaningServices
    UnitIconType.INSURANCE_COLLECTION -> Icons.Rounded.ReceiptLong
    UnitIconType.TRAINING -> Icons.Rounded.School
}

@Composable
fun MonthFilterStrip(
    selectedMonth: Int?,
    onSelectMonth: (Int?) -> Unit,
    allowAllOption: Boolean,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (allowAllOption) {
            item(key = "all_months") {
                FilterChip(
                    selected = selectedMonth == null,
                    onClick = { onSelectMonth(null) },
                    label = {
                        Text(
                            text = "كل الأشهر (1-12)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("month_chip_all")
                )
            }
        }
        items((1..12).toList(), key = { it }) { month ->
            val selected = selectedMonth == month
            val name = ArabicCalendar.monthNames[month].orEmpty()
            FilterChip(
                selected = selected,
                onClick = {
                    if (allowAllOption && selected) {
                        onSelectMonth(null)
                    } else {
                        onSelectMonth(month)
                    }
                },
                label = {
                    Text(
                        text = "$month • $name",
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("month_chip_$month")
            )
        }
    }
}

@Composable
fun QuarterFilterStrip(
    selectedQuarter: Int?,
    onSelectQuarter: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all_quarters") {
            FilterChip(
                selected = selectedQuarter == null,
                onClick = { onSelectQuarter(null) },
                label = { Text("كل الأرباع", style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.testTag("quarter_chip_all")
            )
        }
        items((1..4).toList(), key = { it }) { q ->
            val selected = selectedQuarter == q
            FilterChip(
                selected = selected,
                onClick = { onSelectQuarter(if (selected) null else q) },
                label = {
                    Text(
                        text = ArabicCalendar.quarterShortNames[q].orEmpty(),
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.testTag("quarter_chip_$q")
            )
        }
    }
}

@Composable
fun PerspectiveFilterStrip(
    selectedPerspective: BscPerspective?,
    onSelectPerspective: (BscPerspective?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all_persp") {
            FilterChip(
                selected = selectedPerspective == null,
                onClick = { onSelectPerspective(null) },
                label = { Text("كافة الأبعاد", style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.testTag("perspective_chip_all")
            )
        }
        items(BscPerspective.entries, key = { it.name }) { p ->
            val selected = selectedPerspective == p
            FilterChip(
                selected = selected,
                onClick = { onSelectPerspective(if (selected) null else p) },
                label = { Text(p.shortTitle, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.testTag("perspective_chip_${p.name}")
            )
        }
    }
}

@Composable
fun PerspectiveBadge(
    perspective: BscPerspective,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val colors = perspective.badgeColors(isDark)
    Surface(
        modifier = modifier,
        color = colors.container,
        contentColor = colors.content,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = perspective.shortTitle,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MonthlyTimelineGrid(
    monthMap: Map<Int, String>,
    highlightedMonth: Int?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "جدول التنفيذ الشهري لعام 2027م",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        listOf(1..6, 7..12).forEach { range ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                range.forEach { month ->
                    val marker = monthMap[month]
                    val isActive = marker != null
                    val isHighlighted = highlightedMonth == month
                    val bgColor = when {
                        isHighlighted && isActive -> MaterialTheme.colorScheme.primary
                        isHighlighted && !isActive -> MaterialTheme.colorScheme.tertiaryContainer
                        isActive -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val fgColor = when {
                        isHighlighted && isActive -> MaterialTheme.colorScheme.onPrimary
                        isHighlighted && !isActive -> MaterialTheme.colorScheme.onTertiaryContainer
                        isActive -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    }
                    val borderColor = when {
                        isHighlighted -> MaterialTheme.colorScheme.primary
                        isActive -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgColor)
                            .border(
                                width = if (isHighlighted) 1.5.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = month.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = fgColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = marker ?: "—",
                            style = MaterialTheme.typography.labelMedium,
                            color = fgColor,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlanTaskCard(
    task: PlanTaskEntity,
    highlightedMonth: Int?,
    departments: List<OrganizationalUnit>,
    onDeleteCustomTask: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember(task.id) { mutableStateOf(false) }
    val monthMap = remember(task.monthMarkersEncoded) { task.monthMap() }
    val linkedDepts = remember(task.departmentIdsCsv, departments) {
        val ids = task.linkedDepartmentIds()
        departments.filter { it.id in ids }.map { it.shortTitle }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlightedMonth != null && task.isActiveInMonth(highlightedMonth)) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PerspectiveBadge(perspective = task.perspective)
                    if (task.isCustomAdded) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "مضافة محلياً",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${monthMap.size} أشهر",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.isCustomAdded && onDeleteCustomTask != null) {
                        IconButton(
                            onClick = { onDeleteCustomTask(task.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_custom_task_${task.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف المهمة المضافة",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "إخفاء التفاصيل" else "عرض التفاصيل",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Initiative & Activity
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = task.initiative,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = task.activity,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Target & Owner highlight
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "المستهدف",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = task.target,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مسؤول التنفيذ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = task.executionOwner,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 12-Month visual execution bar
            MonthlyTimelineGrid(
                monthMap = monthMap,
                highlightedMonth = highlightedMonth
            )

            // Expandable 7-level BSC details
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    DetailLine(label = "الهدف الاستراتيجي", value = task.strategicGoal)
                    DetailLine(label = "الهدف الفرعي", value = task.subGoal)
                    DetailLine(label = "مؤشر الأداء (KPI)", value = task.kpi)
                    DetailLine(label = "مسؤول المتابعة والتحقق", value = task.followUpOwner)
                    DetailLine(label = "مصدر التكلفة", value = task.costSource)
                    if (linkedDepts.isNotEmpty()) {
                        DetailLine(
                            label = "الأقسام المرتبطة",
                            value = linkedDepts.joinToString(" • ")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun UnitAvatarBadge(
    iconType: UnitIconType,
    number: Int,
    isAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(48.dp)) {
        Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(14.dp),
            color = if (isAdmin) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (isAdmin) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = unitIconFor(iconType),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp),
            shape = CircleShape,
            color = if (isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            contentColor = if (isAdmin) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun HospitalLogoBadge(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(size)
            .testTag("hospital_logo_badge"),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 2.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hospital_logo),
            contentDescription = "شعار مستشفى طيبة الاستشاري",
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(3.dp).clip(RoundedCornerShape(10.dp))
        )
    }
}

