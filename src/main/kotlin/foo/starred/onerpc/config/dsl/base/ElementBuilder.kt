package foo.starred.onerpc.config.dsl.base

import foo.starred.onerpc.config.dsl.impl.builders.option.ConfigOptionBuilder

@Suppress("UNCHECKED_CAST")
abstract class ElementBuilder<T : ElementBuilder<T>>(
    open val parent: String? = null
) {
    var description: String? = null
    var condition: (() -> Boolean)? = null

    fun description(description: String): T {
        this.description = description
        return this as T
    }

    fun visibleWhen(predicate: () -> Boolean): T {
        condition = predicate
        return this as T
    }

    fun <V> visibleWhen(option: ConfigOptionBuilder<V>, predicate: (V) -> Boolean): T {
        condition = { predicate(option.value) }
        return this as T
    }
}
