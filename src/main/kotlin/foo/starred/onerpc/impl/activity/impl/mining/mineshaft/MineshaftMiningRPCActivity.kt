package foo.starred.onerpc.impl.activity.impl.mining.mineshaft

import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import foo.starred.onerpc.impl.element.impl.mining.powder.PowderRPCElement
import tech.thatgravyboat.skyblockapi.api.area.mining.mineshaft.MineshaftAPI

@LoadableRPCActivity
object MineshaftMiningRPCActivity : AbstractRPCActivity("Mineshaft Mining", -5) {
    private val text0 by config.input("Primary Text", "Corpses Found: {corpses}/4", "Enter primary text...").description("Placeholder: {corpses}")
    private val stat1 = stat("Secondary Stat", PowderRPCElement, "Stat displayed on the secondary line")

    override fun active(): Boolean {
        return PresetSkyBlockIsland.MINESHAFT.active
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        return CustomRPCElement.format(text0.replace("{corpses}", MineshaftAPI.corpses.count { !it.looted }.toString()))
    }

    override fun secondary(): String {
        return stat1.resolve()
    }
}
