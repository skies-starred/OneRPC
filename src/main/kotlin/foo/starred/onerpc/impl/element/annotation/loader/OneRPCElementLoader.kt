package foo.starred.onerpc.impl.element.annotation.loader

import foo.starred.klassgraph.KlassGraph
import foo.starred.kontext.util.safely
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.config.data.impl.ConfigSelectorOptionData
import foo.starred.onerpc.impl.element.annotation.impl.LoadableRPCElement
import foo.starred.onerpc.impl.element.base.AbstractRPCElement

@LoadableOneRPCModule(-10)
object OneRPCElementLoader {
    private val comparator = compareBy<Class<*>>({ it.getAnnotation(LoadableRPCElement::class.java)?.priority ?: 0 }, { it.name })

    var mapped: Map<String, AbstractRPCElement> = emptyMap()
        private set

    var instances: List<AbstractRPCElement> = emptyList()
        private set

    init {
        KlassGraph.scan(OneRPCElementLoader::class.java, "foo.starred.onerpc.impl.element.impl").use { result ->
            val list = result.annotated<LoadableRPCElement>().sortedWith(comparator)
            val all = mutableListOf<AbstractRPCElement>()

            for (klass in list) {
                if (!AbstractRPCElement::class.java.isAssignableFrom(klass)) continue

                safely {
                    all += klass.getField("INSTANCE").get(null) as AbstractRPCElement
                }
            }

            instances = all
            mapped = all.associateBy { it.id }
        }
    }

    fun find(id: String): AbstractRPCElement? {
        return mapped[id]
    }

    fun options(): List<ConfigSelectorOptionData> {
        return instances.map { ConfigSelectorOptionData(it.id, it.name) }
    }
}
