package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DeliveryScreen
import com.example.ui.DeliveryViewModel
import com.example.ui.DeliveryViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Obtém o repositório seguro instanciado na classe DeliveryApplication
                val app = application as DeliveryApplication
                val repository = app.repository
                
                // Inicializa o ViewModel utilizando o Factory correspondente
                val mainViewModel: DeliveryViewModel = viewModel(
                    factory = DeliveryViewModelFactory(repository)
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    DeliveryScreen(viewModel = mainViewModel)
                }
            }
        }
    }
}
