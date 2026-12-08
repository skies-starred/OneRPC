package foo.starred.onerpc.impl.element.impl.player.held

import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableRPCElement(-10)
object HeldItemRPCElement : AbstractRPCElement("Held Item", "Holding {item}", "Placeholder: {item}") {
    override fun active(): Boolean {
        val item = client.player?.mainHandItem ?: return false
        return !item.isEmpty
    }

    override fun format(template: String): String {
        return expand(template) { key ->
            if (key == "item") client.player?.mainHandItem?.hoverName?.stripped() ?: "Nothing" else null
        }
    }
}
