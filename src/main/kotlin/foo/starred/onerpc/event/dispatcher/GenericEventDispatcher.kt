package foo.starred.onerpc.event.dispatcher

import foo.starred.kontext.core.event.impl.KontextEvents
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.event.impl.ScoreboardEvent

@LoadableOneRPCModule
object GenericEventDispatcher {
    init {
        KontextEvents.Scoreboard.UPDATE.register { event ->
            ScoreboardEvent.Update(event.lines0, event.lines1, event.components0, event.components1).post()
        }
    }
}
