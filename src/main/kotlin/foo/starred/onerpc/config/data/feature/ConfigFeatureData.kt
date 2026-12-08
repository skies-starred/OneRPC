package foo.starred.onerpc.config.data.feature

import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.base.IConfigElementData
import foo.starred.onerpc.config.data.impl.ConfigButtonElementData
import foo.starred.onerpc.config.data.impl.ConfigGroupElementData
import foo.starred.onerpc.config.data.impl.ConfigInformationElementData
import foo.starred.onerpc.config.data.impl.ConfigSelectorElementData
import foo.starred.onerpc.config.data.impl.ConfigSliderElementData
import foo.starred.onerpc.config.data.impl.ConfigSwitchElementData
import foo.starred.onerpc.config.data.impl.ConfigTextInputElementData
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory

data class ConfigFeatureData(
    val name: String,
    val description: String,
    val key: String,
    val default: Any?,
    val category: ConfigCategory = ConfigCategory.MODS,
    val toggleable: Boolean = true
) {
    val options = mutableListOf<IConfigElementData>()

    fun option(data: IConfigElementData) {
        options += data

        when (data) {
            is ConfigSwitchElementData -> default(data.key, data.default)
            is ConfigSliderElementData -> default(data.key, data.default)
            is ConfigSelectorElementData -> default(data.key, if (data.multi) data.default else data.default.firstOrNull() ?: "")
            is ConfigTextInputElementData -> default(data.key, data.default)
            is ConfigGroupElementData -> default(data.key, !data.collapsed)
            else -> {}
        }
    }

    fun all(): List<String> {
        val base = if (toggleable) listOf(key) else emptyList()

        return base + options.flatMap {
            when (it) {
                is ConfigButtonElementData, is ConfigGroupElementData, is ConfigInformationElementData -> emptyList()
                else -> listOf(it.key)
            }
        }
    }

    fun default(key: String, default: Any?) {
        if (key !in ConfigManager.values && default != null) ConfigManager.values[key] = default
    }
}
