package com.ventures.apexhorizon3k.engine

import com.ventures.apexhorizon3k.world.BiomeZone

enum class VehicleType(
    val displayName: String,
    val maxSpeedKmh: Float,
    val accelMps2: Float,
    val brakeMps2: Float,
    val turnRateDegPerSec: Float,
    val specialLabel: String,
    val lengthMeters: Float,
    val widthMeters: Float
) {
    F1_CAR(
        displayName = "APEX-26 F1",
        maxSpeedKmh = 340f,
        accelMps2 = 34f,
        brakeMps2 = 52f,
        turnRateDegPerSec = 142f,
        specialLabel = "DRS + ERS",
        lengthMeters = 18f,
        widthMeters = 9.5f
    ),
    SUPERBIKE(
        displayName = "RIDER H2R BIKE",
        maxSpeedKmh = 295f,
        accelMps2 = 39f,
        brakeMps2 = 44f,
        turnRateDegPerSec = 178f,
        specialLabel = "WHEELIE",
        lengthMeters = 13f,
        widthMeters = 6.2f
    )
}

enum class GameMode(val label: String) {
    FREE_ROAM("Free Roam"),
    F1_TIME_TRIAL("F1 GP Circuit"),
    TRAFFIC_RIDER("Traffic Highway"),
    OBBY_PARKOUR("Sky Obby")
}

data class ControlInput(
    val throttle: Boolean = false,
    val brake: Boolean = false,
    val steerLeft: Boolean = false,
    val steerRight: Boolean = false,
    val specialBoost: Boolean = false, // DRS/ERS for F1, Wheelie for Bike
    val tiltSteer: Float = 0f          // -1f..1f from optional accelerometer
)

data class TrafficVehicle(
    val id: Int,
    val segmentIndex: Int,
    val segmentProgress: Float,
    val laneOffset: Float,       // -14f (opposite/inner lane) or +14f (outer lane)
    val speedMps: Float,
    val directionSign: Int,      // +1 clockwise, -1 oncoming
    val x: Float = 0f,
    val y: Float = 0f,
    val headingDeg: Float = 0f,
    val nearMissCooldownSec: Float = 0f
)

data class PlayerVehicleState(
    val vehicleType: VehicleType = VehicleType.F1_CAR,
    val x: Float = BiomeZone.COAST.spawnX,
    val y: Float = BiomeZone.COAST.spawnY,
    val zHeight: Float = 0f,          // Airborne jump height for Obby ramps
    val verticalVel: Float = 0f,
    val headingDeg: Float = BiomeZone.COAST.spawnHeadingDeg,
    val speedMps: Float = 0f,         // meters per second (x 3.6 = km/h)
    val ersOrWheelieMeter: Float = 1f,// 0f..1f energy bar
    val isSpecialActive: Boolean = false,
    val currentBiome: BiomeZone = BiomeZone.COAST,
    val inTunnel: Boolean = false,
    val onRoad: Boolean = true,
    val onObby: Boolean = false,
    val gear: Int = 1
) {
    val speedKmh: Int
        get() = (speedMps * 3.6f).toInt().coerceAtLeast(0)
}

data class RacingWorldState(
    val player: PlayerVehicleState = PlayerVehicleState(),
    val mode: GameMode = GameMode.FREE_ROAM,
    val traffic: List<TrafficVehicle> = emptyList(),
    val score: Int = 0,
    val nearMissCombo: Int = 0,
    val nearMissTimerSec: Float = 0f,
    val activeBanner: String? = null,
    val bannerTimerSec: Float = 0f,
    val currentLap: Int = 1,
    val lapTimeSec: Float = 0f,
    val bestLapSec: Float? = null,
    val nextCircuitCheckpoint: Int = 1,
    val obbyCheckpointReached: Int = 0,
    val gyroSteerEnabled: Boolean = false,
    val soundEnabled: Boolean = true
)
