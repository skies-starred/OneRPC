package foo.starred.onerpc.impl.element.impl.currency.purse

import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import tech.thatgravyboat.skyblockapi.api.profile.currency.CurrencyAPI

@LoadableRPCElement(0)
object PurseRPCElement : AbstractRPCElement("Purse", "{label}: {amount}", "Placeholders: {label}, {amount}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            when (key) {
                "label" -> if (PresetSkyBlockIsland.THE_RIFT.active) "Motes" else "Coins"
                "amount" -> NumberFormatter.format(if (PresetSkyBlockIsland.THE_RIFT.active) CurrencyAPI.motes else CurrencyAPI.purse, false)
                else -> null
            }
        }
    }
}
