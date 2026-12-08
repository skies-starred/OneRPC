package foo.starred.onerpc.annotation.loader

import foo.starred.klassgraph.KlassGraph
import foo.starred.kontext.util.safely
import foo.starred.onerpc.annotation.impl.LoadableOneRPCModule

object OneRPCAnnotationLoader {
    private val comparator = compareBy<Class<*>>({ it.getAnnotation(LoadableOneRPCModule::class.java)?.priority ?: 0 }, { it.name })

    fun init(pkg: String = "foo.starred.onerpc") {
        KlassGraph.scan(OneRPCAnnotationLoader::class.java, pkg).use { result ->
            val list = result.annotated<LoadableOneRPCModule>().sortedWith(comparator)

            for (klass in list) {
                safely {
                    Class.forName(klass.name)
                }
            }
        }
    }
}
