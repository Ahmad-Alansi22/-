package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PlanRepository
import com.example.data.local.TaibaPlanDatabase
import com.example.ui.PlanViewModel
import com.example.ui.TaibaApp
import com.example.ui.theme.TaibaPlanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TaibaPlanDatabase.getInstance(applicationContext)
        val repository = PlanRepository(database.planTaskDao())

        setContent {
            TaibaPlanTheme {
                val planViewModel: PlanViewModel = viewModel(
                    factory = PlanViewModel.Factory(repository)
                )
                TaibaApp(viewModel = planViewModel)
            }
        }
    }
}
