package foo.starred.onerpc.config.data.impl

import foo.starred.onerpc.config.data.base.IConfigElementData

data class ConfigInformationElementData(
    override val name: String = "Information",
    override val key: String,
    val text: String,
    override val parent: String? = null,
    override val description: String? = null,
    override val condition: (() -> Boolean)? = null
) : IConfigElementData {
    override fun with(key: String, parent: String?, description: String?, condition: (() -> Boolean)?): ConfigInformationElementData {
        return copy(key = key, parent = parent, description = description, condition = condition)
    }
}
