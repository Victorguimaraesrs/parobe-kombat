package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CreatorScreen
import com.example.ui.screens.FightScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.theme.BrigaMemeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrigaMemeTheme {
                val vm: MainViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val fighters by vm.fighters.collectAsStateWithLifecycle()

                val selectedP1 = fighters.firstOrNull { it.id == uiState.selectedP1Id } ?: fighters.firstOrNull()
                val selectedCpu = fighters.firstOrNull { it.id == uiState.selectedCpuId } ?: fighters.lastOrNull()

                when (uiState.screen) {
                    AppScreen.Home -> {
                        HomeScreen(
                            fighters = fighters,
                            isMuted = uiState.isMuted,
                            onToggleMute = vm::toggleMute,
                            onPlayClick = { vm.navigate(AppScreen.Roster) },
                            onCreateClick = { vm.navigate(AppScreen.Creator) }
                        )
                    }
                    AppScreen.Roster -> {
                        RosterScreen(
                            fighters = fighters,
                            selectedP1 = selectedP1,
                            selectedCpu = selectedCpu,
                            selectedStage = uiState.selectedStage,
                            selectedDifficulty = uiState.selectedDifficulty,
                            onBack = { vm.navigate(AppScreen.Home) },
                            onSelectP1 = vm::selectP1,
                            onSelectCpu = vm::selectCpu,
                            onSelectStage = vm::selectStage,
                            onSelectDifficulty = vm::selectDifficulty,
                            onDeleteFighter = vm::deleteCustomFighter,
                            onCreateClick = { vm.navigate(AppScreen.Creator) },
                            onStartFight = vm::startFight
                        )
                    }
                    AppScreen.Creator -> {
                        CreatorScreen(
                            onBack = { vm.navigate(AppScreen.Roster) },
                            onSaveFighter = vm::saveCustomFighter
                        )
                    }
                    AppScreen.Fight -> {
                        if (selectedP1 != null && selectedCpu != null) {
                            FightScreen(
                                p1 = selectedP1,
                                p2 = selectedCpu,
                                stage = uiState.selectedStage,
                                difficulty = uiState.selectedDifficulty,
                                isMuted = uiState.isMuted,
                                onToggleMute = vm::toggleMute,
                                onPlaySfx = vm::playSfx,
                                onBackToRoster = { vm.navigate(AppScreen.Roster) },
                                onBackToHome = { vm.navigate(AppScreen.Home) }
                            )
                        } else {
                            androidx.compose.runtime.LaunchedEffect(Unit) {
                                vm.navigate(AppScreen.Roster)
                            }
                        }
                    }
                }
            }
        }
    }
}
