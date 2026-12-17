package com.ventures.apexhorizon3k

import com.ventures.apexhorizon3k.engine.ControlInput
import com.ventures.apexhorizon3k.engine.PhysicsEngine
import com.ventures.apexhorizon3k.engine.VehicleType
import com.ventures.apexhorizon3k.world.BiomeZone
import com.ventures.apexhorizon3k.world.WorldMap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsAndWorldTest {

    @Test
    fun worldAreaIsApproximatelyThreeSquareKilometersWithAllFourBiomes() {
        val areaKm2 = (WorldMap.WORLD_SIZE_METERS * WorldMap.WORLD_SIZE_METERS) / 1_000_000f
        assertTrue("Expected ~3.0 km², got $areaKm2", areaKm2 in 2.95f..3.05f)
        assertEquals(BiomeZone.MOUNTAIN, WorldMap.biomeAt(200f, 200f))
        assertEquals(BiomeZone.TUNNEL, WorldMap.biomeAt(1300f, 300f))
        assertEquals(BiomeZone.CITY, WorldMap.biomeAt(300f, 1300f))
        assertEquals(BiomeZone.COAST, WorldMap.biomeAt(1300f, 1300f))
    }

    @Test
    fun instantSwapSwitchesBetweenF1CarAndSuperbike() {
        val initial = PhysicsEngine.createInitialWorld()
        assertEquals(VehicleType.F1_CAR, initial.player.vehicleType)
        val swapped = PhysicsEngine.swapVehicle(initial)
        assertEquals(VehicleType.SUPERBIKE, swapped.player.vehicleType)
        val swappedBack = PhysicsEngine.swapVehicle(swapped)
        assertEquals(VehicleType.F1_CAR, swappedBack.player.vehicleType)
    }

    @Test
    fun throttleAcceleratesVehicleAndObbyRampTriggersJump() {
        var state = PhysicsEngine.createInitialWorld()
        repeat(60) {
            state = PhysicsEngine.step(state, ControlInput(throttle = true), 1f / 60f)
        }
        assertTrue("Vehicle should accelerate past 100 km/h", state.player.speedKmh > 100)

        val ramp = WorldMap.obbyPlatforms.first { it.isRamp }
        val onRamp = state.copy(
            player = state.player.copy(x = ramp.x, y = ramp.y, speedMps = 40f, zHeight = 0f, verticalVel = 0f)
        )
        val airborne = PhysicsEngine.step(onRamp, ControlInput(throttle = true), 1f / 60f)
        assertTrue("Obby ramp must launch vehicle airborne", airborne.player.zHeight > 0f)
    }
}
