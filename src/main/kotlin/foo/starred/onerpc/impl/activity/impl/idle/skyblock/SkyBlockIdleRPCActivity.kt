package foo.starred.onerpc.impl.activity.impl.idle.skyblock

import foo.starred.onerpc.api.location.LocationAPI
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.currency.purse.PurseRPCElement
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement

@LoadableRPCActivity(Int.MAX_VALUE - 1)
object SkyBlockIdleRPCActivity : AbstractRPCActivity("SkyBlock Idle", Int.MAX_VALUE - 1) {
    private val stat0 = stat("Primary Stat", CustomRPCElement, "Stat displayed on the primary line", "Playing SkyBlock")
    private val stat1 = stat("Secondary Stat", PurseRPCElement, "Stat displayed on the secondary line")

    override fun active(): Boolean {
        return LocationAPI.skyblock.value
    }

    override fun primary(): String {
        return stat0.resolve()
    }

    override fun secondary(): String {
        return stat1.resolve()
    }
}
