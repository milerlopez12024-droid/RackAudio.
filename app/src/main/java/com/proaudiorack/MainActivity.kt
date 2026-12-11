package com.proaudiorack

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proaudiorack.ui.RackSkin
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { ProAudioRackApp() }
    }
}

@Composable
private fun ProAudioRackApp() {
    var skinIndex by remember { mutableIntStateOf(4) }
    var bypass by remember { mutableStateOf(false) }
    var lock by remember { mutableStateOf(false) }
    var fps by remember { mutableIntStateOf(90) }
    var epic36 by remember { mutableFloatStateOf(42f) }
    var epic26 by remember { mutableFloatStateOf(18f) }
    var subharmonics by remember { mutableFloatStateOf(45f) }
    var lfBoost by remember { mutableFloatStateOf(2f) }
    var loContour by remember { mutableFloatStateOf(3f) }
    var process by remember { mutableFloatStateOf(2f) }
    var phase by remember { mutableFloatStateOf(0f) }
    var threshold by remember { mutableFloatStateOf(-1f) }
    var preamp by remember { mutableFloatStateOf(0f) }
    var eqOn by remember { mutableStateOf(true) }
    var advancedOn by remember { mutableStateOf(true) }
    val skin = RackSkin.all[skinIndex]

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = skin.accent,
            secondary = skin.accent,
            background = skin.background,
            surface = skin.panel
        )
    ) {
        Column(Modifier.fillMaxSize().background(skin.background)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(skin.panel, RoundedCornerShape(14.dp))
                            .border(1.dp, skin.muted.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "PRO AUDIO RACK",
                                    color = skin.text,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 21.sp
                                )
                                Text(
                                    text = "ULTRA • DSP PROCESSING SUITE",
                                    color = skin.accent,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                            Led(!bypass, skin)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (bypass) "BYPASS" else "ACTIVE",
                                color = skin.text,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RackChip("A/B BYPASS", bypass, skin) { bypass = !bypass }
                            RackChip("RACK LOCK", lock, skin) { lock = !lock }
                            RackChip("$fps FPS", false, skin) { fps = if (fps == 90) 120 else 90 }
                        }

                        Spacer(Modifier.height(8.dp))

                        Text("SKIN", color = skin.muted, fontSize = 10.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RackChip(skin.name, false, skin) {
                                skinIndex = (skinIndex + 1) % RackSkin.all.size
                            }
                            Text(
                                text = "${skinIndex + 1}/10",
                                color = skin.muted,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                }

                item {
                    RackSection("01  SUB-HARMONIC RESTORER • EPICENTER STYLE", skin) {
                        Text("Detección objetivo: 54–110 Hz", color = skin.muted, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProKnob("36–56 Hz", epic36, 0f, 100f, "%", skin, lock) { epic36 = it }
                            ProKnob("26–36 Hz", epic26, 0f, 100f, "%", skin, lock) { epic26 = it }
                            ProKnob("SUBHARMONICS", subharmonics, 0f, 100f, "%", skin, lock) { subharmonics = it }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProKnob("LF BOOST", lfBoost, -6f, 12f, "dB", skin, lock) { lfBoost = it }
                            ProKnob("PHASE", phase, 0f, 180f, "°", skin, lock) { phase = it }
                            Column(
                                modifier = Modifier.width(110.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RackChip("POLARITY Ø", false, skin) {}
                                RackChip("SUB MONO <80Hz", false, skin) {}
                                RackChip("RESET", false, skin) {
                                    epic36 = 42f
                                    epic26 = 18f
                                    subharmonics = 45f
                                    lfBoost = 2f
                                    phase = 0f
                                }
                            }
                        }
                    }
                }

                item {
                    RackSection("02  SONIC MAXIMIZER • BBE-STYLE", skin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProKnob("LO CONTOUR", loContour, 0f, 10f, "", skin, lock) { loContour = it }
                            ProKnob("PROCESS", process, 0f, 10f, "", skin, lock) { process = it }
                            Column(Modifier.weight(1f)) {
                                Text("Multi-band contour", color = skin.text, fontSize = 11.sp)
                                Text("Alineación perceptual de graves y agudos", color = skin.muted, fontSize = 10.sp)
                            }
                        }
                    }
                }

                item {
                    RackSection("03  BRICKWALL LIMITER / AGC", skin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProKnob("THRESHOLD", threshold, -12f, 0f, "dB", skin, lock) { threshold = it }
                            Column(Modifier.weight(1f)) {
                                Text("Anti-Clipping Protection", color = skin.text, fontSize = 11.sp)
                                Text("Techo dinámico y control automático de ganancia", color = skin.muted, fontSize = 10.sp)
                            }
                        }
                    }
                }

                item {
                    RackSection("04  ADVANCED PROCESSORS", skin) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
