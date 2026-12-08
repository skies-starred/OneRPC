package foo.starred.onerpc.config.ui.elements.slider

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.CirclePrimitive.Companion.circle
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.impl.ConfigSliderElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

open class ConfigSliderElement : ContainerPrimitive() {
    private var update: (Double) -> Unit = {}

    var min: Double = 0.0
    var max: Double = 100.0

    var double: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            refresh()
        }

    var unit: String = ""
        set(value) {
            if (field == value) return
            field = value
            refresh()
        }

    var value: Double = 0.0
        set(value) {
            val clamped = min(max(value, min), max)
            if (field == clamped) return

            field = clamped
            refresh()
            update(clamped)
        }

    private val readout = text {
        wrapper = CascadeTextWrapper
        textSize = 8.5f
        color = CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
    }

    private val fill = rectangle {
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        size = FixedSizeConstraint(0f, 2f)
        color = CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
        interact = false
    }

    private val thumb = circle {
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(ObsidianColorScheme.White.argb)
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(0f, 0f)
        interact = false
    }

    private val track = object : RectanglePrimitive() {
        override fun draw(graphics: GuiGraphicsExtractor) {
            if (root.focused == self) apply(mouseX.toDouble())
            super.draw(graphics)
        }
    }.apply {
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        size = FixedSizeConstraint(92f, 16f)
        color = CascadeGeometricColor.TRANSPARENT
        unfocus = false

        adopt(rectangle {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            size = FixedSizeConstraint(92f, 2f)
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.16f))
            interact = false
        })

        adopt(fill)
        adopt(thumb)

        on<FocusEvent.Gain> {
            readout.animate(120.milliseconds, EaseOutEasingInterpolator) {
                readout::color to CascadeGeometricColor(ObsidianColorScheme.White.argb)
            }
        }

        on<FocusEvent.Lose> {
            readout.animate(140.milliseconds, EaseOutEasingInterpolator) {
                readout::color to CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
            }
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            root.focused = self
            apply(x)
            cancel()
        }

        on<MouseEvent.Release> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            if (root.focused != self) return@on
            root.focused = null
            cancel()
        }

        on<MouseEvent.Move.Any> {
            if (root.focused != self) return@on
            apply(x)
            cancel()
        }
    }

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-14f, 0f)
        size = FixedSizeConstraint(124f, 18f)
        interact = false

        adopt(track)
        adopt(readout)
        refresh()
    }

    fun update(block: (Double) -> Unit) {
        update = block
    }

    private fun apply(x0: Double) {
        val next = min + ((x0 - track.x) / 92f).coerceIn(0.0, 1.0) * (max - min)
        value = if (double) (next * 100.0).roundToInt() / 100.0 else next.roundToInt().toDouble()
    }

    private fun refresh() {
        val ratio = if (max > min) ((value - min) / (max - min)).toFloat().coerceIn(0f, 1f) else 0f
        val width0 = (92f * ratio).coerceAtLeast(if (ratio > 0f) 2f else 0f)

        fill.size = FixedSizeConstraint(width0, 2f)
        thumb.offset = CascadeGeometricOffset(84f * ratio, 0f)

        val display = if (double) String.format("%.2f", value) else value.roundToInt().toString()
        val suffix = unit.ifEmpty { "" }

        readout.text = "$display$suffix".parse()
        root.dirty()
    }

    companion object {
        fun of(parent: IPrimitiveElement<*>, config: ConfigSliderElementData): ConfigSliderElement {
            return ConfigSliderElement().apply {
                min = config.min
                max = config.max
                double = config.double
                unit = config.unit
                value = (ConfigManager.get(config.key) as? Number)?.toDouble() ?: config.default

                attach(parent)
                update {
                    ConfigManager.update(config.key, it)
                }
            }
        }
    }
}
