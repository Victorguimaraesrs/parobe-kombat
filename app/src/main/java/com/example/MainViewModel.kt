package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Difficulty
import com.example.data.Fighter
import com.example.data.FighterRepository
import com.example.data.StageId
import com.example.game.PhotoStorage
import com.example.game.SfxType
import com.example.game.SoundEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object Roster : AppScreen
    data object Creator : AppScreen
    data object Fight : AppScreen
}

data class GameUiState(
    val screen: AppScreen = AppScreen.Home,
    val selectedP1Id: Long? = null,
    val selectedCpuId: Long? = null,
    val selectedStage: StageId = StageId.CAMARA,
    val selectedDifficulty: Difficulty = Difficulty.RAIZ,
    val isMuted: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FighterRepository(AppDatabase.getInstance(application).fighterDao())
    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val fighters: StateFlow<List<Fighter>> = repository.allFighters
        .onEach { list ->
            viewModelScope.launch {
                PhotoStorage.preloadPaths(list.map { it.photoPath })
            }
            if (list.isNotEmpty()) {
                _uiState.update { state ->
                    val defaultP1 = list.firstOrNull { !it.isBuiltIn }
                        ?: list.firstOrNull { it.photoPath != null }
                        ?: list.first()
                    val p1 = list.firstOrNull { it.id == state.selectedP1Id } ?: defaultP1
                    val defaultCpu = list.firstOrNull { it.photoPath != null && it.id != p1.id }
                        ?: list.firstOrNull { it.id != p1.id }
                        ?: p1
                    val cpu = list.firstOrNull { it.id == state.selectedCpuId && it.id != p1.id }
                        ?: defaultCpu
                    state.copy(selectedP1Id = p1.id, selectedCpuId = cpu.id)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        PhotoStorage.preloadBundledResources(
            application,
            mapOf(
                "res:img_fighter_tribuna" to R.drawable.img_fighter_tribuna,
                "res:img_fighter_oculos" to R.drawable.img_fighter_oculos
            )
        )
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun playSfx(type: SfxType) = soundEngine.play(type)

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        soundEngine.isMuted = next
        _uiState.update { it.copy(isMuted = next) }
        if (!next) soundEngine.play(SfxType.BUTTON)
    }

    fun navigate(screen: AppScreen) {
        soundEngine.play(SfxType.BUTTON)
        _uiState.update { it.copy(screen = screen) }
    }

    fun selectP1(fighter: Fighter) {
        soundEngine.play(SfxType.BUTTON)
        _uiState.update { it.copy(selectedP1Id = fighter.id) }
    }

    fun selectCpu(fighter: Fighter) {
        soundEngine.play(SfxType.BUTTON)
        _uiState.update { it.copy(selectedCpuId = fighter.id) }
    }

    fun selectStage(stage: StageId) {
        soundEngine.play(SfxType.BUTTON)
        _uiState.update { it.copy(selectedStage = stage) }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        soundEngine.play(SfxType.BUTTON)
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun saveCustomFighter(fighter: Fighter) {
        viewModelScope.launch {
            val newId = repository.saveFighter(fighter)
            soundEngine.play(SfxType.VICTORY)
            _uiState.update {
                it.copy(
                    selectedP1Id = newId,
                    screen = AppScreen.Roster
                )
            }
        }
    }

    fun deleteCustomFighter(fighter: Fighter) {
        viewModelScope.launch {
            repository.deleteCustomFighter(fighter)
            soundEngine.play(SfxType.BUTTON)
        }
    }

    fun startFight() {
        soundEngine.play(SfxType.ROUND_BELL)
        _uiState.update { it.copy(screen = AppScreen.Fight) }
    }
}
