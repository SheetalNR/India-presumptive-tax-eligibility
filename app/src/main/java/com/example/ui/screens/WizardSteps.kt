package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.BusinessNature
import com.example.domain.GoodsVehicleEntry
import com.example.domain.IndianCurrencyFormatter
import com.example.domain.OptOutHistoryWindow
import com.example.domain.ResidentialStatus
import com.example.domain.SpecifiedProfession
import com.example.domain.TaxAssessmentInput
import com.example.domain.TaxpayerType
import com.example.domain.VehicleCategory
import com.example.domain.WizardStep
import com.example.ui.TaxCheckerUiState
import com.example.ui.TaxCheckerViewModel
import com.example.ui.components.ChapterVIIICReferenceAccordion
import com.example.ui.components.NavyBeigeDropdown
import com.example.ui.components.RupeeInputField
import com.example.ui.components.YesNoQuestionCard
import com.example.ui.theme.MonoFontFamily
import java.math.BigDecimal

@Composable
fun ProfileStepContent(
    input: TaxAssessmentInput,
    errors: Map<String, String>,
    onResidentialStatusSelected: (ResidentialStatus) -> Unit,
    onTaxpayerTypeSelected: (TaxpayerType) -> Unit,
    onBusinessNatureSelected: (BusinessNature) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionIntroCard(
            title = "Taxpayer Profile",
            subtitle = "Select your residential status, legal constitution, and primary business or profession category."
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NavyBeigeDropdown(
                    label = "Residential Status",
                    selectedItem = input.residentialStatus,
                    items = ResidentialStatus.entries,
                    itemLabel = { it.label },
                    onItemSelected = onResidentialStatusSelected,
                    testTag = "residential_status_dropdown",
                    placeholder = "Select Resident or Non-Resident",
                    errorText = errors[TaxCheckerViewModel.KEY_RESIDENTIAL_STATUS]
                )

                NavyBeigeDropdown(
                    label = "Taxpayer Type",
                    selectedItem = input.taxpayerType,
                    items = TaxpayerType.entries,
                    itemLabel = { it.label },
                    onItemSelected = onTaxpayerTypeSelected,
                    testTag = "taxpayer_type_dropdown",
                    placeholder = "Select taxpayer category",
                    errorText = errors[TaxCheckerViewModel.KEY_TAXPAYER_TYPE]
                )

                NavyBeigeDropdown(
                    label = "Nature of Business or Profession",
                    selectedItem = input.businessNature,
                    items = BusinessNature.entries,
                    itemLabel = { it.label },
                    itemSubtitle = { it.subtitle },
                    onItemSelected = onBusinessNatureSelected,
                    testTag = "business_nature_dropdown",
                    placeholder = "Select Business, Profession, or Goods Vehicle",
                    errorText = errors[TaxCheckerViewModel.KEY_BUSINESS_NATURE]
                )
            }
        }
    }
}

@Composable
fun ActivityDetailsStepContent(
    input: TaxAssessmentInput,
    errors: Map<String, String>,
    viewModel: TaxCheckerViewModel,
    modifier: Modifier = Modifier
) {
    when (input.businessNature) {
        BusinessNature.BUSINESS -> Table1CriteriaContent(
            input = input,
            errors = errors,
            viewModel = viewModel,
            modifier = modifier
        )

        BusinessNature.PROFESSION -> Table3ProfessionContent(
            input = input,
            errors = errors,
            onProfessionSelected = viewModel::updateSelectedProfession,
            modifier = modifier
        )

        BusinessNature.GOODS_CARRIAGE -> Table2VehiclesContent(
            input = input,
            errors = errors,
            viewModel = viewModel,
            modifier = modifier
        )

        null -> Unit
    }
}

@Composable
private fun Table1CriteriaContent(
    input: TaxAssessmentInput,
    errors: Map<String, String>,
    viewModel: TaxCheckerViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionIntroCard(
            title = "Business Activities & History",
            subtitle = "Answer these Yes/No questions for your eligible business assessment."
        )

        YesNoQuestionCard(
            question = "1. Do you carry on any business involving earning commission or brokerage, or any agency business?",
            selectedValue = input.isCommissionOrAgency,
            onValueSelected = viewModel::updateCommissionOrAgency,
            yesTag = "commission_yes_btn",
            noTag = "commission_no_btn",
            errorText = errors[TaxCheckerViewModel.KEY_COMMISSION]
        )

        YesNoQuestionCard(
            question = "2. Do you carry on any specified profession (such as accountancy, legal, medical, engineering, architecture, technical consultancy, or IT)?",
            selectedValue = input.isCarryingSpecifiedProfession,
            onValueSelected = viewModel::updateCarryingSpecifiedProfession,
            yesTag = "specified_prof_excl_yes_btn",
            noTag = "specified_prof_excl_no_btn",
            errorText = errors[TaxCheckerViewModel.KEY_SPECIFIED_PROF_EXCL]
        )

        YesNoQuestionCard(
            question = "3. Are you claiming any specified deductions under Chapter VIII-C (Sections 138 to 152)?",
            selectedValue = input.isClaimingChapterVIIIC,
            onValueSelected = viewModel::updateClaimingChapterVIIIC,
            yesTag = "chapter_viiic_yes_btn",
            noTag = "chapter_viiic_no_btn",
            errorText = errors[TaxCheckerViewModel.KEY_CHAPTER_VIIIC],
            extraContent = {
                ChapterVIIICReferenceAccordion()
            }
        )

        YesNoQuestionCard(
            question = "4. Have you previously opted in and then opted out of the Table 1 presumptive scheme in an earlier tax year?",
            helperText = "Applies to previous 5 tax years' presumptive taxation history.",
            selectedValue = input.hasPreviouslyOptedOutTable1,
            onValueSelected = viewModel::updatePreviouslyOptedOut,
            yesTag = "opt_out_yes_btn",
            noTag = "opt_out_no_btn",
            errorText = errors[TaxCheckerViewModel.KEY_OPT_OUT],
            extraContent = {
                AnimatedVisibility(visible = input.hasPreviouslyOptedOutTable1 == true) {
                    Column {
                        Spacer(modifier = Modifier.height(4.dp))
                        NavyBeigeDropdown(
                            label = "In which Tax Year did you opt out?",
                            selectedItem = input.optOutHistoryWindow.takeIf { it != OptOutHistoryWindow.NONE },
                            items = OptOutHistoryWindow.entries.filter { it != OptOutHistoryWindow.NONE },
                            itemLabel = { it.label },
                            onItemSelected = viewModel::updateOptOutWindow,
                            testTag = "opt_out_year_dropdown",
                            placeholder = "Select tax year of opt-out",
                            errorText = errors[TaxCheckerViewModel.KEY_OPT_OUT_WINDOW]
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun Table3ProfessionContent(
    input: TaxAssessmentInput,
    errors: Map<String, String>,
    onProfessionSelected: (SpecifiedProfession) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionIntroCard(
            title = "Nature of Profession",
            subtitle = "Select the profession carried on during Tax Year 2026–27."
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                NavyBeigeDropdown(
                    label = "Profession Category",
                    selectedItem = input.selectedProfession,
                    items = SpecifiedProfession.entries,
                    itemLabel = { it.label },
                    onItemSelected = onProfessionSelected,
                    testTag = "specified_profession_dropdown",
                    placeholder = "Select your profession",
                    errorText = errors[TaxCheckerViewModel.KEY_PROFESSION]
                )
            }
        }
    }
}

@Composable
private fun Table2VehiclesContent(
    input: TaxAssessmentInput,
    errors: Map<String, String>,
    viewModel: TaxCheckerViewModel,
    modifier: Modifier = Modifier
) {
    val totalVehicles = input.totalVehiclesOwnedText.toIntOrNull() ?: 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionIntroCard(
            title = "Goods Carriage Fleet Details",
            subtitle = "Enter the maximum number of goods carriages owned at any time in Tax Year 2026–27 along with category, weight, and ownership period."
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Maximum Number of Goods Carriages Owned at Any Time",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = input.totalVehiclesOwnedText,
                    onValueChange = viewModel::updateTotalVehiclesOwned,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    singleLine = true,
                    isError = errors[TaxCheckerViewModel.KEY_TOTAL_VEHICLES] != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("total_vehicles_input")
                )
                errors[TaxCheckerViewModel.KEY_TOTAL_VEHICLES]?.let { err ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (totalVehicles in 1..10) {
            input.vehicleEntries.forEachIndexed { index, entry ->
                VehicleEntryCard(
                    index = index,
                    entry = entry,
                    canRemove = input.vehicleEntries.size > 1,
                    qtyError = errors["${TaxCheckerViewModel.KEY_VEHICLE_QTY}_${entry.id}"],
                    weightError = errors["${TaxCheckerViewModel.KEY_VEHICLE_WEIGHT}_${entry.id}"],
                    onQtyChanged = { viewModel.updateVehicleQuantity(entry.id, it) },
                    onCategorySelected = { viewModel.updateVehicleCategory(entry.id, it) },
                    onWeightChanged = { viewModel.updateVehicleWeight(entry.id, it) },
                    onMonthsSelected = { viewModel.updateVehicleMonths(entry.id, it) },
                    onRemove = { viewModel.removeVehicleEntry(entry.id) }
                )
            }

            errors[TaxCheckerViewModel.KEY_VEHICLE_SUM]?.let { sumErr ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = sumErr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = viewModel::addVehicleEntry,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("add_vehicle_entry_btn")
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Another Vehicle Specification")
            }
        }
    }
}

@Composable
private fun VehicleEntryCard(
    index: Int,
    entry: GoodsVehicleEntry,
    canRemove: Boolean,
    qtyError: String?,
    weightError: String?,
    onQtyChanged: (String) -> Unit,
    onCategorySelected: (VehicleCategory) -> Unit,
    onWeightChanged: (String) -> Unit,
    onMonthsSelected: (Int) -> Unit,
    onRemove: () -> Unit
) {
    val parsedWeight = entry.grossWeightKgText.toDoubleOrNull()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vehicle Entry #${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (canRemove) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("remove_vehicle_${index}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove vehicle entry",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(0.42f)) {
                    Text(
                        text = "No. of Vehicles",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = entry.quantityText,
                        onValueChange = onQtyChanged,
                        singleLine = true,
                        isError = qtyError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("vehicle_qty_${index}")
                    )
                    qtyError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Column(modifier = Modifier.weight(0.58f)) {
                    NavyBeigeDropdown(
                        label = "Ownership Period",
                        selectedItem = entry.ownershipMonths,
                        items = (1..12).toList(),
                        itemLabel = { "$it ${if (it == 1) "Month" else "Months"}" },
                        onItemSelected = onMonthsSelected,
                        testTag = "vehicle_months_${index}"
                    )
                }
            }

            Text(
                text = "Count any part of a month owned as a full month (1–12 months).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            NavyBeigeDropdown(
                label = "Vehicle Category",
                selectedItem = entry.category,
                items = VehicleCategory.entries,
                itemLabel = { it.label },
                itemSubtitle = { it.thresholdHint },
                onItemSelected = onCategorySelected,
                testTag = "vehicle_category_${index}"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Gross Vehicle Weight (kg)",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = entry.grossWeightKgText,
                    onValueChange = onWeightChanged,
                    placeholder = { Text("e.g., 16000") },
                    suffix = { Text("kg") },
                    singleLine = true,
                    isError = weightError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("vehicle_weight_${index}")
                )
                if (parsedWeight != null && parsedWeight > 0 && weightError == null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val tonnesText = IndianCurrencyFormatter.formatNumber(parsedWeight / 1000.0)
                    Text(
                        text = "$tonnesText tonnes (${if (parsedWeight > 12_000.0) "Heavy Goods Vehicle > 12,000 kg" else "Other Goods Vehicle ≤ 12,000 kg"})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                weightError?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptsStepContent(
    uiState: TaxCheckerUiState,
    viewModel: TaxCheckerViewModel,
    modifier: Modifier = Modifier
) {
    val input = uiState.input
    val errors = uiState.validationErrors
    val isBusiness = input.businessNature == BusinessNature.BUSINESS

    val turnoverLabel = if (isBusiness) {
        "Annual Turnover / Gross Receipts (₹)"
    } else {
        "Annual Gross Receipts (₹)"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionIntroCard(
            title = if (isBusiness) "Turnover & Cash Receipts" else "Gross Receipts & Cash Receipts",
            subtitle = "Enter your annual receipts and cash portion to evaluate limits and presumptive income."
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RupeeInputField(
                    label = turnoverLabel,
                    value = input.annualTurnoverText,
                    onValueChange = viewModel::updateAnnualTurnover,
                    testTag = "annual_turnover_input",
                    errorText = errors[TaxCheckerViewModel.KEY_TURNOVER]
                )

                RupeeInputField(
                    label = "Cash Receipts (₹)",
                    helperText = "Include non-account-payee cheques and non-account-payee bank drafts in cash receipts.",
                    value = input.cashReceiptsText,
                    onValueChange = viewModel::updateCashReceipts,
                    testTag = "cash_receipts_input",
                    errorText = errors[TaxCheckerViewModel.KEY_CASH]
                )

                // Auto-calculated Cash Receipts Percentage Banner
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Percent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cash Receipts Percentage",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = uiState.liveCashReceiptsPercentage,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("live_cash_percentage_text")
                        )
                    }
                }
            }
        }

        if (isBusiness) {
            val turnover = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText) ?: BigDecimal.ZERO
            val cash = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText) ?: BigDecimal.ZERO
            val nonCash = (turnover - cash).max(BigDecimal.ZERO)

            YesNoQuestionCard(
                question = "Were all non-cash banking/digital receipts (${IndianCurrencyFormatter.formatInr(nonCash)}) received within the prescribed time limit?",
                helperText = "Qualifying banking or digital receipts received by the return due date are taxed at 6%; others are taxed at 8%.",
                selectedValue = input.allNonCashQualifyForSixPercent,
                onValueSelected = viewModel::updateAllNonCashQualify,
                yesTag = "all_digital_qualify_yes_btn",
                noTag = "all_digital_qualify_no_btn",
                extraContent = {
                    AnimatedVisibility(visible = !input.allNonCashQualifyForSixPercent) {
                        RupeeInputField(
                            label = "Qualifying Banking / Digital Receipts Received Within Prescribed Time Limit (₹)",
                            value = input.qualifyingDigitalReceiptsText,
                            onValueChange = viewModel::updateQualifyingDigitalReceipts,
                            testTag = "qualifying_digital_input",
                            errorText = errors[TaxCheckerViewModel.KEY_DIGITAL]
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun ReviewStepContent(
    uiState: TaxCheckerUiState,
    onEditStep: (WizardStep) -> Unit,
    modifier: Modifier = Modifier
) {
    val input = uiState.input

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionIntroCard(
            title = "Review & Verify Answers",
            subtitle = "Confirm or edit your inputs below, then tap Check Eligibility."
        )

        ReviewSummaryCard(
            title = "1. Taxpayer Profile",
            onEdit = { onEditStep(WizardStep.PROFILE) },
            editTag = "edit_profile_btn"
        ) {
            ReviewRow("Residential Status", input.residentialStatus?.label ?: "—")
            ReviewRow("Taxpayer Type", input.taxpayerType?.label ?: "—")
            ReviewRow("Nature of Activity", input.businessNature?.label ?: "—")
        }

        ReviewSummaryCard(
            title = "2. Scheme Criteria",
            onEdit = { onEditStep(WizardStep.ACTIVITY_DETAILS) },
            editTag = "edit_activity_btn"
        ) {
            when (input.businessNature) {
                BusinessNature.BUSINESS -> {
                    ReviewRow("Commission / Brokerage / Agency", boolText(input.isCommissionOrAgency))
                    ReviewRow("Carrying Specified Profession", boolText(input.isCarryingSpecifiedProfession))
                    ReviewRow("Claiming Chapter VIII-C Deductions", boolText(input.isClaimingChapterVIIIC))
                    ReviewRow("Previously Opted Out (Table 1)", boolText(input.hasPreviouslyOptedOutTable1))
                    if (input.hasPreviouslyOptedOutTable1 == true) {
                        ReviewRow("Year of Opt-Out", input.optOutHistoryWindow.label)
                    }
                }

                BusinessNature.PROFESSION -> {
                    ReviewRow("Selected Profession", input.selectedProfession?.label ?: "—")
                }

                BusinessNature.GOODS_CARRIAGE -> {
                    val total = input.totalVehiclesOwnedText.toIntOrNull() ?: 0
                    ReviewRow("Total Goods Carriages Owned", "$total")
                    if (total in 1..10) {
                        input.vehicleEntries.forEachIndexed { idx, entry ->
                            val qty = entry.quantityText.toIntOrNull() ?: 0
                            val wt = entry.grossWeightKgText.toDoubleOrNull() ?: 0.0
                            ReviewRow(
                                "Entry #${idx + 1}",
                                "$qty × ${entry.category.label} (${IndianCurrencyFormatter.formatNumber(wt)} kg, ${entry.ownershipMonths} mo)"
                            )
                        }
                    }
                }

                null -> Unit
            }
        }

        if (input.businessNature != BusinessNature.GOODS_CARRIAGE) {
            val turnover = IndianCurrencyFormatter.parseDecimal(input.annualTurnoverText) ?: BigDecimal.ZERO
            val cash = IndianCurrencyFormatter.parseDecimal(input.cashReceiptsText) ?: BigDecimal.ZERO
            ReviewSummaryCard(
                title = "3. Turnover & Receipts",
                onEdit = { onEditStep(WizardStep.RECEIPTS) },
                editTag = "edit_receipts_btn"
            ) {
                ReviewRow(
                    if (input.businessNature == BusinessNature.BUSINESS) "Annual Turnover" else "Annual Gross Receipts",
                    IndianCurrencyFormatter.formatInr(turnover, true)
                )
                ReviewRow("Cash Receipts (incl. non-a/c-payee)", IndianCurrencyFormatter.formatInr(cash, true))
                ReviewRow("Cash Receipts Percentage", uiState.liveCashReceiptsPercentage)
                if (input.businessNature == BusinessNature.BUSINESS) {
                    ReviewRow(
                        "All Non-Cash Received on Time",
                        if (input.allNonCashQualifyForSixPercent) "Yes" else "No"
                    )
                    if (!input.allNonCashQualifyForSixPercent) {
                        val dig = IndianCurrencyFormatter.parseDecimal(input.qualifyingDigitalReceiptsText) ?: BigDecimal.ZERO
                        ReviewRow("Qualifying Digital Receipts (6%)", IndianCurrencyFormatter.formatInr(dig, true))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionIntroCard(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReviewSummaryCard(
    title: String,
    onEdit: () -> Unit,
    editTag: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(editTag)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit $title",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.48f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.52f)
        )
    }
}

private fun boolText(value: Boolean?): String = when (value) {
    true -> "Yes"
    false -> "No"
    null -> "—"
}
