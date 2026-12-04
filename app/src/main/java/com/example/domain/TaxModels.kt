package com.example.domain

enum class ResidentialStatus(val label: String) {
    RESIDENT("Resident"),
    NON_RESIDENT("Non-Resident")
}

enum class TaxpayerType(val label: String) {
    INDIVIDUAL("Individual"),
    HUF("Hindu Undivided Family (HUF)"),
    PARTNERSHIP_FIRM("Partnership Firm"),
    LLP("Limited Liability Partnership (LLP)"),
    COMPANY("Company"),
    OTHER("Other (AOP / BOI / Co-op Society)")
}

enum class BusinessNature(val label: String, val subtitle: String) {
    BUSINESS(
        label = "Business",
        subtitle = "Eligible trading, manufacturing, or service businesses (Table 1)"
    ),
    PROFESSION(
        label = "Profession",
        subtitle = "Specified notified professions (Table 3)"
    ),
    GOODS_CARRIAGE(
        label = "Plying and Hiring of Goods Vehicle",
        subtitle = "Transport & goods carriage fleet operations (Table 2)"
    )
}

enum class SpecifiedProfession(val label: String, val isSpecified: Boolean) {
    ACCOUNTANCY("Accountancy", true),
    LEGAL("Legal", true),
    MEDICAL("Medical", true),
    ENGINEERING("Engineering", true),
    ARCHITECTURE("Architecture", true),
    TECHNICAL_CONSULTANCY("Technical Consultancy", true),
    INFORMATION_TECHNOLOGY("Information Technology", true),
    OTHER_PROFESSION("Other Profession (Not Specified)", false)
}

enum class OptOutHistoryWindow(val label: String, val barsTaxYear2026_27: Boolean) {
    NONE("No previous opt-out", false),
    TY_2025_26("Tax Year 2025–26 (1 year ago)", true),
    TY_2024_25("Tax Year 2024–25 (2 years ago)", true),
    TY_2023_24("Tax Year 2023–24 (3 years ago)", true),
    TY_2022_23("Tax Year 2022–23 (4 years ago)", true),
    TY_2021_22("Tax Year 2021–22 (5 years ago)", true),
    EARLIER_THAN_5_YEARS("Tax Year 2020–21 or earlier (> 5 years ago)", false)
}

enum class VehicleCategory(val label: String, val thresholdHint: String) {
    HEAVY_GOODS_VEHICLE(
        label = "Heavy Goods Vehicle",
        thresholdHint = "Gross Vehicle Weight > 12,000 kg"
    ),
    OTHER_GOODS_VEHICLE(
        label = "Other Goods Vehicle",
        thresholdHint = "Gross Vehicle Weight ≤ 12,000 kg"
    )
}

enum class PresumptiveScheme(
    val title: String,
    val legalReference: String
) {
    TABLE_1(
        title = "Table 1 – Eligible Business",
        legalReference = "Section 58(2) – Table 1 of the Income-tax Act, 2025 (as amended by the Finance Act, 2026)"
    ),
    TABLE_2(
        title = "Table 2 – Goods Carriage Business",
        legalReference = "Section 58(2) – Table 2 of the Income-tax Act, 2025 (as amended by the Finance Act, 2026)"
    ),
    TABLE_3(
        title = "Table 3 – Specified Profession",
        legalReference = "Section 58(2) – Table 3 of the Income-tax Act, 2025 (as amended by the Finance Act, 2026)"
    )
}

data class ChapterVIIICDeduction(
    val section: String,
    val title: String
)

val CHAPTER_VIII_C_DEDUCTIONS = listOf(
    ChapterVIIICDeduction("Section 138", "Profits from infrastructure development and specified industrial undertakings"),
    ChapterVIIICDeduction("Section 139", "Profits from development of Special Economic Zones (SEZ)"),
    ChapterVIIICDeduction("Section 140", "Profits of eligible start-ups"),
    ChapterVIIICDeduction("Section 141", "Profits from specified industrial undertakings"),
    ChapterVIIICDeduction("Section 142", "Profits from eligible housing projects"),
    ChapterVIIICDeduction("Section 143", "Profits from undertakings in North-Eastern states"),
    ChapterVIIICDeduction("Section 144", "Newly established units in SEZ"),
    ChapterVIIICDeduction("Section 145", "Collection and processing of biodegradable waste"),
    ChapterVIIICDeduction("Section 146", "Additional employee cost"),
    ChapterVIIICDeduction("Section 147", "Income of offshore banking units and IFSC units"),
    ChapterVIIICDeduction("Section 148", "Certain inter-corporate dividends"),
    ChapterVIIICDeduction("Section 149", "Income of co-operative societies"),
    ChapterVIIICDeduction("Section 150", "Federal co-operative dividend income"),
    ChapterVIIICDeduction("Section 151", "Royalty income of authors of specified books other than textbooks"),
    ChapterVIIICDeduction("Section 152", "Royalty income from patents")
)

data class GoodsVehicleEntry(
    val id: Long = 1L,
    val quantityText: String = "1",
    val category: VehicleCategory = VehicleCategory.HEAVY_GOODS_VEHICLE,
    val grossWeightKgText: String = "",
    val ownershipMonths: Int = 12
)

data class TaxAssessmentInput(
    val residentialStatus: ResidentialStatus? = null,
    val taxpayerType: TaxpayerType? = null,
    val businessNature: BusinessNature? = null,

    // Table 1 – Business Exclusions, Deductions & History
    val isCommissionOrAgency: Boolean? = null,
    val isCarryingSpecifiedProfession: Boolean? = null,
    val isClaimingChapterVIIIC: Boolean? = null,
    val hasPreviouslyOptedOutTable1: Boolean? = null,
    val optOutHistoryWindow: OptOutHistoryWindow = OptOutHistoryWindow.NONE,

    // Table 3 – Specified Profession
    val selectedProfession: SpecifiedProfession? = null,

    // Table 1 & Table 3 – Turnover / Gross Receipts & Cash Receipts
    val annualTurnoverText: String = "",
    val cashReceiptsText: String = "0",
    val allNonCashQualifyForSixPercent: Boolean = true,
    val qualifyingDigitalReceiptsText: String = "",

    // Table 2 – Goods Carriage
    val totalVehiclesOwnedText: String = "1",
    val vehicleEntries: List<GoodsVehicleEntry> = listOf(GoodsVehicleEntry(id = 1L))
)

enum class WizardStep(val stepTitle: String) {
    PROFILE("Taxpayer Profile"),
    ACTIVITY_DETAILS("Scheme Criteria"),
    RECEIPTS("Turnover & Receipts"),
    REVIEW("Review & Verify"),
    RESULT("Eligibility Result")
}

data class VehicleCalculationBreakdown(
    val entryLabel: String,
    val quantity: Int,
    val category: VehicleCategory,
    val weightKg: Double,
    val months: Int,
    val rateDescription: String,
    val presumptiveIncome: Double
)

data class EligibilityResult(
    val isEligible: Boolean,
    val scheme: PresumptiveScheme,
    val cashReceiptsPercentageText: String,
    val applicableTurnoverLimitText: String,
    val reasons: List<String>,
    val applicableRateText: String,
    val calculatedPresumptiveIncome: Double?,
    val calculationDetails: List<String>,
    val vehicleBreakdowns: List<VehicleCalculationBreakdown> = emptyList(),
    val legalReference: String
)
