package foo.starred.onerpc.event.impl

import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.onerpc.event.core.OneRPCEvent
import net.minecraft.network.chat.Component

sealed class MessageEvent {
    data class Chat(val message: Component) : OneRPCEvent() {
        val stripped = message.stripped()
    }
}
