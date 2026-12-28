package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AssemblyScreen
import com.example.ui.screens.DocsScreen
import com.example.ui.screens.HardwareScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabSurface
import com.example.ui.theme.SmartSafeTheme
import com.example.ui.theme.TextMuted
import com.example.viewmodel.SafeSimulatorViewModel

enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    SIMULATOR(R.string.nav_simulator, Icons.Filled.Lock, Icons.Outlined.Lock, "nav_simulator"),
    HARDWARE(R.string.nav_hardware, Icons.Filled.DeveloperBoard, Icons.Outlined.DeveloperBoard, "nav_hardware"),
    ASSEMBLY(R.string.nav_assembly, Icons.Filled.Code, Icons.Outlined.Code, "nav_assembly"),
    TESTS(R.string.nav_tests, Icons.Filled.FactCheck, Icons.Outlined.FactCheck, "nav_tests"),
    DOCS(R.string.nav_docs, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_docs")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartSafeTheme {
                SmartSafeApp()
            }
        }
    }
}

@Composable
fun SmartSafeApp(
    viewModel: SafeSimulatorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val testStatuses by viewModel.testStatuses.collectAsStateWithLifecycle()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.SIMULATOR) }

    BackHandler(enabled = currentDestination != AppDestination.SIMULATOR) {
        currentDestination = AppDestination.SIMULATOR
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LabBgDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = LabSurface,
                tonalElevation = 4.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = currentDestination == dest
                    val label = stringResource(dest.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentDestination = dest },
                        modifier = Modifier.testTag(dest.tag),
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyanAccent,
                            selectedTextColor = CyanAccent,
                            indicatorColor = CyanContainer,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentDestination) {
                AppDestination.SIMULATOR -> SimulatorScreen(
                    state = uiState,
                    onKeyPress = viewModel::onKeyPress,
                    onToggleMute = viewModel::toggleMute,
                    onReset = viewModel::hardwareReset
                )
                AppDestination.HARDWARE -> HardwareScreen()
                AppDestination.ASSEMBLY -> AssemblyScreen()
                AppDestination.TESTS -> TestsScreen(
                    testStatuses = testStatuses,
                    onUpdateStatus = viewModel::updateTestStatus,
                    onResetAll = viewModel::resetAllTestStatuses,
                    onOpenSimulator = { currentDestination = AppDestination.SIMULATOR }
                )
                AppDestination.DOCS -> DocsScreen(testStatuses = testStatuses)
            }
        }
    }
}
