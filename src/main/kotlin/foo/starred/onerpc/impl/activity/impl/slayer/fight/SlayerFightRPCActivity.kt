package foo.starred.onerpc.impl.activity.impl.slayer.fight

import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.onerpc.api.time.OneRPCScheduler
import foo.starred.onerpc.event.core.on
import foo.starred.onerpc.event.impl.MessageEvent
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import tech.thatgravyboat.skyblockapi.api.area.slayer.SlayerAPI

@LoadableRPCActivity(-5)
object SlayerFightRPCActivity : AbstractRPCActivity("Slayer Fight", -5) {
    private val text0 by config.input("Primary Text", "Slayer: {boss}", "Enter primary text...").description("Placeholders: {boss}, {type}, {tier}")
    private val text1 by config.input("Secondary Text", "Kill time: {time}", "Enter secondary text...").description("Placeholders: {time}, {boss}")

    private val times: MutableMap<String, MutableList<Int>> = mutableMapOf()
    private val average: MutableMap<String, String> = mutableMapOf()

    private val spawnRegex = Regex("SLAYER BOSS! The .* spawned!")
    private val deathRegex = Regex("Your Slayer Kill gave you \\d+ HP healing for \\d+ seconds!")

    private var spawn: Int = 0

    init {
        on<MessageEvent.Chat> {
            if (spawn == 0 && spawnRegex.matches(stripped)) {
                spawn = OneRPCScheduler.ticks.client
                return@on
            }

            if (spawn != 0 && deathRegex.matches(stripped)) {
                val key = key() ?: return@on
                val list = times.getOrPut(key) { mutableListOf() }

                list += OneRPCScheduler.ticks.client - spawn
                average[key] = NumberFormatter.format(list.average() / 20.0, true)

                spawn = 0
            }
        }
    }

    override fun active(): Boolean {
        return spawn != 0
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        val slayer = SlayerAPI.type?.displayName
        val tier = "T${SlayerAPI.level}"

        val formatted = text0
            .replace("{boss}", key() ?: "Unknown")
            .replace("{type}", slayer ?: "Unknown")
            .replace("{tier}", tier)

        return CustomRPCElement.format(formatted)
    }

    override fun secondary(): String {
        if ('{' !in text1) return text1

        val boss = key()
        val time = average[boss]?.let { "${it}s" } ?: "Unknown"
        val formatted = text1
            .replace("{time}", time)
            .replace("{boss}", boss ?: "Unknown")

        return CustomRPCElement.format(formatted)
    }

    private fun key(): String? {
        val slayer = SlayerAPI.type?.displayName ?: return null
        val tier = "T${SlayerAPI.level}"

        return "$slayer T$tier"
    }
}
