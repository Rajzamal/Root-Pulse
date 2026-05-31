package com.example.rootpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.rootpulse.ui.RootPulseRoute
import com.example.rootpulse.ui.RootViewModel
import com.example.rootpulse.ui.screens.DashboardScreen
import com.example.rootpulse.ui.screens.DetailedInsightsScreen
import com.example.rootpulse.ui.theme.RootPulseTheme

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val rootViewModel: RootViewModel = viewModel()
            val verdict by rootViewModel.verdict.collectAsState()
            val isScanning by rootViewModel.isScanning.collectAsState()

            RootPulseTheme {
                val backStack = rememberNavBackStack(RootPulseRoute.Dashboard as NavKey)
                val strategy = rememberListDetailSceneStrategy<NavKey>()

                NavDisplay(
                    backStack = backStack,
                    sceneStrategy = strategy,
                    onBack = { if (backStack.isNotEmpty()) backStack.removeAt(backStack.size - 1) },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator()
                    ),
                    entryProvider = entryProvider {
                        entry<RootPulseRoute.Dashboard>(
                            metadata = ListDetailSceneStrategy.listPane(
                                detailPlaceholder = {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Select 'View Detailed Insights' to see breakdown")
                                    }
                                }
                            )
                        ) {
                            DashboardScreen(
                                verdict = verdict,
                                isScanning = isScanning,
                                onRescan = { rootViewModel.performScan() },
                                onViewDetails = { 
                                    if (!backStack.contains(RootPulseRoute.DetailedInsights)) {
                                        backStack.add(RootPulseRoute.DetailedInsights) 
                                    }
                                }
                            )
                        }
                        entry<RootPulseRoute.DetailedInsights>(
                            metadata = ListDetailSceneStrategy.detailPane()
                        ) {
                            DetailedInsightsScreen(
                                results = verdict?.results ?: emptyList(),
                                onBack = { backStack.removeAt(backStack.size - 1) }
                            )
                        }
                    }
                )
            }
        }
    }
}
