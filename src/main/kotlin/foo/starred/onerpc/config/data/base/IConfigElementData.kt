package foo.starred.onerpc.config.data.base

interface IConfigElementData {
    val name: String
    val key: String
    val parent: String?
    val description: String?
    val condition: (() -> Boolean)?

    fun with(key: String, parent: String?, description: String?, condition: (() -> Boolean)?): IConfigElementData
}
