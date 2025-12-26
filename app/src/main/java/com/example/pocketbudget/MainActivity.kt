package com.example.pocketbudget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketbudget.data.AppDatabase
import com.example.pocketbudget.ui.screens.DashboardScreen
import com.example.pocketbudget.ui.theme.PocketBudgetTheme
import com.example.pocketbudget.ui.theme.PurpleBackground
import com.example.pocketbudget.ui.theme.BlueBackground
import com.example.pocketbudget.viewmodel.BudgetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Database
        val database = AppDatabase.getDatabase(this)
        val dao = database.transactionDao()

        setContent {
            PocketBudgetTheme {
                // Setup ViewModel Factory dengan Application & Dao
                val budgetViewModel: BudgetViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            // FIX: Masukkan 'application' (bawaan Activity) dan 'dao'
                            return BudgetViewModel(application = application, dao = dao) as T
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(PurpleBackground, BlueBackground)
                            )
                        )
                ) {
                    DashboardScreen(viewModel = budgetViewModel)
                }
            }
        }
    }
}