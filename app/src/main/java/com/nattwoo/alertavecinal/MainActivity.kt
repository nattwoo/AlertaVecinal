package com.nattwoo.alertavecinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.presentation.MainUiState
import com.nattwoo.alertavecinal.presentation.MainViewModel
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.navigation.AppNavHost
import com.nattwoo.alertavecinal.presentation.theme.AlertaVecinalTheme
import com.nattwoo.alertavecinal.presentation.theme.Retro
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val theme = (state as? MainUiState.Ready)?.theme ?: AppTheme.SYSTEM
            AlertaVecinalTheme(appTheme = theme) {
                when (val s = state) {
                    MainUiState.Loading -> Box(Modifier.fillMaxSize().dottedBackground(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Retro.colors.ink)
                    }
                    is MainUiState.Ready -> {
                        // Solo se decide la pantalla inicial una vez; después navega el NavHost.
                        val startLoggedIn = remember { s.isLoggedIn }
                        AppNavHost(isLoggedIn = startLoggedIn)
                    }
                }
            }
        }
    }
}
