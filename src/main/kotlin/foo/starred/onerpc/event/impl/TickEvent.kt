package foo.starred.onerpc.event.impl

import foo.starred.onerpc.api.time.OneRPCScheduler
import foo.starred.onerpc.event.core.OneRPCEvent

sealed class TickEvent {
    data object Client : OneRPCEvent() {
        val ticks: Int
            get() = OneRPCScheduler.ticks.client
    }
}
