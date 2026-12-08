package foo.starred.onerpc.event.core

import foo.starred.kbus.data.event.base.KBusEvent
import foo.starred.onerpc.OneRPCModInitializer

abstract class OneRPCEvent : KBusEvent() {
    @Suppress("NOTHING_TO_INLINE")
    inline fun post(): Boolean {
        return post(OneRPCModInitializer.BUS)
    }
}
