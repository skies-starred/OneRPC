package foo.starred.onerpc.impl.element.impl.player.ui

import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableRPCElement(-20)
object UIRPCElement : AbstractRPCElement("UI", "Looking at {screen}", "Placeholder: {screen}") {
    override fun active(): Boolean {
        return MinecraftGui.screen != null
    }

    override fun format(template: String): String {
        return expand(template) { key ->
            if (key == "screen") MinecraftGui.screen?.title?.stripped() ?: "Something" else null
        }
    }
}
