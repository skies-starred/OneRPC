package foo.starred.onerpc.impl.activity.impl.kuudra

import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.api.format.impl.time.TimeFormatter
import foo.starred.onerpc.api.kuudra.impl.KuudraAPI
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.event.core.on
import foo.starred.onerpc.event.impl.LocationEvent
import foo.starred.onerpc.event.impl.MessageEvent
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement

@LoadableRPCActivity
object KuudraRunRPCActivity : AbstractRPCActivity("Kuudra Run", -50) {
    private val text0 by config.input("Primary Text", "Running Kuudra T{tier} [Phase: {phase}]", "Enter primary text...").description("Placeholders: {tier}, {phase}")
    private val text1 by config.input("Secondary Text", "Time: {time}", "Enter secondary text...").description("Placeholder: {time}")

    private val completeRegex = Regex("^\\s+KUUDRA DOWN!")

    private var start: Long = 0

    init {
        on<MessageEvent.Chat> {
            if (stripped == "[NPC] Elle: Okay adventurers, I will go and fish up Kuudra!") {
                start = System.currentTimeMillis()
            }

            if (completeRegex.matches(stripped)) {
                start = 0
            }
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)

        on<LocationEvent.Server.Connect> {
            start = 0
        }
    }

    override fun active(): Boolean {
        return KuudraAPI.inRun
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        val formatted = text0
            .replace("{tier}", "${KuudraAPI.tier?.tier ?: "?"}")
            .replace("{phase}", KuudraAPI.phase?.display ?: "Unknown")

        return CustomRPCElement.format(formatted)
    }

    override fun secondary(): String {
        if ('{' !in text1) return text1

        val formatted = text1.replace("{time}", if (start == 0L) "Unknown" else TimeFormatter.duration((System.currentTimeMillis() - start) / 1000))
        return CustomRPCElement.format(formatted)
    }
}
