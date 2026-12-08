package foo.starred.onerpc.impl.element.impl.custom

import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.annotation.loader.OneRPCElementLoader
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableRPCElement(Int.MAX_VALUE)
object CustomRPCElement : AbstractRPCElement("Custom", "", "") {
    override fun format(template: String): String {
        return expand(template) { key ->
            val element = OneRPCElementLoader.find(key) ?: return@expand null
            if (element === this) return@expand null
            if (element.active()) element.value() else ""
        }
    }
}
