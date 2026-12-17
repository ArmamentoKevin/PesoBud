package ph.edu.comteq.pesobud.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ph.edu.comteq.pesobud.data.BudgetStatus
import ph.edu.comteq.pesobud.data.BudgetSummary
import ph.edu.comteq.pesobud.ui.theme.ErrorRedBg
import ph.edu.comteq.pesobud.ui.theme.ErrorRedText
import ph.edu.comteq.pesobud.ui.theme.WarningAmberBg
import ph.edu.comteq.pesobud.ui.theme.WarningAmberText
import ph.edu.comteq.pesobud.ui.theme.WarningTextAmber

@Composable
fun BudgetWarningBanner(
    budgetSummary: BudgetSummary,
    modifier: Modifier = Modifier
) {
    if (budgetSummary.status == BudgetStatus.NEAR_LIMIT) {
        // Amber warning banner for 80% or more
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WarningAmberBg)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = WarningTextAmber,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "You've used ${budgetSummary.percentageUsed}% of your budget",
                color = WarningAmberText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else if (budgetSummary.status == BudgetStatus.OVER_BUDGET) {
        // Red warning banner for 100% or more
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ErrorRedBg)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = ErrorRedText,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "You've gone over your monthly budget",
                color = ErrorRedText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
