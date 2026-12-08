package foo.starred.onerpc.event.impl

import foo.starred.kbus.data.event.traits.KBusUnconditionalTrait
import foo.starred.onerpc.api.location.area.base.ISkyBlockArea
import foo.starred.onerpc.api.location.island.base.ISkyBlockIsland
import foo.starred.onerpc.event.core.OneRPCEvent
import net.hypixel.data.type.ServerType

sealed class LocationEvent {
    sealed class Hypixel {
        data class Server(
            val name: String,
            val type: ServerType?,
            val lobby: String?,
            val mode: String?,
            val map: String?,
        ) : OneRPCEvent()
    }

    sealed class SkyBlock {
        data class Island(
            val old: ISkyBlockIsland,
            val new: ISkyBlockIsland
        ) : OneRPCEvent(), KBusUnconditionalTrait

        data class Area(
            val old: ISkyBlockArea,
            val new: ISkyBlockArea
        ) : OneRPCEvent(), KBusUnconditionalTrait

        data object Connect : OneRPCEvent()

        data object Disconnect : OneRPCEvent()
    }

    sealed class Server {
        data object Connect : OneRPCEvent(), KBusUnconditionalTrait

        data object Disconnect : OneRPCEvent(), KBusUnconditionalTrait
    }
}
