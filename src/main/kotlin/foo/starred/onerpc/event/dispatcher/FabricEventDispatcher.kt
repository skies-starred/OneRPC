package foo.starred.onerpc.event.dispatcher

import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.event.impl.LocationEvent
import foo.starred.onerpc.event.impl.MessageEvent
import foo.starred.onerpc.event.impl.TickEvent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents

@LoadableOneRPCModule
object FabricEventDispatcher {
    init {
        ClientTickEvents.END_CLIENT_TICK.register { _ ->
            TickEvent.Client.post()
        }

        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            LocationEvent.Server.Connect.post()
        }

        ClientPlayConnectionEvents.DISCONNECT.register { _, _ ->
            LocationEvent.Server.Disconnect.post()
        }

        ClientReceiveMessageEvents.ALLOW_GAME.register { component, bool ->
            if (bool) return@register true
            MessageEvent.Chat(component).post()
            true
        }
    }
}
