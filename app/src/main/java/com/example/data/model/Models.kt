package com.example.data.model

enum class BscPerspective(
    val arabicTitle: String,
    val shortTitle: String,
    val sortOrder: Int
) {
    FINANCIAL("البُعد المالي وكفاءة الموارد", "المالي والموارد", 1),
    PATIENT("بُعد المريض والمستفيدين", "المريض والمستفيدين", 2),
    INTERNAL("بُعد العمليات الداخلية", "العمليات الداخلية", 3),
    LEARNING("بُعد التعلم والنمو", "التعلم والنمو", 4);

    companion object {
        fun fromKey(key: String): BscPerspective =
            entries.firstOrNull { it.name == key } ?: INTERNAL
    }
}

enum class UnitType {
    ADMINISTRATION,
    DEPARTMENT
}

enum class UnitIconType {
    EXECUTIVE,
    FINANCE,
    MAINTENANCE,
    AUDIT,
    HR,
    CLINICAL_NURSING,
    QUALITY,
    IT,
    SUPPLY,
    PR_MEDIA,
    CLINICS,
    EMERGENCY,
    SURGERY,
    ICU,
    OBGYN,
    LAB_RADIOLOGY,
    DENTAL,
    DIALYSIS,
    PHARMACY,
    HOUSEKEEPING_SECURITY,
    INSURANCE_COLLECTION,
    TRAINING
}

data class OrganizationalUnit(
    val id: String,
    val type: UnitType,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val leaderTitle: String,
    val parentAdminName: String,
    val institutionalLink: String,
    val coordinationScope: String,
    val iconType: UnitIconType,
    val pdfReference: String
)

data class InstitutionalGoal(
    val number: Int,
    val perspective: BscPerspective,
    val goal: String,
    val leadAdminId: String,
    val leadAdminName: String,
    val supportAdmins: String,
    val target: String
)

data class ProductivityKpi(
    val number: Int,
    val unitTitle: String,
    val relatedUnitId: String,
    val indicator: String,
    val formula: String,
    val baseline2026: String,
    val target2027: String,
    val frequencyAndOwner: String
)

data class StrategicPillar(
    val pillar: String,
    val translation2027: String
)

data class StandardKpiDefinition(
    val targetTitle: String,
    val definition: String,
    val adoptionRequirements: String
)

object ArabicCalendar {
    val monthNames: Map<Int, String> = mapOf(
        1 to "يناير",
        2 to "فبراير",
        3 to "مارس",
        4 to "أبريل",
        5 to "مايو",
        6 to "يونيو",
        7 to "يوليو",
        8 to "أغسطس",
        9 to "سبتمبر",
        10 to "أكتوبر",
        11 to "نوفمبر",
        12 to "ديسمبر"
    )

    val quarterNames: Map<Int, String> = mapOf(
        1 to "الربع الأول (يناير - مارس)",
        2 to "الربع الثاني (أبريل - يونيو)",
        3 to "الربع الثالث (يوليو - سبتمبر)",
        4 to "الربع الرابع (أكتوبر - ديسمبر)"
    )

    val quarterShortNames: Map<Int, String> = mapOf(
        1 to "ر1 (1-3)",
        2 to "ر2 (4-6)",
        3 to "ر3 (7-9)",
        4 to "ر4 (10-12)"
    )

    fun monthsInQuarter(quarter: Int): IntRange = when (quarter) {
        1 -> 1..3
        2 -> 4..6
        3 -> 7..9
        4 -> 10..12
        else -> 1..12
    }
}
