package foo.starred.onerpc.impl.element.annotation.impl

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class LoadableRPCElement(val priority: Int = 0)
