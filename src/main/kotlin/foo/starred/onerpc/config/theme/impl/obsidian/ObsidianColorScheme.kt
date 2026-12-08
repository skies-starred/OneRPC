@file:Suppress("Unused")

package foo.starred.onerpc.config.theme.impl.obsidian

import foo.starred.kontext.api.format.impl.color.ColorFormatter.rgba
import foo.starred.onerpc.config.theme.base.IThemeColorScheme

enum class ObsidianColorScheme(override val rgba: Int) : IThemeColorScheme {
    Abyss(rgba(6, 6, 8)),
    Void(rgba(9, 9, 11)),
    Onyx(rgba(16, 16, 20)),
    Carbon(rgba(24, 24, 29)),
    Ash(rgba(39, 39, 46)),
    Slate(rgba(82, 82, 91)),
    Smoke(rgba(113, 113, 122)),
    Mist(rgba(161, 161, 170)),
    Silver(rgba(228, 228, 231)),
    White(rgba(244, 244, 245)),
    Edge(rgba(255, 255, 255)),
    Mint(rgba(134, 239, 172)),
    Coral(rgba(252, 165, 165));

    override val argb: Int =
        (rgba ushr 8) or (rgba shl 24)
}
