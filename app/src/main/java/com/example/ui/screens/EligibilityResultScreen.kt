package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.EligibilityResult
import com.example.domain.IndianCurrencyFormatter
import com.example.ui.theme.DarkEligibleGreen
import com.example.ui.theme.DarkEligibleGreenContainer
import com.example.ui.theme.DarkIneligibleRed
import com.example.ui.theme.DarkIneligibleRedContainer
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenContainer
import com.example.ui.theme.IneligibleRed
import com.example.ui.theme.IneligibleRedContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEligibleGreenContainer
import com.example.ui.theme.OnIneligibleRedContainer

@Composable
fun EligibilityResultScreen(
    result: EligibilityResult,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val statusAccent = if (result.isEligible) {
        if (isDark) DarkEligibleGreen else EligibleGreen
    } else {
        if (isDark) DarkIneligibleRed else IneligibleRed
    }
    val statusBg = if (result.isEligible) {
        if (isDark) DarkEligibleGreenContainer else EligibleGreenContainer
    } else {
        if (isDark) DarkIneligibleRedContainer else IneligibleRedContainer
    }
    val statusOnBg = if (result.isEligible) {
        if (isDark) DarkEligibleGreen else OnEligibleGreenContainer
    } else {
        if (isDark) DarkIneligibleRed else OnIneligibleRedContainer
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Verdict Banner (Green for Eligible, Red for Not Eligible)
        Card(
            colors = CardDefaults.cardColors(containerColor = statusBg),
            border = BorderStroke(1.5.dp, statusAccent),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("eligibility_verdict_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(statusAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (result.isEligible) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = if (result.isEligible) "Eligible" else "Not Eligible",
                        tint = statusAccent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (result.isEligible) "ELIGIBLE" else "NOT ELIGIBLE",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusAccent,
                        modifier = Modifier.testTag("eligibility_status_text")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = result.scheme.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = statusOnBg
                    )
                }
            }
        }

        // 2. Calculated Presumptive Income Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (result.isEligible) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = if (result.isEligible) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Calculate,
                        contentDescription = null,
                        tint = if (result.isEligible) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Calculated Presumptive Income",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (result.isEligible) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.calculatedPresumptiveIncome?.let {
                        IndianCurrencyFormatter.formatInr(it, includeDecimalsIfNeeded = true)
                    } ?: "Not Applicable (Ineligible)",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = if (result.calculatedPresumptiveIncome != null) MonoFontFamily else MaterialTheme.typography.headlineSmall.fontFamily
                    ),
                    color = if (result.isEligible) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        statusAccent
                    },
                    modifier = Modifier.testTag("calculated_income_text")
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    color = if (result.isEligible) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                result.calculationDetails.forEach { detail ->
                    Text(
                        text = "• $detail",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (result.isEligible) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // 3. Key Scheme Parameters Summary
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scheme Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ResultMetricRow(
                    label = "Applicable Scheme",
                    value = result.scheme.title,
                    testTag = "result_scheme_text"
                )
                ResultMetricRow(
                    label = "Cash Receipts Percentage",
                    value = result.cashReceiptsPercentageText,
                    testTag = "result_cash_pct_text"
                )
                ResultMetricRow(
                    label = "Applicable Turnover Limit",
                    value = result.applicableTurnoverLimitText,
                    testTag = "result_turnover_limit_text"
                )
                ResultMetricRow(
                    label = "Applicable Presumptive Rate",
                    value = result.applicableRateText,
                    testTag = "result_rate_text"
                )
            }
        }

        // 4. Reasons for Eligibility or Ineligibility
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (result.isEligible) {
                        "Reasons for Eligibility"
                    } else {
                        "Reasons for Ineligibility"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = statusAccent
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                result.reasons.forEach { reason ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (result.isEligible) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 5. Relevant Legal Reference & Sources
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Relevant Legal Reference",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = result.legalReference,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("result_legal_reference")
                )
                Text(
                    text = "Reference Sources: Income-tax Act, 2025 • Finance Act, 2026 • Income Tax Department's official FAQs and applicable notifications.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 6. Mandatory Disclaimer at the end
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("disclaimer_card")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Disclaimer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.disclaimer_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResultMetricRow(
    label: String,
    value: String,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(testTag)
        )
    }
}
