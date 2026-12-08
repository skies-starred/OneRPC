package foo.starred.onerpc.impl.activity.impl.mining.dwarven

import foo.starred.onerpc.api.location.LocationAPI
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import foo.starred.onerpc.impl.element.impl.mining.commission.CommissionRPCElement

@LoadableRPCActivity
object DwarvenMiningRPCActivity : AbstractRPCActivity("Dwarven Mining", -5) {
    private val text0 by config.input("Primary Text", "Mining in {island}...", "Enter primary text...").description("Placeholders: {island}, {area}")
    private val stat1 = stat("Secondary Stat", CommissionRPCElement, "Stat displayed on the secondary line")

    override fun active(): Boolean {
        return PresetSkyBlockIsland.DWARVEN_MINES.active || PresetSkyBlockIsland.CRYSTAL_HOLLOWS.active
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        val formatted = text0
            .replace("{island}", LocationAPI.island.value.string)
            .replace("{area}", LocationAPI.area.value.string)

        return CustomRPCElement.format(formatted)
    }

    override fun secondary(): String {
        return stat1.resolve()
    }
}
