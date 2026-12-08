package foo.starred.onerpc.impl.activity.impl.idle.generic

import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement

@LoadableRPCActivity(Int.MAX_VALUE)
object GenericIdleRPCActivity : AbstractRPCActivity("Generic Idle", Int.MAX_VALUE) {
    private val stat0 = stat("Primary Stat", CustomRPCElement, "Stat displayed on the primary line", "Idling...")
    private val stat1 = stat("Secondary Stat", CustomRPCElement, "Stat displayed on the secondary line", "Waiting for something to happen")

    override fun active(): Boolean {
        return true
    }

    override fun primary(): String {
        return stat0.resolve()
    }

    override fun secondary(): String {
        return stat1.resolve()
    }
}
