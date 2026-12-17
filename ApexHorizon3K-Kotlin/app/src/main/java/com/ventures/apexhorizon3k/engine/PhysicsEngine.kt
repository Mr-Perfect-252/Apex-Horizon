package com.ventures.apexhorizon3k.engine

import com.ventures.apexhorizon3k.world.BiomeZone
import com.ventures.apexhorizon3k.world.WorldMap
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * 60 FPS arcade driving physics engine unifying:
 *  - F1 high-downforce DRS/ERS cornering & lap sector timing
 *  - Traffic Rider superbike wheelies (+10% speed) & >100 km/h near-miss combos
 *  - Sky-Bridge Obby ramp jumps (Z-axis gravity) & checkpoint respawns
 */
object PhysicsEngine {

    private const val GRAVITY_MPS2 = 28f

    fun createInitialWorld(): RacingWorldState {
        val initialTraffic = spawnHighwayTraffic()
        return RacingWorldState(
            player = PlayerVehicleState(
                vehicleType = VehicleType.F1_CAR,
                x = BiomeZone.COAST.spawnX,
                y = BiomeZone.COAST.spawnY,
                headingDeg = BiomeZone.COAST.spawnHeadingDeg
            ),
            traffic = initialTraffic
        )
    }

    fun swapVehicle(state: RacingWorldState): RacingWorldState {
        val nextType = if (state.player.vehicleType == VehicleType.F1_CAR) {
            VehicleType.SUPERBIKE
        } else {
            VehicleType.F1_CAR
        }
        return state.copy(
            player = state.player.copy(
                vehicleType = nextType,
                isSpecialActive = false
            ),
            activeBanner = "SWAPPED TO ${nextType.displayName}!",
            bannerTimerSec = 2.0f
        )
    }

    fun teleportToBiome(state: RacingWorldState, biome: BiomeZone): RacingWorldState =
        state.copy(
            player = state.player.copy(
                x = biome.spawnX,
                y = biome.spawnY,
                zHeight = 0f,
                verticalVel = 0f,
                headingDeg = biome.spawnHeadingDeg,
                speedMps = 0f,
                currentBiome = biome,
                inTunnel = WorldMap.isInsideTunnel(biome.spawnX, biome.spawnY)
            ),
            activeBanner = "TELEPORTED: ${biome.displayName.uppercase()}",
            bannerTimerSec = 2.0f
        )

    fun teleportToObby(state: RacingWorldState): RacingWorldState {
        val start = WorldMap.obbyPlatforms.first()
        return state.copy(
            mode = GameMode.OBBY_PARKOUR,
            obbyCheckpointReached = 0,
            player = state.player.copy(
                x = start.x,
                y = start.y,
                zHeight = 0f,
                verticalVel = 0f,
                headingDeg = 338f,
                speedMps = 0f,
                onObby = true
            ),
            activeBanner = "SKY-BRIDGE OBBY START! HIT THE BOOST RAMPS!",
            bannerTimerSec = 2.5f
        )
    }

    fun step(state: RacingWorldState, input: ControlInput, dtSec: Float): RacingWorldState {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        val p = state.player
        val spec = p.vehicleType

        // Determine surface (track vs obby vs off-road)
        val (trackDist, nearestWp) = WorldMap.nearestTrackDistance(p.x, p.y)
        val onRoad = trackDist <= nearestWp.roadWidth * 0.62f
        val activeObby = WorldMap.obbyPlatforms.firstOrNull { plat ->
            hypot(p.x - plat.x, p.y - plat.y) <= (plat.length * 0.65f)
        }
        val onObby = activeObby != null

        // Special Boost: DRS/ERS for F1, Wheelie (+10% speed) for Superbike
        val wantsSpecial = input.specialBoost && p.speedMps > 14f && p.ersOrWheelieMeter > 0.05f
        val nextMeter = if (wantsSpecial) {
            (p.ersOrWheelieMeter - dt * 0.28f).coerceAtLeast(0f)
        } else {
            (p.ersOrWheelieMeter + dt * 0.14f).coerceAtMost(1f)
        }

        val speedBonusMult = when {
            wantsSpecial && spec == VehicleType.F1_CAR -> if (nearestWp.isDrsZone) 1.18f else 1.12f
            wantsSpecial && spec == VehicleType.SUPERBIKE -> 1.10f // Traffic Rider +10% wheelie speed
            else -> 1f
        }
        val surfaceDrag = if (onRoad || onObby || p.zHeight > 0.2f) 1.0f else 0.72f
        val maxMps = (spec.maxSpeedKmh / 3.6f) * speedBonusMult * surfaceDrag

        var speed = p.speedMps
        if (input.throttle) {
            speed += spec.accelMps2 * (if (wantsSpecial) 1.25f else 1.0f) * dt
        } else if (input.brake) {
            speed -= spec.brakeMps2 * dt
        } else {
            // Natural rolling resistance
            speed -= (6.5f + speed * 0.14f) * dt
        }
        if (activeObby?.isBoostPad == true && p.zHeight <= 0.1f) {
            speed = (speed + 48f * dt).coerceAtMost(maxMps * 1.15f)
        }
        speed = speed.coerceIn(0f, maxMps)

        // Steering (touch buttons + optional gyro tilt)
        val buttonSteer = (if (input.steerRight) 1f else 0f) - (if (input.steerLeft) 1f else 0f)
        val combinedSteer = (buttonSteer + (if (state.gyroSteerEnabled) input.tiltSteer else 0f)).coerceIn(-1f, 1f)
        val steerAuthority = (speed / 12f).coerceIn(0.15f, 1.0f) * (if (p.zHeight > 0.5f) 0.35f else 1f)
        val nextHeading = (p.headingDeg + combinedSteer * spec.turnRateDegPerSec * steerAuthority * dt + 360f) % 360f

        val rad = nextHeading * (PI / 180.0)
        val nextX = (p.x + cos(rad).toFloat() * speed * dt).coerceIn(30f, WorldMap.WORLD_SIZE_METERS - 30f)
        val nextY = (p.y + sin(rad).toFloat() * speed * dt).coerceIn(30f, WorldMap.WORLD_SIZE_METERS - 30f)

        // Obby Ramp Jump Z-Height Physics
        var zHeight = p.zHeight
        var vVel = p.verticalVel
        if (activeObby?.isRamp == true && zHeight <= 0.05f && speed > 18f) {
            vVel = 14f + (speed * 0.12f)
        }
        if (zHeight > 0f || vVel > 0f) {
            zHeight += vVel * dt
            vVel -= GRAVITY_MPS2 * dt
            if (zHeight <= 0f) {
                zHeight = 0f
                vVel = 0f
            }
        }

        // Compute realistic gear (1..8 for F1, 1..6 for Superbike)
        val maxGears = if (spec == VehicleType.F1_CAR) 8 else 6
        val gear = ((speed / (spec.maxSpeedKmh / 3.6f)) * maxGears).toInt().coerceIn(1, maxGears)

        // Advance AI Highway Traffic & check Traffic Rider Near-Misses (>100 km/h)
        var score = state.score
        var combo = state.nearMissCombo
        var comboTimer = (state.nearMissTimerSec - dt).coerceAtLeast(0f)
        if (comboTimer <= 0f) combo = 0

        var banner = state.activeBanner
        var bannerTimer = (state.bannerTimerSec - dt).coerceAtLeast(0f)
        if (bannerTimer <= 0f) banner = null

        val updatedTraffic = state.traffic.map { tv ->
            val advanced = advanceTrafficVehicle(tv, dt)
            val dist = hypot(nextX - advanced.x, nextY - advanced.y)
            val collisionDist = (spec.widthMeters + 8f) * 0.65f
            val nearMissDist = collisionDist + 13f

            if (zHeight < 1.2f && dist < collisionDist) {
                speed *= 0.42f
                combo = 0
                comboTimer = 0f
                banner = "TRAFFIC IMPACT! SPEED LOST"
                bannerTimer = 1.4f
                advanced.copy(nearMissCooldownSec = 2.0f)
            } else if (zHeight < 2.0f && dist < nearMissDist && advanced.nearMissCooldownSec <= 0f && speed * 3.6f >= 100f) {
                combo += 1
                comboTimer = 4.0f
                val wheelieMult = if (wantsSpecial && spec == VehicleType.SUPERBIKE) 2 else 1
                val pts = 120 * combo * wheelieMult
                score += pts
                banner = if (wheelieMult > 1) "WHEELIE NEAR MISS x$combo! +$pts" else "NEAR MISS x$combo! +$pts"
                bannerTimer = 1.6f
                advanced.copy(nearMissCooldownSec = 2.5f)
            } else {
                advanced
            }
        }

        // High-speed distance score
        if (speed * 3.6f >= 120f && onRoad) {
            score += ((speed * dt * (if (wantsSpecial) 1.5f else 0.8f)).toInt())
        }

        // Grand Prix Lap & Checkpoint Telemetry
        var nextCp = state.nextCircuitCheckpoint
        var lap = state.currentLap
        var lapTime = state.lapTimeSec + dt
        var bestLap = state.bestLapSec
        val targetWp = WorldMap.circuitWaypoints[nextCp]
        if (hypot(nextX - targetWp.x, nextY - targetWp.y) < targetWp.roadWidth * 1.15f) {
            nextCp = (nextCp + 1) % WorldMap.circuitWaypoints.size
            if (nextCp == 0) {
                if (bestLap == null || lapTime < bestLap) bestLap = lapTime
                banner = "LAP $lap COMPLETE! (${String.format("%.1f", lapTime)}s)"
                bannerTimer = 2.6f
                score += 500
                lap += 1
                lapTime = 0f
            }
        }

        // Obby Checkpoint Progression
        var obbyCp = state.obbyCheckpointReached
        if (activeObby?.isCheckpoint == true && activeObby.id > obbyCp) {
            obbyCp = activeObby.id
            score += 350
            banner = "OBBY CHECKPOINT REACHED! +350"
            bannerTimer = 2.0f
        }

        return state.copy(
            player = p.copy(
                x = nextX,
                y = nextY,
                zHeight = zHeight,
                verticalVel = vVel,
                headingDeg = nextHeading,
                speedMps = speed,
                ersOrWheelieMeter = nextMeter,
                isSpecialActive = wantsSpecial,
                currentBiome = WorldMap.biomeAt(nextX, nextY),
                inTunnel = WorldMap.isInsideTunnel(nextX, nextY),
                onRoad = onRoad,
                onObby = onObby,
                gear = gear
            ),
            traffic = updatedTraffic,
            score = score,
            nearMissCombo = combo,
            nearMissTimerSec = comboTimer,
            activeBanner = banner,
            bannerTimerSec = bannerTimer,
            currentLap = lap,
            lapTimeSec = lapTime,
            bestLapSec = bestLap,
            nextCircuitCheckpoint = nextCp,
            obbyCheckpointReached = obbyCp
        )
    }

    private fun spawnHighwayTraffic(): List<TrafficVehicle> {
        val wps = WorldMap.circuitWaypoints
        return List(14) { idx ->
            val seg = (idx * 2) % wps.size
            val dir = if (idx % 3 == 0) -1 else 1
            val lane = if (dir == 1) 14f else -14f
            advanceTrafficVehicle(
                TrafficVehicle(
                    id = idx,
                    segmentIndex = seg,
                    segmentProgress = (idx % 4) * 0.22f,
                    laneOffset = lane,
                    speedMps = 22f + (idx % 4) * 4.5f,
                    directionSign = dir
                ),
                dt = 0f
            )
        }
    }

    private fun advanceTrafficVehicle(tv: TrafficVehicle, dt: Float): TrafficVehicle {
        val wps = WorldMap.circuitWaypoints
        var seg = tv.segmentIndex
        var prog = tv.segmentProgress
        val a = wps[seg]
        val b = wps[(seg + 1) % wps.size]
        val segLen = hypot(b.x - a.x, b.y - a.y).coerceAtLeast(1f)

        prog += (tv.speedMps * dt / segLen) * tv.directionSign
        if (prog >= 1f) {
            prog -= 1f
            seg = (seg + 1) % wps.size
        } else if (prog < 0f) {
            prog += 1f
            seg = (seg - 1 + wps.size) % wps.size
        }

        val curA = wps[seg]
        val curB = wps[(seg + 1) % wps.size]
        val dx = curB.x - curA.x
        val dy = curB.y - curA.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len

        val cx = curA.x + dx * prog + nx * tv.laneOffset
        val cy = curA.y + dy * prog + ny * tv.laneOffset
        val heading = ((atan2(dy * tv.directionSign, dx * tv.directionSign) * 180.0 / PI) + 360.0) % 360.0

        return tv.copy(
            segmentIndex = seg,
            segmentProgress = prog,
            x = cx,
            y = cy,
            headingDeg = heading.toFloat(),
            nearMissCooldownSec = (tv.nearMissCooldownSec - dt).coerceAtLeast(0f)
        )
    }
}
