package com.ventures.apexhorizon3k.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ventures.apexhorizon3k.audio.RacingAudioHaptics
import com.ventures.apexhorizon3k.engine.ControlInput
import com.ventures.apexhorizon3k.engine.GameMode
import com.ventures.apexhorizon3k.engine.PhysicsEngine
import com.ventures.apexhorizon3k.engine.RacingWorldState
import com.ventures.apexhorizon3k.world.BiomeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RacingViewModel(application: Application) : AndroidViewModel(application) {

    private val audio = RacingAudioHaptics(application)

    private val _worldState = MutableStateFlow(PhysicsEngine.createInitialWorld())
    val worldState: StateFlow<RacingWorldState> = _worldState.asStateFlow()

    private val _input = MutableStateFlow(ControlInput())
    val input: StateFlow<ControlInput> = _input.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun startFreeRoam() {
        _isPlaying.value = true
    }

    fun returnToMenu() {
        _isPlaying.value = false
        _input.value = ControlInput()
    }

    fun updateInput(transform: (ControlInput) -> ControlInput) {
        _input.value = transform(_input.value)
    }

    fun tickFrame(dtSec: Float) {
        if (!_isPlaying.value) return
        val prev = _worldState.value
        val next = PhysicsEngine.step(prev, _input.value, dtSec)
        if (next.nearMissCombo > prev.nearMissCombo) {
            audio.playNearMissChime()
        } else if (next.activeBanner == "TRAFFIC IMPACT! SPEED LOST" && prev.activeBanner != next.activeBanner) {
            audio.playImpact()
        }
        _worldState.value = next
    }

    fun swapVehicle() {
        _worldState.value = PhysicsEngine.swapVehicle(_worldState.value)
        audio.playSwapChime()
    }

    fun teleportToBiome(biome: BiomeZone) {
        _worldState.value = PhysicsEngine.teleportToBiome(_worldState.value, biome)
        audio.playSwapChime()
    }

    fun teleportToObby() {
        _worldState.value = PhysicsEngine.teleportToObby(_worldState.value)
        audio.playSwapChime()
    }

    fun setMode(mode: GameMode) {
        _worldState.value = _worldState.value.copy(mode = mode)
        if (mode == GameMode.OBBY_PARKOUR) {
            teleportToObby()
        } else if (mode == GameMode.F1_TIME_TRIAL) {
            teleportToBiome(BiomeZone.COAST)
        } else if (mode == GameMode.TRAFFIC_RIDER) {
            teleportToBiome(BiomeZone.TUNNEL)
        }
    }

    fun toggleGyroSteer() {
        val next = !_worldState.value.gyroSteerEnabled
        _worldState.value = _worldState.value.copy(
            gyroSteerEnabled = next,
            activeBanner = if (next) "GYRO TILT STEERING ON" else "TOUCH STEERING ON",
            bannerTimerSec = 1.6f
        )
    }

    fun toggleSound() {
        val next = !_worldState.value.soundEnabled
        audio.soundEnabled = next
        _worldState.value = _worldState.value.copy(soundEnabled = next)
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
