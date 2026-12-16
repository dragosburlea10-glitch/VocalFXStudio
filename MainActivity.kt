package com.vocalfx.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090A0D)
private val Panel = Color(0xFF191B21)
private val Panel2 = Color(0xFF242730)
private val Amber = Color(0xFFFFB33F)
private val Muted = Color(0xFF9BA0AA)

data class Fx(val name: String, val kind: String, var enabled: Boolean = true)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VocalFxApp() }
    }
}

@Composable
fun VocalFxApp() {
    var page by remember { mutableStateOf("Chain") }
    val chain = remember {
        mutableStateListOf(
            Fx("Cleanup", "GATE", false),
            Fx("Soften “S”", "DE-ESSER", false),
            Fx("Steady volume", "COMPRESSOR"),
            Fx("Tone", "EQ"),
            Fx("Tuning", "PITCH"),
            Fx("Room reverb", "REVERB"),
            Fx("Echo", "DELAY")
        )
    }
    var showAdd by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Fx?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Amber,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            Column(Modifier.weight(1f).fillMaxWidth()) {
                when (page) {
                    "Chain" -> ChainScreen(chain, onAdd = { showAdd = true }, onSelect = { selected = it })
                    "Stage" -> SimpleScreen("STAGE", "Live vocal control", "MASTER LEVEL", "LIVE monitor and input/output routing will be connected to the audio engine.")
                    "Voices" -> SimpleScreen("VOICES", "Voice presets", "MY VOICES", "Save and recall complete effect-chain presets.")
                    "Tuning" -> SimpleScreen("TUNING", "Pitch correction", "KEY • SCALE • SPEED", "Natural correction and stronger Auto-Tune modes.")
                    else -> SimpleScreen("AUDIO", "Audio setup", "USB AUDIO", "USB interface detection, input selection, sample rate and latency settings.")
                }
            }
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF111318)).padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Stage", "Voices", "Tuning", "Chain", "Audio").forEach { tab ->
                    Column(
                        Modifier.clickable { page = tab }.padding(horizontal = 7.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            when(tab) { "Stage" -> "♩"; "Voices" -> "▤"; "Tuning" -> "⌁"; "Chain" -> "▦"; else -> "◖" },
                            color = if (page == tab) Amber else Muted, fontSize = 23.sp
                        )
                        Text(tab, color = if (page == tab) Amber else Muted, fontSize = 11.sp,
                            fontWeight = if (page == tab) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }

        if (showAdd) {
            val choices = listOf("Noise Gate" to "GATE", "De-Esser" to "DE-ESSER",
                "Compressor" to "COMPRESSOR", "Equalizer" to "EQ", "Pitch Correction" to "PITCH",
                "Reverb" to "REVERB", "Delay / Echo" to "DELAY", "Chorus" to "CHORUS",
                "Doubler" to "DOUBLER", "Harmonizer" to "HARMONIZER")
            AlertDialog(
                onDismissRequest = { showAdd = false },
                containerColor = Panel,
                title = { Text("Add effect") },
                text = {
                    Column {
                        choices.forEach { item ->
                            Text(item.first, Modifier.fillMaxWidth().clickable {
                                chain.add(Fx(item.first, item.second))
                                showAdd = false
                            }.padding(vertical = 10.dp), color = Color.White)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAdd = false }) { Text("Close") } }
            )
        }

        selected?.let { fx ->
            var amount by remember(fx.name) { mutableFloatStateOf(0.5f) }
            AlertDialog(
                onDismissRequest = { selected = null },
                containerColor = Panel,
                title = { Text(fx.name) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(fx.kind, color = Amber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Effect amount", color = Muted)
                        Slider(value = amount, onValueChange = { amount = it })
                        Text("This is the control-surface prototype. DSP parameters will be wired to the audio engine in the next development stage.", color = Muted, fontSize = 12.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("Done") } }
            )
        }
    }
}

@Composable
fun ChainScreen(
    chain: List<Fx>,
    onAdd: () -> Unit,
    onSelect: (Fx) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(18.dp))
        Text("VOICE: TUNED POP", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Effect chain", fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { /* chain reset is intentionally not destructive in prototype */ }) { Text("Clear", color = Color.White) }
            TextButton(onClick = {}) { Text("◴ Advanced", color = Amber) }
        }
        Text("Sound comes in at the top and leaves at the bottom. Tap a block to adjust it.",
            color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("OUTPUT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(14.dp))
            var stereo by remember { mutableStateOf(true) }
            Row(Modifier.weight(1f).background(Color(0xFF111318), RoundedCornerShape(14.dp)).padding(4.dp)) {
                listOf("Single", "Stereo L/R").forEachIndexed { i, label ->
                    Box(Modifier.weight(1f).background(
                        if (stereo == (i == 1)) Panel2 else Color.Transparent, RoundedCornerShape(10.dp)
                    ).clickable { stereo = i == 1 }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(label, color = if (stereo == (i == 1)) Amber else Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("🎙  INPUT · MONO", Modifier.align(Alignment.CenterHorizontally)
            .background(Panel2, RoundedCornerShape(22.dp)).padding(horizontal = 22.dp, vertical = 10.dp),
            color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
            itemsIndexed(chain, key = { index, fx -> "${fx.name}-$index" }) { index, fx ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.width(2.dp).height(13.dp).background(Amber.copy(alpha = .55f)))
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(17.dp))
                            .clickable { onSelect(fx) }.padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(9.dp).background(if (fx.enabled) Amber else Color(0xFF454953), RoundedCornerShape(50)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(fx.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                                color = if (fx.enabled) Color.White else Muted)
                            Text(fx.kind, color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        }
                        Text(if (fx.enabled) "ON" else "OFF", color = if (fx.enabled) Amber else Muted, fontSize = 10.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("⋮", color = Muted, fontSize = 20.sp,
                            modifier = Modifier.clickable { fx.enabled = !fx.enabled })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("↕", color = Muted, fontSize = 13.sp)
                        Text("Move block with ↑ / ↓ in Advanced controls", color = Color(0xFF666C77), fontSize = 9.sp)
                    }
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Panel2)) {
                    Text("+  Add effect", color = Color.White)
                }
            }
        }
        Text("PROTOTYPE • AUDIO ENGINE NOT YET CONNECTED", color = Muted, fontSize = 9.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
    }
}

@Composable
fun SimpleScreen(tag: String, title: String, section: String, description: String) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(20.dp))
        Text("VOCAL FX STUDIO  /  $tag", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text(title, color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(section, color = Amber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(description, color = Muted, fontSize = 14.sp)
            }
        }
    }
}
