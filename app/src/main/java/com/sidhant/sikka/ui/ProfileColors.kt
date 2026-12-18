package com.sidhant.sikka.ui

import androidx.compose.ui.graphics.Color

object ProfileColors {
    val list = listOf(
        Color(0xFFFFE0B2),
        Color(0xFFBBDEFB),
        Color(0xFFC8E6C9),
        Color(0xFFF8BBD0),
        Color(0xFFE1BEE7),
        Color(0xFFFFF9C4),
        Color(0xFFB2DFDB),
        Color(0xFFD7CCC8)
    )

    fun color(index: Int): Color = list[index.mod(list.size)]
}
