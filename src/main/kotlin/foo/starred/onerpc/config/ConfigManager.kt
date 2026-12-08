package foo.starred.onerpc.config

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.mojang.serialization.Codec
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.storage.impl.generic.extension.jsonObject
import foo.starred.kontext.api.storage.impl.generic.extension.property
import foo.starred.kontext.api.storage.impl.generic.impl.GenericJsonStore
import foo.starred.onerpc.OneRPCModInitializer
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.config.data.feature.ConfigFeatureData
import foo.starred.onerpc.config.dsl.impl.category.ConfigCategory
import foo.starred.onerpc.impl.activity.annotation.loader.OneRPCActivityLoader
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity

@LoadableOneRPCModule(-20)
object ConfigManager {
    private val json = GenericJsonStore(OneRPCModInitializer.Data.id, "config")
    private var priority by json.property("priority", emptyList(), Codec.STRING.listOf())
    private val listeners = mutableListOf<(String) -> Unit>()

    val values = mutableMapOf<String, Any>()
    val features = mutableListOf<ConfigFeatureData>()
    val states = mutableMapOf<String, Observable<Any>>()

    init {
        val data by json.jsonObject("data")

        for ((key, element) in data.entrySet()) {
            values[key] = element.deserialize()
        }
    }

    fun feature(name: String, description: String, key: String, default: Any?, category: ConfigCategory = ConfigCategory.MODS, toggleable: Boolean = true): ConfigFeatureData {
        val existing = features.firstOrNull { it.key == key }
        if (existing != null) return existing

        return ConfigFeatureData(name, description, key, default, category, toggleable).also {
            features += it
            if (toggleable) it.default(key, default)
        }
    }

    fun update(key: String, value: Any) {
        values[key] = value
        states[key]?.value = value
        for (listener in listeners.toList()) listener(key)
        save(false)
    }

    fun observe(key: String, listener: (Any) -> Unit) {
        val target = get(key) ?: return
        states.getOrPut(key) { Observable(target) }.observe(listener).also { listener(it.value) }
    }

    fun listen(listener: (String) -> Unit) {
        if (listener in listeners) return
        listeners += listener
    }

    fun unlisten(listener: (String) -> Unit) {
        listeners -= listener
    }

    fun get(key: String): Any? {
        return values[key]
    }

    fun reorder(order: List<String>) {
        priority = order
        save(true)
        OneRPCActivityLoader.reorder()
    }

    fun ordered(source: List<AbstractRPCActivity>): List<AbstractRPCActivity> {
        val lookup = source.associateBy { it.name }
        val current = priority.filter { it in lookup }.toMutableList()
        val missing = source.filter { it.name !in current }.sortedWith(compareBy({ it.priority }, { it.name }))

        for (item in missing) {
            val index = current.indexOfFirst { (lookup[it]?.priority ?: Int.MAX_VALUE) > item.priority }.takeIf { it >= 0 } ?: current.size
            current.add(index, item.name)
        }

        if (current != priority) {
            priority = current
            save(true)
        }

        val rank = current.withIndex().associate { it.value to it.index }
        return source.sortedWith(compareBy({ rank[it.name] ?: Int.MAX_VALUE }, { it.priority }, { it.name }))
    }

    fun save(force: Boolean) {
        val data = JsonObject()

        for (feature in features) {
            for (key in feature.all()) {
                val value = values[key] ?: continue
                data.add(key, value.serialize())
            }
        }

        var data0 by json.jsonObject("data")
        data0 = data

        if (force) json.save()
    }

    private fun JsonElement.deserialize(): Any {
        return when {
            isJsonPrimitive -> asJsonPrimitive.run {
                when {
                    isBoolean -> asBoolean
                    isNumber -> asNumber.let { if (it.toDouble() % 1.0 == 0.0) it.toInt() else it.toDouble() }
                    else -> asString
                }
            }

            isJsonArray -> asJsonArray.map { it.deserialize() }
            isJsonObject -> asJsonObject.entrySet().associate { it.key to it.value.deserialize() }
            else -> toString()
        }
    }

    private fun Any.serialize(): JsonElement {
        return when (this) {
            is Boolean -> JsonPrimitive(this)
            is Number -> JsonPrimitive(this)
            is String -> JsonPrimitive(this)
            is List<*> -> JsonArray().also { array ->
                for (item in this) item?.let { array.add(it.serialize()) }
            }
            is Map<*, *> -> JsonObject().also { table ->
                for ((key, value) in this) {
                    if (key is String && value != null) table.add(key, value.serialize())
                }
            }
            else -> JsonPrimitive(toString())
        }
    }
}
