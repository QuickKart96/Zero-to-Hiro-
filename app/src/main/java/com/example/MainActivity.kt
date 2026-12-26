package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kalchakra.model.MainTab
import com.example.kalchakra.ui.components.KalchakraTopBar
import com.example.kalchakra.ui.screens.*
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.kalchakra.viewmodel.MoreSubScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KalchakraTheme {
                KalchakraApp()
            }
        }
    }
}

@Composable
fun KalchakraApp(viewModel: KalchakraViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KalchakraTopBar(
                isBn = uiState.isBn,
                location = uiState.location,
                language = uiState.language,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onLocationClick = { viewModel.openMoreSub(MoreSubScreen.LOCATION) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaroonDeep,
                contentColor = GoldBright,
                tonalElevation = 8.dp
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = uiState.activeTab == tab
                    val icon = when (tab) {
                        MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        MainTab.CALENDAR -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
                        MainTab.PANJIKA -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
                        MainTab.RASHIFAL -> if (selected) Icons.Filled.Stars else Icons.Outlined.Stars
                        MainTab.MORE -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = if (uiState.isBn) tab.titleBn else tab.titleEn) },
                        label = {
                            Text(
                                text = if (uiState.isBn) tab.titleBn else tab.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaroonDeep,
                            selectedTextColor = GoldBright,
                            indicatorColor = RoyalGold,
                            unselectedIconColor = GoldSoft.copy(alpha = 0.72f),
                            unselectedTextColor = GoldSoft.copy(alpha = 0.72f)
                        ),
                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
            when (uiState.activeTab) {
                MainTab.HOME -> HomeScreen(uiState, viewModel)
                MainTab.CALENDAR -> CalendarScreen(uiState, viewModel)
                MainTab.PANJIKA -> PanjikaScreen(uiState, viewModel)
                MainTab.RASHIFAL -> RashifalScreen(uiState)
                MainTab.MORE -> MoreHubScreen(uiState, viewModel)
            }
        }

        AddEventDialog(uiState, viewModel)
    }
}
