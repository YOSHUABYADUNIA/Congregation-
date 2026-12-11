package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AssemblyManagerRoot
import com.example.ui.MainViewModel
import com.example.ui.theme.AssemblyManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AssemblyManagerTheme {
                val mainViewModel: MainViewModel = viewModel()
                AssemblyManagerRoot(viewModel = mainViewModel)
            }
        }
    }
}
