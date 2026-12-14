package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ShankarBhaiDatabase
import com.example.data.repository.ShankarBhaiRepository
import com.example.ui.navigation.ShankarBhaiRoot
import com.example.ui.theme.ShankarBhaiTheme
import com.example.ui.viewmodel.ShankarBhaiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ShankarBhaiDatabase.getInstance(applicationContext)
        val repository = ShankarBhaiRepository(database)

        setContent {
            ShankarBhaiTheme {
                val vm: ShankarBhaiViewModel = viewModel(
                    factory = ShankarBhaiViewModel.factory(repository)
                )
                ShankarBhaiRoot(viewModel = vm)
            }
        }
    }
}
