package foo.starred.onerpc.event.impl

import foo.starred.onerpc.event.core.OneRPCEvent
import net.minecraft.network.chat.Component

sealed class ScoreboardEvent {
    data class Update(
        val lines0: List<String>,
        val lines1: List<String>,
        val components0: List<Component>,
        val components1: List<Component>,
    ) : OneRPCEvent() {
        val added: List<String> by lazy(LazyThreadSafetyMode.NONE) {
            lines1 - lines0.toSet()
        }

        val removed: List<String> by lazy(LazyThreadSafetyMode.NONE) {
            lines0 - lines1.toSet()
        }
    }
}
