package com.example

import com.example.domain.BusinessNature
import com.example.domain.OptOutHistoryWindow
import com.example.domain.ResidentialStatus
import com.example.domain.SpecifiedProfession
import com.example.domain.TaxpayerType
import com.example.domain.WizardStep
import com.example.ui.TaxCheckerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaxCheckerViewModelTest {

    @Test
    fun `business flow navigates through all steps, validates inputs, evaluates, and resets`() {
        val vm = TaxCheckerViewModel()

        // Try advancing without selecting anything -> stays on PROFILE with errors
        vm.onNextClicked()
        assertEquals(WizardStep.PROFILE, vm.uiState.value.currentStep)
        assertTrue(vm.uiState.value.validationErrors.isNotEmpty())

        // Complete Step 1
        vm.updateResidentialStatus(ResidentialStatus.RESIDENT)
        vm.updateTaxpayerType(TaxpayerType.INDIVIDUAL)
        vm.updateBusinessNature(BusinessNature.BUSINESS)
        vm.onNextClicked()
        assertEquals(WizardStep.ACTIVITY_DETAILS, vm.uiState.value.currentStep)

        // Complete Step 2 (Table 1)
        vm.updateCommissionOrAgency(false)
        vm.updateCarryingSpecifiedProfession(false)
        vm.updateClaimingChapterVIIIC(false)
        vm.updatePreviouslyOptedOut(false)
        vm.onNextClicked()
        assertEquals(WizardStep.RECEIPTS, vm.uiState.value.currentStep)

        // Step 3: Live cash percentage calculation
        vm.updateAnnualTurnover("10000000") // 1 Cr
        vm.updateCashReceipts("500000")      // 5 L -> 5.00%
        assertEquals("5.00%", vm.uiState.value.liveCashReceiptsPercentage)

        vm.onNextClicked()
        assertEquals(WizardStep.REVIEW, vm.uiState.value.currentStep)

        // Edit back to Step 2 and flip Opt-Out to recent year
        vm.jumpToStep(WizardStep.ACTIVITY_DETAILS)
        assertEquals(WizardStep.ACTIVITY_DETAILS, vm.uiState.value.currentStep)
        vm.updatePreviouslyOptedOut(true)
        vm.updateOptOutWindow(OptOutHistoryWindow.TY_2024_25)
        vm.onNextClicked()
        vm.onNextClicked()
        assertEquals(WizardStep.REVIEW, vm.uiState.value.currentStep)

        // Check Eligibility -> Ineligible due to opt-out
        vm.onCheckEligibilityClicked()
        assertEquals(WizardStep.RESULT, vm.uiState.value.currentStep)
        assertNotNull(vm.uiState.value.result)
        assertFalse(vm.uiState.value.result!!.isEligible)

        // Reset clears back to Profile
        vm.reset()
        assertEquals(WizardStep.PROFILE, vm.uiState.value.currentStep)
        assertNull(vm.uiState.value.result)
    }

    @Test
    fun `goods carriage flow skips receipts step`() {
        val vm = TaxCheckerViewModel()
        vm.updateResidentialStatus(ResidentialStatus.RESIDENT)
        vm.updateTaxpayerType(TaxpayerType.COMPANY)
        vm.updateBusinessNature(BusinessNature.GOODS_CARRIAGE)

        assertEquals(
            listOf(WizardStep.PROFILE, WizardStep.ACTIVITY_DETAILS, WizardStep.REVIEW),
            vm.uiState.value.activeSteps
        )
    }

    @Test
    fun `profession flow evaluates Table 3 properly`() {
        val vm = TaxCheckerViewModel()
        vm.updateResidentialStatus(ResidentialStatus.RESIDENT)
        vm.updateTaxpayerType(TaxpayerType.PARTNERSHIP_FIRM)
        vm.updateBusinessNature(BusinessNature.PROFESSION)
        vm.onNextClicked()

        vm.updateSelectedProfession(SpecifiedProfession.ACCOUNTANCY)
        vm.onNextClicked()

        vm.updateAnnualTurnover("4000000") // 40 L
        vm.updateCashReceipts("500000")    // 5 L (12.5% > 5% -> 50 L limit still ok)
        assertEquals("12.50%", vm.uiState.value.liveCashReceiptsPercentage)
        vm.onNextClicked()
        vm.onCheckEligibilityClicked()

        val result = vm.uiState.value.result!!
        assertTrue(result.isEligible)
        assertEquals(2_000_000.0, result.calculatedPresumptiveIncome!!, 0.01)
    }
}
