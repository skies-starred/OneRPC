package foo.starred.onerpc.config.dsl.impl.builders.option

import foo.starred.kontext.api.data.Observable
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.config.data.base.IConfigElementData
import foo.starred.onerpc.config.dsl.base.ElementBuilder
import foo.starred.onerpc.config.dsl.impl.builders.config.ConfigMainBuilder
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

class ConfigOptionBuilder<T>(
    val builder: ConfigMainBuilder,
    private val default: T,
    private val data: IConfigElementData,
    parent: String? = null
) : ElementBuilder<ConfigOptionBuilder<T>>(parent), ReadOnlyProperty<Any?, T> {
    private val calls = mutableListOf<(ConfigOptionBuilder<T>) -> Unit>()
    private var registered = false

    val state = Observable(default)

    val value: T
        get() = state.value

    lateinit var key: String
        private set

    fun unique(key: String): ConfigOptionBuilder<T> {
        this.key = "${builder.key}.$key"
        register()
        return this
    }

    fun resolve(block: (ConfigOptionBuilder<T>) -> Unit): ConfigOptionBuilder<T> {
        calls += block
        return this
    }

    operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): ReadOnlyProperty<Any?, T> {
        if (!::key.isInitialized) key = "${builder.key}.${property.name}"
        register()
        return this
    }

    override fun getValue(thisRef: Any?, property: KProperty<*>): T {
        return state.value
    }

    private fun register() {
        if (registered) return

        registered = true
        builder.feature.option(data.with(key, parent, description, condition))

        ConfigManager.observe(key) {
            @Suppress("UNCHECKED_CAST")
            state.value = when (default) {
                is Int -> (it as? Number)?.toInt()
                is Double -> (it as? Number)?.toDouble()
                is Float -> (it as? Number)?.toFloat()
                is Long -> (it as? Number)?.toLong()
                is String -> it as? String
                is Boolean -> it as? Boolean
                is List<*> -> (it as? List<*>)?.filterIsInstance<String>()
                else -> it
            } as? T ?: default
        }

        for (call in calls) call(this)
    }
}
