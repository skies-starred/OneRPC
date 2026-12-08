package foo.starred.onerpc.event.core

import foo.starred.kbus.data.event.base.KBusEvent
import foo.starred.kbus.data.node.KBusNode
import foo.starred.kbus.extensions.on
import foo.starred.onerpc.OneRPCModInitializer

inline fun <reified T : KBusEvent> on(priority: Int = 0, noinline handler: T.() -> Unit): KBusNode<T> {
    return OneRPCModInitializer.BUS.on(priority, handler)
}
