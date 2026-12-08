package foo.starred.onerpc.config.dsl.base

import foo.starred.onerpc.config.data.base.IConfigElementData
import foo.starred.onerpc.config.data.impl.ConfigButtonElementData
import foo.starred.onerpc.config.data.impl.ConfigInformationElementData
import foo.starred.onerpc.config.data.impl.ConfigSelectorElementData
import foo.starred.onerpc.config.data.impl.ConfigSelectorOptionData
import foo.starred.onerpc.config.data.impl.ConfigSliderElementData
import foo.starred.onerpc.config.data.impl.ConfigSwitchElementData
import foo.starred.onerpc.config.data.impl.ConfigTextInputElementData
import foo.starred.onerpc.config.dsl.impl.builders.config.ConfigMainBuilder
import foo.starred.onerpc.config.dsl.impl.builders.group.ConfigGroupBuilder
import foo.starred.onerpc.config.dsl.impl.builders.option.ConfigOptionBuilder

interface ConfigScope {
    val builder: ConfigMainBuilder
    val parent: String?
        get() = null

    fun switch(name: String, default: Boolean = false): ConfigOptionBuilder<Boolean> {
        return option(default, ConfigSwitchElementData(name, "", default))
    }

    fun <T : Number> slider(name: String, default: T, min: T, max: T, unit: String = "", double: Boolean = false): ConfigOptionBuilder<T> {
        return option(default, ConfigSliderElementData(name, "", min.toDouble(), max.toDouble(), default.toDouble(), double, unit))
    }

    fun input(name: String, default: String = "", placeholder: String = "", max: Int = Int.MAX_VALUE): ConfigOptionBuilder<String> {
        return option(default, ConfigTextInputElementData(name, "", default, placeholder, max))
    }

    fun selector(name: String, options: List<ConfigSelectorOptionData>, default: String = options.firstOrNull()?.id ?: ""): ConfigOptionBuilder<String> {
        return option(default, ConfigSelectorElementData(name, "", options, listOf(default), false))
    }

    fun selector(name: String, options: List<ConfigSelectorOptionData>, default: List<String>): ConfigOptionBuilder<List<String>> {
        return option(default, ConfigSelectorElementData(name, "", options, default, true))
    }

    fun selector(name: String, options: Map<String, String>, default: String = options.keys.firstOrNull() ?: ""): ConfigOptionBuilder<String> {
        return selector(name, options.map { ConfigSelectorOptionData(it.key, it.value) }, default)
    }

    fun group(name: String, collapsed: Boolean = true): ConfigGroupBuilder {
        return ConfigGroupBuilder(builder, name, collapsed, parent)
    }

    fun button(text: String, onClick: () -> Unit): ConfigOptionBuilder<String> {
        return option(text, ConfigButtonElementData(text, "${builder.key}.button_${text.hashCode()}", onClick))
    }

    fun information(text: String): ConfigOptionBuilder<String> {
        return option(text, ConfigInformationElementData("Information", "${builder.key}.info_${text.hashCode()}", text))
    }

    fun information(name: String, text: String): ConfigOptionBuilder<String> {
        return option(text, ConfigInformationElementData(name, "${builder.key}.info_${name.hashCode()}_${text.hashCode()}", text))
    }

    fun <T> option(default: T, data: IConfigElementData): ConfigOptionBuilder<T> {
        return ConfigOptionBuilder(builder, default, data, parent)
    }
}
