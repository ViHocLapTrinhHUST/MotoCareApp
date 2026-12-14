package com.example.myapplication.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class MotoPalette(
    val canvas: Color,
    val card: Color,
    val recessed: Color,
    val border: Color,
    val borderStrong: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val redline: Color,
    val redlineTint: Color,
    val amber: Color,
    val amberTint: Color,
    val sage: Color,
    val sageTint: Color,
    val steelBlue: Color,
    val clusterBg: Color,
    val clusterSurface: Color,
    val clusterText: Color,
    val clusterMuted: Color,
    val clusterAccent: Color,
    val plateBg: Color,
    val plateInk: Color,
    val isDark: Boolean
)

val LightMotoPalette = MotoPalette(
    canvas = Color(0xFFF3F1EA),
    card = Color(0xFFFCFBF7),
    recessed = Color(0xFFE8E4D9),
    border = Color(0xFFD6D1C4),
    borderStrong = Color(0xFFABA596),
    inkPrimary = Color(0xFF171715),
    inkSecondary = Color(0xFF56544D),
    inkMuted = Color(0xFF837F74),
    redline = Color(0xFFC7371D),
    redlineTint = Color(0xFFF8E5E1),
    amber = Color(0xFFA8660A),
    amberTint = Color(0xFFF6ECD9),
    sage = Color(0xFF1F6A40),
    sageTint = Color(0xFFE1F0E7),
    steelBlue = Color(0xFF2D5978),
    clusterBg = Color(0xFF171816),
    clusterSurface = Color(0xFF232521),
    clusterText = Color(0xFFF4F1E8),
    clusterMuted = Color(0xFF8E9087),
    clusterAccent = Color(0xFFEC6B38),
    plateBg = Color(0xFFFFFFFF),
    plateInk = Color(0xFF141413),
    isDark = false
)

val DarkMotoPalette = MotoPalette(
    canvas = Color(0xFF10110F),
    card = Color(0xFF191A17),
    recessed = Color(0xFF232520),
    border = Color(0xFF2E312B),
    borderStrong = Color(0xFF474A42),
    inkPrimary = Color(0xFFF2EFE7),
    inkSecondary = Color(0xFFA5A196),
    inkMuted = Color(0xFF737067),
    redline = Color(0xFFE65339),
    redlineTint = Color(0xFF331A15),
    amber = Color(0xFFE3A030),
    amberTint = Color(0xFF302412),
    sage = Color(0xFF3DA66C),
    sageTint = Color(0xFF142B1E),
    steelBlue = Color(0xFF5E97BF),
    clusterBg = Color(0xFF0A0B0A),
    clusterSurface = Color(0xFF161815),
    clusterText = Color(0xFFF4F1E8),
    clusterMuted = Color(0xFF7B7E74),
    clusterAccent = Color(0xFFF07443),
    plateBg = Color(0xFFEBE8DF),
    plateInk = Color(0xFF141413),
    isDark = true
)
