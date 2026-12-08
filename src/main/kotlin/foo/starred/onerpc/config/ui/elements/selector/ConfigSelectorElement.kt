package foo.starred.onerpc.config.ui.elements.selector

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.KeyEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.rectangle.rounded.roundedRectangle
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ImagePrimitive.Companion.image
import foo.starred.cascade.primitives.impl.RectanglePrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.api.storage.ResourceAPI
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.impl.ConfigSelectorElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.time.Duration.Companion.milliseconds

class ConfigSelectorElement(
    private val config: ConfigSelectorElementData
) : RoundedRectanglePrimitive() {
    private val selected: MutableList<String> = initial()
    private val items = mutableListOf<RowEntryData>()

    private var open: Boolean = false
    private var flipped: Boolean = false
    private var anchor: Float = 0f

    private var menu: RoundedRectanglePrimitive? = null
    private var closing: RoundedRectanglePrimitive? = null

    private val label = text {
        wrapper = CascadeTextWrapper
        textSize = 8.5f
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(8f, 0f)
    }

    private val chevron = image {
        location = ResourceAPI.identify("textures/gui/config/chevron.png")
        rotation = 180f
        color = tint(false)
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-7f, 0f)
        size = FixedSizeConstraint(6.5f, 6.5f)
        interact = false
    }

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-14f, 0f)
        size = FixedSizeConstraint(124f, 20f)
        radius = CascadeGeometricRadius(4f)
        color = edge(0.06f)

        effect(OutlineEffect {
            width = 1f
            color = edge(0.12f)
            inset = true
        })

        adopt(label)
        adopt(chevron)
        summary()

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            if (config.options.isEmpty()) return@on
            cancel()

            when {
                open -> close()
                else -> expand()
            }
        }

        on<MouseEvent.Move.Enter> {
            if (open) return@on

            animate(130.milliseconds, EaseOutEasingInterpolator) {
                ::color to edge(0.11f)
                chevron::color to tint(true)
            }
        }

        on<MouseEvent.Move.Exit> {
            if (open) return@on

            animate(140.milliseconds, EaseOutEasingInterpolator) {
                ::color to edge(0.06f)
                chevron::color to tint(false)
            }
        }

        bind(this)
    }

    private fun initial(): MutableList<String> {
        val valid = config.options.map { it.id }.toSet()
        val raw = ConfigManager.get(config.key)

        if (config.multi) {
            val saved = (raw as? List<*>)?.filterIsInstance<String>()?.filter { it in valid }
            return (saved ?: config.default.filter { it in valid }).toMutableList()
        }

        val saved = (raw as? String)?.takeIf { it in valid }
        val fallback = config.default.firstOrNull { it in valid }
        return listOfNotNull(saved ?: fallback).toMutableList()
    }

    private fun expand() {
        if (config.options.isEmpty()) return

        val base = root

        closing?.detach()
        closing = null
        close(false)

        val span = width
        val step = 19f
        val extent = config.options.size.coerceIn(1, 6) * step
        val total = extent + 8f
        val below = y + height + 3f

        flipped = below + total > base.height - 8f

        val target = if (flipped) (y - total - 3f).coerceAtLeast(8f) else below
        val begin = if (flipped) y - 3f else target

        anchor = y
        open = true

        animate(150.milliseconds, EaseOutEasingInterpolator) {
            ::color to edge(0.11f)
            chevron::rotation to 0f
            chevron::color to tint(true)
        }

        val bounds = FixedSizeConstraint(span, 0f)
        val placement = FixedPositionConstraint(x, begin)

        val created = object : RoundedRectanglePrimitive() {
            override fun draw(graphics: GuiGraphicsExtractor) {
                super.draw(graphics)
                graphics.roundedRectangle(x, y, width, height, edge(0.08f), radius, false)
            }

            override fun render(graphics: GuiGraphicsExtractor) {
                if (!visible) return

                fun stale(): Boolean {
                    if (this@ConfigSelectorElement.parent == null) return true
                    if (!this@ConfigSelectorElement.visible) return true
                    if (this@ConfigSelectorElement.y != anchor) return true

                    return !belongs(root.focused)
                }

                if (menu === this && stale()) close()
                if (height <= 0f) return

                graphics.guiRenderState.nextStratum()
                graphics.scissor(x, y, width, height) {
                    super.render(graphics)
                }
            }
        }.apply {
            position = placement
            size = bounds
            radius = CascadeGeometricRadius(4f)
            color = CascadeGeometricColor(ObsidianColorScheme.Void.alpha(0.76f))

            effect(OutlineEffect {
                width = 1f
                color = edge(0.14f)
                inset = true
            })
        }

        val scroll = scrollable {
            position = FixedPositionConstraint(0f, 4f)
            size = FixedSizeConstraint(span, extent)
            attach(created)
        }

        items.clear()

        config.options.forEachIndexed { index, option ->
            val picked = option.id in selected

            val indicator = rectangle {
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(6f, 0f)
                size = FixedSizeConstraint(2f, 9f)
                color = indicator(picked)
                interact = false
            }

            val title = text {
                wrapper = CascadeTextWrapper
                text = CascadeFonts.sans.truncate(option.label, 8.5f, span - 28f, "…").parse()
                textSize = 8.5f
                color = shade(picked)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(13f, 0f)
            }

            val row = rectangle {
                position = FixedPositionConstraint(4f, index * step)
                size = FixedSizeConstraint(span - 8f, step)
                color = CascadeGeometricColor.TRANSPARENT

                on<MouseEvent.Move.Enter> {
                    if (menu !== created) return@on

                    animate(110.milliseconds, EaseOutEasingInterpolator) {
                        ::color to edge(0.08f)
                        if (option.id !in selected) title::color to tint(true)
                    }
                }

                on<MouseEvent.Move.Exit> {
                    if (menu !== created) return@on

                    animate(120.milliseconds, EaseOutEasingInterpolator) {
                        ::color to CascadeGeometricColor.TRANSPARENT
                        title::color to shade(option.id in selected)
                    }
                }

                on<MouseEvent.Press> {
                    if (menu !== created) return@on
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                    cancel()

                    if (config.multi) {
                        if (!selected.remove(option.id)) selected.add(option.id)
                        ConfigManager.update(config.key, selected.toList())
                        refresh()
                        return@on
                    }

                    selected.clear()
                    selected.add(option.id)
                    ConfigManager.update(config.key, option.id)
                    refresh()
                    close()
                }

                attach(scroll)

                adopt(indicator)
                adopt(title)
            }

            items += RowEntryData(option.id, row, indicator, title)
            bind(row)
        }

        menu = created
        created.attach(base)
        base.dirty()

        created.animate(160.milliseconds, EaseOutEasingInterpolator) {
            bounds::height to total
            if (flipped) placement::y to target
        }
    }

    private fun close(animated: Boolean = true) {
        val current = menu
        menu = null
        items.clear()

        current?.let {
            it.interact = false

            val bounds = it.size as? FixedSizeConstraint
            if (!animated || it.parent == null || bounds == null) {
                it.detach()
                return@let
            }

            val placement = it.position as? FixedPositionConstraint
            closing = it

            if (flipped && placement != null) {
                it.animate(placement::y, anchor - 3f, 140.milliseconds, easing = EaseOutEasingInterpolator)
            }

            it.animate(bounds::height, 0f, 140.milliseconds, easing = EaseOutEasingInterpolator) {
                if (closing === it) closing = null
                it.detach()
            }
        }

        if (!open) return
        open = false

        animate(150.milliseconds, EaseOutEasingInterpolator) {
            ::color to edge(if (hovered) 0.11f else 0.06f)
            chevron::rotation to 180f
            chevron::color to tint(hovered)
        }
    }

    private fun refresh() {
        summary()

        for (entry in items) {
            val picked = entry.id in selected

            entry.indicator.color = indicator(picked)
            entry.title.color = shade(picked, entry.row.hovered)
        }
    }

    private fun summary() {
        val first = selected.firstOrNull()?.let { id -> config.options.firstOrNull { it.id == id }?.label }
        val content = when {
            first == null -> "None"
            selected.size == 1 -> first
            else -> "${selected.size} elements"
        }

        label.text = CascadeFonts.sans.truncate(content, 8.5f, 94f, "…").parse()
        label.color = tint(first != null)
    }

    private fun bind(target: IPrimitiveElement<*>) {
        target.on<FocusEvent.Lose> {
            if (open && !belongs(root.focused)) close()
        }

        target.on<KeyEvent.Press> {
            if (!open) return@on
            if (key != InputConstants.KEY_ESCAPE) return@on

            close()
            cancel()
        }
    }

    private fun edge(alpha: Float): CascadeGeometricColor {
        return CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(alpha))
    }

    private fun tint(lit: Boolean): CascadeGeometricColor {
        if (lit) return CascadeGeometricColor(ObsidianColorScheme.Silver.argb)

        return CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
    }

    private fun shade(picked: Boolean, lit: Boolean = false): CascadeGeometricColor {
        if (picked) return CascadeGeometricColor(ObsidianColorScheme.White.argb)

        return tint(lit)
    }

    private fun indicator(picked: Boolean): CascadeGeometricColor {
        if (!picked) return CascadeGeometricColor(0x00FFFFFF)
        if (config.multi) return CascadeGeometricColor(ObsidianColorScheme.Mint.argb)

        return CascadeGeometricColor(ObsidianColorScheme.White.argb)
    }

    private fun belongs(element: IPrimitiveElement<*>?): Boolean {
        if (element == null) return false
        if (element === this) return true

        val popup = menu ?: return false
        var current: IPrimitiveElement<*>? = element

        while (current != null) {
            if (current === popup) return true
            current = current.parent
        }

        return false
    }

    private data class RowEntryData(
        val id: String,
        val row: RectanglePrimitive,
        val indicator: RectanglePrimitive,
        val title: TextPrimitive
    )

    companion object {
        fun of(parent: IPrimitiveElement<*>, config: ConfigSelectorElementData): ConfigSelectorElement {
            return ConfigSelectorElement(config).apply {
                attach(parent)
            }
        }
    }
}
