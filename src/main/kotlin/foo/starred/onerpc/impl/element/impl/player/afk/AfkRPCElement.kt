package foo.starred.onerpc.impl.element.impl.player.afk

import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.format.impl.time.TimeFormatter
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableRPCElement(20)
object AfkRPCElement : AbstractRPCElement("AFK", "AFK from {duration}", "Placeholders: {duration}") {
    private val timeout by config.slider("Timeout", 60, 10, 600, "s").description("Seconds without input before considered AFK")

    override fun active(): Boolean {
        return idle() >= timeout * 1000L
    }

    override fun format(template: String): String {
        return expand(template) { key ->
            when (key) {
                "duration" -> TimeFormatter.duration(idle() / 1000L)
                else -> null
            }
        }
    }

    private fun idle(): Long {
        val latest = client.framerateLimitTracker.latestInputTime
        if (latest <= 0L) return 0L

        return (System.currentTimeMillis() - latest).coerceAtLeast(0L)
    }
}
