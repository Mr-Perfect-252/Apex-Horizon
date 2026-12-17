package com.ventures.apexhorizon3k.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ventures.apexhorizon3k.R
import com.ventures.apexhorizon3k.engine.GameMode
import com.ventures.apexhorizon3k.ui.theme.ApexColors

@Composable
fun HomeScreen(
    onLaunchMode: (GameMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.horizontalGradient(listOf(ApexColors.DeepNight, Color(0xFF1E293B))))
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Generated AAA Cover Art
        Image(
            painter = painterResource(id = R.drawable.ic_apex_cover),
            contentDescription = "Apex Horizon 3K Cover",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
        )

        // Right: Title + 4 Instant-Launch Open-World Modes
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "APEX HORIZON 3K",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = "3 km² Open-World Arcade Sandbox · Coast · Mountain · Tunnel · City\nInstant F1 Car & Superbike Swap + Near-Miss Combos + Sky-Bridge Obby",
                color = ApexColors.TextMuted,
                fontSize = 13.sp
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeButton("FREE ROAM", ApexColors.DrsGreen, Modifier.weight(1f)) { onLaunchMode(GameMode.FREE_ROAM) }
                ModeButton("F1 GP CIRCUIT", ApexColors.F1Crimson, Modifier.weight(1f)) { onLaunchMode(GameMode.F1_TIME_TRIAL) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeButton("TRAFFIC RIDER", ApexColors.BikeElectric, Modifier.weight(1f)) { onLaunchMode(GameMode.TRAFFIC_RIDER) }
                ModeButton("SKY-BRIDGE OBBY", ApexColors.ObbyCyan, Modifier.weight(1f)) { onLaunchMode(GameMode.OBBY_PARKOUR) }
            }
        }
    }
}

@Composable
private fun ModeButton(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color(0xFF090D16))
    ) {
        Text(text = label, fontWeight = FontWeight.Black, fontSize = 13.sp)
    }
}
