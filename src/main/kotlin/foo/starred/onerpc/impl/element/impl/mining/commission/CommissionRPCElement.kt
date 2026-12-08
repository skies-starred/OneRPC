package foo.starred.onerpc.impl.element.impl.mining.commission

import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import tech.thatgravyboat.skyblockapi.api.area.mining.CommissionsAPI

@LoadableRPCElement
object CommissionRPCElement : AbstractRPCElement("Commission", "Commissions: {current}/{max}", "Placeholder: {current}, {max}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            when (key) {
                "current" -> CommissionsAPI.commissions.count { it.progress != 1f }.toString()
                "max" -> CommissionsAPI.commissions.size.toString()
                else -> null
            }
        }
    }
}
