package foo.starred.onerpc.config.ui.elements.information

import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.config.data.impl.ConfigInformationElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme

object ConfigInformationElement {
    fun of(parent: IPrimitiveElement<*>, config: ConfigInformationElementData) {
        parent.adopt(text {
            wrapper = CascadeTextWrapper
            text = config.text.parse()
            textSize = 9f
            color = CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(14f, 0f)
        })
    }
}
