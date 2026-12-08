package foo.starred.onerpc.impl.activity.annotation.loader

import foo.starred.klassgraph.KlassGraph
import foo.starred.kontext.util.safely
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule
import foo.starred.onerpc.annotation.loader.OneRPCAnnotationLoader
import foo.starred.onerpc.config.ConfigManager
import foo.starred.onerpc.impl.activity.annotation.impl.LoadableRPCActivity
import foo.starred.onerpc.impl.activity.base.AbstractRPCActivity

@LoadableOneRPCModule(0)
object OneRPCActivityLoader {
    private val comparator = compareBy<Class<*>>({ it.getAnnotation(LoadableRPCActivity::class.java)?.priority ?: 0 }, { it.name })
    private var base: List<AbstractRPCActivity> = emptyList()

    var instances: List<AbstractRPCActivity> = emptyList()
        private set

    init {
        KlassGraph.scan(OneRPCAnnotationLoader::class.java, "foo.starred.onerpc.impl.activity.impl").use { result ->
            val list = result.annotated<LoadableRPCActivity>().sortedWith(comparator)
            val all = mutableListOf<AbstractRPCActivity>()

            for (klass in list) {
                if (!AbstractRPCActivity::class.java.isAssignableFrom(klass)) continue

                safely {
                    all += klass.getField("INSTANCE").get(null) as AbstractRPCActivity
                }
            }

            base = all.sortedWith(compareBy({ it.priority }, { it.name }))
            reorder()
        }
    }

    fun reorder() {
        instances = ConfigManager.ordered(base)
    }
}
