package foo.starred.onerpc.api.kuudra.impl

import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.api.kuudra.data.KuudraPhase
import foo.starred.onerpc.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.onerpc.event.core.on
import foo.starred.onerpc.event.impl.LocationEvent
import foo.starred.onerpc.event.impl.MessageEvent
import foo.starred.onerpc.event.impl.ScoreboardEvent
import foo.starred.onerpc.event.impl.TickEvent
import tech.thatgravyboat.skyblockapi.api.area.isle.kuudra.KuudraTier

@LoadableOneRPCModule
object KuudraAPI {
    private val tierRegex = Regex(" ⏣ Kuudra's Hollow \\(T(?<t>\\d+)\\)")
    private val completeRegex = Regex("^\\s+KUUDRA DOWN!")
    private val defeatRegex = Regex("^\\s+DEFEAT")
    private val eatRegex = Regex("^(?<user>\\w+) has been eaten by Kuudra!$")
    private val stunRegex = Regex("^\\w+ destroyed one of Kuudra's pods!$")

    @JvmStatic
    var inRun: Boolean = false
        private set

    @JvmStatic
    var tier: KuudraTier? = null
        private set

    @JvmStatic
    var phase: KuudraPhase? = null
        private set

    init {
        on<LocationEvent.Server.Connect> {
            reset()
        }

        on<TickEvent.Client> {
            if (!inRun) return@on
            if (ticks % 2 != 0) return@on

            val player = client.player ?: return@on
            if (KuudraPhase.SKIP.active && player.position().y < 10) phase = KuudraPhase.KILL.start()
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)

        on<ScoreboardEvent.Update> {
            if (tier != null) return@on

            for (line in added) {
                val (t) = tierRegex.find(line)?.destructured ?: continue
                tier = KuudraTier.entries.firstOrNull { it.tier == t.toInt() }
                break
            }
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)

        on<MessageEvent.Chat>(Int.MIN_VALUE) {
            when {
                stripped == "[NPC] Elle: Okay adventurers, I will go and fish up Kuudra!" -> {
                    phase = KuudraPhase.SUPPLY.start()
                    inRun = true
                }

                stripped == "[NPC] Elle: OMG! Great work collecting my supplies!" -> {
                    phase = KuudraPhase.BUILD.start()
                }

                stripped == "[NPC] Elle: Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!" -> {
                    phase = KuudraPhase.FUEL.start()
                }

                stripped == "[NPC] Elle: POW! SURELY THAT'S IT! I don't think he has any more in him!" -> {
                    phase = if (tier?.tier in KuudraPhase.SKIP.tiers) KuudraPhase.SKIP.start() else KuudraPhase.KILL.start()
                }

                completeRegex.matches(stripped) -> {
                    inRun = false
                }

                defeatRegex.matches(stripped) -> {
                    inRun = false
                }

                else -> {
                    val tier = tier ?: return@on
                    if (tier.tier < KuudraTier.BURNING.tier) return@on
                    if (KuudraPhase.STUN.started && KuudraPhase.DPS.started) return@on

                    if (!KuudraPhase.STUN.started) {
                        eatRegex.find(stripped)?.let { match ->
                            val (user) = match.destructured
                            if (user != "Elle") phase = KuudraPhase.STUN.start()
                            return@on
                        }
                    }

                    if (!KuudraPhase.DPS.started) {
                        if (stunRegex.containsMatchIn(stripped)) {
                            phase = KuudraPhase.DPS.start()
                            return@on
                        }
                    }
                }
            }
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)
    }

    private fun reset() {
        tier = null
        phase = null
        inRun = false

        KuudraPhase.reset()
    }
}
