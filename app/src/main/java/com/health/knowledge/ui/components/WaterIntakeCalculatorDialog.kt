package com.health.knowledge.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.health.knowledge.habit.WaterIntakeCalculator
import com.health.knowledge.ui.theme.AppText
import com.health.knowledge.ui.theme.CardShape
import com.health.knowledge.ui.theme.CompactCardShape
import com.health.knowledge.ui.theme.ControlShape
import com.health.knowledge.ui.theme.DialogShape
import com.health.knowledge.ui.theme.Spacing
import com.health.knowledge.ui.theme.appBorder
import com.health.knowledge.ui.theme.appColors
import com.health.knowledge.ui.theme.solidOverSurface

private const val WATER_CALC_PREFS = "water_calculator_prefs"
private const val KEY_LAST_WEIGHT = "last_weight_kg"

/**
 * Shared daily water-intake calculator dialog used by Home and the Habit Planner.
 *
 * The weight field starts empty on first use. After a valid calculation, the
 * entered weight is saved locally and prefilled the next time the dialog opens.
 * When [onConfirm] is provided, a confirm action appears to pass the valid result
 * back to the caller.
 */
@Composable
fun WaterIntakeCalculatorDialog(
    onDismiss: () -> Unit,
    onConfirm: ((WaterIntakeCalculator.Result) -> Unit)? = null
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences(WATER_CALC_PREFS, Context.MODE_PRIVATE)
    }
    var weightInput by remember {
        mutableStateOf(prefs.getString(KEY_LAST_WEIGHT, "").orEmpty())
    }
    var outcome by remember { mutableStateOf<WaterIntakeCalculator.Outcome?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            shape = DialogShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "দৈনিক পানি ক্যালকুলেটর",
                        style = AppText.titleMediumBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ")
                    }
                }

                Text(
                    text = "আপনার ওজন লিখুন। নিয়ম: (ওজন ÷ ১০) − ২.৫ লিটার। এক গ্লাস = ২৫০ মিলি।",
                    style = AppText.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val currentOutcome = outcome
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        outcome = null
                    },
                    label = { Text("ওজন (কেজি)") },
                    placeholder = { Text("যেমন: ৫০") },
                    suffix = { Text("কেজি") },
                    singleLine = true,
                    isError = currentOutcome is WaterIntakeCalculator.Outcome.Invalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = ControlShape,
                    modifier = Modifier.fillMaxWidth()
                )

                if (currentOutcome is WaterIntakeCalculator.Outcome.Invalid) {
                    Text(
                        text = currentOutcome.messageBn,
                        style = AppText.bodySmallBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                PrimaryButton(
                    onClick = {
                        val nextOutcome = WaterIntakeCalculator.calculateFromInput(weightInput)
                        outcome = nextOutcome
                        if (nextOutcome is WaterIntakeCalculator.Outcome.Valid) {
                            prefs.edit().putString(KEY_LAST_WEIGHT, weightInput.trim()).apply()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("হিসাব করুন")
                }

                if (currentOutcome is WaterIntakeCalculator.Outcome.Valid) {
                    val result = currentOutcome.result
                    WaterResultCard(result = result)

                    if (result.exceedsWarningThreshold) {
                        Surface(
                            color = MaterialTheme.appColors.warningContainer,
                            shape = CompactCardShape,
                            border = appBorder(MaterialTheme.appColors.warning),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(Spacing.md),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.appColors.onWarningContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = WaterIntakeCalculator.HIGH_WARNING_BN,
                                    style = AppText.bodySmallBold,
                                    color = MaterialTheme.appColors.onWarningContainer
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                        shape = CompactCardShape,
                        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = WaterIntakeCalculator.FOOD_AND_KIDNEY_NOTE_BN,
                            style = AppText.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Spacing.md)
                        )
                    }

                    val confirm = onConfirm
                    if (confirm != null) {
                        PrimaryButton(
                            onClick = {
                                prefs.edit().putString(KEY_LAST_WEIGHT, weightInput.trim()).apply()
                                confirm(result)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("এই হিসাব ব্যবহার করুন")
                        }
                    } else {
                        SecondaryButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ঠিক আছে")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterResultCard(
    result: WaterIntakeCalculator.Result,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f).solidOverSurface(),
        shape = CardShape,
        border = appBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = "দৈনিক পানির পরিমাণ",
                    style = AppText.labelMediumBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${WaterIntakeCalculator.formatLitresBn(result.litres)} লিটার",
                    style = AppText.headlineMediumBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                WaterResultMetric(
                    label = "লিটার",
                    value = WaterIntakeCalculator.formatLitresBn(result.litres),
                    modifier = Modifier.weight(1f)
                )
                WaterResultMetric(
                    label = "গ্লাস",
                    value = WaterIntakeCalculator.formatGlassesBn(result.glasses),
                    modifier = Modifier.weight(1f)
                )
                WaterResultMetric(
                    label = "মিলি",
                    value = WaterIntakeCalculator.formatMillilitresBn(result.millilitres),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WaterResultMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = CompactCardShape,
        border = appBorder(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = AppText.titleMediumBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = label,
                style = AppText.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
