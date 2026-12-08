package foo.starred.onerpc.impl.activity.impl.rift

import foo.starred.kontext.api.format.impl.time.TimeFormatter
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.currency.purse.PurseRPCElement
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import tech.thatgravyboat.skyblockapi.api.area.rift.RiftAPI

@LoadableRPCActivity
object RiftRPCActivity : AbstractRPCActivity("Rift Stats", -1) {
    private val text0 by config.input("Primary Text", "Rift Time: {time}", "Enter primary text...").description("Placeholder: {time}")
    private val stat1 = stat("Secondary Stat", PurseRPCElement, "Stat displayed on the secondary line")

    override fun active(): Boolean {
        return PresetSkyBlockIsland.THE_RIFT.active
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        val formatted = text0.replace("{time}", RiftAPI.time?.let { TimeFormatter.duration(it.inWholeSeconds) } ?: "Unknown")
        return CustomRPCElement.format(formatted)
    }

    override fun secondary(): String {
        return stat1.resolve()
    }
}
