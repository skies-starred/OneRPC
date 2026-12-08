package foo.starred.onerpc.config.data.impl

import foo.starred.onerpc.config.data.base.IConfigElementData

data class ConfigGroupElementData(
    override val name: String,
    override val key: String,
    val collapsed: Boolean = true,
    override val parent: String? = null,
    override val description: String? = null,
    override val condition: (() -> Boolean)? = null
) : IConfigElementData {
    override fun with(key: String, parent: String?, description: String?, condition: (() -> Boolean)?): ConfigGroupElementData {
        return copy(key = key, parent = parent, description = description, condition = condition)
    }
}
