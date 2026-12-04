package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

object PresumptiveTaxEngine {

    private val TWO_CRORE = BigDecimal("20000000")
    private val THREE_CRORE = BigDecimal("30000000")
    private val FIFTY_LAKH = BigDecimal("5000000")
    private val SEVENTY_FIVE_LAKH = BigDecimal("7500000")
    private val HUNDRED = BigDecimal("100")
    private val FIVE = BigDecimal("5")

    fun evaluate(input: TaxAssessmentInput): EligibilityResult {
        val nature = input.businessNature ?: BusinessNature.BUSINESS
        return when (nature) {
            BusinessNature.BUSINESS -> evaluateTable1(input)
            BusinessNature.GOODS_CARRIAGE -> evaluateTable2(input)
            BusinessNature.PROFESSION -> evaluateTable3(input)
        }
    }

    private fun evaluateTable1(input: TaxAssessmentInput): EligibilityResult {
        val scheme = PresumptiveScheme.TABLE_1
        val reasons = mutableListOf<String>()
        var eligible = true

        // 1. Residential Status Check
        if (input.residentialStatus != ResidentialStatus.RESIDENT) {
            eligible = false
            reasons += "Non-Residents are not eligible under Table 1 (Section 58(2))."
        }

        // 2. Taxpayer Type Check
        val allowedTypes = setOf(
            TaxpayerType.INDIVIDUAL,
            TaxpayerType.HUF,
            TaxpayerType.PARTNERSHIP_FIRM
        )
        if (input.taxpayerType !in allowedTypes) {
            eligible = false
            val typeLabel = input.taxpayerType?.label ?: "Selected taxpayer"
            reasons += "$typeLabel is not eligible under Table 1. Only Resident Individuals, HUFs, and Partnership Firms qualify."
        }

        // 3. Excluded Activities
        if (input.isCommissionOrAgency == true) {
            eligible = false
            reasons += "Taxpayer carries on business involving earning commission, brokerage, or an agency business, which is excluded from Table 1."
        }
        if (input.isCarryingSpecifiedProfession == true) {
            eligible = false
            reasons += "Taxpayer carries on a specified profession covered under Table 3, which is excluded from Table 1."
        }

        // 4. Chapter VIII-C Deductions
        if (input.isClaimingChapterVIIIC == true) {
            eligible = false
            reasons += "Taxpayer is claiming specified deductions under Chapter VIII-C (Sections 138 to 152), making them ineligible for Table 1."
        }

        // 5. Previous 5 Years Opt-Out Rule
        if (input.hasPreviouslyOptedOutTable1 == true && input.optOutHistoryWindow.barsTaxYear2026_27) {
            eligible = false
            reasons += "Taxpayer opted out of Table 1 in ${input.optOutHistoryWindow.label} after previously opting in, which bars eligibility for the subsequent 5 tax years (including Tax Year 2026–27)."
        }

        // 6. Turnover & Cash Receipts Limit
        val turnover = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText) ?: BigDecimal.ZERO
        val cashReceipts = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText) ?: BigDecimal.ZERO

        val cashPercent = calculateCashPercentage(cashReceipts, turnover)
        val cashPercentText = IndianCurrencyFormatter.formatPercentage(cashPercent)
        val isCashWithinFivePercent =
            turnover > BigDecimal.ZERO && cashReceipts.multiply(HUNDRED) <= turnover.multiply(FIVE)

        val applicableLimit = if (isCashWithinFivePercent) THREE_CRORE else TWO_CRORE
        val limitLabel = if (isCashWithinFivePercent) {
            "${IndianCurrencyFormatter.formatInr(THREE_CRORE)} (₹3 Crore — cash receipts ≤ 5%)"
        } else {
            "${IndianCurrencyFormatter.formatInr(TWO_CRORE)} (₹2 Crore — cash receipts > 5%)"
        }

        if (turnover <= BigDecimal.ZERO) {
            eligible = false
            reasons += "Annual turnover must be greater than ₹0."
        } else if (cashReceipts > turnover) {
            eligible = false
            reasons += "Cash receipts cannot exceed total annual turnover."
        } else if (turnover > applicableLimit) {
            eligible = false
            reasons += "Annual turnover of ${IndianCurrencyFormatter.formatInr(turnover)} exceeds the applicable limit of ${IndianCurrencyFormatter.formatInr(applicableLimit)}."
        }

        val rateText = "6% of qualifying banking/digital receipts & 8% of cash receipts"

        if (eligible) {
            reasons += "Taxpayer is a ${input.residentialStatus?.label} ${input.taxpayerType?.label}, qualifying under Table 1."
            reasons += "No excluded activities (commission, brokerage, agency, or specified profession) or Chapter VIII-C deductions claimed."
            if (input.hasPreviouslyOptedOutTable1 == true) {
                reasons += "Previous opt-out occurred more than 5 tax years ago, so the 5-year bar has expired."
            } else {
                reasons += "No disqualifying opt-out from Table 1 in the previous 5 tax years."
            }
            reasons += if (isCashWithinFivePercent) {
                "Cash receipts ($cashPercentText) do not exceed 5% of total turnover, unlocking the enhanced ₹3 Crore limit."
            } else {
                "Cash receipts ($cashPercentText) exceed 5% of total turnover; turnover is within the ₹2 Crore limit."
            }

            val nonCashReceipts = (turnover - cashReceipts).max(BigDecimal.ZERO)
            val qualifyingDigital = if (input.allNonCashQualifyForSixPercent) {
                nonCashReceipts
            } else {
                val entered = IndianCurrencyFormatter.parseDecimal(input.qualifyingDigitalReceiptsText) ?: BigDecimal.ZERO
                entered.coerceIn(BigDecimal.ZERO, nonCashReceipts)
            }
            val eightPercentBase = (turnover - qualifyingDigital).max(BigDecimal.ZERO)

            val digitalIncome = qualifyingDigital.multiply(BigDecimal("0.06"))
            val cashAndOtherIncome = eightPercentBase.multiply(BigDecimal("0.08"))
            val totalIncome = digitalIncome.add(cashAndOtherIncome).setScale(2, RoundingMode.HALF_UP)

            val details = mutableListOf(
                "Total Annual Turnover: ${IndianCurrencyFormatter.formatInr(turnover)}",
                "6% on Qualifying Banking / Digital Receipts (${IndianCurrencyFormatter.formatInr(qualifyingDigital)}): ${IndianCurrencyFormatter.formatInr(digitalIncome, true)}",
                "8% on Cash & Other Receipts (${IndianCurrencyFormatter.formatInr(eightPercentBase)}): ${IndianCurrencyFormatter.formatInr(cashAndOtherIncome, true)}"
            )

            return EligibilityResult(
                isEligible = true,
                scheme = scheme,
                cashReceiptsPercentageText = cashPercentText,
                applicableTurnoverLimitText = limitLabel,
                reasons = reasons,
                applicableRateText = rateText,
                calculatedPresumptiveIncome = totalIncome.toDouble(),
                calculationDetails = details,
                legalReference = scheme.legalReference
            )
        }

        return EligibilityResult(
            isEligible = false,
            scheme = scheme,
            cashReceiptsPercentageText = cashPercentText,
            applicableTurnoverLimitText = limitLabel,
            reasons = reasons,
            applicableRateText = rateText,
            calculatedPresumptiveIncome = null,
            calculationDetails = listOf("Presumptive income cannot be computed because the eligibility conditions under Table 1 are not satisfied."),
            legalReference = scheme.legalReference
        )
    }

    private fun evaluateTable2(input: TaxAssessmentInput): EligibilityResult {
        val scheme = PresumptiveScheme.TABLE_2
        val reasons = mutableListOf<String>()
        var eligible = true

        // 1. Taxpayer Type Check
        val allowedTypes = setOf(
            TaxpayerType.INDIVIDUAL,
            TaxpayerType.HUF,
            TaxpayerType.PARTNERSHIP_FIRM,
            TaxpayerType.LLP,
            TaxpayerType.COMPANY
        )
        if (input.taxpayerType !in allowedTypes) {
            eligible = false
            val typeLabel = input.taxpayerType?.label ?: "Selected taxpayer"
            reasons += "$typeLabel is not eligible under Table 2. Eligible taxpayers are Individual, HUF, Partnership Firm, LLP, and Company."
        }

        // 2. Total Vehicles Count Check (Max 10 at any time during tax year)
        val totalVehicles = input.totalVehiclesOwnedText.trim().toIntOrNull() ?: 0
        if (totalVehicles <= 0) {
            eligible = false
            reasons += "Number of goods carriages owned must be at least 1."
        } else if (totalVehicles > 10) {
            eligible = false
            reasons += "Taxpayer owned $totalVehicles goods carriages during the tax year, exceeding the maximum statutory limit of 10 vehicles at any time during Tax Year 2026–27."
        }

        // 3. Validate entries if totalVehicles <= 10
        val breakdowns = mutableListOf<VehicleCalculationBreakdown>()
        var totalPresumptiveIncome = 0.0
        var totalEnteredQty = 0

        for ((index, entry) in input.vehicleEntries.withIndex()) {
            val qty = entry.quantityText.trim().toIntOrNull() ?: 0
            val weightKg = entry.grossWeightKgText.trim().toDoubleOrNull() ?: 0.0
            val months = entry.ownershipMonths.coerceIn(1, 12)
            totalEnteredQty += qty

            if (qty <= 0 || weightKg <= 0.0) {
                if (eligible) {
                    eligible = false
                    reasons += "Vehicle entry ${index + 1} has invalid quantity or gross vehicle weight."
                }
                continue
            }

            // Determine effective statutory category based on weight > 12,000 kg
            val isHeavy = weightKg > 12_000.0
            val effectiveCategory = if (isHeavy) {
                VehicleCategory.HEAVY_GOODS_VEHICLE
            } else {
                VehicleCategory.OTHER_GOODS_VEHICLE
            }

            val entryIncome: Double
            val rateDesc: String
            if (isHeavy) {
                val tonnes = weightKg / 1000.0
                entryIncome = tonnes * 1_000.0 * months * qty
                rateDesc = "${IndianCurrencyFormatter.formatNumber(tonnes)} tonnes × ₹1,000/tonne × $months mo × $qty vehicle(s)"
            } else {
                entryIncome = 7_500.0 * months * qty
                rateDesc = "₹7,500/vehicle × $months mo × $qty vehicle(s)"
            }

            totalPresumptiveIncome += entryIncome
            breakdowns += VehicleCalculationBreakdown(
                entryLabel = "Entry ${index + 1} (${effectiveCategory.label})",
                quantity = qty,
                category = effectiveCategory,
                weightKg = weightKg,
                months = months,
                rateDescription = rateDesc,
                presumptiveIncome = entryIncome
            )
        }

        if (eligible && totalEnteredQty != totalVehicles) {
            eligible = false
            reasons += "Total vehicle quantities in fleet breakdown ($totalEnteredQty) do not match total vehicles owned ($totalVehicles)."
        }

        val rateText = "Heavy (>12,000 kg): ₹1,000/tonne/month • Other (≤12,000 kg): ₹7,500/vehicle/month"
        val limitText = "No turnover limit (Max 10 goods carriages)"
        val cashPercentText = "Not Applicable (Vehicle-based scheme)"

        if (eligible) {
            reasons += "${input.residentialStatus?.label} ${input.taxpayerType?.label} is an eligible taxpayer category under Table 2."
            if (input.residentialStatus == ResidentialStatus.NON_RESIDENT) {
                reasons += "Unlike Tables 1 and 3, Section 58(2) Table 2 does not bar Non-Residents from opting for presumptive taxation on goods carriages."
            }
            reasons += "Total goods carriages owned ($totalVehicles) does not exceed the ceiling of 10 vehicles at any time during Tax Year 2026–27."

            val details = breakdowns.map {
                "${it.entryLabel} [${IndianCurrencyFormatter.formatNumber(it.weightKg)} kg]: ${it.rateDescription} = ${IndianCurrencyFormatter.formatInr(it.presumptiveIncome, true)}"
            }

            return EligibilityResult(
                isEligible = true,
                scheme = scheme,
                cashReceiptsPercentageText = cashPercentText,
                applicableTurnoverLimitText = limitText,
                reasons = reasons,
                applicableRateText = rateText,
                calculatedPresumptiveIncome = totalPresumptiveIncome,
                calculationDetails = details,
                vehicleBreakdowns = breakdowns,
                legalReference = scheme.legalReference
            )
        }

        return EligibilityResult(
            isEligible = false,
            scheme = scheme,
            cashReceiptsPercentageText = cashPercentText,
            applicableTurnoverLimitText = limitText,
            reasons = reasons,
            applicableRateText = rateText,
            calculatedPresumptiveIncome = null,
            calculationDetails = listOf("Presumptive income cannot be computed because the eligibility conditions under Table 2 are not satisfied."),
            legalReference = scheme.legalReference
        )
    }

    private fun evaluateTable3(input: TaxAssessmentInput): EligibilityResult {
        val scheme = PresumptiveScheme.TABLE_3
        val reasons = mutableListOf<String>()
        var eligible = true

        // 1. Residential Status Check
        if (input.residentialStatus != ResidentialStatus.RESIDENT) {
            eligible = false
            reasons += "Non-Residents are not eligible under Table 3 (Section 58(2))."
        }

        // 2. Taxpayer Type Check (Resident Individual and Partnership Firm ONLY — HUF is NOT eligible)
        val allowedTypes = setOf(
            TaxpayerType.INDIVIDUAL,
            TaxpayerType.PARTNERSHIP_FIRM
        )
        if (input.taxpayerType !in allowedTypes) {
            eligible = false
            val typeLabel = input.taxpayerType?.label ?: "Selected taxpayer"
            reasons += "$typeLabel is not eligible under Table 3. Only Resident Individuals and Partnership Firms (other than LLPs) qualify."
        }

        // 3. Specified Profession Check
        val profession = input.selectedProfession
        if (profession == null || !profession.isSpecified) {
            eligible = false
            reasons += "Taxpayer does not carry on a specified profession (Accountancy, Legal, Medical, Engineering, Architecture, Technical Consultancy, or Information Technology)."
        }

        // 4. Gross Receipts & Cash Receipts Limit
        val grossReceipts = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText) ?: BigDecimal.ZERO
        val cashReceipts = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText) ?: BigDecimal.ZERO

        val cashPercent = calculateCashPercentage(cashReceipts, grossReceipts)
        val cashPercentText = IndianCurrencyFormatter.formatPercentage(cashPercent)
        val isCashWithinFivePercent =
            grossReceipts > BigDecimal.ZERO && cashReceipts.multiply(HUNDRED) <= grossReceipts.multiply(FIVE)

        val applicableLimit = if (isCashWithinFivePercent) SEVENTY_FIVE_LAKH else FIFTY_LAKH
        val limitLabel = if (isCashWithinFivePercent) {
            "${IndianCurrencyFormatter.formatInr(SEVENTY_FIVE_LAKH)} (₹75 Lakh — cash receipts ≤ 5%)"
        } else {
            "${IndianCurrencyFormatter.formatInr(FIFTY_LAKH)} (₹50 Lakh — cash receipts > 5%)"
        }

        if (grossReceipts <= BigDecimal.ZERO) {
            eligible = false
            reasons += "Annual gross receipts must be greater than ₹0."
        } else if (cashReceipts > grossReceipts) {
            eligible = false
            reasons += "Cash receipts cannot exceed total annual gross receipts."
        } else if (grossReceipts > applicableLimit) {
            eligible = false
            reasons += "Annual gross receipts of ${IndianCurrencyFormatter.formatInr(grossReceipts)} exceed the applicable limit of ${IndianCurrencyFormatter.formatInr(applicableLimit)}."
        }

        val rateText = "50% of gross receipts"

        if (eligible) {
            reasons += "Taxpayer is a ${input.residentialStatus?.label} ${input.taxpayerType?.label}, qualifying under Table 3."
            reasons += "Profession '${profession?.label}' is a notified specified profession under Section 58(2) Table 3."
            reasons += if (isCashWithinFivePercent) {
                "Cash receipts ($cashPercentText) do not exceed 5% of total gross receipts, unlocking the enhanced ₹75 Lakh limit."
            } else {
                "Cash receipts ($cashPercentText) exceed 5% of total gross receipts; receipts are within the ₹50 Lakh limit."
            }

            val presumptiveIncome = grossReceipts.multiply(BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP)
            val details = listOf(
                "Total Annual Gross Receipts: ${IndianCurrencyFormatter.formatInr(grossReceipts)}",
                "50% Presumptive Income Rate: ${IndianCurrencyFormatter.formatInr(presumptiveIncome, true)}"
            )

            return EligibilityResult(
                isEligible = true,
                scheme = scheme,
                cashReceiptsPercentageText = cashPercentText,
                applicableTurnoverLimitText = limitLabel,
                reasons = reasons,
                applicableRateText = rateText,
                calculatedPresumptiveIncome = presumptiveIncome.toDouble(),
                calculationDetails = details,
                legalReference = scheme.legalReference
            )
        }

        return EligibilityResult(
            isEligible = false,
            scheme = scheme,
            cashReceiptsPercentageText = cashPercentText,
            applicableTurnoverLimitText = limitLabel,
            reasons = reasons,
            applicableRateText = rateText,
            calculatedPresumptiveIncome = null,
            calculationDetails = listOf("Presumptive income cannot be computed because the eligibility conditions under Table 3 are not satisfied."),
            legalReference = scheme.legalReference
        )
    }

    fun calculateCashPercentage(cashReceipts: BigDecimal, totalTurnover: BigDecimal): Double {
        if (totalTurnover <= BigDecimal.ZERO || cashReceipts <= BigDecimal.ZERO) return 0.0
        return cashReceipts
            .multiply(HUNDRED)
            .divide(totalTurnover, 4, RoundingMode.HALF_UP)
            .toDouble()
    }
}
