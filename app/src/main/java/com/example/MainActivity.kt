package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.ui.MainAppContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : FragmentActivity() {

    private lateinit var viewModel: FinanceViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create standard FinanceViewModel
        viewModel = ViewModelProvider(this)[FinanceViewModel::class.java]

        // Collect and display secure feedback toasts
        lifecycleScope.launch {
            viewModel.snackbarMessage.collect { message ->
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
            }
        }

        setContent {
            val themeStr by viewModel.activeTheme.collectAsState()
            MyApplicationTheme(themeStr = themeStr) {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}
