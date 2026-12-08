package foo.starred.onerpc.config.dsl.impl.builders.config

import foo.starred.kontext.api.data.Observable
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.dsl.base.ConfigScope
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory

class ConfigMainBuilder(
    val key: String,
    val name: String,
    val description: String,
    val default: Boolean = true,
    val toggleable: Boolean = true,
    val category: ConfigCategory = ConfigCategory.MODS
) : ConfigScope {
    val feature = ConfigManager.feature(name, description, key, default, category, toggleable)
    val state = Observable(default)

    override val builder: ConfigMainBuilder
        get() = this

    val value: Boolean
        get() = state.value

    init {
        if (toggleable) {
            ConfigManager.observe(key) {
                state.value = it as? Boolean ?: default
            }
        }
    }
}
