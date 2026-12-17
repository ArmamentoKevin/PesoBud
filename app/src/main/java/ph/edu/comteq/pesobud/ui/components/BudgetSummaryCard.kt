package ph.edu.comteq.pesobud.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ph.edu.comteq.pesobud.data.BudgetStatus
import ph.edu.comteq.pesobud.data.BudgetSummary
import ph.edu.comteq.pesobud.data.formatMoney
import ph.edu.comteq.pesobud.ui.theme.ErrorRed
import ph.edu.comteq.pesobud.ui.theme.GreenCardBg
import ph.edu.comteq.pesobud.ui.theme.GreenLightBg
import ph.edu.comteq.pesobud.ui.theme.GreenPrimary
import ph.edu.comteq.pesobud.ui.theme.TextPrimary
import ph.edu.comteq.pesobud.ui.theme.TextSecondary
import ph.edu.comteq.pesobud.ui.theme.WarningAmber
import kotlin.math.abs
import kotlin.math.max

@Composable
fun BudgetSummaryCard(
    budgetSummary: BudgetSummary,
    modifier: Modifier = Modifier
) {
    val isNoBudget = budgetSummary.status == BudgetStatus.NO_BUDGET
    val progress = if (budgetSummary.budget > 0) (budgetSummary.spent / budgetSummary.budget).toFloat().coerceIn(0f, 1f) else 0f

    // Dynamic progress bar color based on budget status
    val progressColor = when (budgetSummary.status) {
        BudgetStatus.OVER_BUDGET -> ErrorRed
        BudgetStatus.NEAR_LIMIT -> WarningAmber
        else -> GreenPrimary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        BudgetWarningBanner(budgetSummary = budgetSummary)
        if (budgetSummary.status == BudgetStatus.NEAR_LIMIT || budgetSummary.status == BudgetStatus.OVER_BUDGET) {
            Spacer(modifier = Modifier.height(12.dp))
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GreenLightBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Budget",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = GreenPrimary
                    )
                    Text(
                        text = if (isNoBudget) "No budget set" else formatMoney(budgetSummary.budget),
                        fontSize = if (isNoBudget) 15.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    color = progressColor,
                    trackColor = GreenCardBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Spent: ${formatMoney(budgetSummary.spent)}",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    val remainingText = if (isNoBudget) {
                        formatMoney(0.0)
                    } else if (budgetSummary.status == BudgetStatus.OVER_BUDGET && budgetSummary.spent > budgetSummary.budget) {
                        val overAmount = abs(budgetSummary.spent - budgetSummary.budget)
                        "Over by ${formatMoney(overAmount)}"
                    } else {
                        val remainingVal = max(0.0, budgetSummary.remaining)
                        "Remaining: ${formatMoney(remainingVal)}"
                    }

                    Text(
                        text = remainingText,
                        fontSize = 13.sp,
                        color = if (budgetSummary.status == BudgetStatus.OVER_BUDGET && budgetSummary.spent > budgetSummary.budget) ErrorRed else GreenPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
