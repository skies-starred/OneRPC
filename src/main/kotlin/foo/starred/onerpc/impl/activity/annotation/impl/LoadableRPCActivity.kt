package foo.starred.onerpc.impl.activity.annotation.impl

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class LoadableRPCActivity(val priority: Int = 0)
