package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.BusinessNature
import com.example.domain.EligibilityResult
import com.example.domain.GoodsVehicleEntry
import com.example.domain.IndianCurrencyFormatter
import com.example.domain.OptOutHistoryWindow
import com.example.domain.PresumptiveTaxEngine
import com.example.domain.ResidentialStatus
import com.example.domain.SpecifiedProfession
import com.example.domain.TaxAssessmentInput
import com.example.domain.TaxpayerType
import com.example.domain.VehicleCategory
import com.example.domain.WizardStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal

data class TaxCheckerUiState(
    val currentStep: WizardStep = WizardStep.PROFILE,
    val input: TaxAssessmentInput = TaxAssessmentInput(),
    val validationErrors: Map<String, String> = emptyMap(),
    val result: EligibilityResult? = null
) {
    val activeSteps: List<WizardStep>
        get() = when (input.businessNature) {
            BusinessNature.GOODS_CARRIAGE -> listOf(
                WizardStep.PROFILE,
                WizardStep.ACTIVITY_DETAILS,
                WizardStep.REVIEW
            )
            else -> listOf(
                WizardStep.PROFILE,
                WizardStep.ACTIVITY_DETAILS,
                WizardStep.RECEIPTS,
                WizardStep.REVIEW
            )
        }

    val currentStepIndex: Int
        get() = activeSteps.indexOf(currentStep).coerceAtLeast(0)

    val liveCashReceiptsPercentage: String
        get() {
            val turnover = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText)
            val cash = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText)
            if (turnover == null || turnover <= BigDecimal.ZERO || cash == null || cash < BigDecimal.ZERO) {
                return "0.00%"
            }
            val pct = PresumptiveTaxEngine.calculateCashPercentage(cash, turnover)
            return IndianCurrencyFormatter.formatPercentage(pct)
        }
}

class TaxCheckerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TaxCheckerUiState())
    val uiState: StateFlow<TaxCheckerUiState> = _uiState.asStateFlow()

    private var nextVehicleId = 2L

    fun updateResidentialStatus(status: ResidentialStatus) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(residentialStatus = status),
                validationErrors = state.validationErrors - KEY_RESIDENTIAL_STATUS
            )
        }
    }

    fun updateTaxpayerType(type: TaxpayerType) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(taxpayerType = type),
                validationErrors = state.validationErrors - KEY_TAXPAYER_TYPE
            )
        }
    }

    fun updateBusinessNature(nature: BusinessNature) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(businessNature = nature),
                validationErrors = state.validationErrors - KEY_BUSINESS_NATURE
            )
        }
    }

    fun updateCommissionOrAgency(value: Boolean) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(isCommissionOrAgency = value),
                validationErrors = state.validationErrors - KEY_COMMISSION
            )
        }
    }

    fun updateCarryingSpecifiedProfession(value: Boolean) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(isCarryingSpecifiedProfession = value),
                validationErrors = state.validationErrors - KEY_SPECIFIED_PROF_EXCL
            )
        }
    }

    fun updateClaimingChapterVIIIC(value: Boolean) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(isClaimingChapterVIIIC = value),
                validationErrors = state.validationErrors - KEY_CHAPTER_VIIIC
            )
        }
    }

    fun updatePreviouslyOptedOut(value: Boolean) {
        _uiState.update { state ->
            val updatedWindow = if (value) state.input.optOutHistoryWindow else OptOutHistoryWindow.NONE
            state.copy(
                input = state.input.copy(
                    hasPreviouslyOptedOutTable1 = value,
                    optOutHistoryWindow = updatedWindow
                ),
                validationErrors = state.validationErrors - KEY_OPT_OUT - KEY_OPT_OUT_WINDOW
            )
        }
    }

    fun updateOptOutWindow(window: OptOutHistoryWindow) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(optOutHistoryWindow = window),
                validationErrors = state.validationErrors - KEY_OPT_OUT_WINDOW
            )
        }
    }

    fun updateSelectedProfession(profession: SpecifiedProfession) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(selectedProfession = profession),
                validationErrors = state.validationErrors - KEY_PROFESSION
            )
        }
    }

    fun updateAnnualTurnover(text: String) {
        val sanitized = sanitizeDecimalInput(text)
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(annualTurnoverText = sanitized),
                validationErrors = state.validationErrors - KEY_TURNOVER - KEY_CASH - KEY_DIGITAL
            )
        }
    }

    fun updateCashReceipts(text: String) {
        val sanitized = sanitizeDecimalInput(text)
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(cashReceiptsText = sanitized),
                validationErrors = state.validationErrors - KEY_CASH - KEY_DIGITAL
            )
        }
    }

    fun updateAllNonCashQualify(qualifies: Boolean) {
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(
                    allNonCashQualifyForSixPercent = qualifies,
                    qualifyingDigitalReceiptsText = if (qualifies) "" else state.input.qualifyingDigitalReceiptsText
                ),
                validationErrors = state.validationErrors - KEY_DIGITAL
            )
        }
    }

    fun updateQualifyingDigitalReceipts(text: String) {
        val sanitized = sanitizeDecimalInput(text)
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(qualifyingDigitalReceiptsText = sanitized),
                validationErrors = state.validationErrors - KEY_DIGITAL
            )
        }
    }

    fun updateTotalVehiclesOwned(text: String) {
        val sanitized = text.filter { it.isDigit() }.take(3)
        _uiState.update { state ->
            state.copy(
                input = state.input.copy(totalVehiclesOwnedText = sanitized),
                validationErrors = state.validationErrors - KEY_TOTAL_VEHICLES - KEY_VEHICLE_SUM
            )
        }
    }

    fun addVehicleEntry() {
        _uiState.update { state ->
            val newEntry = GoodsVehicleEntry(id = nextVehicleId++)
            state.copy(
                input = state.input.copy(vehicleEntries = state.input.vehicleEntries + newEntry),
                validationErrors = state.validationErrors - KEY_VEHICLE_SUM
            )
        }
    }

    fun removeVehicleEntry(id: Long) {
        _uiState.update { state ->
            if (state.input.vehicleEntries.size <= 1) return@update state
            state.copy(
                input = state.input.copy(
                    vehicleEntries = state.input.vehicleEntries.filterNot { it.id == id }
                ),
                validationErrors = clearVehicleErrors(state.validationErrors)
            )
        }
    }

    fun updateVehicleQuantity(id: Long, qtyText: String) {
        val sanitized = qtyText.filter { it.isDigit() }.take(2)
        _uiState.update { state ->
            val updated = state.input.vehicleEntries.map {
                if (it.id == id) it.copy(quantityText = sanitized) else it
            }
            state.copy(
                input = state.input.copy(vehicleEntries = updated),
                validationErrors = state.validationErrors - "${KEY_VEHICLE_QTY}_$id" - KEY_VEHICLE_SUM
            )
        }
    }

    fun updateVehicleCategory(id: Long, category: VehicleCategory) {
        _uiState.update { state ->
            val updated = state.input.vehicleEntries.map {
                if (it.id == id) it.copy(category = category) else it
            }
            state.copy(
                input = state.input.copy(vehicleEntries = updated),
                validationErrors = state.validationErrors - "${KEY_VEHICLE_WEIGHT}_$id"
            )
        }
    }

    fun updateVehicleWeight(id: Long, weightText: String) {
        val sanitized = sanitizeDecimalInput(weightText)
        val parsedWeight = sanitized.toDoubleOrNull()
        _uiState.update { state ->
            val updated = state.input.vehicleEntries.map { entry ->
                if (entry.id == id) {
                    val autoCategory = when {
                        parsedWeight == null -> entry.category
                        parsedWeight > 12_000.0 -> VehicleCategory.HEAVY_GOODS_VEHICLE
                        else -> VehicleCategory.OTHER_GOODS_VEHICLE
                    }
                    entry.copy(grossWeightKgText = sanitized, category = autoCategory)
                } else {
                    entry
                }
            }
            state.copy(
                input = state.input.copy(vehicleEntries = updated),
                validationErrors = state.validationErrors - "${KEY_VEHICLE_WEIGHT}_$id"
            )
        }
    }

    fun updateVehicleMonths(id: Long, months: Int) {
        val clamped = months.coerceIn(1, 12)
        _uiState.update { state ->
            val updated = state.input.vehicleEntries.map {
                if (it.id == id) it.copy(ownershipMonths = clamped) else it
            }
            state.copy(
                input = state.input.copy(vehicleEntries = updated)
            )
        }
    }

    fun onNextClicked() {
        val state = _uiState.value
        val errors = validateStep(state.currentStep, state.input)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(validationErrors = errors) }
            return
        }

        val steps = state.activeSteps
        val idx = steps.indexOf(state.currentStep)
        if (idx in 0 until steps.lastIndex) {
            _uiState.update {
                it.copy(
                    currentStep = steps[idx + 1],
                    validationErrors = emptyMap()
                )
            }
        }
    }

    fun onBackClicked() {
        val state = _uiState.value
        if (state.currentStep == WizardStep.RESULT) {
            _uiState.update {
                it.copy(
                    currentStep = WizardStep.REVIEW,
                    validationErrors = emptyMap()
                )
            }
            return
        }
        val steps = state.activeSteps
        val idx = steps.indexOf(state.currentStep)
        if (idx > 0) {
            _uiState.update {
                it.copy(
                    currentStep = steps[idx - 1],
                    validationErrors = emptyMap()
                )
            }
        }
    }

    fun jumpToStep(step: WizardStep) {
        _uiState.update {
            it.copy(
                currentStep = step,
                validationErrors = emptyMap()
            )
        }
    }

    fun onCheckEligibilityClicked() {
        val state = _uiState.value
        val allErrors = buildMap {
            state.activeSteps.filter { it != WizardStep.REVIEW }.forEach { step ->
                putAll(validateStep(step, state.input))
            }
        }
        if (allErrors.isNotEmpty()) {
            val firstBrokenStep = state.activeSteps.firstOrNull { step ->
                validateStep(step, state.input).isNotEmpty()
            } ?: WizardStep.PROFILE
            _uiState.update {
                it.copy(
                    currentStep = firstBrokenStep,
                    validationErrors = validateStep(firstBrokenStep, state.input)
                )
            }
            return
        }

        val evaluation = PresumptiveTaxEngine.evaluate(state.input)
        _uiState.update {
            it.copy(
                result = evaluation,
                currentStep = WizardStep.RESULT,
                validationErrors = emptyMap()
            )
        }
    }

    fun reset() {
        nextVehicleId = 2L
        _uiState.value = TaxCheckerUiState()
    }

    private fun validateStep(step: WizardStep, input: TaxAssessmentInput): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        when (step) {
            WizardStep.PROFILE -> {
                if (input.residentialStatus == null) {
                    errors[KEY_RESIDENTIAL_STATUS] = "Please select your residential status."
                }
                if (input.taxpayerType == null) {
                    errors[KEY_TAXPAYER_TYPE] = "Please select your taxpayer type."
                }
                if (input.businessNature == null) {
                    errors[KEY_BUSINESS_NATURE] = "Please select the nature of business or profession."
                }
            }

            WizardStep.ACTIVITY_DETAILS -> {
                when (input.businessNature) {
                    BusinessNature.BUSINESS -> {
                        if (input.isCommissionOrAgency == null) {
                            errors[KEY_COMMISSION] = "Please answer Yes or No."
                        }
                        if (input.isCarryingSpecifiedProfession == null) {
                            errors[KEY_SPECIFIED_PROF_EXCL] = "Please answer Yes or No."
                        }
                        if (input.isClaimingChapterVIIIC == null) {
                            errors[KEY_CHAPTER_VIIIC] = "Please answer Yes or No."
                        }
                        if (input.hasPreviouslyOptedOutTable1 == null) {
                            errors[KEY_OPT_OUT] = "Please answer Yes or No."
                        } else if (input.hasPreviouslyOptedOutTable1 && input.optOutHistoryWindow == OptOutHistoryWindow.NONE) {
                            errors[KEY_OPT_OUT_WINDOW] = "Please select the tax year when you opted out."
                        }
                    }

                    BusinessNature.PROFESSION -> {
                        if (input.selectedProfession == null) {
                            errors[KEY_PROFESSION] = "Please select your profession."
                        }
                    }

                    BusinessNature.GOODS_CARRIAGE -> {
                        val totalVehicles = input.totalVehiclesOwnedText.toIntOrNull()
                        if (totalVehicles == null || totalVehicles <= 0) {
                            errors[KEY_TOTAL_VEHICLES] = "Enter at least 1 goods carriage."
                        } else if (totalVehicles <= 10) {
                            var qtySum = 0
                            for (entry in input.vehicleEntries) {
                                val qty = entry.quantityText.toIntOrNull()
                                if (qty == null || qty <= 0) {
                                    errors["${KEY_VEHICLE_QTY}_${entry.id}"] = "Enter valid count (≥ 1)."
                                } else {
                                    qtySum += qty
                                }
                                val weight = entry.grossWeightKgText.toDoubleOrNull()
                                if (weight == null || weight <= 0.0) {
                                    errors["${KEY_VEHICLE_WEIGHT}_${entry.id}"] = "Enter gross vehicle weight in kg."
                                } else if (entry.category == VehicleCategory.HEAVY_GOODS_VEHICLE && weight <= 12_000.0) {
                                    errors["${KEY_VEHICLE_WEIGHT}_${entry.id}"] = "Heavy Goods Vehicle requires weight > 12,000 kg."
                                } else if (entry.category == VehicleCategory.OTHER_GOODS_VEHICLE && weight > 12_000.0) {
                                    errors["${KEY_VEHICLE_WEIGHT}_${entry.id}"] = "Other Goods Vehicle requires weight ≤ 12,000 kg."
                                }
                            }
                            if (qtySum != totalVehicles && errors.none { it.key.startsWith(KEY_VEHICLE_QTY) }) {
                                errors[KEY_VEHICLE_SUM] = "Sum of vehicle counts ($qtySum) must equal total vehicles owned ($totalVehicles)."
                            }
                        }
                    }

                    null -> Unit
                }
            }

            WizardStep.RECEIPTS -> {
                val turnover = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText)
                val cash = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText)
                if (turnover == null || turnover <= BigDecimal.ZERO) {
                    errors[KEY_TURNOVER] = "Enter a valid amount greater than ₹0."
                }
                if (cash == null || cash < BigDecimal.ZERO) {
                    errors[KEY_CASH] = "Enter valid cash receipts (0 or more)."
                } else if (turnover != null && turnover > BigDecimal.ZERO && cash > turnover) {
                    errors[KEY_CASH] = "Cash receipts cannot exceed total turnover/gross receipts."
                }

                if (input.businessNature == BusinessNature.BUSINESS &&
                    !input.allNonCashQualifyForSixPercent &&
                    turnover != null &&
                    cash != null &&
                    cash <= turnover
                ) {
                    val nonCash = turnover - cash
                    val digital = IndianCurrencyFormatter.parseDecimal(input.qualifyingDigitalReceiptsText)
                    if (digital == null || digital < BigDecimal.ZERO) {
                        errors[KEY_DIGITAL] = "Enter valid qualifying banking/digital receipts."
                    } else if (digital > nonCash) {
                        errors[KEY_DIGITAL] = "Cannot exceed non-cash receipts (${IndianCurrencyFormatter.formatInr(nonCash)})."
                    }
                }
            }

            WizardStep.REVIEW, WizardStep.RESULT -> Unit
        }
        return errors
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val builder = StringBuilder()
        var dotSeen = false
        var decimalsCount = 0
        for (ch in raw) {
            if (ch.isDigit()) {
                if (dotSeen) {
                    if (decimalsCount < 2) {
                        builder.append(ch)
                        decimalsCount++
                    }
                } else {
                    if (builder.length < 13) builder.append(ch)
                }
            } else if (ch == '.' && !dotSeen) {
                dotSeen = true
                if (builder.isEmpty()) builder.append('0')
                builder.append('.')
            }
        }
        return builder.toString()
    }

    private fun clearVehicleErrors(errors: Map<String, String>): Map<String, String> =
        errors.filterKeys { !it.startsWith(KEY_VEHICLE_QTY) && !it.startsWith(KEY_VEHICLE_WEIGHT) && it != KEY_VEHICLE_SUM }

    companion object {
        const val KEY_RESIDENTIAL_STATUS = "residential_status"
        const val KEY_TAXPAYER_TYPE = "taxpayer_type"
        const val KEY_BUSINESS_NATURE = "business_nature"
        const val KEY_COMMISSION = "commission"
        const val KEY_SPECIFIED_PROF_EXCL = "specified_prof_excl"
        const val KEY_CHAPTER_VIIIC = "chapter_viiic"
        const val KEY_OPT_OUT = "opt_out"
        const val KEY_OPT_OUT_WINDOW = "opt_out_window"
        const val KEY_PROFESSION = "profession"
        const val KEY_TURNOVER = "turnover"
        const val KEY_CASH = "cash"
        const val KEY_DIGITAL = "digital"
        const val KEY_TOTAL_VEHICLES = "total_vehicles"
        const val KEY_VEHICLE_QTY = "vehicle_qty"
        const val KEY_VEHICLE_WEIGHT = "vehicle_weight"
        const val KEY_VEHICLE_SUM = "vehicle_sum"
    }
}
