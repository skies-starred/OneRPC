package foo.starred.onerpc.config.ui.panels

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.NativeImage
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.BackdropBlurEffect
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.graphics.states.impl.image.data.CascadeImageFilter
import foo.starred.cascade.primitives.impl.CirclePrimitive
import foo.starred.cascade.primitives.impl.CirclePrimitive.Companion.circle
import foo.starred.cascade.primitives.impl.ImagePrimitive
import foo.starred.cascade.primitives.impl.ImagePrimitive.Companion.image
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.client.extension.mainThread
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.api.format.impl.time.TimeFormatter
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.onerpc.OneRPCModInitializer
import foo.starred.onerpc.api.network.http.NetworkAPI
import foo.starred.onerpc.api.storage.ResourceAPI
import foo.starred.onerpc.config.theme.impl.obsidian.ObsidianColorScheme
import foo.starred.onerpc.config.ui.elements.input.ConfigInputElement
import foo.starred.onerpc.impl.rpc.instance.OneRPCInstance
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import java.nio.file.Files
import kotlin.time.Duration.Companion.milliseconds

object PreviewPanel {
    private val fallback = ResourceAPI.identify("mod/icon.png")

    private val textures = mutableMapOf<String, Identifier>()
    private val loading = mutableSetOf<String>()
    private val failed = mutableSetOf<String>()

    private lateinit var panel: RoundedRectanglePrimitive
    private lateinit var icon: ImagePrimitive
    private lateinit var ring: CirclePrimitive
    private lateinit var badge: ImagePrimitive
    private lateinit var primary: TextPrimitive
    private lateinit var secondary: TextPrimitive
    private lateinit var clock: TextPrimitive
    private lateinit var slots: List<ButtonSlotData>

    private var details0: String? = null
    private var state0: String? = null
    private var elapsed0: String? = null
    private var large0: String? = null
    private var small0: String? = null
    private var buttons0: List<Pair<String, String>> = emptyList()

    fun build(): RoundedRectanglePrimitive {
        panel = object : RoundedRectanglePrimitive() {
            override fun draw(graphics: GuiGraphicsExtractor) {
                refresh()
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
        }

        val frame = RoundedRectanglePrimitive().apply {
            position = FixedPositionConstraint(12f, 12f)
            size = FixedSizeConstraint(44f, 44f)
            radius = CascadeGeometricRadius(5f)
            color = CascadeGeometricColor(ObsidianColorScheme.Carbon.argb)

            effect(OutlineEffect {
                width = 1f
                color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.08f))
                inset = true
            })

            attach(panel)
        }

        icon = image {
            location = fallback
            filter = CascadeImageFilter.LINEAR
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(44f, 44f)
            radius = CascadeGeometricRadius(5f)
            interact = false
            attach(frame)
        }

        ring = circle {
            radius = CascadeGeometricRadius(8.5f)
            color = CascadeGeometricColor(ObsidianColorScheme.Onyx.argb)
            position = FixedPositionConstraint(41f, 41f)
            visible = false
            interact = false
            attach(panel)
        }

        badge = image {
            location = fallback
            filter = CascadeImageFilter.LINEAR
            position = FixedPositionConstraint(42.5f, 42.5f)
            size = FixedSizeConstraint(14f, 14f)
            radius = CascadeGeometricRadius(7f)
            visible = false
            interact = false
            attach(panel)
        }

        text {
            wrapper = CascadeTextWrapper
            text = OneRPCModInitializer.Data.name.parse()
            textSize = 8.5f
            color = CascadeGeometricColor(ObsidianColorScheme.White.argb)
            position = FixedPositionConstraint(64f, 12f)
            attach(panel)
        }

        primary = text {
            wrapper = CascadeTextWrapper
            text = "".parse()
            textSize = 8f
            color = CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
            position = FixedPositionConstraint(64f, 23.5f)
            attach(panel)
        }

        secondary = text {
            wrapper = CascadeTextWrapper
            text = "".parse()
            textSize = 8f
            color = CascadeGeometricColor(ObsidianColorScheme.Mist.argb)
            position = FixedPositionConstraint(64f, 34f)
            attach(panel)
        }

        clock = text {
            wrapper = CascadeTextWrapper
            text = "".parse()
            textSize = 7.5f
            color = CascadeGeometricColor(ObsidianColorScheme.Mint.argb)
            position = FixedPositionConstraint(64f, 44.5f)
            attach(panel)
        }

        slots = listOf(slot(12f), slot(109f))

        details0 = null
        state0 = null
        elapsed0 = null
        large0 = null
        small0 = null
        buttons0 = emptyList()

        refresh()
        return panel
    }

    private fun refresh() {
        val enabled = OneRPCInstance.enabled
        val activity = OneRPCInstance.activity

        val details = when {
            !enabled -> "Rich Presence disabled"
            else -> activity?.primary.orEmpty()
        }

        if (details != details0) {
            details0 = details
            primary.visible = details.isNotEmpty()
            primary.color = CascadeGeometricColor(if (enabled) ObsidianColorScheme.Mist.argb else ObsidianColorScheme.Smoke.argb)
            primary.text = CascadeFonts.sans.truncate(details, 8f, 136f, "…").parse()
        }

        val state = activity?.secondary.takeIf { enabled }.orEmpty()
        if (state != state0) {
            state0 = state
            secondary.visible = state.isNotEmpty()
            secondary.text = CascadeFonts.sans.truncate(state, 8f, 136f, "…").parse()
            clock.position = FixedPositionConstraint(64f, if (state.isNotEmpty()) 44.5f else 34f)
        }

        val elapsed = when {
            enabled -> elapsed(activity?.timestamp() ?: OneRPCInstance.timestamp)
            else -> ""
        }

        if (elapsed != elapsed0) {
            elapsed0 = elapsed
            clock.visible = elapsed.isNotEmpty()
            clock.text = elapsed.parse()
        }

        if (panel.root.focused !is ConfigInputElement) {
            val large = OneRPCInstance.image0.ifEmpty { "https://data.starred.foo/onerpc/skyblock.png" }
            val loaded0 = texture(large) ?: fallback
            val key0 = "$large|${loaded0.path}"
            if (key0 != large0) {
                large0 = key0
                icon.location = loaded0
            }

            val small = OneRPCInstance.image1
            val loaded1 = small.takeIf { it.isNotEmpty() }?.let { texture(it) }
            val key1 = "$small|${loaded1?.path.orEmpty()}"
            if (key1 != small0) {
                small0 = key1
                ring.visible = loaded1 != null
                badge.visible = loaded1 != null
                if (loaded1 != null) badge.location = loaded1
            }
        }

        val buttons = when {
            enabled && activity != null -> OneRPCInstance.buttons()
            else -> emptyList()
        }

        if (buttons != buttons0) {
            buttons0 = buttons
            sync(buttons)
        }
    }

    private fun sync(buttons: List<Pair<String, String>>) {
        val width = when (buttons.size) {
            1 -> 188f
            else -> 91f
        }

        slots.forEachIndexed { index, slot ->
            val entry = buttons.getOrNull(index)
            slot.card.visible = entry != null
            slot.url = entry?.second

            if (entry == null) return@forEachIndexed
            slot.card.size = FixedSizeConstraint(width, 19f)
            slot.label.text = CascadeFonts.sans.truncate(entry.first, 8f, width - 12f, "…").parse()
        }
    }

    private fun slot(left: Float): ButtonSlotData {
        val label = text {
            wrapper = CascadeTextWrapper
            text = "".parse()
            textSize = 8f
            color = CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
            position = CenterPositionConstraint()
        }

        val card = RoundedRectanglePrimitive().apply {
            position = FixedPositionConstraint(left, 68f)
            size = FixedSizeConstraint(91f, 19f)
            radius = CascadeGeometricRadius(4f)
            color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))
            visible = false

            effect(OutlineEffect {
                width = 1f
                color = CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.10f))
                inset = true
            })

            on<MouseEvent.Move.Enter> {
                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.11f))
                    label::color to CascadeGeometricColor(ObsidianColorScheme.White.argb)
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(130.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(ObsidianColorScheme.Edge.alpha(0.06f))
                    label::color to CascadeGeometricColor(ObsidianColorScheme.Silver.argb)
                }
            }

            adopt(label)
            attach(panel)
        }

        val entry = ButtonSlotData(card, label)

        card.on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            val target = entry.url ?: return@on

            cancel()
            MinecraftClient.url(target)
        }

        return entry
    }

    private fun texture(url: String): Identifier? {
        if (!url.startsWith("https://")) return null

        textures[url]?.let { return it }
        if (url in loading) return null
        if (url in failed) return null

        loading += url
        fetch(url)

        return null
    }

    private fun fetch(url: String) {
        val output = Files.createTempFile("onerpc-preview-", ".png").toFile()

        with(NetworkAPI) {
            url.download(output, false) {
                success { file ->
                    try {
                        val decoded = file.inputStream().use { NativeImage.read(it) }

                        mainThread {
                            val location = ResourceAPI.identify("preview/${url.hashCode().toUInt()}")

                            client.textureManager.register(location, DynamicTexture({ "onerpc/preview" }, decoded))
                            textures[url] = location
                            loading -= url

                            if (::panel.isInitialized) panel.root.dirty()
                        }
                    } catch (_: Exception) {
                        fail(url)
                    } finally {
                        file.delete()
                    }
                }

                error {
                    output.delete()
                    fail(url)
                }
            }
        }
    }

    private fun fail(url: String) {
        mainThread {
            loading -= url
            failed += url
        }
    }

    private fun elapsed(start: Long): String {
        if (start <= 0L) return "00:00 elapsed"

        val total = ((System.currentTimeMillis() - start) / 1000L).coerceAtLeast(0L)
        return "${TimeFormatter.format(total, total >= 3600L)} elapsed"
    }

    private data class ButtonSlotData(
        val card: RoundedRectanglePrimitive,
        val label: TextPrimitive,
        var url: String? = null
    )
}
