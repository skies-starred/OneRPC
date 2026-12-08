package foo.starred.onerpc.config.ui.elements.toggle

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.CirclePrimitive.Companion.circle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.impl.ConfigSwitchElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import kotlin.time.Duration.Companion.milliseconds

class ConfigSwitchElement : RoundedRectanglePrimitive() {
    private var update: (Boolean) -> Unit = {}
    private var active: Boolean = false

    private val knob = circle {
        radius = CascadeGeometricRadius(5f)
        color = CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(2f, 0f)
        interact = false
    }

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-14f, 0f)
        size = FixedSizeConstraint(28f, 14f)
        radius = CascadeGeometricRadius(7f)
        color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.14f))

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            cancel()

            set(!active)
            update(active)
        }

        on<MouseEvent.Move.Enter> {
            if (active) return@on

            animate(130.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.22f))
            }
        }

        on<MouseEvent.Move.Exit> {
            if (active) return@on

            animate(140.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.14f))
            }
        }

        adopt(knob)
    }

    fun set(state: Boolean, animated: Boolean = true) {
        if (active == state) return
        active = state

        val track = CascadeGeometricColor(if (active) ObsidianColorScheme.Silver.argb else ObsidianColorScheme.Edge.alpha(0.14f))
        val tint = CascadeGeometricColor(if (active) ObsidianColorScheme.Void.argb else ObsidianColorScheme.Mist.argb)
        val target = CascadeGeometricOffset(if (active) 16f else 2f, 0f)

        if (animated) {
            animate(160.milliseconds, EaseOutEasingInterpolator) {
                ::color to track
                knob::offset to target
                knob::color to tint
            }

            return
        }

        color = track
        knob.offset = target
        knob.color = tint
    }

    fun update(block: (Boolean) -> Unit) {
        update = block
    }

    companion object {
        fun of(parent: IPrimitiveElement<*>, config: ConfigSwitchElementData): ConfigSwitchElement {
            return ConfigSwitchElement().apply {
                attach(parent)
                set(ConfigManager.get(config.key) as? Boolean ?: config.default, false)

                update {
                    ConfigManager.update(config.key, it)
                }
            }
        }
    }
}
