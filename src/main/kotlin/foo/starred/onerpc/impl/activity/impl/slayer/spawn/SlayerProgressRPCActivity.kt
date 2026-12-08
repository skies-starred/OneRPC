package foo.starred.onerpc.impl.activity.impl.slayer.spawn

import foo.starred.kontext.api.format.impl.string.StringFormatter
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import tech.thatgravyboat.skyblockapi.api.area.slayer.SlayerAPI

@LoadableRPCActivity(-1)
object SlayerProgressRPCActivity : AbstractRPCActivity("Slayer Progress", -1) {
    private val text0 by config.input("Primary Text", "Slayer: {boss}", "Enter primary text...").description("Placeholders: {boss}, {type}, {tier}")
    private val text1 by config.input("Secondary Text", "Progress: {current}/{max} kills", "Enter secondary text...").description("Placeholders: {current}, {max}")

    override fun active(): Boolean {
        return SlayerAPI.progress != null
    }

    override fun primary(): String {
        if ('{' !in text0) return text0

        val type = SlayerAPI.type?.let { StringFormatter.titleCased(it.toString()) } ?: "Unknown"
        val tier = SlayerAPI.lastLevel.takeIf { it != 0 }?.let { "T$it" } ?: ""
        val formatted = text0
            .replace("{boss}", key()?.let { StringFormatter.titleCased(it) } ?: "Unknown")
            .replace("{type}", type)
            .replace("{tier}", tier)

        return CustomRPCElement.format(formatted)
    }

    override fun secondary(): String {
        if ('{' !in text1) return text1

        val progress = SlayerAPI.progress ?: return ""
        val formatted = text1
            .replace("{current}", progress.current.toString())
            .replace("{max}", progress.max.toString())

        return CustomRPCElement.format(formatted)
    }

    private fun key(): String? {
        val name = SlayerAPI.type ?: return null
        val tier = SlayerAPI.level

        return if (tier != 0) "$name T$tier" else "$name"
    }
}
