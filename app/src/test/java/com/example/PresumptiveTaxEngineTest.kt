package com.example

import com.example.domain.BusinessNature
import com.example.domain.GoodsVehicleEntry
import com.example.domain.IndianCurrencyFormatter
import com.example.domain.OptOutHistoryWindow
import com.example.domain.PresumptiveScheme
import com.example.domain.PresumptiveTaxEngine
import com.example.domain.ResidentialStatus
import com.example.domain.SpecifiedProfession
import com.example.domain.TaxAssessmentInput
import com.example.domain.TaxpayerType
import com.example.domain.VehicleCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresumptiveTaxEngineTest {

    @Test
    fun `indian currency formatting uses lakh and crore commas`() {
        assertEquals("₹1,000", IndianCurrencyFormatter.formatInr(1000L))
        assertEquals("₹75,000", IndianCurrencyFormatter.formatInr(75000L))
        assertEquals("₹50,00,000", IndianCurrencyFormatter.formatInr(5000000L))
        assertEquals("₹3,00,00,000", IndianCurrencyFormatter.formatInr(30000000L))
    }

    @Test
    fun `table 1 eligible with enhanced 3 crore limit when cash receipts up to 5 percent`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.INDIVIDUAL,
            businessNature = BusinessNature.BUSINESS,
            isCommissionOrAgency = false,
            isCarryingSpecifiedProfession = false,
            isClaimingChapterVIIIC = false,
            hasPreviouslyOptedOutTable1 = false,
            annualTurnoverText = "25000000", // 2.5 Cr
            cashReceiptsText = "1000000",    // 10 L (4%)
            allNonCashQualifyForSixPercent = true
        )

        val result = PresumptiveTaxEngine.evaluate(input)

        assertTrue(result.isEligible)
        assertEquals(PresumptiveScheme.TABLE_1, result.scheme)
        assertEquals("4.00%", result.cashReceiptsPercentageText)
        // 6% of 2.4 Cr (14,40,000) + 8% of 10 L (80,000) = 15,20,000
        assertEquals(1_520_000.0, result.calculatedPresumptiveIncome!!, 0.01)
    }

    @Test
    fun `table 1 ineligible when cash exceeds 5 percent and turnover exceeds 2 crore`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.HUF,
            businessNature = BusinessNature.BUSINESS,
            isCommissionOrAgency = false,
            isCarryingSpecifiedProfession = false,
            isClaimingChapterVIIIC = false,
            hasPreviouslyOptedOutTable1 = false,
            annualTurnoverText = "25000000", // 2.5 Cr
            cashReceiptsText = "2000000"     // 20 L (8%)
        )

        val result = PresumptiveTaxEngine.evaluate(input)

        assertFalse(result.isEligible)
        assertEquals("8.00%", result.cashReceiptsPercentageText)
        assertNull(result.calculatedPresumptiveIncome)
    }

    @Test
    fun `table 1 ineligible for non resident, commission, chapter VIIIC, or 5 year opt out`() {
        val base = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.NON_RESIDENT,
            taxpayerType = TaxpayerType.INDIVIDUAL,
            businessNature = BusinessNature.BUSINESS,
            isCommissionOrAgency = true,
            isCarryingSpecifiedProfession = false,
            isClaimingChapterVIIIC = true,
            hasPreviouslyOptedOutTable1 = true,
            optOutHistoryWindow = OptOutHistoryWindow.TY_2023_24,
            annualTurnoverText = "5000000",
            cashReceiptsText = "100000"
        )

        val result = PresumptiveTaxEngine.evaluate(base)
        assertFalse(result.isEligible)
        assertTrue(result.reasons.size >= 4)
    }

    @Test
    fun `table 1 eligible when previous opt out was more than 5 years ago`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.PARTNERSHIP_FIRM,
            businessNature = BusinessNature.BUSINESS,
            isCommissionOrAgency = false,
            isCarryingSpecifiedProfession = false,
            isClaimingChapterVIIIC = false,
            hasPreviouslyOptedOutTable1 = true,
            optOutHistoryWindow = OptOutHistoryWindow.EARLIER_THAN_5_YEARS,
            annualTurnoverText = "10000000", // 1 Cr
            cashReceiptsText = "0"
        )

        val result = PresumptiveTaxEngine.evaluate(input)
        assertTrue(result.isEligible)
        assertEquals(600_000.0, result.calculatedPresumptiveIncome!!, 0.01)
    }

    @Test
    fun `table 2 calculates heavy and other goods vehicles accurately`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.LLP,
            businessNature = BusinessNature.GOODS_CARRIAGE,
            totalVehiclesOwnedText = "2",
            vehicleEntries = listOf(
                GoodsVehicleEntry(
                    id = 1L,
                    quantityText = "1",
                    category = VehicleCategory.HEAVY_GOODS_VEHICLE,
                    grossWeightKgText = "16000", // 16 tonnes * 1000 * 12 = 1,92,000
                    ownershipMonths = 12
                ),
                GoodsVehicleEntry(
                    id = 2L,
                    quantityText = "1",
                    category = VehicleCategory.OTHER_GOODS_VEHICLE,
                    grossWeightKgText = "9000",  // 7500 * 6 = 45,000
                    ownershipMonths = 6
                )
            )
        )

        val result = PresumptiveTaxEngine.evaluate(input)
        assertTrue(result.isEligible)
        assertEquals(PresumptiveScheme.TABLE_2, result.scheme)
        assertEquals(237_000.0, result.calculatedPresumptiveIncome!!, 0.01)
    }

    @Test
    fun `table 2 ineligible when owning more than 10 vehicles`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.COMPANY,
            businessNature = BusinessNature.GOODS_CARRIAGE,
            totalVehiclesOwnedText = "11",
            vehicleEntries = listOf(
                GoodsVehicleEntry(
                    id = 1L,
                    quantityText = "11",
                    category = VehicleCategory.OTHER_GOODS_VEHICLE,
                    grossWeightKgText = "10000",
                    ownershipMonths = 12
                )
            )
        )

        val result = PresumptiveTaxEngine.evaluate(input)
        assertFalse(result.isEligible)
    }

    @Test
    fun `table 3 eligible for specified profession up to 75 lakh when cash up to 5 percent`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.RESIDENT,
            taxpayerType = TaxpayerType.INDIVIDUAL,
            businessNature = BusinessNature.PROFESSION,
            selectedProfession = SpecifiedProfession.INFORMATION_TECHNOLOGY,
            annualTurnoverText = "7000000", // 70 L
            cashReceiptsText = "200000"     // 2 L (2.86%)
        )

        val result = PresumptiveTaxEngine.evaluate(input)
        assertTrue(result.isEligible)
        assertEquals(PresumptiveScheme.TABLE_3, result.scheme)
        assertEquals(3_500_000.0, result.calculatedPresumptiveIncome!!, 0.01)
    }

    @Test
    fun `table 3 ineligible for HUF, Non-Resident, or non-specified profession`() {
        val input = TaxAssessmentInput(
            residentialStatus = ResidentialStatus.NON_RESIDENT,
            taxpayerType = TaxpayerType.HUF,
            businessNature = BusinessNature.PROFESSION,
            selectedProfession = SpecifiedProfession.OTHER_PROFESSION,
            annualTurnoverText = "2000000",
            cashReceiptsText = "0"
        )

        val result = PresumptiveTaxEngine.evaluate(input)
        assertFalse(result.isEligible)
        assertTrue(result.reasons.size >= 3)
    }
}
