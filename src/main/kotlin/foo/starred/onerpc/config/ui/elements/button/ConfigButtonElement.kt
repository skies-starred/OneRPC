package foo.starred.onerpc.config.ui.elements.button

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.config.data.impl.ConfigButtonElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import kotlin.time.Duration.Companion.milliseconds

class ConfigButtonElement(title: String = "Run") : RoundedRectanglePrimitive() {
    private var action: () -> Unit = {}

    private val label = text {
        wrapper = CascadeTextWrapper
        text = title.parse()
        textSize = 9f
        color = CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
        position = CenterPositionConstraint()
    }

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-14f, 0f)
        size = FixedSizeConstraint(72f, 20f)
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.08f))

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

            cancel()
            action()

            animate(::color, CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.24f)), 110.milliseconds) {
                animate(140.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(if (hovered) 0.14f else 0.08f))
                }
            }
        }

        on<MouseEvent.Move.Enter> {
            animate(130.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.14f))
                label::color to CascadeGeometricColor(ObsidianColorScheme.White.argb)
            }
        }

        on<MouseEvent.Move.Exit> {
            animate(140.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.08f))
                label::color to CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
            }
        }

        adopt(label)
    }

    fun action(block: () -> Unit) {
        action = block
    }

    companion object {
        fun of(parent: IPrimitiveElement<*>, config: ConfigButtonElementData): ConfigButtonElement {
            return ConfigButtonElement(config.name).apply {
                action(config.function)
                attach(parent)
            }
        }
    }
}
