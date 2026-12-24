package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.components.AppTab
import com.example.ui.components.OmniBottomNavBar
import com.example.ui.components.OmniTopBar
import com.example.ui.converters.ConvertersScreen
import com.example.ui.subjects.SolverScreen
import com.example.ui.subjects.SolverViewModel
import com.example.ui.subjects.SubjectGradesScreen
import com.example.ui.subjects.SubjectsHomeScreen
import com.example.ui.subjects.SubjectsRoute
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.OmniSolveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge layout.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color(0xFFD8DFE8).toArgb(),
                Color(0xFFD8DFE8).toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color(0xFFD8DFE8).toArgb(),
                Color(0xFFD8DFE8).toArgb()
            )
        )

        setContent {
            val viewModel: SolverViewModel = viewModel()
            val isLightMode by viewModel.isLightMode.collectAsStateWithLifecycle()

            SideEffect {
                val barColor = if (isLightMode) Color.White else Color(0xFFD8DFE8)
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(barColor.toArgb(), barColor.toArgb()),
                    navigationBarStyle = SystemBarStyle.light(barColor.toArgb(), barColor.toArgb())
                )
            }

            OmniSolveTheme(isLightMode = isLightMode) {
                OmniSolveApp(viewModel = viewModel, isLightMode = isLightMode)
            }
        }
    }
}

@Composable
private fun OmniSolveApp(
    viewModel: SolverViewModel,
    isLightMode: Boolean
) {
    val colors = LocalOmniColors.current
    var currentTab by remember { mutableStateOf(AppTab.SUBJECTS) }
    val subjectsRoute by viewModel.route.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val problemInput by viewModel.problemInput.collectAsStateWithLifecycle()
    val attachedBitmap by viewModel.attachedBitmap.collectAsStateWithLifecycle()
    val solverState by viewModel.solverState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.appBackground)
    ) {
        // Fixed Top Slate Bar
        OmniTopBar(
            isLightMode = isLightMode,
            onToggleTheme = { viewModel.toggleTheme() }
        )

        // Main Screen Content
        Box(modifier = Modifier.weight(1f)) {
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    AppTab.SUBJECTS -> {
                        Crossfade(targetState = subjectsRoute, label = "subjects_route") { route ->
                            when (route) {
                                is SubjectsRoute.Home -> SubjectsHomeScreen(
                                    recentHistory = recentHistory,
                                    onSelectSubject = { viewModel.openSubject(it) },
                                    onOpenHistory = { viewModel.openHistoryItem(it) }
                                )
                                is SubjectsRoute.Grades -> SubjectGradesScreen(
                                    subject = route.subject,
                                    onSelectTopic = { viewModel.openTopic(it) },
                                    onBack = { viewModel.navigateBack() }
                                )
                                is SubjectsRoute.Solver -> SolverScreen(
                                    topic = route.topic,
                                    historyRecord = null,
                                    problemInput = problemInput,
                                    attachedBitmap = attachedBitmap,
                                    solverState = solverState,
                                    onProblemInputChange = { viewModel.updateProblemInput(it) },
                                    onAttachImageUri = { viewModel.attachImageFromUri(it) },
                                    onClearImage = { viewModel.clearAttachedImage() },
                                    onSolve = { viewModel.solve(route.topic) },
                                    onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                                    onBack = { viewModel.navigateBack() }
                                )
                                is SubjectsRoute.HistoryDetail -> SolverScreen(
                                    topic = null,
                                    historyRecord = route.record,
                                    problemInput = "",
                                    attachedBitmap = null,
                                    solverState = solverState,
                                    onProblemInputChange = {},
                                    onAttachImageUri = {},
                                    onClearImage = {},
                                    onSolve = {},
                                    onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                        }
                    }
                    AppTab.CALCULATOR -> CalculatorScreen()
                    AppTab.CONVERTERS -> ConvertersScreen()
                }
            }
        }

        // Fixed Bottom Slate Navigation Bar (3 tabs)
        OmniBottomNavBar(
            currentTab = currentTab,
            onSelectTab = { selected ->
                if (selected == AppTab.SUBJECTS && currentTab == AppTab.SUBJECTS) {
                    viewModel.resetToHome()
                }
                currentTab = selected
            }
        )
    }
}
