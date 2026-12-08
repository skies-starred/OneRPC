package foo.starred.onerpc.impl.activity.impl.dungeons.pf

import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import tech.thatgravyboat.skyblockapi.api.profile.party.PartyFinderAPI

@LoadableRPCActivity
object PartyFinderRPCActivity : AbstractRPCActivity("Party Finder", -1) {
    private val stat0 by config.input("Primary Text", "Queuing {mode} [{tier}]", "Enter primary text...").description("Placeholders: {mode}, {tier}")
    private val stat1 = stat("Secondary Stat", CustomRPCElement, "Stat displayed on the secondary line", "Waiting...")

    override fun active(): Boolean {
        return PartyFinderAPI.queuedDungeonFloor != null || PartyFinderAPI.queuedKuudraTier != null
    }

    override fun primary(): String {
        if ('{' !in stat0) return stat0

        val (mode, tier) = queue() ?: return "Unknown"
        return CustomRPCElement.format(stat0.replace("{mode}", mode).replace("{tier}", tier))
    }

    override fun secondary(): String {
        return stat1.resolve()
    }

    private fun queue(): Pair<String, String>? {
        val floor = PartyFinderAPI.queuedDungeonFloor
        if (floor != null) {
            val tag = if (floor.ordinal >= 8) "M${floor.floorNumber}" else "F${floor.floorNumber}"
            return "Dungeons" to tag
        }

        val kuudra = PartyFinderAPI.queuedKuudraTier
        if (kuudra != null) {
            val tier = kuudra.tier
            return "Kuudra" to "T$tier"
        }

        return null
    }
}
