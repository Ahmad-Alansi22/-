package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ArabicCalendar
import com.example.data.model.BscPerspective
import com.example.data.model.OrganizationalUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddItTaskBottomSheet(
    departments: List<OrganizationalUnit>,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var perspective by remember { mutableStateOf(BscPerspective.INTERNAL) }
    var initiative by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("") }
    var kpi by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var executionOwner by remember { mutableStateOf("إدارة نظم المعلومات (أ/ هلال المقدشي)") }
    var followUpOwner by remember { mutableStateOf("المدير التنفيذي / إدارة الجودة") }
    var costSource by remember { mutableStateOf("ضمن موازنة التحول الرقمي") }
    var selectedMonths by remember { mutableStateOf((1..12).toSet()) }
    var linkedDeptIds by remember { mutableStateOf(emptySet<String>()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إضافة مهمة شهرية جديدة — إدارة نظم المعلومات",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "تُحفظ المهام المضافة محلياً على الجهاز وتظهر في المتابعة الشهرية والأقسام المرتبطة.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "البُعد الاستراتيجي (BSC)",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BscPerspective.entries.forEach { item ->
                    FilterChip(
                        selected = perspective == item,
                        onClick = { perspective = item },
                        label = { Text(item.shortTitle) }
                    )
                }
            }

            OutlinedTextField(
                value = initiative,
                onValueChange = {
                    initiative = it
                    validationError = null
                },
                label = { Text("المبادرة / المشروع *") },
                placeholder = { Text("مثال: ربط أجهزة الطوارئ بالنظام الطبي") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("it_input_initiative")
            )

            OutlinedTextField(
                value = activity,
                onValueChange = {
                    activity = it
                    validationError = null
                },
                label = { Text("النشاط / المهمة الشهرية *") },
                placeholder = { Text("وصف المهمة التنفيذية المطلوبة...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("it_input_activity")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = kpi,
                    onValueChange = { kpi = it },
                    label = { Text("مؤشر الأداء") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("المستهدف") },
                    placeholder = { Text("100%") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = executionOwner,
                onValueChange = { executionOwner = it },
                label = { Text("مسؤول التنفيذ") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = followUpOwner,
                    onValueChange = { followUpOwner = it },
                    label = { Text("مسؤول المتابعة") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = costSource,
                    onValueChange = { costSource = it },
                    label = { Text("مصدر التكلفة") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "أشهر التنفيذ (2027م) *",
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedButton(
                    onClick = {
                        selectedMonths = if (selectedMonths.size == 12) setOf(1) else (1..12).toSet()
                    },
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (selectedMonths.size == 12) "تحديد شهر 1" else "تحديد كل الأشهر",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..12).forEach { month ->
                    val isSelected = month in selectedMonths
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedMonths = if (isSelected) selectedMonths - month else selectedMonths + month
                            validationError = null
                        },
                        label = {
                            Text("$month ${ArabicCalendar.monthNames[month]}")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Text(
                text = "ربط بأقسام المستشفى (اختياري)",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                departments.forEach { dept ->
                    val isSelected = dept.id in linkedDeptIds
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            linkedDeptIds = if (isSelected) linkedDeptIds - dept.id else linkedDeptIds + dept.id
                        },
                        label = { Text(dept.shortTitle) }
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("it_cancel_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إلغاء")
                }
                Button(
                    onClick = {
                        when {
                            initiative.isBlank() -> validationError = "يرجى إدخال اسم المبادرة أو المشروع"
                            activity.isBlank() -> validationError = "يرجى إدخال وصف النشاط أو المهمة الشهرية"
                            selectedMonths.isEmpty() -> validationError = "يرجى اختيار شهر واحد على الأقل للتنفيذ"
                            else -> {
                                onSave(
                                    perspective,
                                    initiative,
                                    activity,
                                    kpi,
                                    target,
                                    executionOwner,
                                    followUpOwner,
                                    costSource,
                                    selectedMonths,
                                    linkedDeptIds
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("it_save_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ المهمة")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
