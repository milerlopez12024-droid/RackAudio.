package com.proaudiorack.ui

import androidx.compose.ui.graphics.Color

data class RackSkin(
    val name: String, val background: Color, val panel: Color,
    val accent: Color, val text: Color, val muted: Color
) {
    companion object {
        val all = listOf(
            RackSkin("Arctic Silver", Color(0xFF202A33), Color(0xFF34414B), Color(0xFF75E5FF), Color.White, Color(0xFFB5C5CF)),
            RackSkin("Vintage Tube", Color(0xFF211A14), Color(0xFF3A2A1D), Color(0xFFFFB75E), Color(0xFFFFE7C6), Color(0xFFC6A98A)),
            RackSkin("Stealth Carbon", Color(0xFF080A0D), Color(0xFF171B20), Color(0xFFFF334F), Color.White, Color(0xFF9CA6B1)),
            RackSkin("Cyberpunk Neon", Color(0xFF050508), Color(0xFF151020), Color(0xFF00E5FF), Color.White, Color(0xFFB7A5D8)),
            RackSkin("Competition SPL", Color(0xFF090D0A), Color(0xFF1B241D), Color(0xFFB7F34A), Color.White, Color(0xFFA9B9A7)),
            RackSkin("Gold Master", Color(0xFF0B0A08), Color(0xFF201C15), Color(0xFFE8BD62), Color(0xFFFFF3D3), Color(0xFFB7A98B)),
            RackSkin("Military Field", Color(0xFF11170F), Color(0xFF273020), Color(0xFFB4C77A), Color(0xFFE8EEDB), Color(0xFFAFBA9B)),
            RackSkin("Crystal Glass", Color(0xFF101B26), Color(0xFF243747), Color(0xFF77D8FF), Color.White, Color(0xFFB7D1DF)),
            RackSkin("Retro Synthwave", Color(0xFF160D25), Color(0xFF2A1740), Color(0xFFFF8A55), Color.White, Color(0xFFC5A7E0)),
            RackSkin("Daylight Outdoor", Color(0xFFE1E5E8), Color(0xFFF5F6F7), Color(0xFFE46A25), Color(0xFF15191D), Color(0xFF515B63))
        )
    }
}
