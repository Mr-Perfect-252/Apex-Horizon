package com.ventures.apexhorizon3k.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ventures.apexhorizon3k.engine.ControlInput
import com.ventures.apexhorizon3k.engine.RacingWorldState
import com.ventures.apexhorizon3k.engine.VehicleType
import com.ventures.apexhorizon3k.ui.components.OpenWorldCanvas
import com.ventures.apexhorizon3k.ui.components.WorldMinimap
import com.ventures.apexhorizon3k.ui.theme.ApexColors
import com.ventures.apexhorizon3k.world.BiomeZone

@Composable
fun RacingScreen(
    state: RacingWorldState,
    onInputChange: ((ControlInput) -> ControlInput) -> Unit,
    onSwapVehicle: () -> Unit,
    onTeleportBiome: (BiomeZone) -> Unit,
    onTeleportObby: () -> Unit,
    onToggleGyro: () -> Unit,
    onToggleSound: () -> Unit,
    onBackHome: () -> Unit
) {
    val p = state.player

    Box(modifier = Modifier.fillMaxSize()) {
        // 60 FPS Open-World 3 km² Map Canvas
        OpenWorldCanvas(state = state)

        // TOP HUD BAR: Minimap + Telemetry + Instant Bike/F1 Swap + Biome Teleports
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Minimap + Biome quick-teleport chips
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                WorldMinimap(state = state)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ApexColors.HudGlass)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = p.currentBiome.displayName.uppercase(),
                            color = Color(p.currentBiome.accentHex),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "LAP ${state.currentLap} · ${String.format("%.1fs", state.lapTimeSec)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TeleportChip("Coast") { onTeleportBiome(BiomeZone.COAST) }
                        TeleportChip("Mountain") { onTeleportBiome(BiomeZone.MOUNTAIN) }
                        TeleportChip("Tunnel") { onTeleportBiome(BiomeZone.TUNNEL) }
                        TeleportChip("City") { onTeleportBiome(BiomeZone.CITY) }
                        TeleportChip("Obby", accent = ApexColors.ObbyCyan) { onTeleportObby() }
                    }
                }
            }

            // Right: Score + Instant Vehicle Swap + Utility Controls
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ApexColors.HudGlass)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "${state.score} PTS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    if (state.nearMissCombo > 0) {
                        Text(text = "COMBO x${state.nearMissCombo}", color = ApexColors.TunnelAmber, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    } else {
                        Text(text = "3.0 km² OPEN WORLD", color = ApexColors.TextMuted, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }
                }

                // Instant 1-Tap F1 <-> Superbike Swap Button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (p.vehicleType == VehicleType.F1_CAR) ApexColors.F1Crimson else ApexColors.BikeElectric)
                        .clickable(onClick = onSwapVehicle)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap Vehicle", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (p.vehicleType == VehicleType.F1_CAR) "SWAP BIKE" else "SWAP F1",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = onToggleGyro,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ApexColors.HudGlass).size(38.dp)
                ) {
                    Icon(
                        Icons.Rounded.ScreenRotation,
                        contentDescription = "Gyro Steer",
                        tint = if (state.gyroSteerEnabled) ApexColors.DrsGreen else Color.White
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ApexColors.HudGlass).size(38.dp)
                ) {
                    Icon(
                        if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Sound",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onBackHome,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ApexColors.HudGlass).size(38.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = "Menu", tint = Color.White)
                }
            }
        }

        // Dynamic Event Banner (Near Miss, Lap Complete, Tunnel, Obby Checkpoint)
        if (state.activeBanner != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 66.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xDD090D16))
                    .border(1.5.dp, ApexColors.TunnelAmber, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(text = state.activeBanner, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }

        // BOTTOM CONTROLS: Left/Right Steer | Center F1/Bike Telemetry | Right Gas/Brake/DRS-Wheelie
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left Thumb: Steer Left / Right
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HoldPadButton(
                    label = "LEFT",
                    bg = ApexColors.HudGlass,
                    onHoldChanged = { held -> onInputChange { it.copy(steerLeft = held) } },
                    modifier = Modifier.size(width = 82.dp, height = 66.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Left", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                HoldPadButton(
                    label = "RIGHT",
                    bg = ApexColors.HudGlass,
                    onHoldChanged = { held -> onInputChange { it.copy(steerRight = held) } },
                    modifier = Modifier.size(width = 82.dp, height = 66.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Right", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            // Center Telemetry Cluster (Speed km/h, Gear, ERS / Wheelie Bar)
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(ApexColors.HudGlass)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${p.speedKmh}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp
                    )
                    Text(
                        text = "KM/H · G${p.gear}",
                        color = ApexColors.TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { p.ersOrWheelieMeter },
                    modifier = Modifier.width(136.dp).height(6.dp).clip(RoundedCornerShape(50)),
                    color = if (p.vehicleType == VehicleType.F1_CAR) ApexColors.DrsGreen else ApexColors.BikeElectric,
                    trackColor = Color.White.copy(alpha = 0.15f)
                )
            }

            // Right Thumb: Brake, Special (DRS / Wheelie), Gas
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                HoldPadButton(
                    label = "BRAKE",
                    bg = Color(0xCC991B1B),
                    onHoldChanged = { held -> onInputChange { it.copy(brake = held) } },
                    modifier = Modifier.size(width = 72.dp, height = 58.dp)
                ) {
                    Text("BRK", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                HoldPadButton(
                    label = p.vehicleType.specialLabel,
                    bg = if (p.vehicleType == VehicleType.F1_CAR) Color(0xCC047857) else Color(0xCC0369A1),
                    onHoldChanged = { held -> onInputChange { it.copy(specialBoost = held) } },
                    modifier = Modifier.size(width = 86.dp, height = 66.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(p.vehicleType.specialLabel, color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }
                }
                HoldPadButton(
                    label = "GAS",
                    bg = Color(0xCC16A34A),
                    onHoldChanged = { held -> onInputChange { it.copy(throttle = held) } },
                    modifier = Modifier.size(width = 86.dp, height = 78.dp)
                ) {
                    Text("GAS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
            }
        }
    }
}

@Composable
private fun TeleportChip(label: String, accent: Color = Color.White, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ApexColors.HudGlass)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

@Composable
private fun HoldPadButton(
    label: String,
    bg: Color,
    onHoldChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .pointerInput(label) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChanged(true)
                    waitForUpOrCancellation()
                    onHoldChanged(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
