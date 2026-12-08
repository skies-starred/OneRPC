package foo.starred.onerpc.annotation.impl

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class LoadableOneRPCModule(val priority: Int = 0)
