package foo.starred.onerpc.api.kuudra.data

import foo.starred.kontext.api.format.impl.string.StringFormatter
import tech.thatgravyboat.skyblockapi.api.area.isle.kuudra.KuudraTier

enum class KuudraPhase(val tiers: IntRange = KuudraTier.BASIC.tier..KuudraTier.INFERNAL.tier) {
    SUPPLY,
    BUILD,
    FUEL,
    STUN(KuudraTier.BURNING.tier..KuudraTier.INFERNAL.tier),
    DPS(KuudraTier.BURNING.tier..KuudraTier.INFERNAL.tier),
    SKIP(KuudraTier.INFERNAL.tier..KuudraTier.INFERNAL.tier),
    KILL;

    val display: String = StringFormatter.titleCased(name)

    val active: Boolean
        get() = started && !ended

    val started: Boolean
        get() = start != 0L

    val ended: Boolean
        get() = end != 0L

    var start: Long = 0
    var end: Long = 0

    fun reset() {
        start = 0
        end = 0
    }

    fun start() = apply {
        if (started) return@apply

        start = System.currentTimeMillis()
        entries.filter { it.ordinal < ordinal }.forEach { it.end() }
    }

    fun end() = apply {
        if (ended) return@apply

        end = System.currentTimeMillis()
    }

    companion object {
        fun reset() {
            entries.forEach { it.reset() }
        }
    }
}
