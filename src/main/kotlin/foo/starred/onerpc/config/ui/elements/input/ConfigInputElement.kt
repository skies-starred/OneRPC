package foo.starred.onerpc.config.ui.elements.input

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.KeyEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.rectangle.solid.rectangle
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.base.interfaces.IPrimitiveTypable
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.impl.ConfigTextInputElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

open class ConfigInputElement : RoundedRectanglePrimitive(), IPrimitiveTypable {
    private var update: ((String) -> Unit)? = null
    private var _cursor = 0f
    private var _selection0 = 0f
    private var _selection1 = 0f

    var placeholder: String = ""
    var scroll: Int = 0
    var max: Int = Int.MAX_VALUE

    var value: String = ""
        set(value) {
            val clamped = if (value.length > max) value.substring(0, max) else value
            if (field == clamped) return

            field = clamped
            measure()
            update?.invoke(clamped)
        }

    var caret: Int = 0
        set(value) {
            val clamped = value.coerceIn(0, this.value.length)
            if (field == clamped) return

            field = clamped
            sync()
        }

    var anchor: Int = -1
        set(value) {
            if (field == value) return

            field = value
            sync()
        }

    var range: Pair<Int, Int> = 0 to 0
        private set

    var selected: Boolean = false
        private set

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-14f, 0f)
        size = FixedSizeConstraint(124f, 20f)
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))

        effect(OutlineEffect {
            width = 1f
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.12f))
            inset = true
        })

        on<FocusEvent.Gain> {
            animate(130.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.09f))

                effect<OutlineEffect> {
                    ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.30f))
                }
            }
        }

        on<FocusEvent.Lose> {
            anchor = -1
            animate(150.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))

                effect<OutlineEffect> {
                    ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.12f))
                }
            }
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

            root.focused = self
            cancel()

            val font = CascadeFonts.sans
            val target = x.toFloat() - (self.x + 6f) + scroll
            var best = 0
            var distance = Float.MAX_VALUE

            for (index in 0..value.length) {
                val delta = abs(font.width(value.substring(0, index), 9f) - target)
                if (delta >= distance) continue

                distance = delta
                best = index
            }

            anchor = if (KeyboardInputState.States.shift()) anchor.takeIf { it != -1 } ?: caret else -1
            caret = best
        }

        on<KeyEvent.Press> {
            val shift = KeyboardInputState.States.shift()
            val control = KeyboardInputState.States.control()

            when (key) {
                InputConstants.KEY_LEFT -> {
                    if (shift && anchor == -1) anchor = caret

                    if (!shift && selected) {
                        caret = range.first
                        anchor = -1
                        cancel()
                        return@on
                    }

                    if (!shift) anchor = -1
                    caret = max(0, caret - 1)
                    cancel()
                }

                InputConstants.KEY_RIGHT -> {
                    if (shift && anchor == -1) anchor = caret

                    if (!shift && selected) {
                        caret = range.second
                        anchor = -1
                        cancel()
                        return@on
                    }

                    if (!shift) anchor = -1
                    caret = min(value.length, caret + 1)
                    cancel()
                }

                InputConstants.KEY_HOME -> {
                    if (shift && anchor == -1) anchor = caret
                    if (!shift) anchor = -1
                    caret = 0
                    cancel()
                }

                InputConstants.KEY_END -> {
                    if (shift && anchor == -1) anchor = caret
                    if (!shift) anchor = -1
                    caret = value.length
                    cancel()
                }

                InputConstants.KEY_BACKSPACE -> {
                    if (erase()) {
                        cancel()
                        return@on
                    }

                    if (caret > 0) {
                        val next = caret - 1
                        value = value.substring(0, next) + value.substring(caret)
                        caret = next
                    }

                    cancel()
                }

                InputConstants.KEY_DELETE -> {
                    if (erase()) {
                        cancel()
                        return@on
                    }

                    if (caret < value.length) {
                        value = value.substring(0, caret) + value.substring(caret + 1)
                    }

                    cancel()
                }

                InputConstants.KEY_ESCAPE, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
                    root.focused = null
                    cancel()
                }

                InputConstants.KEY_A -> {
                    if (!control) return@on

                    anchor = 0
                    caret = value.length
                    cancel()
                }

                InputConstants.KEY_C -> {
                    if (!control) return@on
                    if (!selected) return@on

                    MinecraftClient.clipboard = value.substring(range.first, range.second)
                    cancel()
                }

                InputConstants.KEY_X -> {
                    if (!control) return@on
                    if (!selected) return@on

                    MinecraftClient.clipboard = value.substring(range.first, range.second)
                    erase()
                    cancel()
                }

                InputConstants.KEY_V -> {
                    if (!control) return@on

                    erase()
                    paste(MinecraftClient.clipboard)
                    cancel()
                }
            }
        }

        on<KeyEvent.Type> {
            if (char.code < 32) return@on
            if (char.code == 127) return@on

            erase()
            paste(char.toString())
            cancel()
        }
    }

    override fun draw(graphics: GuiGraphicsExtractor) {
        val unfocused = root.focused != this
        if (unfocused) scroll = 0

        super.draw(graphics)

        val font = CascadeFonts.sans
        val height1 = font.regular.height * 9f

        graphics.scissor(x + 4f, y, width - 8f, height) {
            val x1 = x + 6f - scroll
            val y1 = y + (height - height1) / 2f

            if (selected && !unfocused) {
                val left = min(_selection0, _selection1)
                val right = max(_selection0, _selection1)

                graphics.rectangle(x1 + left, y1, right - left, height1, ObsidianColorScheme.Edge.alpha(0.18f))
            }

            val empty = value.isEmpty() && unfocused
            val shown = if (empty) placeholder else value
            val tint = if (empty) ObsidianColorScheme.Smoke.argb else ObsidianColorScheme.White.argb
            font.extract(graphics, shown, x1, y1, tint, false, 9f)

            if (!unfocused && (System.currentTimeMillis() / 500) % 2 == 0L) {
                font.extract(graphics, "|", x1 + _cursor - 0.5f, y1 - 0.5f, ObsidianColorScheme.White.argb, false, 9f)
            }
        }
    }

    fun update(block: ((String) -> Unit)?) {
        update = block
    }

    private fun paste(text: String) {
        val room = (max - value.length).coerceAtLeast(0)
        if (room <= 0) return

        val insert = if (text.length > room) text.substring(0, room) else text
        val position = caret.coerceIn(0, value.length)

        value = value.substring(0, position) + insert + value.substring(position)
        caret = position + insert.length
    }

    private fun sync() {
        selected = anchor != -1 && anchor != caret
        range = if (anchor == -1) caret to caret else min(anchor, caret) to max(anchor, caret)
        measure()
    }

    private fun measure() {
        val font = CascadeFonts.sans
        val safe = min(caret, value.length)
        _cursor = font.width(value.substring(0, safe), 9f)

        val visible = (width - 12f).toInt()
        if (visible > 0) {
            while (_cursor - scroll > visible) scroll += 10
            while (_cursor - scroll < 0 && scroll > 0) scroll = max(0, scroll - 10)

            val total = font.width(value, 9f)
            val limit = max(0, (total - visible).toInt())
            if (scroll > limit) scroll = limit
        }

        if (!selected) return

        _selection0 = font.width(value.substring(0, min(range.first, value.length)), 9f)
        _selection1 = font.width(value.substring(0, min(range.second, value.length)), 9f)
    }

    private fun erase(): Boolean {
        if (!selected) return false

        val from = min(range.first, value.length)
        val to = min(range.second, value.length)

        value = value.substring(0, from) + value.substring(to)
        caret = from
        anchor = -1
        return true
    }

    companion object {
        fun of(parent: IPrimitiveElement<*>, config: ConfigTextInputElementData): ConfigInputElement {
            return ConfigInputElement().apply {
                max = config.max
                placeholder = config.placeholder
                value = ConfigManager.get(config.key) as? String ?: config.default
                caret = value.length

                attach(parent)
                update { next ->
                    ConfigManager.update(config.key, next)
                }
            }
        }
    }
}
