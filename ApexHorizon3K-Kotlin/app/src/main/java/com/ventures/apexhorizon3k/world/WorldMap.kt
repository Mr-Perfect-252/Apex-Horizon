package com.ventures.apexhorizon3k.world

import kotlin.math.hypot

/**
 * 3.00 km² compact open-world map (1732m x 1732m = 2,999,824 m² ≈ 3.00 km²).
 * Divided into 4 distinct, seamlessly connected biomes:
 *  - North-West (x < 866, y < 866): MOUNTAIN HAIRPIN PASS
 *  - North-East (x >= 866, y < 866): EXPRESS MOUNTAIN TUNNEL
 *  - South-West (x < 866, y >= 866): DOWNTOWN CITY CIRCUIT & SKY-OBBY
 *  - South-East (x >= 866, y >= 866): COASTAL GRAND PRIX STRIP
 */
enum class BiomeZone(
    val displayName: String,
    val groundHex: Long,
    val accentHex: Long,
    val spawnX: Float,
    val spawnY: Float,
    val spawnHeadingDeg: Float
) {
    COAST("Coastal GP Strip", 0xFF0E7490, 0xFF38BDF8, 1280f, 1340f, 270f),
    MOUNTAIN("Mountain Hairpins", 0xFF365314, 0xFF84CC16, 420f, 410f, 0f),
    TUNNEL("Express Tunnel", 0xFF1E293B, 0xFFF59E0B, 1290f, 430f, 90f),
    CITY("Downtown City", 0xFF334155, 0xFF818CF8, 430f, 1310f, 180f)
}

data class Vec2(val x: Float, val y: Float)

data class TrackWaypoint(
    val x: Float,
    val y: Float,
    val roadWidth: Float = 56f,
    val isDrsZone: Boolean = false,
    val isTunnel: Boolean = false,
    val sectorIndex: Int = 1
)

data class ObbyPlatform(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val length: Float,
    val isRamp: Boolean = false,
    val isBoostPad: Boolean = false,
    val isCheckpoint: Boolean = false
)

data class SceneryProp(
    val x: Float,
    val y: Float,
    val radius: Float,
    val kind: PropKind
)

enum class PropKind { PALM_TREE, PINE_TREE, SKYSCRAPER, TUNNEL_ARCH, GRANDSTAND }

object WorldMap {
    const val WORLD_SIZE_METERS = 1732f // 1732m x 1732m ≈ 3.00 km²
    const val HALF_WORLD = WORLD_SIZE_METERS / 2f

    /**
     * Continuous 3.4 km Grand Prix & Highway circuit looping through all 4 biomes:
     * Coast DRS Straight -> City Street Chicanes -> Mountain Hairpins -> Express Tunnel -> Coast.
     */
    val circuitWaypoints: List<TrackWaypoint> = listOf(
        // Sector 1: Coastal Grand Prix DRS Straight (South-East)
        TrackWaypoint(1440f, 1460f, 64f, isDrsZone = true, sectorIndex = 1),
        TrackWaypoint(1120f, 1490f, 64f, isDrsZone = true, sectorIndex = 1),
        TrackWaypoint(840f, 1450f, 60f, isDrsZone = false, sectorIndex = 1),
        // Sector 2: Downtown City Street Circuit (South-West)
        TrackWaypoint(520f, 1460f, 58f, sectorIndex = 2),
        TrackWaypoint(250f, 1320f, 58f, sectorIndex = 2),
        TrackWaypoint(240f, 1040f, 58f, sectorIndex = 2),
        TrackWaypoint(480f, 960f, 56f, sectorIndex = 2),
        TrackWaypoint(290f, 760f, 54f, sectorIndex = 2),
        // Sector 3: Mountain Hairpin Pass (North-West)
        TrackWaypoint(240f, 440f, 52f, sectorIndex = 3),
        TrackWaypoint(470f, 250f, 52f, sectorIndex = 3),
        TrackWaypoint(640f, 490f, 52f, sectorIndex = 3),
        TrackWaypoint(820f, 260f, 54f, sectorIndex = 3),
        // Sector 4: High-Speed Express Tunnel (North-East) -> Coastal Return
        TrackWaypoint(1180f, 270f, 62f, isDrsZone = true, isTunnel = true, sectorIndex = 3),
        TrackWaypoint(1480f, 340f, 62f, isDrsZone = true, isTunnel = true, sectorIndex = 3),
        TrackWaypoint(1510f, 690f, 62f, isTunnel = true, sectorIndex = 3),
        TrackWaypoint(1480f, 1120f, 64f, isDrsZone = true, sectorIndex = 1)
    )

    /**
     * Elevated Sky-Bridge Obby Parkour Course spanning Downtown City toward the Coastal Harbor.
     * Includes boost pads, jump ramps (airborne Z-physics), narrow beams, and 4 checkpoints.
     */
    val obbyPlatforms: List<ObbyPlatform> = listOf(
        ObbyPlatform(0, x = 560f, y = 1220f, width = 46f, length = 90f, isCheckpoint = true),
        ObbyPlatform(1, x = 640f, y = 1170f, width = 34f, length = 85f, isBoostPad = true),
        ObbyPlatform(2, x = 735f, y = 1130f, width = 32f, length = 75f, isRamp = true),
        ObbyPlatform(3, x = 860f, y = 1130f, width = 44f, length = 88f, isCheckpoint = true),
        ObbyPlatform(4, x = 965f, y = 1165f, width = 28f, length = 82f, isBoostPad = true),
        ObbyPlatform(5, x = 1075f, y = 1200f, width = 32f, length = 78f, isRamp = true),
        ObbyPlatform(6, x = 1205f, y = 1235f, width = 48f, length = 95f, isCheckpoint = true)
    )

    val sceneryProps: List<SceneryProp> = buildList {
        // Coastal palms along the beach edge
        for (i in 0..14) {
            add(SceneryProp(980f + i * 48f, 1615f - (i % 3) * 18f, 18f, PropKind.PALM_TREE))
        }
        // Mountain pines in NW ridge
        val pineCoords = listOf(
            140f to 180f, 320f to 160f, 560f to 150f, 390f to 390f,
            150f to 600f, 520f to 620f, 700f to 360f, 670f to 170f
        )
        pineCoords.forEach { (x, y) -> add(SceneryProp(x, y, 22f, PropKind.PINE_TREE)) }
        // Downtown City skyscrapers
        val towerCoords = listOf(
            120f to 1180f, 130f to 1450f, 370f to 1160f, 380f to 1360f,
            610f to 1350f, 680f to 1010f, 160f to 890f
        )
        towerCoords.forEach { (x, y) -> add(SceneryProp(x, y, 42f, PropKind.SKYSCRAPER)) }
        // Tunnel portal markers
        add(SceneryProp(1120f, 270f, 38f, PropKind.TUNNEL_ARCH))
        add(SceneryProp(1510f, 760f, 38f, PropKind.TUNNEL_ARCH))
        // Coastal Grand Prix Grandstands
        add(SceneryProp(1280f, 1385f, 36f, PropKind.GRANDSTAND))
    }

    fun biomeAt(x: Float, y: Float): BiomeZone = when {
        x < HALF_WORLD && y < HALF_WORLD -> BiomeZone.MOUNTAIN
        x >= HALF_WORLD && y < HALF_WORLD -> BiomeZone.TUNNEL
        x < HALF_WORLD && y >= HALF_WORLD -> BiomeZone.CITY
        else -> BiomeZone.COAST
    }

    fun isInsideTunnel(x: Float, y: Float): Boolean =
        x in 1080f..1590f && y in 190f..770f

    fun nearestTrackDistance(x: Float, y: Float): Pair<Float, TrackWaypoint> {
        var bestDist = Float.MAX_VALUE
        var bestWp = circuitWaypoints.first()
        for (i in circuitWaypoints.indices) {
            val a = circuitWaypoints[i]
            val b = circuitWaypoints[(i + 1) % circuitWaypoints.size]
            val d = pointToSegmentDistance(x, y, a.x, a.y, b.x, b.y)
            if (d < bestDist) {
                bestDist = d
                bestWp = a
            }
        }
        return bestDist to bestWp
    }

    fun pointToSegmentDistance(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax
        val dy = by - ay
        val lenSq = dx * dx + dy * dy
        if (lenSq <= 0.0001f) return hypot(px - ax, py - ay)
        val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
        val projX = ax + t * dx
        val projY = ay + t * dy
        return hypot(px - projX, py - projY)
    }
}
