package com.codmcrosshair.app.model

import androidx.compose.runtime.Immutable

/**
 * Every reticle this app can draw. The same renderer is used for the in-app preview
 * and for the real on-screen overlay, so what you see in the Studio is what you get in-game.
 */
enum class CrosshairShape(val label: String, val hint: String) {
    CLASSIC("Classic", "Four-arm cross"),
    DOT("Dot", "Single precision dot"),
    CROSS_DOT("Cross + Dot", "Cross with a center dot"),
    HALO("Halo", "Ring around a center dot"),
    T_SHAPE("T-Shape", "Open-top T — left, right and bottom arms"),
    X_SHAPE("X-Shape", "Diagonal X arms"),
    CHEVRON("Chevron", "Upward chevron above a center dot"),
    RANGE("Range", "Long cross with ranging ticks"),
    RING_CROSS("Ring Cross", "Cross arms through a ring around the center"),
    BRACKETS("Brackets", "Four corner brackets framing a center dot"),
    DIAMOND("Diamond", "Diamond outline around a center dot"),
    TRIANGLE("Triangle", "Upward triangle around a center dot"),
    SPLIT_CROSS("Split Cross", "Broken cross arms with a center dot"),
    QUAD_DOT("Quad Dot", "Four outer dots around a center dot"),
    CUSTOM("Custom", "Draw your own reticle in the 9×9 grid below")
}

/** Custom reticles are a 9×9 grid of on/off cells stored as '#' and '.' characters. */
const val CUSTOM_GRID_SIZE = 9
const val CUSTOM_GRID_CELLS = CUSTOM_GRID_SIZE * CUSTOM_GRID_SIZE
const val DEFAULT_CUSTOM_PATTERN =
    "........." +
        "....#...." +
        "....#...." +
        "........." +
        "##..#..##" +
        "........." +
        "....#...." +
        "....#...." +
        "........."

/** Returns a safe 81-character pattern, falling back to the example grid if stored data is stale. */
fun normalizeCustomPattern(pattern: String?): String {
    if (pattern != null && pattern.length == CUSTOM_GRID_CELLS && pattern.all { it == '#' || it == '.' }) {
        return pattern
    }
    return DEFAULT_CUSTOM_PATTERN
}

/** Flips one cell in the 9×9 custom reticle grid. */
fun toggleCustomCell(pattern: String, index: Int): String {
    val chars = normalizeCustomPattern(pattern).toCharArray()
    if (index in chars.indices) {
        chars[index] = if (chars[index] == '#') '.' else '#'
    }
    return chars.concatToString()
}

/**
 * A complete crosshair definition.
 *
 * Sizes are stored in dp so a preset looks identical on every screen density.
 * [color] is an ARGB int. [offsetX] / [offsetY] shift the overlay from the exact
 * screen center (positive X = right, positive Y = down).
 */
@Immutable
data class CrosshairConfig(
    val shape: CrosshairShape = CrosshairShape.CLASSIC,
    val color: Int = 0xFFFFFFFF.toInt(),
    val size: Float = 21f,
    val thickness: Float = 2.2f,
    val gap: Float = 6f,
    val dotSize: Float = 2.4f,
    val outline: Boolean = true,
    val opacity: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val customPattern: String = DEFAULT_CUSTOM_PATTERN
)

data class ColorOption(val name: String, val argb: Int)

object Palette {
    val colors: List<ColorOption> = listOf(
        ColorOption("White", 0xFFFFFFFF.toInt()),
        ColorOption("Ice Cyan", 0xFF35E0FF.toInt()),
        ColorOption("Mint", 0xFF4DFF9A.toInt()),
        ColorOption("Toxic Lime", 0xFFB6FF3B.toInt()),
        ColorOption("Solar Gold", 0xFFFFD23F.toInt()),
        ColorOption("Hot Orange", 0xFFFF8A3D.toInt()),
        ColorOption("Red Dot", 0xFFFF3B30.toInt()),
        ColorOption("Hot Pink", 0xFFFF3D8B.toInt()),
        ColorOption("Violet", 0xFFB388FF.toInt()),
        ColorOption("Steel", 0xFFD7E3F4.toInt())
    )

    fun nameOf(argb: Int): String = colors.firstOrNull { it.argb == argb }?.name ?: "Custom"
}
