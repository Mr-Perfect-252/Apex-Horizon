package com.ventures.apexhorizon3k.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.ventures.apexhorizon3k.R
import com.ventures.apexhorizon3k.engine.RacingWorldState
import com.ventures.apexhorizon3k.engine.VehicleType
import com.ventures.apexhorizon3k.world.BiomeZone
import com.ventures.apexhorizon3k.world.PropKind
import com.ventures.apexhorizon3k.world.WorldMap
import kotlin.math.roundToInt

/**
 * 60 FPS hardware-accelerated 3 km² open-world renderer drawing all 4 biomes,
 * the continuous F1/Highway Grand Prix loop, Sky-Bridge Obby platforms, AI traffic,
 * and our custom alpha-transparent F1 & Superbike sprites.
 */
@Composable
fun OpenWorldCanvas(
    state: RacingWorldState,
    modifier: Modifier = Modifier
) {
    val f1Sprite = ImageBitmap.imageResource(id = R.drawable.sprite_f1_car)
    val bikeSprite = ImageBitmap.imageResource(id = R.drawable.sprite_superbike)
    val trafficSprite = ImageBitmap.imageResource(id = R.drawable.sprite_traffic_sedan)

    val circuitPath = remember {
        Path().apply {
            val wps = WorldMap.circuitWaypoints
            moveTo(wps[0].x, wps[0].y)
            for (i in 1 until wps.size) {
                lineTo(wps[i].x, wps[i].y)
            }
            close()
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = state.player
        // Dynamic arcade camera zoom: pulls out smoothly at high F1/Superbike speeds
        val speedFactor = (p.speedKmh / 340f).coerceIn(0f, 1f)
        val pixelsPerMeter = (size.minDimension / 205f) * (1.12f - speedFactor * 0.24f)

        withTransform({
            translate(left = size.width / 2f, top = size.height / 2f)
            scale(scaleX = pixelsPerMeter, scaleY = pixelsPerMeter, pivot = Offset.Zero)
            translate(left = -p.x, top = -p.y)
        }) {
            drawBiomes()
            drawCircuitTrack(circuitPath)
            drawObbyPlatforms(state.obbyCheckpointReached)
            drawSceneryProps()

            // AI Highway Traffic
            for (tv in state.traffic) {
                drawSpriteAt(
                    bitmap = trafficSprite,
                    worldX = tv.x,
                    worldY = tv.y,
                    headingDeg = tv.headingDeg,
                    widthMeters = 15f,
                    lengthMeters = 19f,
                    zHeight = 0f
                )
            }

            // Player Vehicle (F1 Car or Superbike) with DRS/Wheelie boost aura
            val playerSprite = if (p.vehicleType == VehicleType.F1_CAR) f1Sprite else bikeSprite
            if (p.isSpecialActive) {
                val auraColor = if (p.vehicleType == VehicleType.F1_CAR) Color(0xFF10B981) else Color(0xFF38BDF8)
                drawCircle(
                    color = auraColor.copy(alpha = 0.28f),
                    radius = if (p.vehicleType == VehicleType.F1_CAR) 14f else 11f,
                    center = Offset(p.x, p.y)
                )
            }
            drawSpriteAt(
                bitmap = playerSprite,
                worldX = p.x,
                worldY = p.y,
                headingDeg = p.headingDeg,
                widthMeters = if (p.vehicleType == VehicleType.F1_CAR) 17f else 15f,
                lengthMeters = if (p.vehicleType == VehicleType.F1_CAR) 21f else 19f,
                zHeight = p.zHeight
            )
        }

        // Express Tunnel lighting vignette overlay when player drives inside the mountain tunnel
        if (p.inTunnel) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xAA090D16)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.72f
                ),
                size = size
            )
        }
    }
}

private fun DrawScope.drawBiomes() {
    val half = WorldMap.HALF_WORLD
    val full = WorldMap.WORLD_SIZE_METERS

    // NW: Mountain Hairpin Pass
    drawRect(Color(0xFF2B411C), topLeft = Offset(0f, 0f), size = Size(half, half))
    // NE: Express Mountain Tunnel Ridge
    drawRect(Color(0xFF1F2937), topLeft = Offset(half, 0f), size = Size(half, half))
    // SW: Downtown City Concrete Grid
    drawRect(Color(0xFF283244), topLeft = Offset(0f, half), size = Size(half, half))
    // SE: Coastal Beach + Turquoise Ocean Strip
    drawRect(Color(0xFFE7D2A5), topLeft = Offset(half, half), size = Size(half, half))
    drawRect(Color(0xFF0284C7), topLeft = Offset(half, 1575f), size = Size(half, full - 1575f))
    drawRect(Color(0xFF38BDF8), topLeft = Offset(half, 1565f), size = Size(half, 14f))

    // Express Tunnel roof housing with glowing amber sodium lights
    drawRoundRect(
        color = Color(0xFF111827).copy(alpha = 0.72f),
        topLeft = Offset(1080f, 195f),
        size = Size(505f, 570f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    for (ly in 260..710 step 90) {
        drawCircle(color = Color(0xFFFBBF24).copy(alpha = 0.35f), radius = 14f, center = Offset(1495f, ly.toFloat()))
    }
}

private fun DrawScope.drawCircuitTrack(circuitPath: Path) {
    // Red & white F1 outer kerbs
    drawPath(
        path = circuitPath,
        color = Color(0xFFEF4444),
        style = Stroke(width = 68f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = circuitPath,
        color = Color.White,
        style = Stroke(
            width = 68f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 18f))
        )
    )
    // Main smooth dark racing asphalt
    drawPath(
        path = circuitPath,
        color = Color(0xFF1E293B),
        style = Stroke(width = 58f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Dashed highway center line
    drawPath(
        path = circuitPath,
        color = Color(0xFFFACC15).copy(alpha = 0.8f),
        style = Stroke(
            width = 2.4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f))
        )
    )
    // Start/Finish checkered marker on Coastal DRS straight
    drawLine(
        color = Color.White,
        start = Offset(1280f, 1445f),
        end = Offset(1280f, 1505f),
        strokeWidth = 6f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    )
}

private fun DrawScope.drawObbyPlatforms(reachedCheckpoint: Int) {
    for (plat in WorldMap.obbyPlatforms) {
        val fill = when {
            plat.isCheckpoint && plat.id <= reachedCheckpoint -> Color(0xFF10B981)
            plat.isCheckpoint -> Color(0xFF6366F1)
            plat.isRamp -> Color(0xFFF59E0B)
            plat.isBoostPad -> Color(0xFF06B6D4)
            else -> Color(0xFF475569)
        }
        drawRoundRect(
            color = fill.copy(alpha = 0.88f),
            topLeft = Offset(plat.x - plat.length / 2f, plat.y - plat.width / 2f),
            size = Size(plat.length, plat.width),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.7f),
            topLeft = Offset(plat.x - plat.length / 2f, plat.y - plat.width / 2f),
            size = Size(plat.length, plat.width),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 2.2f)
        )
    }
}

private fun DrawScope.drawSceneryProps() {
    for (prop in WorldMap.sceneryProps) {
        when (prop.kind) {
            PropKind.PALM_TREE -> {
                drawCircle(Color(0xFF15803D), radius = prop.radius, center = Offset(prop.x, prop.y))
                drawCircle(Color(0xFF22C55E), radius = prop.radius * 0.6f, center = Offset(prop.x - 3f, prop.y - 3f))
            }
            PropKind.PINE_TREE -> {
                drawCircle(Color(0xFF14532D), radius = prop.radius, center = Offset(prop.x, prop.y))
                drawCircle(Color(0xFF166534), radius = prop.radius * 0.55f, center = Offset(prop.x, prop.y))
            }
            PropKind.SKYSCRAPER -> {
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(prop.x - prop.radius, prop.y - prop.radius),
                    size = Size(prop.radius * 2f, prop.radius * 2f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF38BDF8).copy(alpha = 0.35f),
                    topLeft = Offset(prop.x - prop.radius + 5f, prop.y - prop.radius + 5f),
                    size = Size(prop.radius * 2f - 10f, prop.radius * 2f - 10f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 2f)
                )
            }
            PropKind.TUNNEL_ARCH -> {
                drawCircle(Color(0xFFF59E0B), radius = 10f, center = Offset(prop.x, prop.y))
            }
            PropKind.GRANDSTAND -> {
                drawRoundRect(
                    color = Color(0xFFCBD5E1),
                    topLeft = Offset(prop.x - 52f, prop.y - 16f),
                    size = Size(104f, 32f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

private fun DrawScope.drawSpriteAt(
    bitmap: ImageBitmap,
    worldX: Float,
    worldY: Float,
    headingDeg: Float,
    widthMeters: Float,
    lengthMeters: Float,
    zHeight: Float
) {
    val jumpScale = 1f + (zHeight * 0.045f).coerceAtMost(0.45f)
    val w = widthMeters * jumpScale
    val h = lengthMeters * jumpScale

    // Drop shadow offsets when airborne off Obby ramps
    drawCircle(
        color = Color.Black.copy(alpha = (0.35f - zHeight * 0.02f).coerceIn(0.12f, 0.35f)),
        radius = widthMeters * 0.55f,
        center = Offset(worldX + 2f + zHeight * 0.8f, worldY + 2f + zHeight * 0.8f)
    )

    // Sprites point UP (-90 deg in math angle), so rotate by headingDeg + 90f
    rotate(degrees = headingDeg + 90f, pivot = Offset(worldX, worldY)) {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset((worldX - w / 2f).roundToInt(), (worldY - h / 2f).roundToInt()),
            dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1))
        )
    }
}
