package foo.starred.onerpc.impl.rpc.instance

import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.onerpc.OneRPCModInitializer
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.dsl.impl.builders.config.ConfigMainBuilder
import foo.starred.onerpc.event.core.on
import foo.starred.onerpc.event.impl.TickEvent
import foo.starred.onerpc.impl.activity.annotation.loader.OneRPCActivityLoader
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.activity.impl.idle.generic.GenericIdleRPCActivity
import foo.starred.onerpc.impl.rpc.logger.DiscordRPCLogger
import io.github.vyfor.kpresence.ConnectionState
import io.github.vyfor.kpresence.RichClient
import io.github.vyfor.kpresence.event.DisconnectEvent
import net.minecraft.SharedConstants

@LoadableOneRPCModule(-5)
object OneRPCInstance {
    val config: ConfigMainBuilder = ConfigMainBuilder("general", "General", "Core Discord Rich Presence settings", true, false)

    val enabled by config.switch("Enabled", true).description("Broadcast Discord Rich Presence")
    val rotation by config.slider("Rotation Interval", 5, 1, 60, "s").description("Seconds between rotating multiple selected stats")
    val image0 by config.input("Large image", "https://data.starred.foo/onerpc/skyblock.png").description("Image URL. Leave empty for default.")
    val text0 by config.input("Large image text", "Playing Hypixel SkyBlock").description("Description for large image hover")
    val image1 by config.input("Small image", "https://data.starred.foo/onerpc/badge.png").description("Image URL. Leave empty for none.")
    val button0 by config.input("Button 1 text", "SkyCrypt", "Enter label...", 32).description("Label shown on the top button. Leave empty for none.")
    val url0 by config.input("Button 1 URL", "https://sky.shiiyu.moe/stats/{player}", "https://...", 512).description("Link opened by the top button. Supports {player}.")
    val button1 by config.input("Button 2 text", "Get OneRPC", "Enter label...", 32).description("Label shown on the bottom button. Leave empty for none.")
    val url1 by config.input("Button 2 URL", "https://starred.foo", "https://...", 512).description("Link opened by the bottom button. Supports {player}.")

    var instance: RichClient? = null
        private set

    var timestamp: Long = 0
        private set

    var activity: AbstractRPCActivity? = GenericIdleRPCActivity
        private set

    var dirty: Boolean = false
        private set

    init {
        ConfigManager.listen {
            dirty = true
        }

        on<TickEvent.Client> {
            if (!enabled) {
                if (instance != null) {
                    disconnect()
                }

                return@on
            }

            if (instance?.connectionState != ConnectionState.SENT_HANDSHAKE) {
                connect()
            }

            if (ticks % 20 == 0 || dirty) {
                dirty = false

                activity = OneRPCActivityLoader.instances.firstOrNull { it.active }
                sync()
            }
        }
    }

    fun sync() {
        val instance = instance ?: return
        if (instance.connectionState != ConnectionState.SENT_HANDSHAKE) return

        val current = activity
        if (current == null || !enabled) {
            instance.update(null)
            return
        }

        instance.update {
            details = current.primary
            state = current.secondary

            timestamps {
                start = current.timestamp()
            }

            assets {
                largeImage = image0.takeIf { it.length in 2..256 } ?: "https://data.starred.foo/onerpc/skyblock.png"
                largeText = text0.takeIf { it.length in 2..128 }

                if (image1.length in 2..256) {
                    smallImage = image1
                    smallText = "Using OneRPC v${OneRPCModInitializer.Data.version} on Minecraft ${SharedConstants.getCurrentVersion().name()}"
                }
            }

            for ((label, target) in buttons()) {
                button(label, target)
            }
        }
    }

    fun buttons(): List<Pair<String, String>> {
        val player = client.user.name

        return listOf(button0 to url0, button1 to url1).mapNotNull { (label, raw) ->
            val target = raw.replace("{player}", player)
            if (label.length !in 2..32) return@mapNotNull null
            if (target.length !in 2..512) return@mapNotNull null
            if (!target.startsWith("https://")) return@mapNotNull null

            label to target
        }
    }

    fun reconnect() {
        disconnect()
        if (enabled) connect()
    }

    private fun connect() {
        if (instance == null) {
            timestamp = System.currentTimeMillis()
        }

        instance = try {
            RichClient(1577027155509125140).apply {
                logger = DiscordRPCLogger

                on<DisconnectEvent> {
                    disconnect()
                }

                connect()
            }
        } catch (e: Exception) {
            OneRPCModInitializer.LOGGER.warn("Failed to connect to Discord!", e)
            null
        }
    }

    private fun disconnect() {
        if (instance?.connectionState != ConnectionState.SENT_HANDSHAKE) return ::instance.set(null)

        instance?.update(null)
        instance?.shutdown()
        instance = null

        OneRPCModInitializer.LOGGER.info("Stopping Discord RPC!")
    }
}
