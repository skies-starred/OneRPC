package foo.starred.onerpc.impl.element.impl.area

import foo.starred.onerpc.api.location.LocationAPI
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableRPCElement(5)
object AreaRPCElement : AbstractRPCElement("Area", "{area} [{island}]", "Placeholders: {area}, {island}") {
    override fun format(template: String): String {
        return expand(template) { key ->
            when (key) {
                "area" -> LocationAPI.area.value.string
                "island" -> LocationAPI.island.value.string
                else -> null
            }
        }
    }
}
