package com.proaudiorack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.*
import com.proaudiorack.dsp.RackDsp
import com.proaudiorack.ui.RackSkin
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setKeepScreenOn(true)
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
    var subharmonics by remember { mutableFloatStateOf(35f) }
    var lfBoost by remember { mutableFloatStateOf(2f) }
    var loContour by remember { mutableFloatStateOf(3f) }
    var process by remember { mutableFloatStateOf(2f) }
    var phase by remember { mutableFloatStateOf(0f) }
    var threshold by remember { mutableFloatStateOf(-1f) }
    var preamp by remember { mutableFloatStateOf(0f) }
    var eqOn by remember { mutableStateOf(true) }
    var advancedOn by remember { mutableStateOf(true) }
    val skin = RackSkin.all[skinIndex]
    MaterialTheme(colorScheme = darkColorScheme(
        primary = skin.accent, secondary = skin.accent,
        background = skin.background, surface = skin.panel
    )) {
        Column(Modifier.fillMaxSize().background(skin.background)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth().background(skin.panel, RoundedCornerShape(14.dp)).border(1.dp, skin.accent.copy(alpha=.55f), RoundedCornerShape(14.dp)).padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("PRO AUDIO RACK", color = skin.text, fontWeight = FontWeight.Black, fontSize = 21.sp)
                                Text("ULTRA • DSP PROCESSING SUITE", color = skin.accent, fontSize = 10.sp, letterSpacing = 1.5.sp)
                            }
                            Led(bypass.not(), skin.accent)
                            Text(if (bypass) "BYPASS" else "ACTIVE", color = skin.text, fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                            RackChip("A/B BYPASS", bypass, skin) { bypass = !bypass }
                            RackChip("RACK LOCK", lock, skin) { lock = !lock }
                            RackChip("${fps} FPS", false, skin) { fps = if (fps == 90) 120 else 90 }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("SKIN", color = skin.muted, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RackChip(skin.name, false, skin) { skinIndex = (skinIndex + 1) % RackSkin.all.size }
                            Text("${skinIndex + 1}/10", color = skin.muted, modifier = Modifier.align(Alignment.CenterVertically), fontSize = 11.sp)
                        }
                    }
                }
                item {
                    RackSection("01  SUB-HARMONIC RESTORER  •  EPICENTER STYLE", skin) {
                        Text("Detección objetivo: 54–110 Hz", color = skin.muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProKnob("36–56 Hz", epic36, 0f, 100f, "%", skin, lock) { epic36 = it }
                            ProKnob("26–36 Hz", epic26, 0f, 100f, "%", skin, lock) { epic26 = it }
                            ProKnob("SUBHARMONICS", subharmonics, 0f, 100f, "%", skin, lock) { subharmonics = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProKnob("LF BOOST", lfBoost, -6f, 12f, "dB", skin, lock) { lfBoost = it }
                            ProKnob("PHASE", phase, 0f, 180f, "°", skin, lock) { phase = it }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RackChip("POLARITY Ø", false, skin) {}
                                RackChip("SUB MONO <80Hz", false, skin) {}
                                RackChip("RESET", false, skin) {
                                    epic36=42f; epic26=18f; subharmonics=35f; lfBoost=2f; phase=0f
                                }
                            }
                        }
                    }
                }
                item {
                    RackSection("02  SONIC MAXIMIZER  •  BBE-STYLE", skin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProKnob("THRESHOLD", threshold, -12f, 0f, "dB", skin, lock) { threshold = it }
                            Column(Modifier.weight(1f)) {
                                Text("SUBSONIC FILTER", color = skin.text, fontSize = 11.sp)
                                Text("Protección configurable: 20–35 Hz", color = skin.muted, fontSize = 10.sp)
                                LinearProgressIndicator(progress = { .08f }, modifier = Modifier.fillMaxWidth().padding(top=8.dp), color = skin.accent)
                                Text("GR  •  0.0 dB", color = skin.accent, fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    RackSection("04  ADVANCED PROCESSORS", skin) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Sección avanzada", color = skin.text, modifier = Modifier.weight(1f))
                            Switch(advancedOn, { advancedOn = it })
                        }
                        if (advancedOn) {
                            Text("INTELLIGENT SUB-HARMONIC ENGINE", color = skin.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("AUTO / MANUAL  •  ZC Hz monitor", color = skin.muted, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                RackChip("AUTO", true, skin) {}
                                RackChip("SOLO SUB", false, skin) {}
                                RackChip("BEAT DEMO", false, skin) {}
                            }
                            Divider(color = skin.muted.copy(alpha=.25f), modifier = Modifier.padding(vertical=8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("DUAL EQ", color = skin.text, modifier = Modifier.weight(1f))
                                Switch(eqOn, { eqOn = it })
                            }
                            Text("16 bandas  •  20 Hz–8 kHz  |  Studio 10 bandas", color = skin.muted, fontSize = 10.sp)
                            ProKnob("PREAMP", preamp, -12f, 12f, "dB", skin, lock) { preamp = it }
                        }
                    }
                }
                item {
                    RackSection("05  TELEMETRY / CALIBRATION", skin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Meter("INPUT", .72f, skin)
                            Meter("OUTPUT", .58f, skin)
                            Meter("PHASE", .91f, skin)
                        }
                        Text("RTA 31 BANDS  •  OSCILLOSCOPE  •  STEREO CORRELATION", color = skin.muted, fontSize = 9.sp)
                        Text("Time alignment: SUB / MID / HIGH  •  Audio route monitor", color = skin.muted, fontSize = 10.sp)
                    }
                }
                item {
                    Text("DSP CORE API disponible para procesar PCM suministrado por la aplicación. Android no permite insertar automáticamente este motor en el audio de todas las demás apps sin una ruta de captura/reproducción compatible.", color = skin.muted, fontSize = 10.sp, lineHeight = 14.sp)
                    Text("PRO AUDIO RACK ULTRA  •  build 1.0.0", color = skin.muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp))
                }
            }
        }
    }
}

@Composable private fun RackSection(title: String, skin: RackSkin, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(skin.panel, RoundedCornerShape(12.dp)).border(1.dp, skin.muted.copy(alpha=.35f), RoundedCornerShape(12.dp)).padding(12.dp)) {
        Text(title, color = skin.accent, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = .6.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable private fun ProKnob(label: String, value: Float, min: Float, max: Float, unit: String, skin: RackSkin, locked: Boolean, onValue: (Float)->Unit) {
    Column(Modifier.weight(1f).padding(vertical=4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        var drag by remember { mutableFloatStateOf(0f) }
        Canvas(Modifier.size(76.dp).pointerInput(locked, min, max, value) {
            detectDragGestures(onDragStart = { drag = value }) { change, amount ->
                if (!locked) {
                    change.consume()
                    val next = (value - amount.y * (max-min) / 220f).coerceIn(min,max)
                    onValue(next)
                }
            }
        }.pointerInput(locked) {
            detectTapGestures(onDoubleTap = { if (!locked) onValue((min+max)/2f) })
        }) {
            val c = Offset(size.width/2, size.height/2)
            val r = size.minDimension*.39f
            drawCircle(Color(0xFF090C11), r, c)
            drawCircle(skin.muted.copy(alpha=.5f), r, c, style=Stroke(3.dp.toPx()))
            val fraction = ((value-min)/(max-min)).coerceIn(0f,1f)
            drawArc(skin.accent, 135f, 270f*fraction, false, topLeft=Offset(c.x-r,c.y-r), size=androidx.compose.ui.geometry.Size(r*2,r*2), style=Stroke(4.dp.toPx(), cap=StrokeCap.Round))
            val angle = Math.toRadians((135+270*fraction).toDouble())
            val end = Offset(c.x+cos(angle).toFloat()*r*.72f,c.y+sin(angle).toFloat()*r*.72f)
            drawLine(skin.text,c,end,3.dp.toPx(),cap=StrokeCap.Round)
            drawCircle(skin.accent,3.dp.toPx(),c)
        }
        Text(label, color=skin.muted, fontSize=8.sp, fontWeight=FontWeight.Bold, maxLines=1)
        Text(String.format("%.1f%s",value,unit), color=skin.text, fontSize=12.sp, fontWeight=FontWeight.Bold, fontFamily=FontFamily.Monospace)
    }
}

@Composable private fun RackChip(label: String, active: Boolean, skin: RackSkin, onClick: ()->Unit) {
    Surface(onClick=onClick, color=if(active) skin.accent.copy(alpha=.18f) else skin.background, shape=RoundedCornerShape(6.dp), border=androidx.compose.foundation.BorderStroke(1.dp, if(active) skin.accent else skin.muted.copy(alpha=.45f))) {
        Text(label, color=if(active) skin.accent else skin.text, fontSize=9.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(horizontal=8.dp, vertical=7.dp))
    }
}
@Composable private fun Led(on: Boolean, skin: RackSkin) {
    Canvas(Modifier.size(10.dp)) { drawCircle(if(on) skin.accent else Color.DarkGray); if(on) drawCircle(skin.accent.copy(alpha=.25f), size.minDimension*.9f) }
}
@Composable private fun Meter(label: String, level: Float, skin: RackSkin) {
    Column(Modifier.weight(1f).background(skin.background, RoundedCornerShape(6.dp)).padding(8.dp)) {
        Text(label, color=skin.muted, fontSize=9.sp)
        Spacer(Modifier.height(5.dp))
        LinearProgressIndicator(progress={level}, color=skin.accent, trackColor=skin.muted.copy(alpha=.2f), modifier=Modifier.fillMaxWidth())
        Text("${(level*100).toInt()}%", color=skin.text, fontSize=10.sp, fontFamily=FontFamily.Monospace)
    }
}
