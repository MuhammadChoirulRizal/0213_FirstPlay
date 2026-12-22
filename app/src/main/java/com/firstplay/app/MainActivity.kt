package com.firstplay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firstplay.app.ui.navigation.FirstPlayNavGraph
import com.firstplay.app.ui.theme.FirstPlayTheme
import com.firstplay.app.ui.viewmodel.AdminViewModel
import com.firstplay.app.ui.viewmodel.AuthViewModel
import com.firstplay.app.ui.viewmodel.CustomerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B0D18"))
        )

        val app = application as FirstPlayApp

        setContent {
            FirstPlayTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(
                        app.repository,
                        app.retrofitClient.tokenAuthenticator,
                        app.localFileStorage
                    )
                )
                val customerViewModel: CustomerViewModel = viewModel(
                    factory = CustomerViewModel.Factory(
                        app.repository,
                        app.localFileStorage
                    )
                )
                val adminViewModel: AdminViewModel = viewModel(
                    factory = AdminViewModel.Factory(
                        app.repository,
                        app.localFileStorage
                    )
                )

                FirstPlayNavGraph(
                    authViewModel = authViewModel,
                    customerViewModel = customerViewModel,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}
