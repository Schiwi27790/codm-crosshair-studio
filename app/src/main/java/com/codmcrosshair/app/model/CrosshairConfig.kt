package com.codmcrosshair.app.model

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
    RANGE("Range", "Long cross with ranging ticks")
}

/**
 * A complete crosshair definition.
 *
 * Sizes are stored in dp so a preset looks identical on every screen density.
 * [color] is an ARGB int. [offsetX] / [offsetY] shift the overlay from the exact
 * screen center (positive X = right, positive Y = down).
 */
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
    val offsetY: Float = 0f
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
