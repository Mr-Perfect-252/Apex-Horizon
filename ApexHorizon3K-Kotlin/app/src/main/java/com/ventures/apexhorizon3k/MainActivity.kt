package com.ventures.apexhorizon3k

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ventures.apexhorizon3k.ui.screens.HomeScreen
import com.ventures.apexhorizon3k.ui.screens.RacingScreen
import com.ventures.apexhorizon3k.ui.theme.ApexColors
import com.ventures.apexhorizon3k.ui.theme.ApexHorizonTheme
import com.ventures.apexhorizon3k.ui.viewmodel.RacingViewModel

class MainActivity : ComponentActivity(), SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var activeVm: RacingViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            ApexHorizonTheme {
                val vm: RacingViewModel = viewModel()
                activeVm = vm
                val worldState by vm.worldState.collectAsState()
                val isPlaying by vm.isPlaying.collectAsState()

                // 60 FPS frame-synchronized physics loop
                LaunchedEffect(isPlaying) {
                    if (!isPlaying) return@LaunchedEffect
                    var lastNanos = 0L
                    while (true) {
                        withFrameNanos { frameTimeNanos ->
                            if (lastNanos != 0L) {
                                val dt = (frameTimeNanos - lastNanos) / 1_000_000_000f
                                vm.tickFrame(dt)
                            }
                            lastNanos = frameTimeNanos
                        }
                    }
                }

                Surface(modifier = Modifier.fillMaxSize(), color = ApexColors.DeepNight) {
                    if (!isPlaying) {
                        HomeScreen(
                            onLaunchMode = { mode ->
                                vm.setMode(mode)
                                vm.startFreeRoam()
                            }
                        )
                    } else {
                        RacingScreen(
                            state = worldState,
                            onInputChange = { vm.updateInput(it) },
                            onSwapVehicle = { vm.swapVehicle() },
                            onTeleportBiome = { vm.teleportToBiome(it) },
                            onTeleportObby = { vm.teleportToObby() },
                            onToggleGyro = { vm.toggleGyroSteer() },
                            onToggleSound = { vm.toggleSound() },
                            onBackHome = { vm.returnToMenu() }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        // Landscape tilt axis
        val tilt = (event.values[1] / 4.5f).coerceIn(-1f, 1f)
        activeVm?.updateInput { it.copy(tiltSteer = tilt) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
