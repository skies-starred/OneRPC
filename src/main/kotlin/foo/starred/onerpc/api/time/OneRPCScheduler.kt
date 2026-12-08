package foo.starred.onerpc.api.time

import foo.starred.kontext.api.scheduling.scheduler.impl.AbstractScheduler
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.event.core.on
import foo.starred.onerpc.event.impl.TickEvent

@LoadableOneRPCModule
object OneRPCScheduler : AbstractScheduler() {
    init {
        on<TickEvent.Client> {
            client1()
        }
    }
}
