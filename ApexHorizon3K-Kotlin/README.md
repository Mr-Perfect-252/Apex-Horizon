# Apex Horizon 3K — 3 km² Open-World F1 + Superbike + Obby Arcade Racer (Android Kotlin)

## Overview
A compact **3.00 km² (1,732 m × 1,732 m)** realistic-arcade open-world driving sandbox built in **Kotlin + Jetpack Compose** with custom-generated transparent vehicle sprites and a 60 FPS hardware-accelerated Canvas world engine.

### 4 Interconnected Biomes
1. **Coastal Grand Prix Strip (SE)** — Turquoise shoreline, beach palms, grandstands, and high-speed DRS straight.
2. **Mountain Hairpin Pass (NW)** — Tight alpine switchbacks and pine groves.
3. **Express Mountain Tunnel (NE)** — Vaulted tunnel with sodium lights, tunnel lighting vignette, and Traffic Rider high-speed weaving.
4. **Downtown City Circuit & Sky-Bridge Obby (SW)** — Urban chicanes plus an elevated neon parkour course with boost pads, jump ramps (airborne Z-physics), and checkpoints.

### Gameplay Mechanics (Inspired by Traffic Rider & F1 Mobile Games)
- **1-Tap Live Vehicle Swap:** Instantly switch between the **APEX-26 F1 Car** (340 km/h, DRS + ERS boost, 8-speed gearbox) and **RIDER H2R Superbike** (295 km/h, Wheelie +10% speed & 2x near-miss multiplier).
- **Traffic Rider Near-Miss Combos:** Closely overtake AI highway traffic above 100 km/h to chain combo multipliers.
- **Controls:** Landscape dual-thumb touch controls + toggleable Gyroscope/Accelerometer tilt steering + 1-tap Biome & Obby teleport chips on the live 3 km² minimap.

## Cloud APK Build (No Android Studio Needed)
1. Unzip `apex_horizon_3k_kotlin_production.zip` and push the `ApexHorizon3K-Kotlin` folder to a GitHub repository.
2. Open the **Actions** tab → **Build Apex Horizon 3K APK** will automatically run `testDebugUnitTest` and `assembleDebug` and attach `ApexHorizon3K-debug-apk` for download.
