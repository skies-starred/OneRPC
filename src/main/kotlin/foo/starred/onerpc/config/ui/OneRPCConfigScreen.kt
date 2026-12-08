package foo.starred.onerpc.config.ui

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.base.ISizeConstraint
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.BackdropBlurEffect
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.graphics.geometry.CascadeGeometricResolution
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.ContainerPrimitive.Companion.container
import foo.starred.cascade.primitives.impl.RectanglePrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.screen.CascadeScreen
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.feature.ConfigFeatureData
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import foo.starred.onerpc.config.ui.pages.ConfigSettingsPage
import foo.starred.onerpc.config.ui.panels.PreviewPanel
import foo.starred.onerpc.config.ui.panels.PriorityPanel
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import kotlin.time.Duration.Companion.milliseconds

@LoadableOneRPCModule(10)
object OneRPCConfigScreen : CascadeScreen("Config UI [OneRPC]", CascadeGeometricResolution.FHD.of(2f)) {
    private val left: RoundedRectanglePrimitive
    private val sidebar: ContainerPrimitive
    private val settings: ScrollablePrimitive
    private val divider: RectanglePrimitive

    private val entries = mutableListOf<NavRowData>()
    private var selected: ConfigFeatureData? = null

    init {
        val main = container {
            position = CenterPositionConstraint()
            size = FixedSizeConstraint(720f, 390f)
            attach(scene)
        }

        left = roundedRectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(496f, 390f)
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

            attach(main)
        }

        divider = rectangle {
            position = FixedPositionConstraint(140f, 10f)
            size = FixedSizeConstraint(1f, 370f)
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.08f))
            interact = false
            attach(left)
        }

        sidebar = container {
            position = FixedPositionConstraint(1f, 0f)
            size = FixedSizeConstraint(139f, 390f)
            attach(left)
        }

        settings = scrollable {
            position = FixedPositionConstraint(141f, 0f)
            size = FixedSizeConstraint(355f, 390f)
            attach(left)
        }

        val right = container {
            position = FixedPositionConstraint(508f, 0f)
            size = FixedSizeConstraint(212f, 390f)
            interact = false
            attach(main)
        }

        val preview = PreviewPanel.build().apply {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(212f, 99f)
            attach(right)
        }

        PriorityPanel.build(scene).apply {
            position = AnchorPositionConstraint({ preview }, PositionAnchor.BELOW)
            offset = CascadeGeometricOffset(0f, 12f)
            size = FixedSizeConstraint(212f, 279f)
            attach(right)
        }

        selected = ConfigCategory.entries.flatMap { features(it) }.firstOrNull()

        populate()
        selected?.let { ConfigSettingsPage.render(settings, it) }
    }

    private fun features(category: ConfigCategory): List<ConfigFeatureData> {
        val list = ConfigManager.features.filter { it.category == category }

        return when (category) {
            ConfigCategory.ACTIVITIES -> list.sortedBy { it.name }
            ConfigCategory.ELEMENTS -> list.filter { it.key != CustomRPCElement.config.key }.sortedBy { it.name }
            else -> list
        }
    }

    private fun populate() {
        for (child in sidebar.children) child.detach()
        entries.clear()

        val mods = features(ConfigCategory.MODS)
        val activities = features(ConfigCategory.ACTIVITIES)
        val elements = features(ConfigCategory.ELEMENTS)

        val top = mods.size * 24f
        val gaps = (listOf(mods, activities, elements).count { it.isNotEmpty() } - 1).coerceAtLeast(0)
        val span = (370f - top - gaps * 12f).coerceAtLeast(0f) / listOf(activities, elements).count { it.isNotEmpty() }.coerceAtLeast(1)

        var last: IPrimitiveElement<*>? = null

        if (mods.isNotEmpty()) {
            val block = container {
                position = FixedPositionConstraint(0f, 10f)
                size = FixedSizeConstraint(139f, top)
                attach(sidebar)
            }

            fill(block, mods)
            last = block
        }

        if (activities.isNotEmpty()) {
            last = last?.let { separator(it) }
            last = pane(activities, last, span)
        }

        if (elements.isNotEmpty()) {
            last = last?.let { separator(it) }
            pane(elements, last, span)
        }
    }

    private fun pane(features: List<ConfigFeatureData>, above: IPrimitiveElement<*>?, height: Float): IPrimitiveElement<*> {
        val created = scrollable {
            position = above?.let { AnchorPositionConstraint({ it }, PositionAnchor.BELOW) } ?: FixedPositionConstraint(0f, 10f)
            offset = CascadeGeometricOffset(0f, if (above != null) 2f else 0f)
            size = FixedSizeConstraint(139f, height)
            attach(sidebar)
        }

        fill(created, features)
        return created
    }

    private fun separator(above: IPrimitiveElement<*>): ContainerPrimitive {
        return container {
            position = AnchorPositionConstraint({ above }, PositionAnchor.BELOW)
            offset = CascadeGeometricOffset(0f, 3f)
            size = FixedSizeConstraint(139f, 7f)
            interact = false
            attach(sidebar)

            adopt(rectangle {
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                size = object : ISizeConstraint {
                    override fun _width(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                        return (divider.x - parent.x).coerceAtLeast(0f)
                    }

                    override fun _height(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                        return 1f
                    }
                }
                color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))
                interact = false
            })
        }
    }

    private fun fill(parent: IPrimitiveElement<*>, features: List<ConfigFeatureData>) {
        features.forEachIndexed { index, feature ->
            val active = selected == feature

            val indicator = rectangle {
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(9f, 0f)
                size = FixedSizeConstraint(2f, 10f)
                color = CascadeGeometricColor(if (active) ObsidianColorScheme.White.argb else 0x00FFFFFF)
                interact = false
            }

            val label = text {
                wrapper = CascadeTextWrapper
                text = CascadeFonts.sans.truncate(feature.name, 9.5f, 112f, "…").parse()
                textSize = 9.5f
                color = CascadeGeometricColor(if (active) ObsidianColorScheme.White.argb else ObsidianColorScheme.Smoke.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(17f, 0f)
            }

            val row = rectangle {
                position = FixedPositionConstraint(0f, index * 24f)
                size = FixedSizeConstraint(139f, 24f)
                color = CascadeGeometricColor.TRANSPARENT

                on<MouseEvent.Move.Enter> {
                    if (selected == feature) return@on

                    animate(130.milliseconds, EaseOutEasingInterpolator) {
                        label::color to CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
                    }
                }

                on<MouseEvent.Move.Exit> {
                    if (selected == feature) return@on

                    animate(140.milliseconds, EaseOutEasingInterpolator) {
                        label::color to CascadeGeometricColor(ObsidianColorScheme.Smoke.argb)
                    }
                }

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                    cancel()
                    select(feature)
                }

                attach(parent)

                adopt(indicator)
                adopt(label)
            }

            entries += NavRowData(feature, row, indicator, label)
        }
    }

    private fun select(feature: ConfigFeatureData) {
        if (selected == feature) return
        selected = feature

        for (entry in entries) {
            val active = entry.feature == feature

            entry.row.animate(140.milliseconds, EaseOutEasingInterpolator) {
                entry.indicator::color to CascadeGeometricColor(if (active) ObsidianColorScheme.White.argb else 0x00FFFFFF)
                entry.label::color to CascadeGeometricColor(if (active) ObsidianColorScheme.White.argb else ObsidianColorScheme.Smoke.argb)
            }
        }

        ConfigSettingsPage.render(settings, feature)
    }

    private data class NavRowData(
        val feature: ConfigFeatureData,
        val row: RectanglePrimitive,
        val indicator: RectanglePrimitive,
        val label: TextPrimitive
    )
}
