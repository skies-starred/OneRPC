package foo.starred.onerpc.api.command

import foo.starred.kommand.IKommand
import foo.starred.kommand.scopes.KommandCommandScope
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.config.ui.OneRPCConfigScreen
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

@LoadableOneRPCModule(10)
object OneRPCCommand : IKommand<FabricClientCommandSource> {
    override val loader: KommandCommandScope<FabricClientCommandSource> = KommandCommandScope()

    init {
        command("onerpc") {
            executes {
                OneRPCConfigScreen.open()
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            loader.register(dispatcher)
        }
    }
}
