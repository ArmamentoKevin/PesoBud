package ph.edu.comteq.pesobud

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ph.edu.comteq.pesobud.navigation.NavGraph
import ph.edu.comteq.pesobud.ui.theme.PesoBudTheme
import ph.edu.comteq.pesobud.workers.ExpenseReminderWorker

class MainActivity : ComponentActivity() {

    private var openAddExpenseTarget by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            openAddExpenseTarget = checkNotificationIntent(intent)
        }

        // Enable edge-to-edge layout with transparent system bars
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        setContent {
            PesoBudTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(
                        openAddExpense = openAddExpenseTarget,
                        onAddExpenseHandled = {
                            openAddExpenseTarget = false
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (checkNotificationIntent(intent)) {
            openAddExpenseTarget = true
        }
    }

    private fun checkNotificationIntent(intent: Intent?): Boolean {
        val target = intent?.getStringExtra(ExpenseReminderWorker.EXTRA_OPEN_SCREEN)
        return target == ExpenseReminderWorker.SCREEN_ADD_EXPENSE
    }
}
