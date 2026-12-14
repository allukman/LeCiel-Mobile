package com.leciel.design

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.common.utils.LocalActivity
import com.leciel.design.core.navigation.AppNavHost
import com.leciel.design.core.navigation.base.BaseNavGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.leciel.design.feature.entry.screen.EntryScreen
import com.leciel.design.feature.entry.viewmodel.EntryViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val entryViewModel: EntryViewModel by viewModels()

    @Inject
    lateinit var navGraphs: Set<@JvmSuppressWildcards BaseNavGraph>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LeCielDesignTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                   CompositionLocalProvider(LocalActivity provides this) {
                       val entryState by entryViewModel.uiState.collectAsState()
                       EntryScreen(
                           state = entryState,
                           onRetry = entryViewModel::loadEntry,
                           onEnterAsGuest = entryViewModel::enterAsGuest,
                           onSignInWithGoogle = entryViewModel::signInWithGoogle
                       ) {
                           AppNavHost(navGraphs = navGraphs)
                       }
                   }
                }
            }
        }
    }
}
