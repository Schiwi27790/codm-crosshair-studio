package com.codmcrosshair.app.model

import androidx.compose.runtime.Immutable

@Immutable
data class CrosshairPreset(
    val id: String,
    val name: String,
    val category: String,
    val tagline: String,
    val config: CrosshairConfig
)

/**
 * Hand-tuned reticles grouped by how they play in CODM. Categories are used as
 * gallery filters: MP (multiplayer), BR (battle royale), Sniper and Style.
 */
object Presets {
    const val CATEGORY_ALL = "All"
    const val CATEGORY_MP = "MP"
    const val CATEGORY_BR = "BR"
    const val CATEGORY_SNIPER = "Sniper"
    const val CATEGORY_STYLE = "Style"

    val categories = listOf(CATEGORY_ALL, CATEGORY_MP, CATEGORY_BR, CATEGORY_SNIPER, CATEGORY_STYLE)

    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val CYAN = 0xFF35E0FF.toInt()
    private const val MINT = 0xFF4DFF9A.toInt()
    private const val LIME = 0xFFB6FF3B.toInt()
    private const val GOLD = 0xFFFFD23F.toInt()
    private const val ORANGE = 0xFFFF8A3D.toInt()
    private const val RED = 0xFFFF3B30.toInt()
    private const val PINK = 0xFFFF3D8B.toInt()
    private const val VIOLET = 0xFFB388FF.toInt()
    private const val STEEL = 0xFFD7E3F4.toInt()

    val all: List<CrosshairPreset> = listOf(
        CrosshairPreset(
            id = "garena-classic",
            name = "Garena Classic",
            category = CATEGORY_MP,
            tagline = "Balanced white cross that reads on any map",
            config = CrosshairConfig(
                shape = CrosshairShape.CLASSIC,
                color = WHITE,
                size = 21f,
                thickness = 2.2f,
                gap = 6f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "pro-cross",
            name = "Pro Cross",
            category = CATEGORY_MP,
            tagline = "Crisp cross + micro dot for ranked gunfights",
            config = CrosshairConfig(
                shape = CrosshairShape.CROSS_DOT,
                color = WHITE,
                size = 24f,
                thickness = 2.0f,
                gap = 7f,
                dotSize = 2.2f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "ghost-dot",
            name = "Ghost Dot",
            category = CATEGORY_BR,
            tagline = "Tiny center dot that never hides your target",
            config = CrosshairConfig(
                shape = CrosshairShape.DOT,
                color = WHITE,
                size = 12f,
                thickness = 2.2f,
                gap = 4f,
                dotSize = 3.2f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "neon-pulse",
            name = "Neon Pulse",
            category = CATEGORY_STYLE,
            tagline = "Electric cyan glow for late-night lobbies",
            config = CrosshairConfig(
                shape = CrosshairShape.CROSS_DOT,
                color = CYAN,
                size = 20f,
                thickness = 2.4f,
                gap = 5f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "pink-rush",
            name = "Pink Rush",
            category = CATEGORY_MP,
            tagline = "Thick, loud cross built for SMG rushers",
            config = CrosshairConfig(
                shape = CrosshairShape.CLASSIC,
                color = PINK,
                size = 18f,
                thickness = 2.8f,
                gap = 4f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "lime-reflex",
            name = "Lime Reflex",
            category = CATEGORY_BR,
            tagline = "High-visibility dot for long BR rotations",
            config = CrosshairConfig(
                shape = CrosshairShape.DOT,
                color = LIME,
                size = 12f,
                thickness = 2.2f,
                gap = 4f,
                dotSize = 3.8f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "sniper-hairline",
            name = "Sniper Hairline",
            category = CATEGORY_SNIPER,
            tagline = "Fine long cross with ticks for quick ranging",
            config = CrosshairConfig(
                shape = CrosshairShape.RANGE,
                color = WHITE,
                size = 34f,
                thickness = 1.4f,
                gap = 9f,
                dotSize = 1.4f,
                outline = true,
                opacity = 0.95f
            )
        ),
        CrosshairPreset(
            id = "longshot-t",
            name = "Longshot T",
            category = CATEGORY_SNIPER,
            tagline = "Open-top T keeps the area above your aim clear",
            config = CrosshairConfig(
                shape = CrosshairShape.T_SHAPE,
                color = MINT,
                size = 22f,
                thickness = 2.2f,
                gap = 5f,
                dotSize = 2.0f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "halo-lock",
            name = "Halo Lock",
            category = CATEGORY_MP,
            tagline = "Ring + dot for tracking strafing enemies",
            config = CrosshairConfig(
                shape = CrosshairShape.HALO,
                color = GOLD,
                size = 13f,
                thickness = 2.2f,
                gap = 4f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "x-marks",
            name = "X Marks",
            category = CATEGORY_STYLE,
            tagline = "Diagonal X for aggressive flick shots",
            config = CrosshairConfig(
                shape = CrosshairShape.X_SHAPE,
                color = WHITE,
                size = 18f,
                thickness = 2.2f,
                gap = 5f,
                dotSize = 2.0f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "chevron-ace",
            name = "Chevron Ace",
            category = CATEGORY_STYLE,
            tagline = "Orange chevron with dot — clean and fast to read",
            config = CrosshairConfig(
                shape = CrosshairShape.CHEVRON,
                color = ORANGE,
                size = 20f,
                thickness = 2.6f,
                gap = 6f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "violet-range",
            name = "Violet Range",
            category = CATEGORY_SNIPER,
            tagline = "Thin violet cross for scope-free long shots",
            config = CrosshairConfig(
                shape = CrosshairShape.CLASSIC,
                color = VIOLET,
                size = 26f,
                thickness = 1.8f,
                gap = 8f,
                dotSize = 2.2f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "quick-red-dot",
            name = "Quick Red Dot",
            category = CATEGORY_BR,
            tagline = "Classic red dot that pops on dark corners",
            config = CrosshairConfig(
                shape = CrosshairShape.DOT,
                color = RED,
                size = 12f,
                thickness = 2.2f,
                gap = 4f,
                dotSize = 3.0f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "stealth-mono",
            name = "Stealth Mono",
            category = CATEGORY_STYLE,
            tagline = "Minimal slim steel-white cross without the bulk",
            config = CrosshairConfig(
                shape = CrosshairShape.CLASSIC,
                color = STEEL,
                size = 16f,
                thickness = 2.0f,
                gap = 4f,
                dotSize = 2.2f,
                outline = true,
                opacity = 0.9f
            )
        ),
        CrosshairPreset(
            id = "bracket-lock",
            name = "Bracket Lock",
            category = CATEGORY_MP,
            tagline = "Corner brackets frame the target without blocking it",
            config = CrosshairConfig(
                shape = CrosshairShape.BRACKETS,
                color = CYAN,
                size = 19f,
                thickness = 2.2f,
                gap = 6f,
                dotSize = 2.0f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "ring-reflex",
            name = "Ring Reflex",
            category = CATEGORY_STYLE,
            tagline = "Cross through a hot-orange ring for bold tracking",
            config = CrosshairConfig(
                shape = CrosshairShape.RING_CROSS,
                color = ORANGE,
                size = 17f,
                thickness = 2.2f,
                gap = 5f,
                dotSize = 2.2f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "diamond-focus",
            name = "Diamond Focus",
            category = CATEGORY_SNIPER,
            tagline = "Clean diamond around a fine dot for precise flicks",
            config = CrosshairConfig(
                shape = CrosshairShape.DIAMOND,
                color = WHITE,
                size = 17f,
                thickness = 1.8f,
                gap = 7f,
                dotSize = 2.0f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "triangle-tactical",
            name = "Triangle Tactical",
            category = CATEGORY_MP,
            tagline = "Triangle + dot gives your eye an instant apex",
            config = CrosshairConfig(
                shape = CrosshairShape.TRIANGLE,
                color = MINT,
                size = 17f,
                thickness = 2.2f,
                gap = 6f,
                dotSize = 2.2f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "split-zero",
            name = "Split Zero",
            category = CATEGORY_BR,
            tagline = "Broken arms keep the target clear while marking your zero",
            config = CrosshairConfig(
                shape = CrosshairShape.SPLIT_CROSS,
                color = LIME,
                size = 21f,
                thickness = 2.2f,
                gap = 5f,
                dotSize = 2.4f,
                outline = true
            )
        ),
        CrosshairPreset(
            id = "quad-spark",
            name = "Quad Spark",
            category = CATEGORY_STYLE,
            tagline = "Four gold sparks around a center dot — a unique sight picture",
            config = CrosshairConfig(
                shape = CrosshairShape.QUAD_DOT,
                color = GOLD,
                size = 17f,
                thickness = 2.2f,
                gap = 5f,
                dotSize = 2.8f,
                outline = true
            )
        )
    )

    val default: CrosshairPreset = all.first()

    fun byId(id: String?): CrosshairPreset? = all.firstOrNull { it.id == id }

    fun recommended(): List<CrosshairPreset> = listOf(
        "garena-classic",
        "ghost-dot",
        "neon-pulse",
        "sniper-hairline"
    ).mapNotNull { byId(it) }
}
