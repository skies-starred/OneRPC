package foo.starred.onerpc.config.ui.elements.group

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.TrianglePrimitive.Companion.triangle
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.impl.ConfigGroupElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import org.joml.Vector2f

object ConfigGroupElement {
    fun of(parent: IPrimitiveElement<*>, config: ConfigGroupElementData, function: (Boolean) -> Unit) {
        var expanded = ConfigManager.get(config.key) as? Boolean ?: !config.collapsed

        val indicator = triangle {
            color = CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-14f, 0f)
            interact = false
        }

        fun sync(shown: Boolean) {
            if (shown) {
                indicator.p0 = Vector2f(0f, 0f)
                indicator.p1 = Vector2f(6f, 0f)
                indicator.p2 = Vector2f(3f, 4f)
                return
            }

            indicator.p0 = Vector2f(1f, 0f)
            indicator.p1 = Vector2f(5f, 3f)
            indicator.p2 = Vector2f(1f, 6f)
        }

        sync(expanded)
        indicator.attach(parent)

        rectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(parent.width.takeIf { it > 0f } ?: 355f, parent.height.takeIf { it > 0f } ?: 28f)
            color = CascadeGeometricColor.TRANSPARENT

            on<MouseEvent.Press> {
                cancel()
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                expanded = !expanded
                ConfigManager.update(config.key, expanded)
                sync(expanded)
                function(expanded)
            }

            attach(parent)
        }
    }
}
