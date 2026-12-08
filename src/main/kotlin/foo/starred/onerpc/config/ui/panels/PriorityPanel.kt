package foo.starred.onerpc.config.ui.panels

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.BackdropBlurEffect
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.CirclePrimitive
import foo.starred.cascade.primitives.impl.CirclePrimitive.Companion.circle
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.ContainerPrimitive.Companion.container
import foo.starred.cascade.primitives.impl.RectanglePrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.ScrollablePrimitive
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import foo.starred.onerpc.impl.activity.annotation.loader.OneRPCActivityLoader
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.rpc.instance.OneRPCInstance
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.time.Duration.Companion.milliseconds

object PriorityPanel {
    private val entries = mutableListOf<PriorityRowData>()

    private lateinit var list: ScrollablePrimitive
    private lateinit var ghost: RoundedRectanglePrimitive

    private var dragged: PriorityRowData? = null
    private var offset: Float = 0f

    private var activity: AbstractRPCActivity? = null
    private var enabled: Boolean? = null

    fun build(scene: ContainerPrimitive): RoundedRectanglePrimitive {
        ghost = object : RoundedRectanglePrimitive() {
            override fun draw(graphics: GuiGraphicsExtractor) {
                move(mouseY)
                graphics.nextStratum()
                super.draw(graphics)
            }
        }.apply {
            size = FixedSizeConstraint(212f, 30f)
            color = CascadeGeometricColor.TRANSPARENT
            visible = false
            interact = false

            attach(scene)
        }

        val panel = object : RoundedRectanglePrimitive() {
            override fun draw(graphics: GuiGraphicsExtractor) {
                if (activity !== OneRPCInstance.activity || enabled != OneRPCInstance.enabled) {
                    activity = OneRPCInstance.activity
                    enabled = OneRPCInstance.enabled
                    refresh()
                }

                super.draw(graphics)
            }
        }.apply {
            color = CascadeGeometricColor(ObsidianColorScheme.Void.alpha(0.62f))
            radius = CascadeGeometricRadius(6f)

            effect(BackdropBlurEffect {
                blur = 14f
                color = CascadeGeometricColor(ObsidianColorScheme.Void.alpha(0.26f))
                radius = CascadeGeometricRadius(6f)
            })

            effect(OutlineEffect {
                width = 1f
                color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.14f))
                inset = true
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "Priority".parse()
                textSize = 9f
                color = CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.START)
                offset = CascadeGeometricOffset(12f, 10f)
            })
        }

        list = scrollable {
            position = FixedPositionConstraint(0f, 26f)
            size = FixedSizeConstraint(212f, 246f)
            attach(panel)
        }

        populate()
        return panel
    }

    fun populate() {
        list.children.clear()
        entries.clear()

        OneRPCActivityLoader.instances.forEachIndexed { index, activity ->
            val created = row(activity, index)
            entries += created
            list.adopt(created.card)
        }
    }

    fun refresh() {
        if (!::list.isInitialized) return
        if (entries.map { it.activity } != OneRPCActivityLoader.instances) {
            populate()
            return
        }

        entries.forEachIndexed { index, entry ->
            style(entry, index)
        }
    }

    private fun move(y0: Float) {
        val current = dragged ?: return
        val y1 = (y0 - offset).coerceIn(list.y, list.y + list.height - 30f)

        ghost.y = y1
        ghost.position = FixedPositionConstraint(current.card.x, y1)
        ghost.root.dirty()

        val center = y1 + 15f - list.y + list.scroll
        val target = (center / 30f).toInt().coerceIn(0, entries.lastIndex)
        val index = entries.indexOf(current)

        if (index != -1 && target != index) {
            entries.removeAt(index)
            entries.add(target, current)
            relayout(current)
        }
    }

    private fun release() {
        val current = dragged ?: return
        dragged = null

        current.card.unfocus = true
        ghost.visible = false
        ghost.children.clear()

        toggle(current, true)

        entries.forEachIndexed { index, entry ->
            entry.card.offset = CascadeGeometricOffset(0f, index * 30f)
            style(entry, index)
        }

        ConfigManager.reorder(entries.map { it.activity.name })
    }

    private fun row(activity: AbstractRPCActivity, index: Int): PriorityRowData {
        val enabled = activity.config.value
        val active = OneRPCInstance.activity == activity && enabled && OneRPCInstance.enabled

        val grip0 = grip(ObsidianColorScheme.Slate.argb).apply {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(12f, 0f)
        }

        val label = text {
            wrapper = CascadeTextWrapper
            text = CascadeFonts.sans.truncate(activity.name, 9.5f, 146f).parse()
            textSize = 9.5f
            color = CascadeGeometricColor(if (enabled) ObsidianColorScheme.White.argb else ObsidianColorScheme.Slate.argb)
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(26f, 0f)
        }

        val dot = circle {
            radius = CascadeGeometricRadius(2.5f)
            color = tone(enabled, active)
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-12f, 0f)
            interact = false
        }

        val divider = rectangle {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.START)
            offset = CascadeGeometricOffset(12f, 0f)
            size = FixedSizeConstraint(188f, 1f)
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))
            interact = false
        }

        val card = rectangle {
            position = FixedPositionConstraint(0f, 0f)
            offset = CascadeGeometricOffset(0f, index * 30f)
            size = FixedSizeConstraint(212f, 30f)
            color = CascadeGeometricColor.TRANSPARENT

            adopt(divider)
            adopt(grip0)
            adopt(label)
            adopt(dot)
        }

        val entry = PriorityRowData(activity, card, divider, grip0, label, dot)
        divider.visible = index > 0

        card.on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            grab(entry, y.toFloat())
            cancel()
        }

        card.on<MouseEvent.Release> {
            if (dragged !== entry) return@on
            release()
            cancel()
        }

        card.on<FocusEvent.Lose> {
            if (dragged !== entry) return@on
            release()
        }

        return entry
    }

    private fun grab(entry: PriorityRowData, y0: Float) {
        dragged = entry
        offset = y0 - (entry.card.y - list.scroll)

        entry.card.unfocus = false
        toggle(entry, false)

        ghost.children.clear()

        val enabled = entry.activity.config.value
        val active = OneRPCInstance.activity == entry.activity && enabled && OneRPCInstance.enabled

        ghost.adopt(grip(ObsidianColorScheme.Mist.argb).apply {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(12f, 0f)
        })

        ghost.adopt(text {
            wrapper = CascadeTextWrapper
            text = CascadeFonts.sans.truncate(entry.activity.name, 9.5f, 146f).parse()
            textSize = 9.5f
            color = CascadeGeometricColor(ObsidianColorScheme.White.argb)
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(26f, 0f)
        })

        ghost.adopt(circle {
            radius = CascadeGeometricRadius(2.5f)
            color = tone(enabled, active)
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-12f, 0f)
            interact = false
        })

        ghost.position = FixedPositionConstraint(entry.card.x, y0 - offset)
        ghost.visible = true
        ghost.root.dirty()
    }

    private fun relayout(current: PriorityRowData) {
        entries.forEachIndexed { index, entry ->
            style(entry, index)
            val target = CascadeGeometricOffset(0f, index * 30f)

            if (entry === current) {
                entry.card.offset = target
                return@forEachIndexed
            }

            entry.card.animate(120.milliseconds, EaseOutEasingInterpolator) {
                entry.card::offset to target
            }
        }
    }

    private fun style(entry: PriorityRowData, index: Int) {
        val enabled = entry.activity.config.value
        val active = OneRPCInstance.activity == entry.activity && enabled && OneRPCInstance.enabled

        entry.divider.visible = index > 0 && dragged !== entry
        entry.label.color = CascadeGeometricColor(if (enabled) ObsidianColorScheme.White.argb else ObsidianColorScheme.Slate.argb)
        entry.dot.color = tone(enabled, active)
    }

    private fun toggle(entry: PriorityRowData, visible: Boolean) {
        entry.divider.visible = visible && entries.indexOf(entry) > 0
        entry.grip.visible = visible
        entry.label.visible = visible
        entry.dot.visible = visible
    }

    private fun tone(enabled: Boolean, active: Boolean): CascadeGeometricColor {
        if (!enabled) return CascadeGeometricColor(ObsidianColorScheme.Coral.alpha(0.55f))
        if (active) return CascadeGeometricColor(ObsidianColorScheme.Mint.argb)

        return CascadeGeometricColor(ObsidianColorScheme.Slate.argb)
    }

    private fun grip(tint: Int): ContainerPrimitive {
        return container {
            size = FixedSizeConstraint(6f, 10f)
            interact = false

            for (y0 in 0..2) {
                for (x0 in 0..1) {
                    adopt(circle {
                        radius = CascadeGeometricRadius(0.9f)
                        color = CascadeGeometricColor(tint)
                        position = FixedPositionConstraint(x0 * 3.5f, y0 * 4f)
                        interact = false
                    })
                }
            }
        }
    }

    private data class PriorityRowData(
        val activity: AbstractRPCActivity,
        val card: RectanglePrimitive,
        val divider: RectanglePrimitive,
        val grip: ContainerPrimitive,
        val label: TextPrimitive,
        val dot: CirclePrimitive
    )
}
