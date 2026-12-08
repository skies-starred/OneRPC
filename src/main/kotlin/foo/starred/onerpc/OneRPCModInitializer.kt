@file:Suppress("ConstPropertyName")

package foo.starred.onerpc

import foo.starred.kbus.impl.KBus
import foo.starred.onerpc.annotation.loader.OneRPCAnnotationLoader
import net.fabricmc.api.ClientModInitializer
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object OneRPCModInitializer : ClientModInitializer {
    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(Data.name)

    @JvmField
    val BUS: KBus = KBus()

    override fun onInitializeClient() {
        OneRPCAnnotationLoader.init()
    }

    object Data {
        const val version: String = /*$ mod_version*/ "0.0.1"
        const val name: String = /*$ mod_name*/ "OneRPC"
        const val id: String = /*$ mod_id*/ "onerpc"
    }
}
