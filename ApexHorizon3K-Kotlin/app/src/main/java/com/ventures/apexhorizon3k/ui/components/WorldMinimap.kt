package com.ventures.apexhorizon3k.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ventures.apexhorizon3k.engine.RacingWorldState
import com.ventures.apexhorizon3k.engine.VehicleType
import com.ventures.apexhorizon3k.world.WorldMap

@Composable
fun WorldMinimap(
    state: RacingWorldState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(108.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xCC0F172A))
            .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val scale = size.width / WorldMap.WORLD_SIZE_METERS
            val half = size.width / 2f

            // 4 biome quadrants
            drawRect(Color(0x55365314), Offset(0f, 0f), Size(half, half))
            drawRect(Color(0x55F59E0B), Offset(half, 0f), Size(half, half))
            drawRect(Color(0x556366F1), Offset(0f, half), Size(half, half))
            drawRect(Color(0x550EA5E9), Offset(half, half), Size(half, half))

            // Grand Prix Circuit loop
            val path = Path().apply {
                val wps = WorldMap.circuitWaypoints
                moveTo(wps[0].x * scale, wps[0].y * scale)
                for (i in 1 until wps.size) lineTo(wps[i].x * scale, wps[i].y * scale)
                close()
            }
            drawPath(path, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 3.5f))

            // Obby platforms
            for (plat in WorldMap.obbyPlatforms) {
                drawCircle(Color(0xFF22D3EE), radius = 2.5f, center = Offset(plat.x * scale, plat.y * scale))
            }

            // Traffic dots
            for (tv in state.traffic) {
                drawCircle(Color(0xFFFACC15), radius = 2f, center = Offset(tv.x * scale, tv.y * scale))
            }

            // Player dot
            val pColor = if (state.player.vehicleType == VehicleType.F1_CAR) Color(0xFFEF4444) else Color(0xFF38BDF8)
            drawCircle(Color.White, radius = 5.5f, center = Offset(state.player.x * scale, state.player.y * scale))
            drawCircle(pColor, radius = 3.8f, center = Offset(state.player.x * scale, state.player.y * scale))
        }
    }
}
