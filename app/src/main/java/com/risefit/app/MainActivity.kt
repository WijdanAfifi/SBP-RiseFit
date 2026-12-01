package com.risefit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.risefit.app.data.local.SessionState
import com.risefit.app.ui.navigation.RiseFitNavGraph
import com.risefit.app.ui.theme.RiseFitTheme
import com.risefit.app.ui.viewmodel.AuthViewModel
import com.risefit.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as RiseFitApplication
        val repository = app.repository

        setContent {
            RiseFitTheme {
                val session by repository.sessionFlow.collectAsState(initial = SessionState())
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(repository)
                )
                val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(repository)
                )

                RiseFitNavGraph(
                    isLoggedIn = session.isLoggedIn,
                    authViewModel = authViewModel,
                    mainViewModel = mainViewModel
                )
            }
        }
    }
}
