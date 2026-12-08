package foo.starred.onerpc.config.ui.pages

import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.constraints.impl.size.FlexibleSizeConstraint
import foo.starred.cascade.constraints.impl.size.MixedSizeConstraint
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.ContainerPrimitive.Companion.container
import foo.starred.cascade.primitives.impl.RectanglePrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.base.IConfigElementData
import foo.starred.onerpc.config.data.feature.ConfigFeatureData
import foo.starred.onerpc.config.data.impl.ConfigButtonElementData
import foo.starred.onerpc.config.data.impl.ConfigGroupElementData
import foo.starred.onerpc.config.data.impl.ConfigInformationElementData
import foo.starred.onerpc.config.data.impl.ConfigSelectorElementData
import foo.starred.onerpc.config.data.impl.ConfigSliderElementData
import foo.starred.onerpc.config.data.impl.ConfigSwitchElementData
import foo.starred.onerpc.config.data.impl.ConfigTextInputElementData
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import foo.starred.onerpc.config.ui.elements.button.ConfigButtonElement
import foo.starred.onerpc.config.ui.elements.group.ConfigGroupElement
import foo.starred.onerpc.config.ui.elements.information.ConfigInformationElement
import foo.starred.onerpc.config.ui.elements.input.ConfigInputElement
import foo.starred.onerpc.config.ui.elements.selector.ConfigSelectorElement
import foo.starred.onerpc.config.ui.elements.slider.ConfigSliderElement
import foo.starred.onerpc.config.ui.elements.toggle.ConfigSwitchElement
import foo.starred.onerpc.config.ui.panels.PriorityPanel
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.time.Duration.Companion.milliseconds

object ConfigSettingsPage {
    private var listener: ((String) -> Unit)? = null

    fun render(container: ScrollablePrimitive, feature: ConfigFeatureData) {
        listener?.let { ConfigManager.unlisten(it) }
        listener = null

        for (child in container.children) child.detach()

        val options = buildList {
            if (feature.toggleable) {
                add(ConfigSwitchElementData("Enable ${feature.name}", feature.key, feature.default as? Boolean ?: true, null, feature.description))
            }

            addAll(feature.options)
        }

        val blocks = buildList {
            val pending = mutableListOf<IConfigElementData>()

            for (element in options.filter { it.parent == null }) {
                if (element !is ConfigGroupElementData) {
                    pending.add(element)
                    continue
                }

                if (pending.isNotEmpty()) add(pending.toList())
                pending.clear()
                add(listOf(element) + options.filter { it.parent == element.key })
            }

            if (pending.isNotEmpty()) add(pending)
        }

        val entries = mutableListOf<ConditionalEntryData>()
        var last: IPrimitiveElement<*>? = null

        for (block in blocks) {
            if (block.isEmpty()) continue

            if (block.first() is ConfigGroupElementData) {
                last = group(container, block, last, feature, entries)
                continue
            }

            for (item in block) {
                last = row(container, item, last, feature, entries)
            }
        }

        sync(entries)

        val observer: (String) -> Unit = {
            sync(entries)
        }

        listener = observer
        ConfigManager.listen(observer)

        if (last == null) return
        container {
            position = AnchorPositionConstraint({ last }, PositionAnchor.BELOW)
            offset = CascadeGeometricOffset(0f, 10f)
            size = FixedSizeConstraint(1f, 1f)
            attach(container)
        }
    }

    private fun row(parent: IPrimitiveElement<*>, item: IConfigElementData, above: IPrimitiveElement<*>?, feature: ConfigFeatureData, entries: MutableList<ConditionalEntryData>): IPrimitiveElement<*> {
        val show = allowed(item.condition)
        val frame = clipped(355f, if (show) 42f else 0f).apply {
            position = above?.let { AnchorPositionConstraint({ it }, PositionAnchor.BELOW) } ?: FixedPositionConstraint(0f, 8f)
            attach(parent)
        }

        val line = hairline().apply {
            attach(frame)
        }

        val inner = rectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(355f, 42f)
            color = CascadeGeometricColor.TRANSPARENT
            attach(frame)

            content(this, item, feature)
        }

        inner.visible = show
        entries += ConditionalEntryData(frame, line, item.condition, true, show) { next ->
            if (!next) blur(frame)
            resize(frame, if (next) 42f else 0f)
        }

        return frame
    }

    private fun group(container: ScrollablePrimitive, block: List<IConfigElementData>, above: IPrimitiveElement<*>?, feature: ConfigFeatureData, entries: MutableList<ConditionalEntryData>): IPrimitiveElement<*> {
        val head = block.first() as ConfigGroupElementData
        val items = block.subList(1, block.size)
        val active = allowed(head.condition)

        var expanded = ConfigManager.get(head.key) as? Boolean ?: !head.collapsed

        fun span(): Float {
            if (!allowed(head.condition)) return 0f
            if (!expanded) return 0f
            return items.count { allowed(it.condition) } * 42f
        }

        val frame = Clipped(active).apply {
            position = above?.let { AnchorPositionConstraint({ it }, PositionAnchor.BELOW) } ?: FixedPositionConstraint(0f, 8f)
            size = MixedSizeConstraint(FixedSizeConstraint(355f, 0f), FlexibleSizeConstraint(0f))
            attach(container)
        }

        val header = clipped(355f, if (active) 30f else 0f).apply {
            position = FixedPositionConstraint(0f, 0f)
            attach(frame)
        }

        val line = hairline().apply {
            attach(header)
        }

        val bar = container {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(355f, 30f)
            attach(header)

            adopt(text {
                wrapper = CascadeTextWrapper
                text = head.name.parse()
                textSize = 9.5f
                color = CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(14f, 0f)
            })
        }

        val body = clipped(355f, if (active) span() else 0f).apply {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            attach(frame)
        }

        var previous: IPrimitiveElement<*>? = null
        val nested = mutableListOf<ConditionalEntryData>()

        for (item in items) {
            val anchor = previous
            val show = allowed(item.condition)
            val cell = clipped(355f, if (show) 42f else 0f).apply {
                position = anchor?.let { AnchorPositionConstraint({ it }, PositionAnchor.BELOW) } ?: FixedPositionConstraint(0f, 0f)
                attach(body)
            }

            val rule = hairline().apply {
                attach(cell)
            }

            rectangle {
                position = FixedPositionConstraint(0f, 0f)
                size = FixedSizeConstraint(355f, 42f)
                color = CascadeGeometricColor.TRANSPARENT
                attach(cell)

                content(this, item, feature)
            }

            nested += ConditionalEntryData(cell, rule, item.condition, false, show) { next ->
                if (!next) blur(cell)
                resize(cell, if (next) 42f else 0f)
            }

            previous = cell
        }

        ConfigGroupElement.of(bar, head) { open ->
            expanded = open
            if (!open) blur(body)
            resize(body, span())
        }

        entries += ConditionalEntryData(header, line, head.condition, true, active) { next ->
            if (!next) blur(frame)

            resize(header, if (next) 30f else 0f)
            resize(body, span())
        }

        entries += ConditionalEntryData(
            target = body,
            hairline = null,
            condition = {
                for (entry in nested) {
                    val next = allowed(entry.condition)
                    if (entry.visible == next) continue

                    entry.visible = next
                    entry.animate(next)
                }

                resize(body, span())
                true
            },
            top = false,
            visible = true
        ) {
        }

        return frame
    }

    private fun sync(entries: List<ConditionalEntryData>) {
        var first = true

        for (entry in entries) {
            val next = allowed(entry.condition)

            if (entry.top) {
                entry.hairline?.visible = next && !first
                if (next) first = false
            }

            if (entry.visible == next) {
                continue
            }

            entry.visible = next
            entry.animate(next)
        }
    }

    private fun clipped(width: Float, height: Float): ContainerPrimitive {
        return Clipped(height > 0f).apply {
            size = FixedSizeConstraint(width, height)
        }
    }

    private fun resize(target: ContainerPrimitive, value: Float) {
        target.animate(180.milliseconds, EaseOutEasingInterpolator) {
            size<FixedSizeConstraint> {
                ::height to value
            }
        }
    }

    private fun allowed(condition: (() -> Boolean)?): Boolean {
        return condition?.invoke() ?: true
    }

    private fun blur(target: IPrimitiveElement<*>) {
        val focused = target.root.focused ?: return
        target.iterateChildren { child ->
            if (child === focused) target.root.focused = null
        }
    }

    private fun hairline(): RectanglePrimitive {
        return rectangle {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.START)
            offset = CascadeGeometricOffset(14f, 0f)
            size = FixedSizeConstraint(327f, 1f)
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))
            interact = false
        }
    }

    private fun content(parent: IPrimitiveElement<*>, config: IConfigElementData, feature: ConfigFeatureData) {
        if (config is ConfigInformationElementData) {
            ConfigInformationElement.of(parent, config)
            return
        }

        val description = config.description?.takeIf { it.isNotEmpty() }
        val limit = when (config) {
            is ConfigSliderElementData -> 185f
            is ConfigSelectorElementData -> 190f
            is ConfigTextInputElementData -> 190f
            else -> 240f
        }

        val title = CascadeFonts.sans.truncate(config.name, 9.5f, limit, "…")

        parent.adopt(text {
            wrapper = CascadeTextWrapper
            text = title.parse()
            textSize = 9.5f
            color = CascadeGeometricColor(ObsidianColorScheme.White.argb)
            position = AlignPositionConstraint(PositionAlignment.START, if (description != null) PositionAlignment.START else PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(14f, if (description != null) 9f else 0f)
        })

        if (description != null) {
            val subtitle = CascadeFonts.sans.truncate(description, 7.5f, limit, "…")

            parent.adopt(text {
                wrapper = CascadeTextWrapper
                text = subtitle.parse()
                textSize = 7.5f
                color = CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.END)
                offset = CascadeGeometricOffset(14f, -9f)
            })
        }

        when (config) {
            is ConfigSliderElementData -> ConfigSliderElement.of(parent, config)
            is ConfigTextInputElementData -> ConfigInputElement.of(parent, config)
            is ConfigSwitchElementData -> {
                val toggle = ConfigSwitchElement.of(parent, config)
                if (feature.toggleable && config.key == feature.key) {
                    toggle.update { state ->
                        ConfigManager.update(config.key, state)
                        PriorityPanel.refresh()
                    }
                }
            }
            is ConfigButtonElementData -> ConfigButtonElement.of(parent, config)
            is ConfigSelectorElementData -> ConfigSelectorElement.of(parent, config)
            else -> {
            }
        }
    }

    private class Clipped(private var shown: Boolean) : ContainerPrimitive() {
        override fun render(graphics: GuiGraphicsExtractor) {
            val active = height > 0f
            if (shown != active) {
                shown = active
                for (child in children) child.visible = active
            }

            if (!active) {
                return
            }

            graphics.scissor(x, y, width, height) {
                super.render(graphics)
            }
        }
    }

    private data class ConditionalEntryData(
        val target: IPrimitiveElement<*>,
        val hairline: RectanglePrimitive?,
        val condition: (() -> Boolean)?,
        val top: Boolean,
        var visible: Boolean,
        val animate: (Boolean) -> Unit
    )
}
