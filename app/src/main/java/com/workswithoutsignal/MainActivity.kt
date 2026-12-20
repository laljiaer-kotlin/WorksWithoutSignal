package com.workswithoutsignal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.workswithoutsignal.presentation.TodayRoute
import com.workswithoutsignal.presentation.LogVisitRoute
import com.workswithoutsignal.presentation.SyncedVisitsRoute
import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.ui.theme.WorksWithoutSignalTheme

@dagger.hilt.android.AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WorksWithoutSignalTheme {
                val navController = rememberNavController()
                val selectedVisit = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Visit?>(null) }
                NavHost(navController = navController, startDestination = "today") {
                    composable("today") {
                        TodayRoute(
                            onAddVisit = { selectedVisit.value = null; navController.navigate("log") },
                            onEditVisit = { visit -> selectedVisit.value = visit; navController.navigate("log") },
                            onShowSynced = { navController.navigate("synced") },
                        )
                    }
                    composable("log") {
                        val parentEntry = remember(it) { navController.getBackStackEntry("today") }
                        LogVisitRoute(
                            onSaved = { selectedVisit.value = null; navController.popBackStack() },
                            onCancel = { navController.popBackStack() },
                            visit = selectedVisit.value,
                            viewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry),
                        )
                    }
                    composable("synced") {
                        val parentEntry = remember(it) { navController.getBackStackEntry("today") }
                        SyncedVisitsRoute(onBack = { navController.popBackStack() }, viewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(parentEntry))
                    }
                }
            }
        }
    }
}
