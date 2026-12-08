package foo.starred.onerpc.impl.activity.base

import foo.starred.kontext.api.format.impl.string.StringFormatter
import foo.starred.onerpc.OneRPCModInitializer
import foo.starred.onerpc.api.time.OneRPCScheduler
import foo.starred.onerpc.config.dsl.impl.builders.config.ConfigMainBuilder
import foo.starred.onerpc.config.dsl.impl.builders.option.ConfigOptionBuilder
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory
import foo.starred.onerpc.impl.element.annotation.loader.OneRPCElementLoader
import foo.starred.onerpc.impl.element.base.AbstractRPCElement
import foo.starred.onerpc.impl.element.impl.custom.CustomRPCElement
import foo.starred.onerpc.impl.rpc.instance.OneRPCInstance

abstract class AbstractRPCActivity(val name: String, val priority: Int) {
    val id: String = StringFormatter.camelCased(name)
    val config: ConfigMainBuilder = ConfigMainBuilder("activity.$id", name, "Configure $name activity", true, true, ConfigCategory.ACTIVITIES)

    val active: Boolean
        get() = config.value && active()

    val primary: String?
        get() = primary().validate("Primary line")

    val secondary: String?
        get() = secondary().validate("Secondary line")

    open fun timestamp(): Long {
        return OneRPCInstance.timestamp
    }

    protected abstract fun active(): Boolean

    protected abstract fun primary(): String
    protected abstract fun secondary(): String

    protected fun stat(name: String, default: AbstractRPCElement, description: String = "Stat displayed on the line", custom: String = "Chilling on SkyBlock"): RPCStat {
        val key = StringFormatter.camelCased(name)
        val options = OneRPCElementLoader.options()

        val initial = default.id.takeIf { id -> options.any { it.id == id } } ?: options.first().id
        val selector = config.selector(name, options, listOf(initial)).description(description).unique(key)
        val input = config.input("Custom $name", custom, "Enter custom text...").description("Supports element IDs like {purse}, {area}, {bits}").visibleWhen(selector) { CustomRPCElement.id in it }.unique("${key}Custom")

        return RPCStat(selector, input)
    }

    companion object {
        private val warned = hashSetOf<String>()

        private fun String.validate(field: String): String? {
            if (isBlank()) return null

            if (length in 2..128) {
                warned.remove(field)
                return this
            }

            if (warned.add(field)) {
                OneRPCModInitializer.LOGGER.warn("$field must be between 2 and 128 characters! Returning null...")
            }

            return null
        }

        class RPCStat internal constructor(
            private val selector: ConfigOptionBuilder<List<String>>,
            private val input: ConfigOptionBuilder<String>
        ) {
            private var cached: List<AbstractRPCElement> = selector.value.mapNotNull(OneRPCElementLoader::find)

            init {
                selector.state.observe { ids ->
                    cached = ids.mapNotNull(OneRPCElementLoader::find)
                }
            }

            fun resolve(fallback: () -> String = { "" }): String {
                if (cached.isEmpty()) return fallback()

                if (cached.size == 1) {
                    return evaluate(cached[0]) ?: fallback()
                }

                var active = 0
                for (element in cached) {
                    if (ready(element)) active++
                }

                if (active == 0) return fallback()

                val interval = (OneRPCInstance.rotation * 20).coerceAtLeast(20)
                val step = (OneRPCScheduler.ticks.client / interval) % active
                var seen = 0

                for (element in cached) {
                    if (!ready(element)) continue
                    if (seen == step) return evaluate(element) ?: fallback()
                    seen++
                }

                return fallback()
            }

            private fun ready(element: AbstractRPCElement): Boolean {
                return element === CustomRPCElement || element.active()
            }

            private fun evaluate(element: AbstractRPCElement): String? {
                if (element === CustomRPCElement) return CustomRPCElement.format(input.value)
                if (!element.active()) return null

                return element.value()
            }
        }
    }
}
