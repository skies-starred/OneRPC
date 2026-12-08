package foo.starred.onerpc.impl.element.impl.mining.powder

import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.onerpc.api.location.LocationAPI
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import tech.thatgravyboat.skyblockapi.api.area.mining.GlaciteAPI
import tech.thatgravyboat.skyblockapi.api.profile.hotm.PowderAPI

@LoadableRPCElement
object PowderRPCElement : AbstractRPCElement("Powder", "{type}: {amount}", "Placeholders: {type}, {amount}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            val island = LocationAPI.island.value
            val (type, amount) = when (island) {
                PresetSkyBlockIsland.CRYSTAL_HOLLOWS -> "Gemstone Powder" to PowderAPI.gemstone
                PresetSkyBlockIsland.DWARVEN_MINES if GlaciteAPI.inGlaciteTunnels() -> "Glacite Powder" to PowderAPI.glacite
                PresetSkyBlockIsland.DWARVEN_MINES -> "Mithril Powder" to PowderAPI.mithril
                else -> null to null
            }

            when (key) {
                "type" -> type
                "amount" -> NumberFormatter.format(amount ?: 0, false)
                else -> null
            }
        }
    }
}
